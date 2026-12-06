# Known Issues

Bugs and gaps found during the 1.21.11 port (Dec 2026). **Not fixed yet**: bug fixing is a
later phase. Story context is in [story.md](story.md).

Severity: 🔴 breaks the story · 🟠 wrong behaviour · 🟡 cleanup · 📜 = the lore notes confirm
the intended behaviour

> Hold story fixes until the lore is complete (the author is still gathering it). Several
> fixes depend on the 🆚 decisions in [story.md](story.md#open-questions-for-the-author).

## Story flow
- 🔴 **Days can't advance past Day 1.** `progressionDay` only increases when sleeping
  (`SleepEventHandler.advanceTime`) or waking, but `PlayerProgress.canSleep()` blocks
  sleeping once `hasSeenMordrom` is set. So Days 2–4 (Zoomer, Mordröm, ending) never happen.
  The lore notes don't say how days should advance. Needs an author decision.
- 🔴 **The ending never triggers.** `FuelingMordromMod.mordromKilled` and
  `PlayerProgress.mordromKilled` are never set to `true` (nothing calls
  `markMordromKilled`, and `MordromEntity.die` doesn't set it). 📜 Day 3 should hold until
  Mordröm is defeated, then Day 4 decides the ending based on the Free Will.
- 🟠 📜 **Death reset never triggers.** `killedByMordrom` is never set to `true`, so the
  "reset to Day 0" loop in `resetDayCycle` is dead code. The lore confirms that death by
  Mordröm should reset the day progression (a trapped cycle).
- 🟠 📜 **Mordröm messages missing.** After the "He is here. RUN!" countdown the lore has a
  brief **"..."**, then **"Only death."** when he reaches you. Neither is in the code.
- 🟡 📜 **Morse typo.** `MordromEntity` has `. - .-. -. .- .-..` (ETRNAL). The canonical code
  from the lore is `. - . .-. -. .- .-..` (ETERNAL).
- 🟠 **Ban system is never used.** Nothing calls `setBanned`.
- 🟠 📜 **Lectern trigger not wired.** `SleepEventHandler.onLecternOpened` (early wake +
  jumpscare) is never called. The lore confirms the sequence: open the book → brief
  countdown → jumpscare → back to your ordinary spawn point.
- 🟠 📜 **Day 3 time-freeze does nothing.** `world.setDayTime(world.getDayTime())` is a no-op.
  The lore confirms the day should be held on Day 3 until Mordröm is defeated.
- 🟠 📜 **No chase time window.** The lore says the Mordröm chase has a limited time window.
  The code has none (see the 🆚 questions in story.md).
- 🟠 📜 **"World never returns to normal" isn't implemented.** Nothing persists after the
  ending.
- 🟠 **Global state is shared across players.** `mordromSpawned`, `twoEyesActive`, the spawn
  timers and the dream-order map are global statics, so multiplayer will behave oddly.

## Entities / effects
- 🟠 **Scares only work in singleplayer.** Server code calls `EffectsManager` /
  `JumpscareHUD` statics directly. On a real server the jumpscare, cutscene and fake crash
  show on nobody's screen (or on the host's only). Needs server→client packets (a
  `FakeCrashPayload` type exists but the server never sends it).
- 🟠 **Fake player mixin does nothing.** In `FakePlayerMixin`, `fakePlayer` is always
  `null`, so its spawn/follow code never runs. (The Kuzu entity is spawned separately by
  `SleepEventHandler`, which works.)
- 🟠 **Cutscene ends twice as fast.** `CameraMixin` and `GameRendererMixin` both decrement
  `cutsceneTicks` every frame. It also counts frames, not ticks, so the length depends on FPS.
- 🟡 **Unused tracked data.** `PlayerEntityMixin` registers a `SHOULD_SPAWN_FAKE_PLAYER`
  flag that nothing reads.
- 🟡 **Unused assets:** sounds `cutscene` and `jumpscare1`, texture `gui/scribblesplash.png`,
  and `EffectsManager.startShake`.
- 🟠 📜 **Free Will protection isn't enforced.** The lore says it can't be thrown away and
  **survives death**. The code does neither (the old `onDroppedByPlayer` was never a real
  hook and was removed during the port), and the Zoomer's inventory wipe deletes it too.

## Code quality
- 🟡 Leftover debug `System.out.println`s everywhere (use a logger).
- 🟡 `StructureSpawner` scans about 16k biome positions on every player join.
- 🟡 The compass sync loop rewrites the inventory every tick for every player (cheap now, but
  not ideal).
