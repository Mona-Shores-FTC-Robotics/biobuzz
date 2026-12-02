# Nectar launch guide v4: centring NECTAR and POLLEN before the flywheels grab them

The v2 Nectar launch guide (the light-blue arc under the turret plate), extended down to the feeder wheels:

- **For NECTAR, a curved funnel** that reaches a **94 mm bore by z 100**, just before the flywheels grab a NECTAR
  (z ~103), and holds it through the midline. A NECTAR (91.4 mm) is within ±1.3 mm across the lane when it is grabbed.
- **For POLLEN, a pair of sprung PETG leaves**, one each side, inside the funnel. They centre a POLLEN (71.1 mm) by
  z 105 and hold it centred to where the flywheels grab it (z ~132). Equal springs both sides put it on the column's
  centre line, not anywhere within a gap.

**Why both, and why symmetric:** the hood. At turret home the shot runs across the lane, so a POLLEN off centre
across the lane is off centre along the shot: past a few millimetres away from the hood, it misses a flat hood's face
(the hood review session, 2 Dec 2026). The turret is to turn a full circle, so the hood faces either way along the
lane: only the centre is safe at every angle, never a bias to one side.

It is v2 with material added: v2's top 60 mm, its outer face and all of its mounting are unchanged, so it goes on
where v2 went. **Both sides are the same print** (v2's two guides are one part turned half a turn about the column).

Measured from the mentor's export `new fixed wheel launcher Copy 1 Copy 1.step` (30 Nov 2026). **v3, the
NECTAR-only guide (its funnel reaching 94 mm at z 140, no leaves), is on the robot since 2 Dec 2026 and working;**
its files are in git history (commit `8810d8a`). v4 replaces it once printed. The team's Onshape still shows v2 until
someone inserts `nectar_launch_guide_v4.step` in its place: do that before modelling anything near the column.

![Section through the column](section.png)

## What was wrong (from the CAD)

Column frame: **z** up the column (the turret's axis), **D** across the lane along the wheel axles, **U** from one
flywheel toward the other. Feeder axles at z 6, flywheel axles at z 150.

| Where | What holds a NECTAR across the lane (D) |
|---|---|
| Cradle under the feeders (`feeder guide - foam V2`) | Two foam lips about 20 mm either side of centre: centred only as well as the foam compresses evenly |
| Feeder wheels | Nothing across the lane. The two feeder stacks are also **6.25 mm apart across the lane**: the left stack's centre is 4.6 mm to one side of the flywheels' centre, the right one 1.65 mm to the other. Check that first: it twists the ball as it leaves |
| **z 58 to 144** | **Nothing.** The Simba wheels let go at about z 60; the flywheels first grip a NECTAR at about z 103 |
| v2 guide, z 144 to 204 | A 111 mm bore: ±10 mm. It starts after the flywheels already have the ball |

## What v4 does

**NECTAR: the funnel and bore.**

- A curved funnel, 116 mm at its mouth (z 31.5), reaching **94 mm at z 100**. It is a trumpet, not a cone: it
  narrows fastest at the mouth, where the ball has room, and eases into the 94 mm bore with no corner. Around the
  ball it is round, like the bore.
- Straight at 94 mm through the midline to z 158, then a curved flare back out to v2's own bore by z 172, so a
  NECTAR the wheels are squeezing (it bulges across the lane) isn't dragged once it is gripped.
- **Not tighter than 94:** NECTAR already has ±1.3 mm, and a tighter bore would rub the bulge where the wheels
  squeeze it. `BORE_D_AT_MIDLINE` in `parts.py` is the one number to change to try 93 or 95.

| Centre of a NECTAR at | z 60 | z 80 | z 100 to 158 (grabbed at ~103) | z 172 |
|---|---|---|---|---|
| Bore | 101.5 mm | 95.9 mm | 94.0 mm | 107 mm |
| Room each side | 4.3 mm | 2.1 mm | 1.3 mm | 6 mm |

**POLLEN: the leaves.** Each leaf is 28 mm wide. Its root is 3 mm thick whatever the leaf's thickness, so every leaf
fits one snug slot (0.15 mm clearance) in a block at the bottom of the guide: it cannot rattle. **The leaves load from
the top of the column and click in**, so a leaf is changed without taking the guide off (taking it off is a 2 to 4
hour job on the robot): the slot has a floor, so a ball run back down (an eject) can't push a leaf out the bottom, and
a snap catch holds it from pulling up. Above the slot the leaf thins to its own thickness. Its ball-side face, from the column's centre:

| z | 52 (leaves the slot) | 72 | 92 | 105 to 126 | 132 (tip) |
|---|---|---|---|---|---|
| Face | 49.1 mm | 43.4 | 37.8 | **33.5**: a centred POLLEN (radius 35.55) presses each leaf 2 mm | 37.0, curled out |

- A POLLEN off centre meets the near leaf early (10 mm off: at about z 65; 5 mm off: about z 83) and is pushed back over the ramp; by z 105
  both leaves have it, and they hold it to the grab.
- A NECTAR pushes both leaves back into their pockets (face to about 45.7 mm) and rides the rigid bore beside them.
- **Nothing faces a ball:** the leaf leaves its slot 2 mm outboard of the face below it, its tip curls the way the
  ball goes, and the pocket's roof ramps at 45° into the rigid bore.

| Leaf | Stiffness (at the hold) | POLLEN 10 mm off: push back | NECTAR: each leaf presses | Bending strain (PETG yields near 4 %) |
|---|---|---|---|---|
| 1.0 mm | 0.05 N/mm | 0.5 N | 0.6 N | 0.4 % |
| **1.2 mm, the starting one** | 0.09 N/mm | 0.9 N | 1.1 N | 0.5 % |
| 1.5 mm | 0.17 N/mm | 1.7 N | 2.1 N | 0.65 % |

A simple beam estimate (E = 2000 MPa assumed for printed PETG, not measured); `verify.py` prints how.

**The snap catch.** Beside each slot's −U wall, a thin fin of the guide (0.8 mm thick, 12 mm long) is attached only
along its outer edge, so it flexes sideways; a bump on it (0.6 mm) clicks into a notch in the leaf's −U edge when the
leaf is seated. The bump's top face is 25° (a leaf pushed down slides past it, about 7 N) and its bottom face 45° (a
leaf pulled up must push the fin aside, about 15 N). A ball drags a leaf up with well under 1 N, a few N in a hard
hit. The fin bends 1.8 % passing a leaf (PETG yields near 4 %). The fin stands upright as the guide prints, so it
needs no support; the notch is cut from the leaf's top edge as it prints. Estimates: `verify.py` prints them.

**The block at the leaves' roots** sticks into the funnel's mouth; its face clears a centred NECTAR by 1.3 mm, like
the bore (checked on the solid at every height from z 35 up).

**Clearance:** everything new is inside the bore or 33.7 mm or more from the column across the lane, as v2 already
is; the wheel stacks reach 28.6. The outside is v3's, checked on both sides against every part in the export: it
only touches the 3-hole channels its outer face sits flat on, and its bottom is 1.5 mm above the two channels below.

## For the hood: what reaches it now

Measured in the same export and frame (column axis at D 0, U 0). Anyone modelling the hood, or anything else above
the flywheels, should start from these.

| | |
|---|---|
| Across the lane (D), at the flywheels' grab | **A NECTAR is centred within ±1.3 mm** (it was ±10). **A POLLEN is held on the centre line by the leaves** (it floated ±11 mm without them); how centred it stays off the wheels is for the film to say |
| Along U | Unchanged: the two flywheels set it, as before |
| Top of the guide | z 204.4; its bore there is v2's, about 105 mm |
| Turret bearing, inner race | z 207 to 220, 104.6 mm across, centred on the column: a NECTAR clears it by 6.6 mm a side |
| Hood side plates (`Hood side right v2`, `Part 19`) | Their nearest points are about 54 mm from the column axis, so a NECTAR on the centre line clears them by about 8 mm. In this export the hood is turned about 39° from the column's U and D, so read hood positions as distances from the axis, not as U or D (the hood review session's measurement, 2 Dec 2026) |
| POLLEN, for the hood | At turret home the shot runs along D, so POLLEN off centre across the lane is toward or away from the hood: away, past a few millimetres, misses a flat face. The leaves hold it on the centre line at the grab; the wheels squeeze a POLLEN only about 4 mm, so it may still drift by the hood: measure it there |

So: model both pieces as arriving on the column's centre line, and check POLLEN's drift at the hood on the film.

## Files

| File | What it is | Print |
|---|---|---|
| `nectar_launch_guide_v4.stl` / `.3mf` | The guide, outer flat face down on the bed | 2 per robot (one each side) |
| `pollen_leaf_1p2mm.stl` / `.3mf` | The leaf, standing on edge | 2 per robot, the starting stiffness |
| `pollen_leaf_1p0mm.*`, `pollen_leaf_1p5mm.*` | Softer and stiffer leaves | 2 of each, to try |
| `nectar_launch_guide_v4_no_leaves.stl` / `.3mf` / `.step` | **The fallback:** the same guide with no leaves, pockets or root block. NECTAR as in v4 (94 mm by z 100), POLLEN untouched as in v3 | 2 per robot, if the leaves are dropped |
| `nectar_launch_guide_v4.step` | The guide in the launcher assembly's coordinates: insert at the origin and it lands on v2 | |
| `pollen_leaf_in_place.step` | The 1.2 mm leaf where it sits in that guide, same coordinates | |
| `nectar_launch_guide_v2_source.step` | v2, cut out of the export, that v4 is built on | |
| `parts.py` | Makes them. Every size is a constant at the top | `pip install cadquery scipy` |
| `verify.py` | Re-derives every number in this file from the STEPs, including the snap catch; given the launcher export, also checks both sides' clearance against every part | |

**Print the guide:** PETG, 0.2 mm layers, 4 walls, 40% gyroid, outer face on the bed, no supports (the leaf slot's
roof bridges about 33 mm). 26 mm tall as it prints. Check in the slicer that the catch's 0.8 mm fin, beside each slot,
prints as solid wall lines (2 lines with a 0.4 mm nozzle) and that its 1.2 mm gap stays open.

**Print the leaves standing on edge, as exported** (99 × 24 mm footprint, 28 mm tall): one straight edge on the bed,
the catch's notch on top, no supports. PETG, 100% infill, perimeters only if your slicer allows it. Standing up, every layer runs the leaf's whole length, so
it bends along its lines; printed flat it could not hold its bends, and one bent across its layers snaps. A brim
helps it stand. The face that touches the ball is the one with the 33.5 mm straight section: smooth it if it is
rough.

## Fitting

1. **Fit the guide** where v2 was, the same way. The 3-hole lowside channel lies flat on its new lower outer face; its
   two **M4 × 10** screws would reach through it: **swap them for M4 × 6** into the two 3.3 mm pilot holes there
   (5 mm deep; they self-tap into the PETG). They only steady the bottom end; v2's own mounting holds the guide.
2. **Load the leaves from the top**, with the hood off, down through the turret's 105 mm opening (about 17 cm to the
   slot). Each leaf goes in tip up, notched edge on the −U side (the side the catch's fin is on), its root lowered
   into the pocket, then pushed straight down along the slot until it clicks and rests on the slot's floor: a long
   rod on the leaf's curled tip does it.
3. Check by hand: push each leaf back, it swings into its pocket and springs back, rubbing nothing.
4. **To change a leaf:** hood off, grip its curled tip with long needle-nose pliers, pull straight up (about 15 N),
   drop the new one in as in step 2. The guide stays on.

## Checks still on the robot

In `doc/robot-todo.md` ("The NECTAR launch guide v4"): the feeder stacks' offset across the lane, and a slow-motion
film of NECTAR and POLLEN through the column, measured at the flywheels and at hood height. If a NECTAR rubs or slows
at the midline (it bulges when the wheels squeeze it 24 mm), open the bore to 95 mm; if a NECTAR slows in the leaves,
the 1.0 mm leaf; if a POLLEN still wanders at the grab, the 1.5 mm leaf. If POLLEN is centred at the grab but off at
the hood, the leaves can't fix that: it leaves the wheels drifting, and the fix is the wheel gap.
