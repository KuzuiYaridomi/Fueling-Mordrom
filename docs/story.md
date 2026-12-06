# Fueling Mordröm: Story

> **Status:** merged from three sources (Dec 2026):
>
> | Source | Age | Notes |
> |---|---|---|
> | **Notes 0**: [sources/lore-chatgpt-0-first-chat.txt](sources/lore-chatgpt-0-first-chat.txt) | Oldest: the first chat where the mod was designed | Rich descriptions and exact messages, but some details are outdated |
> | **Notes 1**: [sources/lore-chatgpt-1.txt](sources/lore-chatgpt-1.txt) | Later | Shorter, reflects the later design |
> | **Code**: the 1.20.1 mod as built | Latest | What actually got made. Fills in text and timings, but some parts are unfinished |
>
> **Precedence rule:** where sources conflict, **later beats earlier** (code ≈ notes 1 >
> notes 0), unless it's clearly a bug or typo in the code. Outdated versions are kept below
> as *"earlier version"* for reference. The author can override anything.
>
> Markers:
> - 📜 = confirmed by the author's lore notes (canon)
> - ✅ = wired up in code and should happen in game
> - ⚠️ = written in code but never triggered, broken, or missing (see [known-issues.md](known-issues.md))
> - 🆚 = sources disagree and it's not obvious which wins. The author needs to decide.
> - ❓ = guess / interpretation (not canon)

Tagline (from `fabric.mod.json`): **"When your nightmares turn real."**

---

## Premise 📜

A horror story about a Minecraft world whose ordinary reality is **gradually invaded by
something that doesn't belong there**.

- **Sleep is not an escape. It's a doorway** 📜. Each sleep pulls you one step deeper
  through a fixed sequence of places. They aren't just different locations: they mark your
  **growing exposure to the presence behind the events**, and each is more hostile and
  personal than the last.
- **The world escalates day by day** 📜: One Eye → Two Eyes → Mordröm.
- **Two endings** 📜. The way out is a **hidden chance that's easy to miss**: the Free Will.
- **The world never returns to normal** 📜, even after the main nightmare.

Still unknown in every source: *why* the player starts dreaming, and what Mordröm really is.
Don't invent a backstory until the author supplies one.

### Themes 📜 (notes 0)
- **Sleep as a doorway**: sleeping takes you to places that aren't ordinary dreams.
- **Escalation**: One Eye, Two Eyes, then Mordröm. The activity is *developing*, not random.
- **Warnings without answers**: the Whisper and the Warning book reveal that something is
  wrong without explaining it.
- **Imitation and distrust**: Fake Mr. Kuzu. Familiar faces can't be trusted.
- **A hidden choice**: Free Will. Your fate can be challenged.
- **A cycle of fear**: the day progression and the death reset make you relive it.
- **The abyss**: the loss of escape. Finality.

---

## Act 1: The Sleeps (before Day 1)

From the start, **time in the overworld runs fast** (about 2.25×) ✅, pushing you toward
night. It stops once anyone has met Mordröm. *(Code only.)*

Sleeping in a bed at night **teleports you into a dream dimension** instead of skipping the
night ✅. The order is fixed 📜:

**The Dream → Nightmare: Whisper → Nightmare: Solution → Nightmare: Mordröm**

### Sleep 1: The Dream (`fuelingmordrom:dream`) 📜 ✅
- 📜 The gentle beginning, and the **closest thing to familiar and peaceful**: grass and
  natural colours, but clearly *not* the waking world. Its calm is a **contrast** that makes
  the later nightmares feel more unnatural.
- ✅ Code: flowers under a **red sky**, time frozen near noon, music disc *"cat"*, strong
  **Regeneration**. You wake after **90 s** to a decimal ASCII message: **"You want to know
  what can happen?"**

### Sleep 2: Nightmare "Whisper" (`fuelingmordrom:nightmare_whisper`) 📜 ✅
- 📜 The **first true nightmare**: bleak and muted, stripped of the Dream's warmth. You
  begin to **notice something**: a presence, a warning, or a message that hasn't revealed
  itself yet. What the whisper says and who makes it is a deliberate mystery.
- 📜 (notes 1) **Associated with One Eye.**
- ✅ Code: a black void with a black glazed terracotta floor and an End sky. You're
  **blinded**, hear **whispers**, and wake after **90 s**.
- 🆚 The code never shows One Eye here. It only appears on Day 1 in the overworld.

### Sleep 3: Nightmare "Solution" (`fuelingmordrom:nightmare_solution`) 📜 ✅
- 📜 A **warning book on a lectern**, a short distance from where you arrive.
- 📜 **Opening the book starts a brief countdown. When it ends, a jumpscare plays and you're
  returned to your ordinary spawn point.** The book is what *ends* this nightmare.
- **The book (current version, code):** **Title:** "Warning" · **Author:** "Well."
  > *"You must obtain the will from the house located in the flower forest.. or you will
  > never be free.. if you fail. The moment you entered this dimension, I have granted you
  > the compass. You must use the compass to locate that house if you want to stay in this
  > world."*
  - *Earlier version (notes 0):* Author **"Unknown"**, message only **"You are not alone
    here..."**. The later version turned the book into the pointer to the Free Will.
    ❓ The two could be combined (e.g. open with "You are not alone here..." on page 1).
- ✅ Entering grants the advancement **"Your guiding path"** (*Locate the house*), which
  gives you the **Structure Compass**.
- ✅ The lectern appears **5 blocks straight ahead**, its reading side facing you, inside the
  blindness fog. (It used to land 10 blocks south, out of sight.)
- ✅ Opening the book: **jumpscare 5 s later, back next to your bed 2 s after that**. If you
  never open it, you wake after **80 s**.

### Sleep 4: Nightmare "Mordröm" (`fuelingmordrom:nightmare_mordrom`) 📜 ✅
- 📜 The final and most dangerous sleep. Not a place to explore but a **confrontation with
  Mordröm himself**: the feeling that you've **reached the source of the threat**, not
  another cryptic warning. You get **only a limited time** there before you're returned.
- ✅ Code: the void, blindness, a **distorted voice**. After about 25 s **the Scribble**
  (*"your nightmare"*) appears in your face. You wake at 30 s: *"You wake up... and it's
  already Day 1."* From then on beds refuse you: *"too afraid to sleep again"*.
- 🆚 **Where's the countdown and chase?** Notes 1 put a countdown, a cutscene and a timed
  chase in *this nightmare*. Notes 0 and the code put the "He is here. RUN!" countdown at
  **Mordröm's Day 3 arrival** instead, and keep this nightmare short. **Leaning: the code /
  notes 0 version** (countdown on Day 3). Notes 1 was probably merging the two Mordröm
  encounters. Author to confirm.

### Interlude: Fake Mr. Kuzu 📜 ✅
- 📜 Appears **after the Mordröm nightmare**. A **false version of a familiar player** (notes
  0: "a false version of the player or a player-like presence"). The theme is **imitation**:
  it looks like someone you know, but it isn't them. Used for **deception and
  manipulation**, and **distinct from Mordröm**. Whether it's a copy, an illusion or
  something else is unknown.
- ✅ Code: about 2 min after the Mordröm nightmare, fake chat says **"Kuzu joined the
  game"** and a fake player **"Irritation"** with Steve's skin appears. It follows you,
  can't be hurt, and teleports to you if you get away.
- ✅ The tab list shows a fake multiplayer list in singleplayer (*"Fueling Mordröm - Local
  Simulation"*).

---

## Act 2: The Days 📜

Each day brings the world closer to the confrontation: **watched → hunted → Mordröm**.

> ✅ **How days advance (code default, Dec 2026):** you can't sleep any more, so days pass the
> slow way. **A new story day starts at each dawn** after you wake from the Mordröm nightmare
> (a full 20-minute Minecraft day each), with a small "Day N." in chat. ❓ No source says how
> it was meant to work, so the author can change this (`story/StoryDirector`).

### Day 1: The Watcher (One Eye) 📜 ✅
- 📜 The first sign of strange activity. It **watches you**, **appears near you, then
  disappears**. The world still seems survivable, but you're no longer alone.
- ✅ Code: every few minutes a One Eye appears a few blocks away. If you look at it (within
  40 blocks), or after 5 s, it vanishes and leaves an **oak sign**:
  "What time is it? type it down" · "You can never escape" · "how many hours do you sleep?"
  · "like dreaming eh?"

### Day 2: The Pursuer (Two Eyes, "Zoomer") 📜 ✅
- 📜 (notes 1, current) Openly dangerous. It **tracks or charges you** and **kills on
  contact**. You've gone from being watched to being hunted.
  - *Earlier version (notes 0):* only "a temporary but unsettling presence" near the player.
    It was upgraded to a killer later.
- ✅ Code: it spawns 14–22 blocks away, one at a time, for 60 s
  each. **Look at it and it charges.** On contact: a full-screen **jumpscare**, an instant
  kill (*"You were killed by Zoomer"*), your **inventory is wiped**, then the **game really
  crashes**. A file **`FromHim.txt`** opens from your Downloads folder:
  > There's no beating him in a staring contest.
  > Anyway, you cannot do anything but weep once the ritual takes place.
  > I will be watching you, always.
  > you will never know how to avoid it.
  >
  > \- The Owner.

  *(The fake crash and the note are code-only.)*

### Day 3: Mordröm 📜 ✅
- 📜 The turning point. As the world **approaches sunset**, Mordröm arrives. The central
  entity has entered the world, and it's now a **survival chase**, not a normal fight.
- 📜 **The day doesn't move on until the encounter is resolved** (notes 1: "held on Day 3
  until Mordröm is defeated"). ✅ Code: once he arrives, **the night stops at midnight**
  until he's dead (📜 confirmed by the author, Dec 2026).
- 📜 **The message sequence** (notes 0):
  1. **"He is here. RUN!"**, counting down ✅ (code: 10 s, *"He is here. RUN! [10]…[1]"*)
  2. then a brief **"..."** ✅
  3. when he **reaches you**: **"Only death."** ✅ (big title text, with jumpscare and screen shake)
- ✅ Code: at **sunset** (time 13000) Mordröm spawns 30–50 blocks away. He's a
  4-block-tall three-eyed boss with a red **"MORDROM" boss bar** and 500 HP. After the
  countdown, a **4 s cutscene** pulls your camera to him, then he hunts you, about as fast as
  you can sprint. He can't be hurt during the intro. If you get away (or he unloads), he comes
  back near you 10 s later.
- 🆚 Notes 1 mention a **limited time window** for the chase. The code has none. Do you
  survive by lasting until the timer runs out, or only by killing him?

**If Mordröm kills you: the reset** 📜
- 📜 Death by Mordröm **doesn't count as a normal ending. The day progression resets** so
  the sequence starts again, and you're trapped in a cycle. Why it restarts is unknown.
- Code: you're kicked with *"Your Death is certain. Your soul has been claimed by him. Now
  restart."* ✅ When you come back, **the days restart at Day 1** at the next dawn (❓ Day 1, not
  the whole sleep sequence: the author can change this).

**If you defeat Mordröm: the Morse clue** 📜
- 📜 Notes 0 give the canonical code:
  `.. --- / -. .-.. .. --. .... - / .. ... / . - . .-. -. .- .-..`
  This reads literally as **"IO NLIGHT IS ETERNAL"**.
- ✅ The code now uses the canonical version (it used to drop a letter: "ETRNAL").
- 📜 The notes say its meaning is **deliberately undecided** and should stay an
  unexplained clue until the author picks one. ❓ Best guess: **"NO LIGHT IS ETERNAL"**.
  "LIGHT" is spelled exactly, and the N seems to have slipped off "NO". Another option is
  "NO NIGHT IS ETERNAL".

### Day 4: The Consequence 📜 ✅
- 📜 Your fate is decided. If you arrive **without the Free Will**, you're **cast into the
  abyss** with the final message:
  > **"You can never escape the abyss. Now sleep forever"** ✅ (exact match in code)

  The abyss is an inescapable fate: you've run out of chances. It's a closed loop, an
  inescapable sentence.
- 📜 **With the Free Will:** the good ending. The final scene isn't established in any
  source. The code has *"You chose to live the life you always wanted."*
- ✅ Both endings trigger at the dawn after Mordröm dies. Each plays once.
- 📜 **Afterward the world stays changed and unsettling** (notes 1). Not in the code yet.
- ⚠️ An unused ban system exists in the code (kick on join, *"You failed"*). ❓ Maybe for
  the bad ending.

---

## The Free Will: the hidden chance 📜 ✅

- 📜 A special **paper** item, **"your only chance to survive"**. It stands for the
  possibility that **your fate isn't fully decided for you**: the symbol of choice in a
  world that otherwise controls your path. The key to the good ending.
- 📜 **It's protected from being lost: it can't be thrown away, and it survives your
  death.**
- 📜 It's in a chest hidden inside a **birch house** at a **random spot in a Flower Forest**,
  **away from the obvious path** of the story. The chest holds **one Free Will per player**.
  Finding the house means discovering the world has a way out, even if it's hard to find.
- 📜 A **special compass** guides you to the house or chest.
- 📜 Obtaining it grants the advancement **"Freedom to exist"** (*"your only chance to
  survive"*).
- ✅ Code: **the birch tree house** (rebuilt Dec 2026, see below) goes in the Flower Forest
  nearest to spawn, once per world. The Structure Compass (and any vanilla compass) points at
  the **house, not the chest**: *"You are N blocks away from freedom"*, then *"Your freedom is
  here... somewhere."* when you arrive. The Free Will can't burn and can't go in bundles or
  shulkers. Picking it up says *"You might be **spared**...
  hopefully."*
- ✅ Code: **it can't be thrown away and it survives death** (given back on respawn). The
  Zoomer's inventory wipe spares it too.

### The tree house (code, Dec 2026)
The author's original small house was replaced. The new one is generated by
`tools/build_freewill_house.py`:
- A big birch tree with a 3×3 trunk, roots, and four stilt posts. A **spiral staircase**
  hugs the trunk up to a round platform with a fence railing and lanterns.
- A **cabin the trunk grows through**: windows, a door onto the balcony, a crafting table,
  bookshelves, carpets, and a bench outside.
- A **ladder up the trunk and a trapdoor in the ceiling** lead to a hidden attic under the
  hip roof. The leafy canopy is on top.
- **17 chests**, 3 of them trapped chests (purely cosmetic: nothing is wired to them). They
  are in the cabin (including a stack of two), the attic, the balcony, on a ledge against the
  trunk, between the roots (one is **buried flush with the ground**), and one on top of the
  trunk hidden in the leaves.
- **The Free Will is put in one random chest** when the house is built. The other chests
  are worth searching, so the player opens them all:
  - spread across the house: **1–5 golden apples, 3–10 diamonds, 1–2 iron spears**
  - every chest: **food** (bread, cooked meat, baked potatoes, apples, berries)
  - often something useful (torches, iron, arrows, coal, bow, shield, iron pickaxe, logs)
  - sometimes **plain paper**, the fake-out that looks like the Free Will at a glance
  - sometimes a little junk (sticks, flowers, string…)

  The real chest also gets food, so it doesn't stand out.

---

## Cast

| Entity | In-game name | Lore 📜 | Code |
|---|---|---|---|
| Mordröm | "Mordröm" / "MORDROM" | The central hostile presence. Day 3 at sunset. Survival chase. "He is here. RUN!" → "..." → "Only death." Killing you resets the days. | 500 HP boss, countdown, cutscene, Morse drop |
| One Eye | "One Eye" | Day 1. The first intruder. Watches you, appears and disappears. Linked to Whisper (notes 1). | Vanishes when seen, leaves signs |
| Two Eyes | "Zoomer" | Day 2. Follows One Eye as the next escalation. Hunts you and kills on contact. | Charges when looked at, instant kill, fake crash |
| Fake Mr. Kuzu | "Irritation" (joins as "Kuzu") | After the Mordröm nightmare. A false version of a familiar player. Imitation and deception. Not Mordröm. | Invincible stalker, fake join message |
| Scribble | "your nightmare" | Appears **at the end of / after the Mordröm sequence**. Its look and purpose are unestablished. | Appears in your face at the end of the Mordröm nightmare (fits the lore). Can't be hurt or touched. |
| Book author | "Well." (code) / "Unknown" (notes 0) | Who wrote the warning is deliberately unresolved | Signs the Solution book |
| "The Owner" | (crash note) | Not in the lore | Signs `FromHim.txt` |

## Unused assets (hints at cut or planned content) ❓
- Sounds `cutscene` (probably Mordröm's cutscene) and `jumpscare1` (maybe the lectern
  jumpscare?).
- Texture `textures/gui/scribblesplash.png` (a Scribble jumpscare screen?).
- Screen shake (`EffectsManager.startShake`), never triggered.

## Open questions for the author

**Decisions** (sources disagree or say nothing)
1. 🆚 Is the countdown on **Day 3** (code, notes 0, current leaning) or in the **Mordröm
   nightmare** (notes 1)?
2. 🆚 Does the Day 3 chase have a **time limit**? Does surviving it count, or must you kill
   Mordröm?
3. 🆚 Should **One Eye appear in the Whisper nightmare**?
4. **How do days advance** once you can't sleep? (The code now uses "each dawn". Keep it?)
5. Book text: keep the code version, the old "You are not alone here...", or both?
6. The code-default choices made during bug fixing (all marked ❓ above): days advance at
   dawn, death by Mordröm restarts at Day 1, the "Day N." chat line. Keep them? (Day 3's
   sunset spawn + midnight freeze is confirmed.)

**Lore still unknown** (the sources' own open lists, plus code leftovers)
7. **Scribble:** look, purpose, origin.
8. Mordröm's origin and nature. Why the player starts dreaming. Why the cycle resets.
9. What One Eye and Two Eyes are. Made by Mordröm, or just connected to him?
10. What Whisper whispers. Who wrote the book, and what you're "not alone" with.
11. Who Kuzu imitates and what it really is. Who hid the Free Will, and why a Flower Forest.
12. Who "The Owner" is. What the "ritual" in `FromHim.txt` is.
13. The good ending's final scene. What "the world stays changed" looks like. The nature of
    the abyss.
14. What the Morse means (it's meant to stay a mystery until you decide). Was the ban meant
    for the bad ending?
