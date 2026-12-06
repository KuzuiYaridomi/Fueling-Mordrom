# Playtest Checklist

A full playthrough in about 20 minutes. Use a **new Survival world with cheats on**, in Normal
difficulty (Peaceful makes Mordröm harmless). Run it with `gradlew runClient`.

**Time skips:** a new story day starts at each dawn, so `/time add 24000` jumps one story
day. Use `/time add`, not `/time set`: `set` moves the clock backwards. Check the log
(`run/logs/latest.log`) for errors after each section.

## 0. World start
- [ ] Log says `Free Will tree house built at … (17 chests)` (no "No Flower Forest" warning).
- [ ] `/tp` to that position: the birch tree house sits on the ground (no floating roots on a
      slope), with no chopped trees poking through it.
- [ ] Climb the spiral stairs into the cabin, then the ladder and trapdoor into the attic.
- [ ] Open the chests: every one has food. Across the house there are 1–5 golden apples,
      3–10 diamonds and 1–2 iron spears. Some have plain paper. **Exactly one** has the Free Will.
- [ ] A vanilla compass points at the house.
- [ ] The day/night cycle runs noticeably fast (about 2.25×).

## 1. The sleeps (sleep in a bed at night 4 times; `/time set night` is fine here)
- [ ] **Dream:** red sky, flowers, "cat" disc, Regeneration. After 90 s you're back **next to
      your bed, facing the same way**, it's morning, and you get the number message.
- [ ] **Whisper:** black void, blindness, whispers. Wake after 90 s.
- [ ] **Solution:** the lectern is **right in front of you (5 blocks)** and faces you. You get
      the compass and the "Your guiding path" advancement.
- [ ] Open the book: **jumpscare after ~5 s**, then back by your bed. The lectern is gone if you
      sleep there again. *(Try once without opening it: you wake after 80 s.)*
- [ ] **Mordröm nightmare:** blindness and distorted voice. The **Scribble appears in your face**
      at about 25 s. Wake at 30 s with *"…it's already Day 1."*
- [ ] Beds now say *"You're too afraid to sleep again..."*. The fast clock has stopped.
- [ ] About 1.5 min later: **"Kuzu joined the game"**. "Irritation" follows you, stops ~3
      blocks away, can't be hurt, and reappears if you run or fly 40+ blocks away.
- [ ] The tab list shows the fake player list.

## 2. Day 1: One Eye (wait a few minutes; spawns every 4–8 min, the first after 1–2)
- [ ] It appears **on the ground in front of you** and turns to watch you.
- [ ] Looking at it **through a wall does nothing**. Looking at it directly makes it vanish
      after half a second.
- [ ] It leaves an oak sign with text **on the side facing you**, wrapped across lines. The
      sign never replaces blocks.
- [ ] If you ignore it, it vanishes after 30 s.

## 3. Day 2: Zoomer (`/time add 24000` → "Day 2." in chat)
- [ ] Two Eyes appears 14–22 blocks away and stares. It doesn't move until you look at it.
- [ ] Look at it: it **charges straight at you** (no circling) and jumps up blocks.
- [ ] Getting caught: jumpscare with scream → death ("killed by Zoomer") → items **don't drop**
      → 2 s later the game crashes and **FromHim.txt opens** from Downloads.
- [ ] Restart. The Free Will is still yours if you had it. Otherwise inventory is empty.

## 4. Free Will (do this before Day 4)
- [ ] Holding the compass shows the distance to the house, never the chest's coordinates.
- [ ] Take the Free Will: "Freedom to exist" advancement + *"You might be spared..."*.
- [ ] Press Q or throw it out of the inventory: it **comes back**. Die (`/kill`): it's
      **back after respawn**.

## 5. Day 3: Mordröm (`/time add 24000` → "Day 3.", then `/time add 13000` to reach sunset)
- [ ] At sunset he spawns 30–50 blocks away. The **"MORDROM" boss bar** appears.
- [ ] Countdown **"He is here. RUN! [10…1]"** → **"..."** → 4 s camera pull onto his face.
      Hitting him during this does nothing.
- [ ] He chases at about your sprint speed. Close up: jumpscare + shake + **"Only death."**.
- [ ] **The night freezes at midnight** and doesn't move while he's alive (watch the sky, or
      `/time query daytime`).
- [ ] Run far away: about 10 s later he's back near you, and the old one is gone.
- [ ] **Death test:** let him kill you. You're kicked with *"Your Death is certain…"*. Rejoin:
      "Day 1." again at dawn. *(Use a copy of the world, or `/time add` back to Day 3.)*
- [ ] **Kill him** (`/effect give @s strength 100 10` helps): Morse message in chat, boss bar
      gone, the clock moves again.

## 6. Day 4: ending (keep playing to the next dawn after killing him)
- [ ] **With** the Free Will: *"You chose to live the life you always wanted."*
- [ ] **Without** it (second world, or drop it into a chest first): dropped into the void and
      kicked with *"You can never escape the abyss. Now sleep forever"*.
- [ ] Rejoining doesn't trigger the ending again.

## Extra checks
- [ ] Quit **mid-nightmare** and reload: you still wake up properly.
- [ ] Open a second world in the same session: it gets its own house, and nothing carries
      over from the first.
- [ ] Optional: LAN with a friend. Jumpscares and the cutscene appear on *their* screen too.
