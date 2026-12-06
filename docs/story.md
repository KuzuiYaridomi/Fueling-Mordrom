# Fueling Mordröm: Story

> **Status:** merged from two sources (Dec 2026):
> 1. **The author's lore notes**, recovered from old ChatGPT chats:
>    [sources/lore-chatgpt-1.txt](sources/lore-chatgpt-1.txt). These are canon, though
>    incomplete. A second lore summary is on its way.
> 2. **The code**: what the 1.20.1 mod actually does. It fills in details the notes lost
>    (text, timings, names), but some of it is unfinished or contradicts the notes.
>
> Markers:
> - 📜 = confirmed by the author's lore notes (canon)
> - ✅ = wired up in code and should happen in game
> - ⚠️ = written in code but never triggered, or broken (see [known-issues.md](known-issues.md))
> - 🆚 = the lore notes and the code disagree. The author needs to decide.
> - ❓ = guess / interpretation (not canon)
>
> When something is in the code but not in the notes, it isn't canon yet. It's just the
> best info we have.

Tagline (from `fabric.mod.json`): **"When your nightmares turn real."**

---

## Premise 📜

A psychological horror story inside a Minecraft world. It starts as unsettling dreams and
strange encounters, then becomes a nightmare that **intrudes on the player's world**.

- **Sleep drives the story** 📜. Each sleep moves you one step deeper through a fixed
  sequence of dreams and nightmares, and the world grows more hostile as you get closer to
  Mordröm.
- **Two endings** 📜: a good one and a bad one. The way out is a **hidden chance that's easy
  to miss** (the Free Will).
- **The world never returns to normal** 📜, even after the main nightmare.

Still unknown, even to the notes: *why* the player starts having these dreams, and what
Mordröm really is. Don't invent a backstory until the author supplies one.

Someone signing as **"Well."** (the book) and **"The Owner"** (the crash note) leaves you
messages in the code. They don't appear in the lore notes ❓.

---

## Act 1: The Sleeps (before Day 1)

From the start, **time in the overworld runs fast** (roughly 2.25×) ✅, pushing you toward
night. It stops once anyone has met Mordröm. (Code-only detail, not in the notes.)

Sleeping in a bed at night **teleports you into a dream dimension** instead of skipping
the night ✅. The order is fixed 📜:

**Dream → Nightmare: Whisper → Nightmare: Solution → Nightmare: Mordröm**

The notes don't preserve what the names "Whisper" and "Solution" mean 📜.

### Sleep 1: The Dream (`fuelingmordrom:dream`) 📜 ✅
- 📜 The opening stage: the shift from ordinary sleep into the dream world.
- ✅ Code: a peaceful world of flowers under a **red sky**, time frozen near noon, music disc
  *"cat"* playing, strong **Regeneration**. You wake after **90 s** to a decimal ASCII
  message: **"You want to know what can happen?"**

### Sleep 2: Nightmare "Whisper" (`fuelingmordrom:nightmare_whisper`) 📜 ✅
- 📜 The early, more mysterious stage of the horror. **Associated with OneEye**, the
  watcher.
- ✅ Code: a black void with a black glazed terracotta floor and an End sky. You're
  **blinded**, hear **whispers**, and wake after **90 s**.
- 🆚 The code never shows OneEye here. OneEye only appears on Day 1 in the overworld. Should
  it appear in (or be heard in) this nightmare?

### Sleep 3: Nightmare "Solution" (`fuelingmordrom:nightmare_solution`) 📜 ✅
- 📜 A **mysterious book on a lectern**, an important turning point. **Opening the book ends
  the nightmare** and returns you after a short delay. Interacting with it changes what
  happens next.
- ✅ Code: the same void, blindness and whispers. A lectern 10 blocks ahead holds the book:
  - **Title:** "Warning" · **Author:** "Well." *(the notes say the real title, contents and
    author were lost, so the code's version is the only one we have)*
  - *"You must obtain the will from the house located in the flower forest.. or you will
    never be free.. if you fail. The moment you entered this dimension, I have granted you
    the compass. You must use the compass to locate that house if you want to stay in this
    world."*
- ✅ Entering grants the advancement **"Your guiding path"** (*Locate the house*), which
  gives you the **Structure Compass**.
- ⚠️ The book-opens-then-wake behaviour is canon 📜 but **not hooked up**.
  `onLecternOpened` (jumpscare 5 s after opening, wake at 10 s) is never called. Right now
  you just wake after **80 s**.

### Sleep 4: Nightmare "Mordröm" (`fuelingmordrom:nightmare_mordrom`) 📜 ✅
- 📜 The final major nightmare, which **leads into the confrontation with Mordröm**. In the
  notes it's a **survival chase** with a **countdown**, a **short dramatic cutscene**, and a
  **limited time window** for the chase.
- ✅ Code: the void, blindness, a **distorted voice**. After about 25 s **the Scribble**
  (*"your nightmare"*) appears in your face. You wake at 30 s: *"You wake up... and it's
  already Day 1."* From then on beds refuse you: *"too afraid to sleep again"*.
- 🆚 **Big mismatch.** In the code the countdown (*"He is here. RUN!"*) and the cutscene
  belong to **Mordröm's Day 3 spawn in the overworld**, not this nightmare. There is also no
  chase timer anywhere. Possible readings ❓:
  - (a) the nightmare is a *preview* and the real chase is on Day 3 (the current code), or
  - (b) the Day 3 confrontation *pulls you into* this nightmare. The notes say on Day 3 "the
    player is drawn into the final confrontation".

### Interlude: Fake Mr. Kuzu 📜 ✅
- 📜 Appears **after the Mordröm nightmare**. A **fake version of Mr. Kuzu**, a familiar
  player-like identity used for **deception and manipulation**. **Distinct from Mordröm.**
- ✅ Code: about 2 min after the Mordröm nightmare, fake chat says **"Kuzu joined the
  game"** and a fake player **"Irritation"** with Steve's skin appears. It follows you,
  can't be hurt, and teleports to you if you get away.
- ✅ The tab list shows a fake multiplayer list in singleplayer (*"Fueling Mordröm - Local
  Simulation"*).
- The notes don't explain Kuzu's deeper identity.

---

## Act 2: The Days 📜

Each day the ordinary world gets more dangerous: **watched → hunted → Mordröm**.

> ⚠️ **Story-breaking gap (code):** days only advance when you sleep or wake, but sleeping is
> blocked after the Mordröm nightmare, so you get stuck on **Day 1**. The notes don't say
> how days were meant to advance. **The author needs to decide.**

### Day 1: The Watcher (One Eye) 📜 ✅
- 📜 Watches you and creates the feeling of being observed. **Appears, then disappears.**
  The first clear sign that something is wrong.
- ✅ Code: every few minutes a One Eye appears a few blocks away. If you look at it (within
  40 blocks), or after 5 s, it vanishes and leaves an **oak sign**:
  "What time is it? type it down" · "You can never escape" · "how many hours do you sleep?"
  · "like dreaming eh?"

### Day 2: The Pursuer (Two Eyes, "Zoomer") 📜 ⚠️
- 📜 Openly dangerous. It **tracks or charges you** and **kills on contact**. You've gone
  from being watched to being hunted.
- Code (blocked by the day gap): it spawns within about 20 blocks, one at a time, for 60 s
  each. **Look at it and it charges.** On contact: a full-screen **jumpscare**, an instant
  kill (*"You were killed by Zoomer"*), your **inventory is wiped**, then the **game really
  crashes**. A file **`FromHim.txt`** opens from your Downloads folder:
  > There's no beating him in a staring contest.
  > Anyway, you cannot do anything but weep once the ritual takes place.
  > I will be watching you, always.
  > you will never know how to avoid it.
  >
  > \- The Owner.

  *(The fake crash and the note are code-only. They're not in the notes.)*

### Day 3: Mordröm 📜 ⚠️
- 📜 Mordröm appears **after sunset**. The player is **drawn into the final confrontation**,
  a **survival chase**, not a normal fight.
- 📜 **The day is held on Day 3 until Mordröm is defeated.** This confirms the code's
  time-freeze was intended. It's currently a no-op ⚠️.
- 📜 **Your fate in the encounter affects the later outcome.**
- Code (blocked by the day gap): at nightfall Mordröm spawns within about 50 blocks. He's a
  4-block-tall three-eyed boss with a red **"MORDROM" boss bar** and 500 HP. A **10 s
  countdown** (*"He is here. RUN!"*) plays, then a **4 s cutscene** pulls your camera to
  him, then he hunts you. Getting within about 3 blocks means a jumpscare and a heavy hit.
- If he kills you (code): you're kicked: *"Your Death is certain. Your soul has been claimed
  by him. Now restart."* ⚠️ A "reset to Day 0" loop exists but never triggers.
- If you kill him (code): a Morse message that reads literally "IO NLIGHT IS ETRNAL".
  ❓ Probably meant to be **"NO NIGHT IS ETERNAL"**.
- 🆚 The notes mention a **limited time window** for the chase. The code has none. Do you
  survive by lasting until the timer runs out, or only by killing him?

### Day 4: The Consequence 📜 ⚠️
- 📜 **Without the Free Will:** you're sent **into the abyss** on Day 4 (the bad ending).
- 📜 **With the Free Will:** the good-ending path.
- Code (never triggers, because "Mordröm killed" is never recorded): the bad ending drops you
  into the void, kills you and kicks you: *"You can never escape the abyss. Now sleep
  forever"*. The good ending: *"You chose to live the life you always wanted."*
- 📜 **Afterward the world stays changed and unsettling.** It never goes back to how it was.
  Nothing in the code does this yet.
- ⚠️ An unused ban system exists in the code (kick on join, *"You failed"*). ❓ Maybe for
  the bad ending.

---

## The Free Will: the hidden chance 📜 ✅

- 📜 A special **paper** item, **"the player's only chance to survive"**. It's the key to
  the good ending.
- 📜 It's hidden in a chest inside a **secret birch house in a Flower Forest**. The house is
  meant to be *discovered*, not handed to you as an obvious destination.
- 📜 A **special compass** guides you to it.
- 📜 Finding it grants the advancement **"Freedom to exist"**.
- ✅ Code: the house (`freewillhouse`) is placed in the nearest Flower Forest (±1024 blocks,
  Y 91), with one Free Will per online player. The Structure Compass (and any vanilla
  compass) points at the chest: *"Chest at [x, y, z] (You are N blocks away from
  freedom)"*. Free Will can't burn and can't go in bundles or shulkers. Picking it up says
  *"You might be **spared**... hopefully."*
- ⚠️ Code: meant to be undroppable, but that isn't enforced.
- The notes don't preserve who hid the paper or why the house is in a Flower Forest.

---

## Cast

| Entity | In-game name | Lore notes 📜 | Code |
|---|---|---|---|
| Mordröm | "Mordröm" / "MORDROM" | Main antagonist. Day 3 after sunset. Survival chase. Day held until he's defeated. | 500 HP boss, countdown, cutscene, Morse drop |
| One Eye | "One Eye" | Day 1 watcher. Appears and disappears. Linked to Whisper. | Vanishes when seen, leaves signs |
| Two Eyes | "Zoomer" | Day 2 pursuer. Kills on contact. | Charges when looked at, instant kill, fake crash |
| Fake Mr. Kuzu | "Irritation" (joins as "Kuzu") | After the Mordröm nightmare. Deception. Not Mordröm. | Invincible stalker, fake join message |
| Scribble | "your nightmare" | **Exists, but its description was lost.** | Appears in your face in the Mordröm nightmare. Can't be hurt or touched. |
| "Well." | (book author) | Not mentioned | Signs the Solution book |
| "The Owner" | (crash note) | Not mentioned | Signs `FromHim.txt` |

## Unused assets (hints at cut or planned content) ❓
- Sounds `cutscene` (probably Mordröm's cutscene) and `jumpscare1`.
- Texture `textures/gui/scribblesplash.png` (a Scribble jumpscare screen?).
- Screen shake (`EffectsManager.startShake`), never triggered.

## Open questions for the author

**Decisions (lore vs code)**
1. 🆚 Is the **countdown + cutscene + timed chase** part of the *Mordröm nightmare* (notes)
   or the *Day 3 overworld spawn* (code)? Or both?
2. 🆚 How long is the **chase time window**, and does surviving it count as escaping, or do
   you have to kill Mordröm?
3. 🆚 Should **OneEye appear in the Whisper nightmare**?
4. **How do days advance** once you can't sleep? (Real time? In-game days? Story events?)

**Lore still missing** (from the notes' own "unknown" list, plus code leftovers)
5. **Scribble:** look, role, when it appears. (The code puts it in the Mordröm nightmare.)
6. Mordröm's origin and nature. Why the player starts dreaming.
7. What Whisper whispers. What the Solution book really says.
8. Who Kuzu really is. Who hid the Free Will, and why a Flower Forest.
9. Who are **"Well."** and **"The Owner"**? What's the **"ritual"** in `FromHim.txt`?
10. What exactly happens in each ending. What "the world stays changed" looks like.
11. Was the ban meant for the bad ending? Was the Morse meant to say "NO NIGHT IS ETERNAL"?
