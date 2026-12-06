# Fueling Mordröm: Control Panel

Fabric horror mod: *"When your nightmares turn real."* Sleeping drags you through dreams
and nightmares until **Mordröm** crosses into your world. Find your **Free Will** to survive.

This file is the **main control panel**. Keep it short: project facts, rules, and links.
Details live in `docs/`.

## 📍 Navigation

| Doc | What's in it |
|---|---|
| [docs/story.md](docs/story.md) | **The canon story**, act by act: lore notes merged with what the code does, plus open questions |
| [docs/known-issues.md](docs/known-issues.md) | Bugs and story gaps waiting to be fixed |
| [docs/sources/](docs/sources/) | Raw lore from the author's old chats: `lore-chatgpt-0-first-chat.txt` (oldest, the original design) and `lore-chatgpt-1.txt` (later). Read-only: never edit, merge into story.md |

## 📖 The story in brief
Sleep drives everything. Each sleep goes one step deeper: **Dream → Nightmare: Whisper →
Nightmare: Solution** (a "Warning" book on a lectern: open it → countdown → jumpscare →
back to spawn) **→ Nightmare: Mordröm** (a brief confrontation with him). A **Fake Mr. Kuzu**
player appears after it. Then the days escalate: **Day 1** One Eye watches → **Day 2** Two
Eyes hunts and kills on contact → **Day 3** Mordröm arrives at sunset ("He is here. RUN!" →
"..." → "Only death."), a survival chase, and the day is held until he's resolved. Dying to
him **resets the days**, a cycle of fear. The only way
out is the **Free Will** paper, hidden in a birch house in a Flower Forest (the compass
leads there, advancement "Freedom to exist"). **Day 4:** without it you're sent into the
abyss (bad ending); with it you get the good ending. The world never returns to normal.

**Lore rule:** the author's notes (📜 in story.md) are canon. Between sources, later beats
earlier (code ≈ notes 1 > notes 0). Code-only details are not canon
yet. Never invent backstory: unknowns stay marked ❓ until the author answers. Where lore and
code disagree (🆚), ask the author before changing either.

**Doc rules**
- When a section here (or any doc) gets big, **split it into its own file under `docs/`**
  (by story arc or feature, e.g. `docs/entities/mordrom.md`, `docs/dimensions.md`) and
  leave a one-line link in the table above.
- Story changes go in `docs/story.md`. When the author confirms or changes a ❓ guess there,
  update the marker.
- When a bug from `docs/known-issues.md` is fixed, delete it from that file (git history
  keeps the record).

## 🧱 Tech stack

| | |
|---|---|
| Minecraft | **1.21.11** (ported from 1.20.1 in Dec 2026) |
| Loader | Fabric Loader 0.20.1, Fabric API 0.141.7+1.21.11 |
| Build | Loom 1.19 (`net.fabricmc.fabric-loom-remap`), Gradle 9.8.2 |
| Mappings | **Official Mojang** (not Yarn): `Identifier`, `ServerLevel`, `Component`... |
| Java | Mod targets **21**; Gradle itself runs on **JDK 25** (`gradle/gradle-daemon-jvm.properties`) |
| Animation | GeckoLib **5.4.6** |
| Mod id / package | `fuelingmordrom` / `net.fuelingmordrom` |

Future target: **26.x** (unobfuscated; switching to Mojang mappings already did most of
the work). GeckoLib supports 26.1.

## ⚙️ Commands

```
gradlew build          # compile + jar -> build/libs/
gradlew runClient      # play in dev (run/ folder; old 1.20.1 saves in run/saves are untouched)
gradlew runGametest    # headless smoke test: boots a server, loads datapack + dimensions, exits
gradlew genSources     # decompiled MC sources, for looking up 1.21.11 APIs
```

## 🗂️ Code map

```
src/main/java/net/fuelingmordrom/
  FuelingMordromMod.java      main init + per-tick story director (day-based spawns, ending)
  event/SleepEventHandler     bed -> dream/nightmare sequence, wake-up, lectern, Kuzu join
  event/BanEventHandler       kick banned players on join
  progression/                per-player story state (SavedData in the overworld)
  entity/                     Mordrom, OneEye, TwoEyes ("Zoomer"), Scribble, FakeMrKuzu
  item/                       StructureCompassItem, FreeWillItem, ModItems
  world/StructureSpawner      places the Free Will house + chest in a flower forest
  effects/EffectsManager      shared state for jumpscare/cutscene/fake crash (singleplayer only)
  network/FakeCrashPayload    S2C packet type for the fake crash
  mixin/                      server mixins (FakePlayerMixin, PlayerEntityMixin)
src/client/java/net/fuelingmordrom/
  client/                     client init, GeckoLib models + renderers
  hud/                        JumpscareHUD, FakeTabListHud (Fabric HudElementRegistry)
  mixin/                      Camera (cutscene), GameRenderer (shake), Minecraft (fake crash)
src/main/resources/
  assets/fuelingmordrom/geckolib/{models,animations}/   GeckoLib 5 asset location
  assets/fuelingmordrom/items/                           1.21.4+ item model definitions
  data/fuelingmordrom/{dimension,dimension_type,worldgen,advancement,structure,function}/
```

## 📏 Conventions & gotchas (1.21.11)
- Build ids with `FuelingMordromMod.id("path")`. `new ResourceLocation(...)` no longer exists.
- **Items/entities must be registered with a `ResourceKey`** (see `ModItems.registerItem`,
  `ModEntities.register`). New items also need `assets/fuelingmordrom/items/<name>.json`.
- **No item NBT**: use data components (`DataComponents.*`, `CustomData` for custom tags).
- Damage hooks are `hurtServer(ServerLevel, DamageSource, float)`, not `hurt`.
- Spawn entities with `FuelingMordromMod.spawnAt(...)`, not `/summon` commands (1.21.11
  reworked command permissions).
- **Dimension/biome JSON** use 1.21.11 *environment attributes*: sky/fog colors, ambient
  sounds and bed rules go under `"attributes"`, not `"effects"`. Copy from vanilla's JSON
  in the client jar when unsure.
- GeckoLib models reference short ids (`fuelingmordrom:mordrom`), resolved under
  `geckolib/models|animations/`.
- `EffectsManager` must **not** get `@Environment(CLIENT)`: server code uses it, and Fabric
  strips client-only classes on dedicated servers.
- Mixin targets are plain strings: when Minecraft updates, re-check them against
  `genSources`. With `defaultRequire: 1` a missed target crashes on startup.

## 🧭 Current status
- ✅ Port to 1.21.11 done. Builds, the headless server boots, the client reaches the title
  screen.
- ⏳ Not yet play-tested end to end in game.
- 🟡 **Lore gathering.** Notes 0 (first chat) and notes 1 are merged. Put any new source in
  `docs/sources/` and merge it into `docs/story.md`.
- ⏳ After the lore is complete: answer the 🆚 questions in story.md, then **bug fixing**
  (see [known-issues.md](docs/known-issues.md)). Biggest item: days can't advance past Day 1.

## Git
History starts at the original 1.20.1 snapshot (`3bb4eab`). `run/`, `build/` and `.gradle/`
are ignored.
