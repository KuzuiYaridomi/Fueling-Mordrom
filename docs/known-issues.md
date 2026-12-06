# Known Issues

What's still open after the bug-fixing pass (Dec 2026). Story context is in
[story.md](story.md). The list of what was fixed is in git history (commit "Fix story
progression and entity bugs").

Severity: 🔴 breaks the story · 🟠 wrong behaviour · 🟡 cleanup · 🧭 needs an author decision

## Needs testing
- ⏳ **Nothing has been play-tested end to end yet.** Verified so far: the code builds, the
  headless server boots, and the client reaches the title screen. The Free Will house finder
  could not be tested there (the test server uses a flat world with no Flower Forest), so check
  it in a normal world.
- 🟡 **No debug command for days**, but `/time add 24000` skips a story day (see
  [playtest-checklist.md](playtest-checklist.md)).

## Story decisions (🧭)
- 🧭 **Chase time window.** The lore mentions a limited time for the Mordröm chase. The code
  has none: you have to kill him. See the 🆚 questions in story.md.
- 🧭 **"The world never returns to normal"** (lore) isn't implemented. Nothing changes after
  the ending yet.
- 🧭 **Ban system is unused.** `PlayerProgress.setBanned` exists (kick on join, "You failed"),
  but nothing calls it. Maybe meant for the bad ending.
- 🧭 The code-default choices from the bug-fixing pass (days advance at dawn, death by
  Mordröm → Day 1, "Day N." chat line) are listed in story.md. (Day 3's sunset spawn +
  midnight freeze is confirmed by the author.)

## Gameplay
- 🟠 **Multiplayer time is shared.** Sleeping skips the night for everyone, the Day 3 freeze
  stops everyone's clock, and a Mordröm death reset moves everyone's clock to dawn. Story
  progress itself is per player.
- 🟠 **Mordröm can't follow into small spaces.** He's 4 blocks tall, so you can hide in
  tunnels or under low ceilings. Revisit once the new model sets his real size.
- 🟠 **Peaceful difficulty:** mob damage is 0, so Mordröm's hits do nothing. The Zoomer still
  kills (it falls back to `kill()`).
- 🟡 **Old worlds keep their old house.** The tree house is only built in worlds that don't
  have a saved house yet (old 1.20.1 saves may get a second one, since they never saved it).
  Test the tree house in a new world.
- 🟡 **The jumpscare image is drawn at 256×256 in the middle of the screen**, not full screen.

## Assets
- 🟡 **Entity models are placeholders.** They'll be replaced with new GeckoLib models made in
  Blockbench. Hitbox sizes are in `ModEntities`, animation names in each entity class and
  `client/model/*Model`.
- 🟡 **Unused assets:** sounds `cutscene` and `jumpscare1`, texture `gui/scribblesplash.png`.
