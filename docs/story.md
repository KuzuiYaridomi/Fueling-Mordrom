# Fueling Mordröm: Story

> **Status:** reconstructed from the code (Dec 2026). The author doesn't remember the
> original plan and is digging it up from old chats, so treat this as *what the code says*,
> not the final canon. Mark anything confirmed or changed by the author.
>
> - ✅ = wired up and should happen in game
> - ⚠️ = written but never triggered, or broken (see [known-issues.md](known-issues.md))
> - ❓ = guess / interpretation

Tagline (from `fabric.mod.json`): **"When your nightmares turn real."**

---

## Premise ❓

Something called **Mordröm** feeds on your sleep. Every time you sleep you're dragged
through a dream, then deeper nightmares, until he notices you. After that you can't sleep
again, and he crosses into the real world over a few in-game days. The only way to survive
is to find your **Free Will** before he comes for you.

Someone (or something) signing as **"Well."** and **"The Owner"** leaves you messages:
warnings in a book, signs, a crash report on your real desktop. Whether they help you,
taunt you, or are Mordröm himself is unclear ❓.

---

## Act 1: The Sleeps (before Day 1)

From the start, **time in the overworld runs fast** (roughly 2.25× normal speed) ✅,
pushing you toward night. This stops once anyone has met Mordröm.

Sleeping in a bed **at night** doesn't skip the night. It **teleports you into a dream
dimension** ✅. The night is skipped to the next morning and the overworld clock is set
to morning. Each sleep takes you one step deeper, in a fixed order:

### Sleep 1: The Dream (`fuelingmordrom:dream`) ✅
- A peaceful world of flowers and grass under a **red sky**. Time is frozen near noon, and
  the music disc *"cat"* plays as ambience.
- You get strong **Regeneration**. It feels safe.
- You wake after **90 seconds**.
- Waking message, in decimal ASCII:
  `89 111 117 32 119 97 110 116 ...` = **"You want to know what can happen?"**

### Sleep 2: Nightmare "Whisper" (`fuelingmordrom:nightmare_whisper`) ✅
- A black void with a floor of black glazed terracotta and an End-style sky. You're
  **blinded** and hear **whispers**.
- You wake after **90 seconds**.

### Sleep 3: Nightmare "Solution" (`fuelingmordrom:nightmare_solution`) ✅
- The same black void, blindness and whispers.
- A **lectern** appears 10 blocks in front of you with a written book:
  - **Title:** "Warning" · **Author:** "Well."
  - *"You must obtain the will from the house located in the flower forest.. or you will
    never be free.. if you fail. The moment you entered this dimension, I have granted you
    the compass. You must use the compass to locate that house if you want to stay in this
    world."*
- Entering grants the advancement **"Your guiding path"** (*Locate the house*), which gives
  you the **Structure Compass** ✅.
- You wake after **80 seconds**.
- ⚠️ Planned: opening the lectern triggers a **jumpscare** 5 s later and wakes you
  10 s after opening (`onLecternOpened`). Never hooked up.

### Sleep 4: Nightmare "Mordröm" (`fuelingmordrom:nightmare_mordrom`) ✅
- The black void again. Blindness, and a **distorted voice**.
- You have now **seen Mordröm**.
- After about 25 seconds, **the Scribble** (entity name: *"your nightmare"*) appears
  right in front of your face ✅.
- You wake after **30 seconds**: *"You wake up... and it's already Day 1."* The clock
  jumps to the next day.
- **From now on you are "too afraid to sleep again"**: beds refuse you ✅.

### Interlude: "Kuzu joined the game" ✅
- About **2 minutes** after the Mordröm nightmare, a fake chat message says
  **"Kuzu joined the game"** and a fake player called **"Irritation"** appears, wearing
  Steve's skin.
- It **follows you everywhere**, can't be hurt, and **teleports to you** if you get away.
  ❓ "Kuzu" seems to be named after the author (Kuzui Yaridomi). It's a fourth-wall
  "someone else is in your singleplayer world" scare.
- The **tab list** also shows a fake multiplayer player list in singleplayer
  (*"Fueling Mordröm - Local Simulation"*) ✅.

---

## Act 2: The Days

> ⚠️ **Story-breaking gap:** days only advance when you sleep or wake, but sleeping is
> blocked after the Mordröm nightmare, so in practice you stay on **Day 1**.
> Days 2–4 below are how the code is *meant* to play.

### Day 1: One Eye ✅
- Every few minutes a **One Eye** appears a few blocks away. It doesn't move.
- **If you look at it** (within 40 blocks), or after 5 seconds, it vanishes and leaves an
  **oak sign** with one of these messages:
  - "What time is it? type it down"
  - "You can never escape"
  - "how many hours do you sleep?"
  - "like dreaming eh?"

### Day 2: Two Eyes, "the Zoomer" ⚠️ (blocked by the day gap)
- A tall **Two Eyes** creature spawns within about 20 blocks every few minutes, one at a
  time. Each lasts 60 seconds.
- **If you look at it, it charges you.** On contact:
  - a full-screen **jumpscare** (Mordröm's face plus a red glitch) with a scream,
  - you're **killed instantly**: *"You were killed by Zoomer"*,
  - your **inventory is wiped**,
  - then the **game crashes for real**. A file **`FromHim.txt`** is written to your real
    **Downloads** folder and opened:
    > There's no beating him in a staring contest.
    > Anyway, you cannot do anything but weep once the ritual takes place.
    > I will be watching you, always.
    > you will never know how to avoid it.
    >
    > \- The Owner.

### Day 3: Mordröm arrives ⚠️ (blocked by the day gap)
- At **nightfall** on Day 3, **Mordröm** spawns within about 50 blocks. He's a huge
  (4-block-tall) three-eyed boss with a red **"MORDROM" boss bar** and 500 HP.
- **10-second countdown** on screen: *"He is here. RUN! [10]…[1]"*. He doesn't move yet.
- **4-second cutscene**: your camera is pulled to look at him.
- Then he **hunts you**. Getting within about 3 blocks triggers the jumpscare and a heavy
  hit.
- ❓ Time is meant to **freeze on Day 3** while he's alive (this code currently does
  nothing).
- **If he kills you**, you're kicked: *"Your Death is certain. Your soul has been claimed
  by him. Now restart."* ⚠️ A "reset back to Day 0" loop exists but is never triggered.
- **If you kill him**, you get a Morse message:
  `.. --- / -. .-.. .. --. .... - / .. ... / . - .-. -. .- .-..`
  This reads literally as "IO NLIGHT IS ETRNAL". ❓ It was probably meant to be
  **"NO NIGHT IS ETERNAL"** (a couple of Morse typos).

### Day 4: The Ending ⚠️ (never triggers: "Mordröm killed" is never recorded)
- **Without the Free Will:** you're dropped into the void, killed, and kicked:
  *"You can never escape the abyss. Now sleep forever"* (the bad ending).
- **With the Free Will:** *"You chose to live the life you always wanted."* (the good
  ending).
- ⚠️ A "ban" system exists (kicks you on join with a reason, default *"You failed"*) but
  nothing ever bans you. ❓ Maybe meant to permanently lock out players who got the bad
  ending.

---

## The Free Will (survival objective) ✅

- When the world loads, a **house** (`freewillhouse`) is placed in the nearest **flower
  forest** (search radius ±1024 blocks, at Y 91). Inside is a **chest** with one
  **Free Will** per online player.
- The **Structure Compass** (and any vanilla compass) points at the chest. Holding it shows
  *"Chest at [x, y, z] (You are N blocks away from freedom)"*.
- Free Will can't be burned, can't go in bundles or shulkers, and is meant to be
  undroppable.
- Picking it up grants the advancement **"Freedom to exist"** (*your only chance to
  survive*) and the message *"You might be **spared**... hopefully."*

---

## Cast

| Entity | In-game name | Role |
|---|---|---|
| Mordröm | "Mordröm" / boss bar "MORDROM" | The antagonist, a giant three-eyed shadow. Day 3 boss. |
| Scribble | "your nightmare" | Scribbled figure that appears in the Mordröm nightmare. Can't be hurt or touched. |
| One Eye | "One Eye" | Day 1 watcher. Vanishes when seen and leaves signs. |
| Two Eyes | "Zoomer" | Day 2 charger. Instant kill plus fake crash. |
| Fake Mr. Kuzu | "Irritation" (joins as "Kuzu") | Fake player that stalks you after the nightmares. |
| "Well." | (book author) | Leaves the warning and grants the compass. ❓ Ally? |
| "The Owner" | (crash report) | Signs the `FromHim.txt` message. ❓ Mordröm? The mod author? |

## Unused assets (hints at cut or planned content) ❓
- Sounds `cutscene` (probably meant for Mordröm's cutscene) and `jumpscare1`.
- Texture `textures/gui/scribblesplash.png` (a Scribble jumpscare screen?).
- A screen-shake effect (`EffectsManager.startShake`) that is never triggered.

## Open questions for the author
1. Who are "Well." and "The Owner"? Are they the same person?
2. Is Kuzu / "Irritation" meant to be you (the author) haunting the player?
3. How should days advance after you can no longer sleep? (Real time? Game days?)
4. What exactly is the "ritual" mentioned in `FromHim.txt`?
5. Was the ban meant to permanently lock the world after the bad ending?
6. Was the Morse message meant to say "NO NIGHT IS ETERNAL"?
