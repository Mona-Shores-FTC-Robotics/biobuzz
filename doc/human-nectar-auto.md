# Human NECTAR in AUTO: where, when, and is it worth it (4 Nov 2026 study; 28 Nov 2026 update first)

> **What is on master now (late 28 Nov 2026):** R-RightUnderHive with L-RightUnderHive takes **both** NECTARs
> (#792), and the sections below describe steps on the way there. NECTAR 1: once LEFT is up, L lights the alliance
> colour (`CallNectar`), turns to 215° at `NECTAR_LEFT_CATCH`, fires its preloads turret-aimed while the human player
> rolls, holds at most 2.5 s for the NECTAR and fires it at LEFT. NECTAR 2: after its WALL FLOWER volley at RIGHT, L
> lights again, turns to 109° at `NECTAR_RIGHT_CATCH`, holds until it is in or 26.0 s, fires it at RIGHT and parks by
> the wall, while R parks at `LEFT_PARK` back under the HIVE. There is no INIT row (#793). The simulator now keeps
> every piece a robot picks, assumes FLOWER picks of four and no feed jams (#790): **91 of 120 three-TIP runs at
> Fruitport rates**, 2+ TIPs in 119, both parked in 120, one contact. The 29 misses are a NECTAR not caught
> (NECTAR 1 82 of 120, NECTAR 2 71 of 108) with one shot missed, mostly long from 51 in. What decides it now is on
> the robot: `doc/robot-todo.md`, "Human NECTAR in AUTO". How the human player rolls: `doc/human-player-playbook.md`.

## 28 Nov 2026: NECTAR 1 into LEFT, for the RightUnderHive pair (read this first)

Everything below this section is the 4 Nov study: it predates the turret, the simulator's GARDEN and corner
wheels, the Fruitport rates and the RightUnderHive pair, and its times are stale. This section is the current
answer. Its runs are the Java simulator's (`SimRunTest`), times are seconds after our PLAY, the realistic case
is `"calibration": "fruitport"` and the best case `"scenario": "best"`. R is master's R-RightUnderHive
(`RIGHT_START` facing 90°, preloads from `RIGHT_AUTO_HIVE`). Every arm ran the same seeds: 60 in the best case,
120 at Fruitport rates.

**Current numbers and the current draft** (later on 28 Nov; they replace the table and the draft paragraph
below, which are kept for the arms that were rejected). Two things changed. `"calibration": "fruitport"` now
gives both robots' FLOWER picks four in 9 of 10 (mentor, 28 Nov 2026; 19429's logged 4 of 10 is
`BIOBUZZ_FRUITPORT_19429_LOADS=logged`). And the hold was redrawn after the Visualizer's Match view showed the
fixed 12.0 s hold idling L for 8 s behind an early TIP 1: the hold now ends when the NECTAR is in
(`NectarIn`, then `LaunchOneAimed` at once), or 2.5 s after the turn, or at 12.0 s on the match clock when the
turn ended after 9.5 s; the shot never starts after 12.0 s. It is drawn as "TIP 1 early?" (9.5 s on the clock)
choosing between a hold of at most 2.5 s and a hold to 12.0 s, each with one trigger row and one time row.

| Same seeds, Java simulator | Best case, 3 TIPs | Fruitport, 3 TIPs | Fruitport, 2+ TIPs | Both parked | Contact |
|---|---|---|---|---|---|
| master's pair (no NECTAR) | 59 of 60 | 31 of 120 | 119 | 120 | 1 |
| **the draft: NECTAR 1 into LEFT, the redrawn hold** | 59 of 60 | **46 of 120** | 119 | 120 | 1 |

| Where the Fruitport runs lose TIP 3 (120 each) | master's pair | the draft |
|---|---|---|
| TIP 2 late: LEFT one or more short when R fired | 43 | 13 |
| A short FLOWER load at RIGHT (R's SCORING FLOWER pick) | 26 | 34 |
| 8 fired at RIGHT, one or more missed | 17 | 24 |
| TIP 1 late or missed | 3 | 3 |

L leaves the left end at 11.7 s (median; 12.6 s at the 90th percentile), master's L at 9.3 s. In the
Visualizer's preview (its typical timing, TIP 1 settled at 3.1 s) the hold runs 4.6 to 6.6 s with `NectarIn`
answered yes (the 2.0 s is `CatchNectar`'s typical time, which the preview uses for a trigger with a command
alongside) and 4.6 to 7.1 s answered no, and the pair keeps three TIPs both ways.

**NECTAR 2 at the right end, on the spot, does not fit yet.** The same trick at `RIGHT_AUTO_OFFSET` (turn the
intake to the LOADING ZONE, hold, fire aimed at RIGHT, park) had contact in 6 to 8 of 8 best-case runs in three
tries: R's park path passes 18 in from `RIGHT_AUTO_OFFSET` while L holds there; L leaving with R crosses it at
the foot of the outer lane; and L leaving after R has to pass R, parked, with 16 in between centres. It needs
R's park or L's park redrawn, which is R's route and was not touched.

**The draft** (`auto/l-right-under-hive-nectar`, L-RightUnderHive only; R is untouched). L fires its preloads
from `LEFT_AUTO_OFFSET` as now. If that volley is done by 11.0 s, it turns on the spot to 215° (its own spot
`L_NECTAR_TURN`, since the team spot `NECTAR_LEFT_CATCH`: the intake at the LOADING ZONE, the turret left on the LEFT CELL, about 84° left of forward),
holds there with the intake on (`CatchNectar`) until 12.0 s on the match clock while the human player rolls the
NECTAR TIP 1 earned at it, fires that NECTAR at LEFT with the turret if the lane holds one (`NectarIn`,
`LaunchOneAimed`), and leaves for the WALL FLOWER. LEFT then holds 4 POLLEN and a NECTAR (5.65 POLLEN-weights)
before R's GARDEN load, so R's four tip it with one of them missed. A NECTAR that comes after 12.0 s is not
waited for.

| L's plan for NECTAR 1 | Best case, 3 TIPs | Fruitport, 3 TIPs | Fruitport, 2+ TIPs | Both parked | Contact |
|---|---|---|---|---|---|
| master's pair (no NECTAR) | 59 of 60 | 21 of 120 | 116 | 120 | 1 |
| **the draft: hold to 12.0 s, fire it aimed from 215°** | 59 of 60 | **27 of 120** | 116 | 120 | 1 |
| the same, leaving as soon as the NECTAR is in (no fixed hold) | 59 of 60 | 30 of 120 | 115 | 120 | 1 |
| turn back to 298.7° and fire it locked | 54 of 60 | 30 of 120 | 116 | 120 | 2 |
| fire it with a one-ball `LaunchAll` (the whole 2.4 s feed), aimed / locked | 59 / 54 of 60 | 25 / 21 of 120 | 115 | 120 | 10 / 13 |
| no shot at LEFT: carry it to RIGHT in the WALL FLOWER load (rolled to L 7 in from its spot) | 59 of 60 | 34 of 120 | 117 | 120 | 2 |
| the same, picked up still from a spot 16 in off the zone (`PickNectar`) | 58 of 60 | 29 of 120 | 117 | 120 | 1 |
| the intake-forward pair (f9926276, L drives through the zone), the new R start patched in | 58 of 60 | 22 of 120 | 118 | 120 | 0 |

The hold time: 12.0 s gives 27 of 120, 11.5 s 26, 11.0 s 23. All three keep the best case at 59 of 60.

**Rejected, with the numbers** (60 seeds each, best case / Fruitport 3-TIP runs, Fruitport contact):
- Drive into the zone, pick the NECTAR up, come back and fire it at LEFT: 29 / 5, contact 21. L is still at the
  left end when R leaves `R_LEFT_CATCH` for the SCORING FLOWER at 14.8 s, and reaches `RIGHT_AUTO_OFFSET` after
  its 21.5 s check.
- Move partway (7 in, or to 16 in off the zone), catch, come back to a left-end spot and fire with a one-ball
  `LaunchAll`: 54 / 6 and 42 / 5, contact 7.
- NECTAR 2 at the right end (the TIP 2 NECTAR rolled down the outer lane at L, fired at RIGHT as its own
  shot), at `RIGHT_AUTO_OFFSET` and at catch points 19 and 34 in up the lane: 19 to 20 of 60 against 18
  without it, both robots parked in only 40 to 46 of 60 and contact in 34 to 37. L stands or drives on the
  outer lane when R's park comes up it at about 25 s. It does not fit; the human keeps NECTAR 2 for TELEOP.

**Where the Fruitport runs lose their third TIP** (120 runs each):

| Cause | master's pair | NECTAR 1 into LEFT (leaving when it is in) |
|---|---|---|
| 3 TIPs | 21 | 30 |
| TIP 2 late: LEFT one or more short when R fired, so L or R gave up on RIGHT | 43 | 4 |
| A short FLOWER load: fewer than 8 fired at RIGHT (R's, L's, both) | 46 (20, 14, 12) | 70 (32, 22, 16) |
| 8 fired at RIGHT, one or more missed | 7 | 13 |
| TIP 1 late or missed (L crosses to fix it) | 3 | 3 |

So the NECTAR does what the mentor wanted, TIP 2 on time in all but 4 runs, and what is left is the FLOWER
loads: at Fruitport's loads a pick brings four in 13 of 20 volleys. That is the next lever, not more weight in
LEFT.

**Times in the simulator** (medians; 10th to 90th percentile in brackets): TIP 1 settles at 6.9 s (6.3 to
9.0); L's preloads are out at 9.2 (8.6 to 11.2); the NECTAR, released 1 s after TIP 1 and rolled 31 in at
13 in/s, is in the intake at about 10.4; the shot takes 0.9 s. Leaving as soon as it is in, L is gone from the
left end at 11.4 s (13.3 at the 90th percentile); with the draft's hold, at 12.9 s; R reaches `R_LEFT_CATCH`
at 12.2 s and leaves it for the SCORING FLOWER, 6.5 in from L's spot, at 14.8 s. L then reaches
`RIGHT_AUTO_OFFSET` at about 20.6 s with the hold (16.8 today), inside its 21.5 s check, and TIP 2 has come by
then (17.9 s, a second sooner than today: 9.65 weights is well past the tipping point).

**What the numbers rest on, all placeholders:** the human's release 1 s after TIP 1 and the roll's speed and
aim (the simulator catches 108 of 111 such rolls: nobody has rolled one); the turn (0.3 s in the simulator,
about 0.6 s on a robot at 150°/s); the one-ball shot ending at its counted shot in 0.9 s. On the robot
`LaunchOne`'s 0.5 s feed is shorter than the 0.75 to 0.85 s from gate to first ball, so the draft uses the new
`LaunchOneAimed` (1.2 s backstop), and a one-ball `LaunchAll` costs its whole feed, which the table shows is
worth 5 TIPs in 120 runs and adds contact. The robot checks are `doc/robot-todo.md`, "Human NECTAR in AUTO".

**One difference from the mentor's sketch.** The check at 12.0 s is `NectarIn` (the lane holds our own NECTAR,
by the entrance colour sensor's lane count), not `Empty`: on the robot `Empty` means "a `LaunchAll` has
finished since this wait began", not "the lane is empty", so it would never skip the shot.

---

A study for the mentor's decision, backed by simulator runs. No robot code changes here. The rules are as the team
read them and the Q&A confirmed them (`doc/human-nectar.md` in branch history, commit `f9831183`;
`doc/game/qa-review.md` on `claude/simulator`). Our human player may enter one NECTAR per TIP of our HIVE (G426.A,
Q11). They release it in the air, its first touch is the LOADING ZONE tile (G427.C), they may roll it in a useful
direction (Q7), they never touch it again, and they never signal the robot.

## The answer

- **For R-Solo and L-Partner, NECTAR #2 has no use in AUTO.** It comes after TIP 2 (16–28 s) and they have no
  third TIP, so the human **keeps #2 for TELEOP** (a NECTAR need not go in when it is earned, G426 note). It also
  should not go in while our robots park in the zone (LEFT_PARK, RIGHT_PARK; G427.C). **The 3-TIP swap pairs are
  the exception**: there both NECTARs can be banked and rolled to a RIGHT launch spot for TIP 3 (see
  "Receiving at a RIGHT launch spot" below, the mentor's correction).
- **NECTAR #1 earns no extra points of its own.** The robot holds 4 pieces, so a NECTAR takes a POLLEN's place in
  the TIP-2 volley. What it adds is weight: 1N+7P is 8.65 POLLEN-weights where 8P is 8.0. That gives a one-POLLEN
  miss margin only if the TIP point lies between 7.3 and 7.65, and the Field Setup Guide cases only bound it between
  7.3 and 8.0. The **cost is time**: about 2–3 s to grab it, which pushes TIP 2 later.
- **So it is worth it only if our AUTO shots really miss.** In the simulator, at 99 % of shots scoring, the NECTAR
  changes nothing except a TIP 2 that comes 2 s later. At 93 % it lifts R-Solo's TIP 2 from 15/30 to 22/30 runs
  (+4.6 points a match on average), and L-Partner's from 7/20 to 12/20 (+5 points). At 76 % and below, TIP 1 itself fails too often for a NECTAR to matter.
  **Measure our AUTO shot percentage from the match logs first.** That one number makes the decision.
- **If we pursue it:** start with **R-Solo** (it does not depend on a partner's timing), then L-Partner when the
  partner's last shot is 8 s or earlier. Use a drive-in grab of a NECTAR dropped in the middle of the zone, taken
  after the first LEFT volley. Do not use a waiting catch, and do not stay at the LEFT launch spot.
- **Receiving at a RIGHT launch spot** (the mentor's correction) is the bigger prize: 2 banked NECTARs, 3.3
  POLLEN-weights, put into the RIGHT CELL with no travel, which is TIP 3's margin in the swap pairs. It rests on two
  things nobody has measured yet: an 80–105 in roll that arrives within ±2–4° during a volley, and the swap pairs'
  GARDEN load (the simulator has no GARDEN). **Do the roll drill and the intake bench test first.**

## Where #1 can be taken (R-Solo, and L-Partner)

R-Solo's TIP 1 lands at about 4.7 s, so #1 can be on the tile from about 6–7 s. Its sequence: preload at the RIGHT
CELL (0–3.7 s) → WALL FLOWER pick (5.5–8.8 s, **robot full: 4**) → LEFT_LAUNCH_OFFSET volley (11.1–14.1 s, empty)
→ SCORING FLOWER pick → LEFT volley → TIP 2 (~24.2 s).

| Slot | Possible? | Cost |
|---|---|---|
| A stop on the way from WALL_FLOWER_STAGING to LEFT_LAUNCH_OFFSET (the brief's idea) | **No.** The robot is full (4 POLLEN) after the WALL FLOWER pick. It only works if the pick stops at 3, which no card can do today. | — |
| **After the first LEFT volley, before the SCORING FLOWER**: drive to (26, 106) facing the wall, then in to (12, 106), then on to SCORING_FLOWER_STAGING. The PickFlower then tops up to 4 (1N+3P). | Yes | **+2.8 s** to the next pick; **TIP 2 +2.0 s** (24.2 → 26.2 s) |
| A waiting catch: park at (10, 96) facing +y, and the human rolls it along the wall on cue (the old doc's technique) | Yes | **+5.1 s**; TIP 2 at 27.8 s, 2 s from the end of AUTO. Too costly. |
| Stay at LEFT_LAUNCH_OFFSET while the human rolls it there | Geometrically possible, but worse (see below) | ~4–5 s, with the most risk |

**L-Partner** has the same slot: after its first LEFT volley from LEFT_LAUNCH_CATCH (57.5, 123.5), drive to the
zone, then on to the SCORING FLOWER. It costs TIP 2 **+1.7–2.0 s**. With a partner whose last shot is at 12 s, that
TIP 2 lands at 28.0 s instead of 26.3 s, which is the case to worry about. L-Partner's request runs the POLLEN-only
design. Taking NECTAR also assumes the robot launches NECTAR in AUTO, which the 3–4 Nov shots suggest it does.

## Simulator results

Settings for every run: the "real robot, turret locked forward" design (no turret, launches NECTAR), red, 50 in/s
for R-Solo. The study variants were Autos in the test source set only, not committed, built from master's generated
R-Solo and L-Partner with the grab or catch added. The simulator's sim-only `IntakeOn` card kept the intake running
on the drive in. The human entry was the simulator's default (dropped mid-zone 2 s after the TIP), or `roll` + `cue`
for the catch.

**R-Solo + a still partner** (seeds 1–20 at spread 1; 1–30 at the others). `BIOBUZZ_AUTO_SPREAD` scales the
launcher's spread; "shots" is the share of shots that scored.

| Spread (shots) | Master R-Solo | + drive-in grab | + waiting catch |
|---|---|---|---|
| 1 (99 %) | TIP 2 20/20 @ 24.2 s, 48.0 pts | 20/20 @ 26.2 s, 48.0 pts (NECTAR fired 10/20) | 20/20 @ 27.8 s, 48.0 pts (caught 16/20) |
| 2 (93 %) | 15/30 @ 24.0 s, 36.7 pts | **22/30 @ 26.3 s, 41.3 pts** | 22/30 @ 28.7 s, 41.3 pts |
| 3 (76 %) | 1/30, 20.7 pts | 3/30, 22.0 pts | 4/30, 22.7 pts |
| 4 (66 %) | TIP 1 only 13/30, 16.7 pts | 2/30 TIP 2, 18.0 pts | 16.7 pts |

**L-Partner** (SimRunTest on its own request's six partner cases, 20 seeds each):

| Partner | Master L-Partner | + drive-in grab (NECTAR fired 13–14/20) |
|---|---|---|
| last shot at 2 / 5 / 8 / 12 s, spread 1 | TIP 2 20/20 @ 16.3 / 19.3 / 22.3 / 26.3 s, 56 pts | 20/20 @ 18.3 / 21.0 / 24.0 / 28.0 s, 56 pts |
| misses / dead | no TIP 2, 36 / 28 pts | the same |
| last shot at 2 / 5 / 8 s, spread 2 | TIP 2 7/20 each, 43 pts | **12/20 each, 48 pts** (TIP 2 @ 19.3 / 22.4 / 25.4 s) |
| last shot at 12 s, spread 2 | 7/20 @ 26.3 s, 43 pts | 10/20 @ 29.1 s, 46 pts: TIP 2 lands in AUTO's last second |

The drive-in grab was blind: it drove to a fixed point, and the NECTAR went into the volley only 50 % (R) to 70 % (L)
of the time. A webcam-steered grab should do better, so the drive-in numbers at spread 2 are a floor.

**Missing in the simulator and on the robot:**
- A grab card for a loose piece, e.g. `PickNectar`: `GrabRoutine`'s push, dwell and back-out, steered by
  `PieceVisionSubsystem` onto our NECTAR in the LOADING ZONE, giving up after a set time when nothing is seen. The
  simulator needs the same card; today a study can only fake it with the sim-only `IntakeOn` and a fixed point.
- A trigger that ends a wait as soon as a piece is taken ("Held"/"HoldsNectar"). Without it, the catch variant
  waits its full 2.5 s.
- NECTAR's HSV range in `PieceVisionSubsystem` is still unmeasured (−1).
- A check that the SCORING FLOWER pick stops at 4 when it starts already holding a NECTAR (`IntakeFull`). In the
  simulator it does.

## Staying at a launch spot while the human rolls it there (the mentor's idea)

It is geometrically possible, but it costs more than driving over to grab it.
- The zone is x 0–11, y 94–118. The nearest release, about (6, 117), is **36 in** from LEFT_LAUNCH_OFFSET (41, 121.5)
  and **52 in** from LEFT_LAUNCH_CATCH. The roll is straight out from the wall, not along it.
- The intake and the launcher both face the front. At LEFT_LAUNCH_OFFSET the robot faces 296°, and to face the roll
  it must turn to about 187°: **about 110° each way**, and it cannot fire while turned.
- The roll covers about 27 in to the intake. At 15 in/s with the simulator's NECTAR rolling resistance (1.5 in/s²)
  that takes about 2 s. Add about 1 s for the human to see the robot turned and release, about 0.5 s for each turn,
  and the intake time: **about 4–5 s**, against 2–3 s for the drive-in grab.
- Its risks are worse too. A 27–36 in roll across open tiles has to stop in a 14 in intake (the one filmed entry,
  Saline P3, stopped 11 in out from a 17–20 in/s roll, so distance control is unknown). The roll line also crosses
  the robots' own path into LEFT_LAUNCH_OFFSET and LEFT_PARK (14.5, 117.4).
- Only a rear intake or a turret would let the robot wait at the spot without turning, and the mentor has decided
  against a turret.

## Receiving at a RIGHT launch spot (the mentor's correction, 4 Nov)

Without a turret the intake faces the launch direction. At the RIGHT spots the robot faces up-field toward the
LOADING ZONE, so a roll can reach the intake while the robot shoots. The intake already runs inward during every feed
(`IntakeSubsystem`, "Running for a feed": the stars, and the roller unless `rollerWhileFeeding` is off), so a NECTAR
that arrives during the volley is pulled in and fired with no turn and no travel.

**Geometry** (release inside the zone at x 5.5, robot frame 8.1 in from centre to intake mouth, mouth taken as 12 in
wide):

| Spot | Release y 95 | Release y 117 | Aim tolerance |
|---|---|---|---|
| RIGHT_LAUNCH_OFFSET (41, 20, 68.7°) | 78 in, 51° off the intake axis | 97 in, 45° off | ±3.5–4.5° |
| RIGHT_LAUNCH_CATCH (57.5, 18, 91.9°) | 86 in, 35° off | 105 in, 28° off | ±3.3–4.0° |

Release from the zone's **near end (y ≈ 95)**: it is the shortest roll, and the aim is the least critical there.

**Roll speed.** At the simulator's NECTAR rolling resistance (1.5 in/s², from match video), 80–100 in needs about
17–20 in/s at release to arrive at 6–10 in/s, and takes **6–8 s**. In the simulator, 19–25 in/s rolls arrived in
4–6 s. The one filmed entry (Saline P3) went 17–20 in/s and stopped after 11 in. If that is the tiles' real rolling
resistance, a roll this long cannot be done at all. **The drill's first measurement decides whether the idea lives.**
A volley lasts about 4 s and the roll 4–8 s, so the human releases **before the robot arrives**, timed off the
robot's drive, not off its stop. That is still legal: the NECTAR's first touch is the zone tile, no robot is in the
zone, and nobody signals the robot.

**Simulator check (local hack, not committed).** I added an aimed roll from (5.5, 95) to the intake mouth of a robot
waiting at RIGHT_LAUNCH_OFFSET with its intake on, 20 seeds per cell, subtracting the 0.70 NECTAR a run that the
robot picks up from the TIP-1 spill:

| Aim spread (1σ) | 18 in/s | 21 in/s | 25 in/s |
|---|---|---|---|
| 0° | 65 % | 80 % | 75 % |
| 2° | 50 % | 65 % | 75 % |
| 4° | 30 % | 35 % | 45 % |

So ±2° is the target for the human, and ±4° loses about half the rolls. The robot here was waiting, not firing. The
simulator's intake takes pieces whenever it is not full, so these numbers stand in for feed assist and say nothing
about how the real roller handles a ball 30–50° off its axis. That is the bench test below.

**What the simulator cannot express today:** its rolled entry (`BIOBUZZ_AUTO_HUMAN_ENTRY=roll`) rolls only along the
wall, and its cue (`BIOBUZZ_AUTO_HUMAN_CUE=1`) waits for a robot at one fixed spot (10, 96). An aimed roll needs a
release point, a target, a speed and an aim spread. The hack above is about 25 lines in `FieldSim`/`AutoSim` and can
be made a proper option (say `BIOBUZZ_AUTO_HUMAN_ENTRY=aim`) if the mentor wants it. The bigger gap: **the simulator
has no GARDEN** (`GardenGather: no GARDEN in the simulator: standing 6.0 s, taking nothing`). Both swap-pair L drafts
load TIP 3 from it, so TIP 3 cannot be scored in the simulator, with or without NECTAR. In the baseline swap-pair runs
(`R3TipA/B` with `L3TipA/B`, 20 seeds), L arrives at the RIGHT spot empty, and TIP 3 never happens.

**Obstacles on the roll line** (zone → RIGHT_LAUNCH_OFFSET runs through the wall lane, x 5–44, y 27–95):
- **The WALL FLOWER** (2.7, 47.4) is 26–37 in off the line: it is clear.
- **The TIP-1 spill** lands around the RIGHT spots, and in the simulator the RIGHT CELL's starting NECTAR ends up
  there too: the waiting robot picked up 0.7 NECTAR a run from it. Loose POLLEN at the end of the line can deflect
  the roll or be taken first.
- **Our own robots, which is the real problem.** In Pair A, L drives the wall lane to RIGHT_LAUNCH_OFFSET at
  19.1–20.7 s, just when the rolls must be released. In Pair B, R crosses back south through the wall lane at
  23.7–26.8 s, across the line during L's RIGHT volley (21.7–25.7 s). Rolls go only when the lane is clear, so
  Pair B needs R to wait, or to cross in the centre lane.
- **The GARDEN**, near GARDEN_STAGING (11.5, 22), sits by the wall, short of the line's end.

**Payoff.** RIGHT needs more than 7.3 POLLEN-weights for TIP 3 (8.0 tips, 7.3 does not).
- **Pair B** (L 4 from the GARDEN, R 4 from the SCORING FLOWER): 8 becomes **11.3**, a margin of three POLLEN. Or L's
  4 + 2N = 7.3, and R's *first* ball makes 8.3: TIP 3 comes about 3 s sooner (R's last ball ≈ 29.7 s → about 27 s),
  which is the swap pairs' known timing problem.
- **Pair A**: R's spill catch gave 1–3 in the simulator, so 4 + 3 = 7 fails, and **+2N = 10.3 tips**.
- **R-Solo's RIGHT route**: 4P + 2N = 7.3, still one short. The guard skips that volley anyway (24.2 s), so it is no
  use to R-Solo.
- **G407**: a NECTAR arriving while the robot still holds 4 would make 5. It must arrive after the first ball has
  left, or the lane-full hold must refuse it. Check this in the bench test.

**Bench test: the intake taking a ball off axis.** On the bench robot, launcher off, feed running as in a volley:
1. Roll a NECTAR from a ramp into the intake at 6 and 12 in/s (the speeds at the end of a long roll), at 0°, 25°,
   35° and 45° off the intake axis, and at the mouth's centre and ±4 in. Do 10 of each, first with feed assist
   alone, then with the roller on.
2. Count taken / bounced off / deflected past, and time from contact to held.
3. Repeat with 4 held and with 3 held, to see what the lane-full hold does (G407).
4. Pass: 9 in 10 taken out to 35° at the mouth's centre. Otherwise find the angle where it starts to fail; it decides
   between RIGHT_LAUNCH_CATCH (28–35°) and RIGHT_LAUNCH_OFFSET (45–51°).

**Human drill: the long roll.** Tape a 12 in gate on the floor 85 in from a release mark (the real spot's distance),
on foam tiles with seams like the field's.
1. Release in the air, low, at about 20 in/s toward the gate. Do 20 a person.
2. Record for each: whether it reaches the gate, how far off its centre, its time to the gate (from video), and its
   speed there. The **first five rolls answer the go/no-go**: if it stops short at any sane speed, stop here.
3. Targets: 17 of 20 through the gate (±2°), arriving in 4–6 s, the two banked rolls 0.6–1 s apart.
4. Then on the field with a robot running the swap-pair L's RIGHT volley: release on the robot's drive into the spot
   (a fixed point on its path, chosen from the drill's roll time), and count NECTARs fired.

## Recommendation

1. **Now:** the human player keeps NECTAR #2 for TELEOP, and enters #1 in AUTO only once an Auto takes it. A NECTAR
   left in the zone stays in the way of both PARK spots.
2. **Measure first:** our AUTO shot percentage, from the 3–4 Nov match logs and the next event. If it is about 97 %
   or better, stop here: the NECTAR costs 2 s and buys nothing. If it is about 90–95 %, go on to step 3.
3. **Build, in order:** the `PickNectar` grab card on the robot, and the same card in the simulator; the NECTAR HSV
   range; then an R-Solo variant on `autos-experiment` with the grab between the first LEFT volley and the SCORING
   FLOWER. Re-run the spread-2 study with it. L-Partner gains as much (7/20 → 12/20 at spread 2) but comes second:
   with a partner whose last shot is at 12 s, its TIP 2 moves to 29.1 s. Skip the grab there, for example with an
   INIT option keyed to the partner's last shot.
4. **Drop the waiting catch and the LEFT stay-at-spot roll.** Both cost twice as much time as the drive-in grab.
5. **The RIGHT reception for the swap pairs, in parallel:** the long-roll drill's first five rolls (go/no-go), then the
   intake bench test. If both pass, give the simulator a GARDEN and an aimed-roll entry, and score TIP 3 with and
   without the two NECTARs. Plan the pairs so that no robot uses the wall lane while the rolls are out (Pair B's R
   crossing back).

## Practice drill for the human player (the drop the drive-in grab wants)

This replaces the roll-along-the-wall drill in `doc/human-nectar.md`. The grab needs a NECTAR that lies **still near
one known spot** (the middle of the zone, about 5 in off the wall) by about 10 s, not a roll that has to be timed.
1. Tape a 4 in square in the middle of the LOADING ZONE. Someone calls "TIP" at random. The human releases the
   NECTAR in the air, low, over the square, and never touches it again. Do 20 a person.
2. Record for each: the time from the call to release, where it came to rest (in or out of the square, and how far
   from its centre), and whether it rolled out of the zone.
3. Targets: released within 2 s of the call, and 19 of 20 at rest inside the square. One that rolls out of the zone
   is a fail.
4. With a robot, once `PickNectar` exists: 20 drops, counting clean grabs and the time from the start of the card to
   holding the NECTAR. Send the numbers to the simulator: they replace its fixed mid-zone drop.

## Reproducing

The Android SDK was installed in the session (`platforms;android-34`, `build-tools;34.0.0`), and Gradle ran the
studies. Examples:
```
BIOBUZZ_AUTO_STUDY="RSoloAuto,PartnerStillAuto@50" BIOBUZZ_AUTO_DESIGNS="real robot, turret locked forward" \
  BIOBUZZ_AUTO_RUNS=30 BIOBUZZ_AUTO_SPREAD=2 ./gradlew :TeamCode:testDebugUnitTest --tests '*AutoStudyTest*' -i
# catch variant: add BIOBUZZ_AUTO_HUMAN_ENTRY=roll BIOBUZZ_AUTO_HUMAN_CUE=1
```
The variants' `kit.sequence` changes are in the table above. Each inserts `IntakeOn` and two path cards
(LEFT_LAUNCH → (26, 106, 180°) → (12, 106, 180°) → SCORING_FLOWER_STAGING) after the first LEFT `LaunchAll`.
`SimRunTest` does not read `BIOBUZZ_AUTO_SPREAD`, so the L-Partner spread-2 runs used a local one-line patch to it,
which is not committed.
