#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
JDK21="${JDK21_HOME:-/usr/lib/jvm/java-21-openjdk-arm64}"
JDK25="${JDK25_HOME:-$ROOT/dev-environment/java/jdk-25}"
for spec in "21:$JDK21" "25:$JDK25"; do
  version="${spec%%:*}"; home="${spec#*:}"
  test -x "$home/bin/java" || { echo "Missing Java $version at $home" >&2; exit 1; }
  "$home/bin/java" -version 2>&1 | head -n 3
  actual="$("$home/bin/java" -XshowSettings:properties -version 2>&1 | awk '/java.specification.version =/{print $3;exit}')"
  test "$actual" = "$version" || { echo "Expected Java $version, found $actual" >&2; exit 1; }
done
"$ROOT/gradlew" --version
