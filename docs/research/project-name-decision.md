# Project name decision

**Review date:** 2026-12-02

**Selected product name:** Netra

**Repository slug:** `netra-api`

## Decision

Use **Netra** as the short product name and `netra-api` as the repository slug. The coined name begins with “Net,” which hints at the network-status scope while leaving room for the project to grow across Paper and Velocity. It ranked first for clarity, pronunciation, distinctiveness, and room to grow. Keep the public description explicit: “Read-only REST API plugins for Paper and Velocity Minecraft servers.”

## Candidate findings

Netra was the preferred candidate. The exact-term search of the official Modrinth plugin catalog returned zero results at the time of review. [1] The GitHub check found exact-name repositories, including `The-Robotics-Forum/netra`, which had 47 stars, and smaller projects. The naming checker used 1,000 stars as its “famous repository” threshold, so its `free` result did not mean globally unique or clear of all collisions. [2]

A crowd-sourced Urban Dictionary page has several entries for “Netra,” including one sexualized definition and a personal-name entry that describes it as a Hindi word for “eyes.” [3] This is a low-confidence slang signal, not evidence that “Netra” is a common English word. Treat it as a residual naming risk; use a clear English project description so the product category is unambiguous.

Beacon was rejected because Modrinth already lists an exact-name Velocity plugin that forwards forced-host pings through TCPShield. [4] Radar was not selected because the Minecraft plugin catalog includes related projects RadarX and RadarLink, increasing category confusion. [5] [6] Nodra remained a fallback: the official Modrinth exact-term plugin search returned no result, but an existing software project uses Nodra for an edge runtime/control plane covering MQTT/HTTP, device state, and fleet health. [7] [8]

The target repository slug `motaz-darawsha/netra-api` did not resolve to an existing repository when checked with the authenticated GitHub CLI on 2026-12-02. The user's existing empty public repository was renamed to this slug on 2026-12-02. GitHub read-back confirmed public visibility and the requested description and topics.

## Checks not performed

No domains were searched, registered, or reserved, as requested. Trademark registers, app stores, social handles, and native-speaker review were not checked. This decision is not legal clearance and does not guarantee exclusive use of the name.

## References

[1]: https://api.modrinth.com/v2/search?query=Netra&facets=%5B%5B%22project_type%3Aplugin%22%5D%5D&limit=20 "Official Modrinth exact-name search for Netra plugins"
[2]: https://github.com/The-Robotics-Forum/netra "Exact-name Netra repository found in the GitHub check"
[3]: https://www.urbandictionary.com/define.php?term=Netra "Crowd-sourced Urban Dictionary entries for Netra"
[4]: https://modrinth.com/plugin/beacon "Beacon Velocity plugin on Modrinth"
[5]: https://modrinth.com/plugin/radarx "RadarX plugin on Modrinth"
[6]: https://modrinth.com/plugin/radarlink "RadarLink plugin on Modrinth"
[7]: https://github.com/zyvorai/nodra "Nodra edge runtime project on GitHub"
[8]: https://api.modrinth.com/v2/search?query=Nodra&facets=%5B%5B%22project_type%3Aplugin%22%5D%5D&limit=20 "Official Modrinth exact-name search for Nodra plugins"
