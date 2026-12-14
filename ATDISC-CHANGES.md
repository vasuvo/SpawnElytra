# Our changes to SpawnElytra

SpawnElytra is made by Knabbiii (MIT). This file lists everything ATDisc changed in it.
Anything not listed here is the author's original code. The author's code alone is on the branch `original`;
`python tools/fork.py diff SpawnElytra` in the ATDisc workspace shows the exact difference.

Each entry needs What, Why, Files (in backticks, `*` allowed), Since and Status. How it works:
`plugins/MODIFYING.md` in the workspace.

## C1: Project files and version

- **What:** `CLAUDE.md`, this document, the fork section in the README, the version number and plugin description, and unit tests in the build.
- **Why:** Working notes, and labels the build as ours.
- **Files:** `CLAUDE.md`, `README.md`, `build.gradle.kts`, `src/main/resources/plugin.yml`
- **Since:** 2.6.1-pads.1 (ba20bc0)
- **Status:** active
- **When updating:** The version is in both `build.gradle.kts` and `plugin.yml`.

## C2: Jump pads

- **What:** `/spawnelytra pad add`, `remove`, `power` and `list`. Stepping on a pad launches a player straight up into the usual glide. Pads are stored in `pads.yml`; the settings are under `pads:`, the permission is `spawnelytra.pad`. The start of a glide was moved out of `onDoubleJump` into `startFlight`, so both use the same code.
- **Why:** The user wanted jump pads for ATDisc, and no existing plugin had them.
- **Files:** `src/main/java/de/knabbiii/spawnelytra/pads/*`, `src/test/java/de/knabbiii/spawnelytra/pads/*`, `src/main/java/de/knabbiii/spawnelytra/SpawnElytra.java`, `src/main/java/de/knabbiii/spawnelytra/commands/SpawnElytraCommand.java`, `src/main/java/de/knabbiii/spawnelytra/listener/SpawnBoostListener.java`, `src/main/resources/config.yml`, `src/main/resources/plugin.yml`
- **Since:** 2.6.1-pads.1 (ba20bc0); made reliable with high ping in pads.2 (db88a6e)
- **Status:** active
- **When updating:** `padStore` must be created before the first `getConfig()` in `onEnable`.

## C3: Pads without double-jump flight

- **What:** `spawnFlightEnabled: false` turns the original double-jump at spawn off. The plugin then also leaves players with a real elytra alone.
- **Why:** ATDisc only uses the pads.
- **Files:** `src/main/java/de/knabbiii/spawnelytra/listener/SpawnBoostListener.java`, `src/main/resources/config.yml`
- **Since:** 2.6.1-pads.1 (ba20bc0)
- **Status:** active

## C4: Bedrock boost without the F key

- **What:** Gliding Bedrock players boost by pressing jump, sneaking (the author's way) or tapping/attacking. If they do none of these, they are boosted automatically after `bedrockAutoBoostDelay` seconds (default 2, 0 = off), never downward. Whether someone plays on Bedrock is checked again when the glide starts, and the hint text is new (`bedrockBoostHintAuto`, `bedrockBoostHint` in `messages.yml`, instead of `bedrockActivation`).
- **Why:** Bedrock has no off-hand key, and sneaking alone didn't work for players on ATDisc.
- **Files:** `src/main/java/de/knabbiii/spawnelytra/listener/BedrockBoostControls.java`, `src/test/java/de/knabbiii/spawnelytra/listener/*`, `src/main/java/de/knabbiii/spawnelytra/listener/SpawnBoostListener.java`, `src/main/resources/config.yml`, `src/main/resources/messages.yml`, `README.md`
- **Since:** 2.6.1-pads.3
- **Status:** active
- **When updating:** The jump key is read by reflection, because the author compiles against an older API.

## C5: Pads work in Creative

- **What:** Pads also launch Creative players into the glide. They keep their Creative flight: flying over a pad does nothing, and double-tapping jump during the launch or glide switches to normal flight. The double-jump at spawn still ignores Creative, as the author made it.
- **Why:** Pads did nothing in Creative, because they used the author's game mode check for the double-jump.
- **Files:** `src/main/java/de/knabbiii/spawnelytra/listener/SpawnBoostListener.java`, `README.md`
- **Since:** 2.6.1-pads.4
- **Status:** active
- **When updating:** Any new `setAllowFlight(false)` from the author on a gliding player needs the `hasNativeFlight` check.

## Updates from the author

| Date | Author's version | Our version | Notes |
| :--- | :--- | :--- | :--- |
| 2026-12-03 | 2.6.1 | 2.6.1-pads.1 | Starting point (9a84bbc) |
