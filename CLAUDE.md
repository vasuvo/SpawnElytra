# CLAUDE.md: SpawnElytra (ATDisc fork)

Notes for future Claude sessions. The README's "ATDisc fork" section is the user-facing summary.

## What this is

- Fork of [Knabbiii/SpawnElytra](https://github.com/Knabbiii/SpawnElytra) (MIT), forked at
  upstream 2.6.1 (commit 9a84bbc) on 2026-12-03. `origin` = vasuvo/SpawnElytra, `upstream` =
  Knabbiii/SpawnElytra, branch `original` = only the author's code. Our changes are listed in ATDISC-CHANGES.md;
  take the author's updates with `python tools/fork.py update SpawnElytra` (workspace `plugins/MODIFYING.md`).
- Lives at `Desktop/Claude/ATDisc/plugins/SpawnElytra`. Released and deployed through the ATDisc
  workspace (`bash tools/release.sh plugins/SpawnElytra`, then `ATDisc/plugins/README.md`).
- **GitHub and commits: vasuvo only** (repo-local identity and gh credential helper are set).
- Version scheme: `<upstream version>-pads.<n>`, set in both `build.gradle.kts` and
  `src/main/resources/plugin.yml` (plugin.yml is not expanded by Gradle). Bump before every release.

## Why the user wanted it

Jump pads for ATDisc: step on a pad, get launched, glide with a temporary elytra, lose it on
landing. No existing open-source plugin did that (researched 2026-12-03); this one already had
the hard part, elytra-free gliding that also works for Bedrock (Geyser) players.

User decisions: pads are created only by admins with a command (players can't build pads in
survival), and pads launch **straight up only** (players steer the glide themselves).

## How pads work (code map)

- `pads/JumpPad` record (world, block x/y/z, power), `pads/PadStore` (pads.yml, owned by the
  plugin main class so it survives `/spawnelytra reload`), `pads/LaunchMath` (pure, unit-tested).
- **Startup order matters:** the first `getConfig()` in `onEnable` runs the overridden
  `reloadConfig()`, which builds the listener, and the listener takes the pad store in its
  constructor. So `padStore` is created before `saveDefaultConfig()`/`getConfig()` (pads.1 got
  this wrong: pads did nothing until `/spawnelytra reload`).
- `listener/SpawnBoostListener`:
  - `onMoveOntoPad` (PlayerMoveEvent, MONITOR) fires only on block-to-block moves, checks the feet
    block then the block below.
  - `launchFromPad` sets velocity (0, power, 0), plays sound/particles, then a 1-tick task feeds
    the server-side Y into `pads/AscentTracker` (pure, unit-tested). Movement is client-driven, so
    with ping the server sees the player still on the pad for several ticks after launch: the
    tracker waits until Y is 1 block above the pad before judging anything (pads.1 checked after
    3 ticks, saw "on ground", and dropped the launch with no glide and no fall protection). Apex =
    no new high for 3 ticks or 0.3 below the high, or 80 ticks. If the server never sees the
    player leave, the next fall-damage hit is cancelled.
  - `startFlight` was extracted from upstream's `onDoubleJump`, so both triggers share it.
  - Creative (pads.4): `isPadGameMode` allows it for pads only; the author's `isGameModeAllowed` still
    keeps double-jump out of Creative. So a Creative player in `flying` always came from a pad. Never call
    `setAllowFlight(false)` on them (check `hasNativeFlight` first): they'd lose Creative flight until
    the next game mode switch.
  - Fall damage is cancelled during the ascent (`padAscents`) and the glide (`flying`).
  - `spawnFlightEnabled: false` turns off upstream's double-jump area entirely. With it off, the
    5-tick loop also stops forcing `allowFlight=false` on players gliding with a real elytra.
- Upstream compiles against spigot-api 1.20.1 with a Java 21 toolchain; keep that (it is what
  makes one jar run on 1.20 through 26.x). Particle/Sound names must exist in 1.20.1.

## ATDisc deployment notes

- ATDisc runs it pads-only: `spawnFlightEnabled: false` (the user asked for jump pads, not
  double-jump flight around spawn; turn it on only if they ask) and `checkForUpdates: false` (it
  would nag about upstream versions).
- There is no automated in-game test; the user tests on ATDisc as Vasuvo.
