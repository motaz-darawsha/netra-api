#!/usr/bin/env python3
"""Small, bounded loopback HTTP benchmark for an already-running isolated Paper test server."""
import argparse
import concurrent.futures
import json
import os
import platform
import sys
import time
import urllib.error
import urllib.request
from collections import Counter, defaultdict
from pathlib import Path


def percentile(values, p):
    if not values:
        return None
    ordered = sorted(values)
    index = max(0, min(len(ordered) - 1, int((len(ordered) - 1) * p + 0.999999)))
    return round(ordered[index], 3)


def latency_summary(values):
    return {
        "count": len(values),
        "p50": percentile(values, .50),
        "p95": percentile(values, .95),
        "p99": percentile(values, .99),
        "max": round(max(values), 3) if values else None,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--port", type=int, required=True)
    parser.add_argument("--key-file", type=Path, required=True)
    parser.add_argument("--seconds", type=int, default=8)
    parser.add_argument("--concurrency", type=int, default=4)
    args = parser.parse_args()
    if not 1 <= args.seconds <= 30 or not 1 <= args.concurrency <= 8:
        parser.error("seconds must be 1..30 and concurrency must be 1..8")
    key = args.key_file.read_text(encoding="ascii").strip()
    endpoint = f"http://127.0.0.1:{args.port}/api/v1/status"
    request = urllib.request.Request(endpoint, headers={"Authorization": "Bearer " + key})
    deadline = time.monotonic() + args.seconds

    def worker():
        local_statuses = Counter()
        local_latencies = defaultdict(list)
        local_sizes = defaultdict(list)
        while time.monotonic() < deadline:
            started = time.perf_counter()
            status = None
            size = 0
            try:
                with urllib.request.urlopen(request, timeout=2) as response:
                    body = response.read()
                    status, size = response.status, len(body)
            except urllib.error.HTTPError as exc:
                body = exc.read()
                status, size = exc.code, len(body)
            except Exception as exc:  # report only exception class, never request/key data
                status = "transport_error:" + type(exc).__name__
            local_statuses[str(status)] += 1
            local_latencies[str(status)].append((time.perf_counter() - started) * 1000)
            local_sizes[str(status)].append(size)
        return local_statuses, local_latencies, local_sizes

    started = time.monotonic()
    statuses = Counter()
    latencies = defaultdict(list)
    sizes = defaultdict(list)
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.concurrency) as pool:
        for local_statuses, local_latencies, local_sizes in pool.map(lambda _: worker(), range(args.concurrency)):
            statuses.update(local_statuses)
            for status, samples in local_latencies.items():
                latencies[status].extend(samples)
            for status, samples in local_sizes.items():
                sizes[status].extend(samples)
    elapsed = time.monotonic() - started
    accepted = statuses.get("200", 0)
    payload_summary = {}
    for status, samples in sorted(sizes.items()):
        nonzero = [size for size in samples if size]
        payload_summary[status] = {
            "responses": len(samples),
            "min_bytes": min(nonzero) if nonzero else 0,
            "max_bytes": max(nonzero) if nonzero else 0,
            "mean_bytes": round(sum(nonzero) / len(nonzero), 2) if nonzero else 0,
        }
    result = {
        "target": "127.0.0.1",
        "route": "/api/v1/status",
        "method": "GET",
        "request_body_bytes": 0,
        "duration_seconds": round(elapsed, 2),
        "concurrency": args.concurrency,
        "requests_total": sum(statuses.values()),
        "http_200": accepted,
        "http_429": statuses.get("429", 0),
        "other_status_or_errors": {k: v for k, v in sorted(statuses.items()) if k not in ("200", "429")},
        "successful_requests_per_second": round(accepted / elapsed, 2) if elapsed else 0,
        "latency_ms_by_status": {status: latency_summary(values) for status, values in sorted(latencies.items())},
        "response_payload_bytes_by_status": payload_summary,
        "host": {"os": platform.platform(), "cpu_count": os.cpu_count()},
        "limits": "isolated loopback only; max 8 workers, max 30 seconds; not a saturation/soak/tick-impact test",
    }
    print(json.dumps(result, indent=2))
    has_transport_error = any(key.startswith("transport_error:") for key in statuses)
    return 0 if not has_transport_error and latencies.get("200") else 1


if __name__ == "__main__":
    sys.exit(main())
