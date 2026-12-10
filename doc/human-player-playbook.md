# Human player playbook (for the Michigan State Championship, 11–12 Dec 2026)

You manage our 5 NECTAR. A NECTAR in our robot's load weighs 1.65 POLLEN toward a TIP
(`doc/three-tips.md`). A CELL tips somewhere between 7.3 and 8 POLLEN-weights, so two full loads of
8 POLLEN tip it only if every ball goes in. Put one NECTAR in those 8 and it is 8.65: **the TIP still
comes even if one ball misses.** Each TIP is 20 points.

## The rules (manual TU10)

**You may:**
- Enter **one NECTAR each time our HIVE tips**, in AUTO or TELEOP (G426.A). You do not have to enter it
  right away (G426, note): save it for the right moment.
- Enter **all the rest once the field timer shows 1:00 or less** (G426.B).
- Re-enter one of ours that left the field, at any time (G426 note, G427).
- Release it by hand, low, so it lands on a tile **inside our LOADING ZONE** (G427). A gentle roll is
  fine (Q&A, in `doc/human-nectar-auto.md`).

**You may not:**
- Enter one early: that is a MINOR FOUL per NECTAR (G426). Keep the unused ones where the referee can
  see them, and keep count out loud.
- Let it touch a robot or a field element before the tile (G427.C), use a tool (G427.A), or enter
  POLLEN or the other alliance's NECTAR (G427.B). Hand those to the field staff (G427 note). Each is a
  MINOR FOUL.
- Touch a robot, a ball already on a tile or in a robot, or the field (G425: a MAJOR FOUL and a YELLOW
  CARD if it helps us). Never reach in to fix a ball.
- Take anything off the field (G428), or score anything by hand (G427 note, G202).
- Be the drive coach: a coach may not touch NECTAR (G424).

## In AUTO: two targets, LEFT and RIGHT

Our Autos take your NECTAR in AUTO at one of **two spots**, the same in every Auto, so you practise two rolls
(mentor, 28 Nov 2026). Release from the same place each time: low, on the
LOADING ZONE's tile, at your release mark (tape marks below). The robot that wants it turns its intake straight at you.

| Target | Where the robot stands | How far | Used by |
|---|---|---|---|
| **LEFT** (`NECTAR_LEFT_CATCH`) | On the LEFT end's OFFSET spot, intake turned at you | **about 3 ft out** | L-RightUnderHive (NECTAR 1), R-LeftUnderHive, R-Solo, R-Clockwise, L-NoCross |
| **RIGHT** (`NECTAR_RIGHT_CATCH`) | Out at the RIGHT end, beside the HIVE, intake turned at you | **about 6 ft out** | L-RightUnderHive (NECTAR 2), L-Clockwise |

**Watch the robot's light:** it flashes our alliance colour when the robot wants the NECTAR, and flashes **faster**
when it is about to give up and leave.

- **LEFT, about 7 to 9 s in** (after our first TIP). The robot turns at you on the OFFSET spot and its light starts
  flashing. **Roll one NECTAR straight at its intake**, along the floor, as soon as the light starts. It fires its own balls while the NECTAR rolls, then catches it and shoots it.
- **RIGHT, about 19 to 22 s in** (L-RightUnderHive, after TIP 2). L is at the RIGHT end and turns toward you again,
  light flashing. **Roll the second NECTAR firmly at L's intake**: it has to cover the 6 ft in about 3 s. It is
  TIP 3's spare: with it, TIP 3 still comes if one ball misses.

**R-LeftUnderHive** (beside L-LeftUnderHiveGarden) asks once, **about 11 to 14 s in**, at the LEFT target: R comes up the
wall lane with its FLOWER load at about 11.4 s, turns at you and fires while you roll, and gives up at 14.5 s. Same roll
as L-RightUnderHive's first, a few seconds later. It never asks for the second NECTAR: keep that one for TELEOP.

**R-Solo** (our robot alone at the RIGHT start) asks once, about 19 s in, during its last LEFT volley, at the same
LEFT target: the same roll as L-RightUnderHive's first.

**L-NoCross** (beside R-NoCross) asks **after both its POLLEN loads, about 17 to 18 s in**, at the LEFT target (mentor,
4 Dec 2026): L fires its preloads and the SCORING FLOWER's four first, then turns at you. Roll **NECTAR 1** on the light; L
catches it (it waits at most 5 s), turns back to look at LEFT, and either fires it there (no TIP 2 yet) or keeps it. Once
**TIP 2** has happened, L turns at you again: roll **NECTAR 2**; it waits until about 28 s, then parks nose first with both
in it for TELEOP. Never roll NECTAR 2 before you see TIP 2 (G426). The same LEFT roll each time.

**The Clockwise pair** asks twice, once per robot: **R-Clockwise** at the LEFT target, **about 12 to 16 s in**, as R
comes up the outside lane with its pickup, turns at you and fires while you roll (it gives up at 16.2 s); **L-Clockwise** at
the RIGHT target, **about 19 to 24 s in**, after its pickup at the RIGHT end (it gives up at 24 s). The same two rolls.

If you can't roll in time, or a robot is in the way, **keep the NECTAR**: the robot gives up, leaves as planned, and
the NECTAR is still yours for TELEOP. The usual rules hold: release low, onto a tile inside the LOADING ZONE, never onto
a robot. These rolls are practice targets, not yet measured: practise both until 9 of 10 reach the intake, and tell the
programmers how fast you roll (`doc/robot-todo.md`, "The NECTAR roll reaches L").

**Practice tape marks.** On the practice field, tape each target so the rolls are always at the same place, robot or
no robot. Measured from our alliance wall and the side walls as you face the field, the same for red and blue
(in the Auto's numbers, drawn for red: x out from our wall, y from the right side wall):

- **Your release mark:** a short strip on the LOADING ZONE's tile about 8 in off our wall and 43 in from the left side
  wall (8, 98.3). Kneel there every time.
- **LEFT target:** an X 40 in out from our wall and 21 in from the left side wall (40.2, 120.8), with an arrow
  pointing back at your release mark: the robot's intake faces along it. About 3 ft from your mark.
- **RIGHT target:** an X 32 in out from our wall and 17 in from the right side wall (32.1, 17.0), arrow back at your
  mark. About 7 ft from your mark, the intake's front about 6 ft.
- With no robot, roll at the X and count a roll **good** when it stops on or crosses the X within about 5 in of the
  arrow; with a robot placed on the X by hand, count the catches.

## Where

Our LOADING ZONE is the taped box against our wall, on the **second tile from the left corner** as
you face the field (red A5, blue F2). It is 23 in along the wall and 11 in deep (§9.3). It is on the
**LEFT CELL's half**. So it feeds the robot that owns the left end in the TeleOp plan ("one end per
robot", `doc/drive-team-cycle-playbook.md`). Agree before the match which of our robots that is.

**Drop it in the middle of the box, about 5 in off the wall, so it lies still.** A still ball is easy
to drive over. A ball that rolls out is still legal, but the driver has to hunt for it.

## When

1. **AUTO: hold them.** Our Autos do not pick up NECTAR, and a robot parks in this box at 30 s. A ball
   there can cost us the 5-point PARK.
2. **TeleOp, after each TIP of our HIVE:** wait for the left robot to finish firing and turn to reload.
   Drop it as it comes back toward the left end, so the NECTAR is one of its next 4. Spend AUTO's
   NECTAR the same way, once the robot has left the box.
3. **Never drop while a robot is in the box, or about to drive through it.** It would hit the robot
   before the tile (G427.C). Wait 2 s and go.
4. **At 1:00 on the field timer:** the rest may all go in. Enter them **one at a time**, one per
   reload, not as a pile. **Stop at 0:15.** Our robots park in this box at the end (PARK, 5 points
   each, §10.5.4).

## How many

At Fruitport (21 Nov) about 1 of our own NECTAR a match reached each robot: 13 in 15 match logs, all in
TeleOp. Only 3 of them were picked up near the LOADING ZONE, and the colour gate of the time threw out
most of them. Both robots now keep our own NECTAR (#709). **Target for States: every NECTAR we earn goes in, and the left robot fires at least 2 of
them a match.** That is a first target. Raise it after the first few matches.

## What to say (short, every time)

| Who | When | Says |
|---|---|---|
| You | our HIVE tips | "TIP, one NECTAR." |
| Left driver | turning to reload | "Reloading left." That is your cue. |
| You | it lands | "NECTAR in." |
| You | the box is busy | "Zone busy." Then "NECTAR in" when it is in. |
| You | field timer 1:00 | "One minute, N left." |

Never wave at or signal the robot. You talk to the driver only.

## The 10-minute drill (beside the cycle drill)

Run it during the driver's 20-minute cycle drill at the **left** end. Tape a 23 × 11 in box on the
wall, second tile from the left corner. You need 5 NECTAR of our colour and the tally line below.

1. **Dry drops (2 min, no robot).** 10 drops into the middle of the box. Count the ones that stop in
   the box and lie still.
2. **With the robot (6 min, the driver's three 2-minute rounds).** The coach calls "TIP" at random,
   3 times a round, plus "one minute" once in round 3. Each time, run the whole routine: wait for
   "Reloading left" and a clear box, drop, and call "NECTAR in". Another student picks up the loose ones
   between rounds.
3. **Tally (2 min).** Fill in the line. To check what was fired, run
   `python3 tools/pull-logs/read_logs.py series <the log> /Events | grep "NECTAR in"`.
   It lists every NECTAR the lane took in, with the time.

**The count to record:**

```
Date ____  Human ____  Dry: still in box __/10
Drops __   Clean __   Picked up on the next load __   Fired __   Late (over 3 s after the cue) __
```

A **clean** drop lands on the box's tile first, touches no robot, and nobody reaches in. **Pass:** every
drop clean, and 8 of 10 picked up on the next load. A drop that is not clean would be a foul in a
match, so work on that first.
