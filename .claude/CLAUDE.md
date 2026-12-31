# Orcs 'N' Trolls: working notes for Claude

Fabric mod for Minecraft 1.20.1 (Yarn `1.20.1+build.10`, Java 17). Mod id `orcsntrolls`,
base package `net.elektrosonikai.orcsntrolls`. Claude Code loads this file automatically.

## Rules from the user

- **Documentation phase, since 2026-12-30.** The user is still planning. Record designs and answers in `docs/`, and don't
  implement new features until they ask for it.
- **Never commit or push.** The user does both. Leave finished work uncommitted and say so. Don't offer to do it.
- **Be careful with anything that is not in version control.** Git cannot restore it, so ask before changing, moving or
  deleting it. Outside the repo, in the instance's `mods/` folder (this project's parent): `models/` (the original
  Blockbench files), `animations/`, `entities/` and `textures/`. Also the `OrcTower` world in the instance's `saves/`,
  where the tower was built. Check `git status` too, since new files in the project may not be committed yet.
- **Keep new code files to 300 lines or fewer.** Split by responsibility before a file gets there.
  Four files are already over (`ModAnimations`, `CaveTroll1Entity`, `GorthirEntity`, `OrcSoldier1Entity`).
  Put new features in new classes instead of growing those, and don't refactor them unless asked.
- **Record vanilla and third-party usage.** When code calls, extends or copies something from vanilla or
  another mod, note it in the matching `docs/dev/` page and in `docs/dev/vanilla-and-library-usage.md`.
  Check that page first, so the same job is done the same way everywhere.
- **Document every change** in `docs/changelogs/`, and update the `dev/` and `user/` pages it affects.

## Purpose of each documentation folder

| Folder | Purpose | Update it when |
| --- | --- | --- |
| `docs/design/` | The user's high-level plan for what the mod should become, including features that don't exist yet. Theirs to decide. `reference/` holds images they gave as references. | The user gives or changes a requirement, or answers an open question |
| `docs/dev/` | Notes for developers on how things are implemented now, including what each feature uses from vanilla and other mods, so code stays consistent and organised | Code changes, or reading the code shows a page is wrong or incomplete |
| `docs/user/` | Player documentation: what each feature does and how to use it | Something a player would notice changes |
| `docs/changelogs/` | A record of changes, one file per mod version | Anything changes, docs included |
| `.claude/` | Notes and instructions for Claude on how to work on this project | The user gives a lasting instruction about how to work |

Each folder in `docs/` has a `README.md` that lists its pages. Add new pages to it.
Read `docs/dev/known-issues.md` before touching an area: it lists the bugs and leftovers already found.

## Working on docs

- `design/` describes intent, `dev/` and `user/` describe the code as it is. Never describe a planned
  feature as if it exists.
- In `design/`, keep the user's requirements apart from proposals and open questions.
- User pages contain no class names. Dev pages use the real names from the code.
- Mark behaviour as untested until it has been seen working in the game.

## Working on code

- Animation times from the user and Blockbench are `m:ss:cc`: `0:00:35` is 0.35 s, which is 7 ticks.
  One tick is 0.05 s.
- To check a vanilla signature, run `javap` on the Yarn-mapped jar under
  `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged/`.
- `./gradlew build` compiles. `./gradlew runDatagen` writes `src/main/generated`, which is not in the repo.
- Before adding tracked data to `GorthirEntity`, read the tracked data entry in `known-issues.md`.
