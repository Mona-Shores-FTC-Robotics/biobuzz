# Nectar launch guide v3: centring both pieces between the feeder and the flywheels

The v2 Nectar launch guide (the light-blue arc under the turret plate), extended down to the feeder wheels, with a
94 mm bore at the flywheels' midline, a funnel below it, and a sprung PETG leaf in the funnel that centres a POLLEN.
It is v2 with material added: v2's top 60 mm, its outer face and all of its mounting are unchanged, so it goes on
where v2 went. **Both sides are the same print** (v2's two guides are one part turned half a turn about the column).

Measured from the mentor's export `new fixed wheel launcher Copy 1 Copy 1.step` (30 Nov 2026).

![Section through the column](section.png)

## What was wrong (from the CAD)

Robot frame of the column: **z** up the column (the turret's axis), **D** across the lane along the wheel axles,
**U** from one flywheel toward the other. Heights from the assembly: feeder axles at z 6, flywheel axles at z 150.

| Where | What holds the ball across the lane (D) |
|---|---|
| Cradle under the feeders (`feeder guide - foam V2`) | Two foam lips about 20 mm either side of centre, 11 mm deep. Both pieces are wider than that, so they ride on the lips: centred only as well as the foam compresses evenly |
| Feeder wheels, z −45 to 58 | Nothing across the lane. The two feeder stacks are also **6.25 mm apart across the lane**: the left stack's centre is 4.6 mm to one side of the flywheels' centre, the right one 1.65 mm to the other. Look at that first: it twists the ball as it leaves |
| **z 58 to 144** | **Nothing at all.** The Simba wheels let go of a POLLEN at about z 60 and the flywheels first grip it at about z 132 (a NECTAR: about 103). It coasts 70 mm unguided |
| v2 guide, z 144 to 204 | A 111 mm bore (radius 55.5, narrowing to 52.5 at the top): NECTAR ±10 mm, POLLEN ±20 mm. It starts above where a POLLEN is already gripped |

The flywheel stacks are 48 mm wide (two 24 mm Geckos) and a POLLEN is 71 mm, so a POLLEN 10 mm off centre is held by
one wheel of each pair, not two.

## What v3 does

- **The bore:** a funnel from 120 mm at z 30 to **94 mm at z 85**, straight through the midline to z 158, then a
  flare back out to v2's own bore by z 172 (a NECTAR squeezed in U by the wheels bulges in D; the flare keeps it off
  the wall once it is gripped). A NECTAR (91.4) has ±1.3 mm. `BORE_D_AT_MIDLINE` in `parts.py` is the one number
  to change for 93 or 95.
- **The POLLEN leaf:** a rigid bore can only be tight on one size; a POLLEN in a 94 mm bore still has ±11 mm. So
  each side has a 28 mm wide, 1.5 mm PETG leaf, rooted in a slot from z 30 to 52 and leaning in at 9.9° to its tip at z 132. A centred
  POLLEN just touches both near their tips (2.4 mm preload). One 10 mm off meets its near leaf at about z 61 and is
  pushed back gradually as it rises, about 0.9 N at 10 mm. A NECTAR presses both leaves back into their pockets and
  rides the rigid bore. Equal leaves both sides means the centre is the column's centre, whatever the ball's size.
- **Nothing faces the ball:** the leaf leaves its slot 2 mm outboard of the face below it, the leaf's free tip points
  the way the ball goes, and the pocket's roof ramps at 45° into the rigid ring.
- **Clearance:** everything new is at D 33.7 or more from the column, where v2 already is. The wheel stacks reach
  D 28.6. The band below v2 down to z 26 is empty in the CAD (checked against every part in the export).

## Files

| File | What it is | Print |
|---|---|---|
| `nectar_launch_guide_v3.stl` / `.3mf` | The guide, outer flat face down on the bed | 2 per robot (one each side) |
| `pollen_leaf_1p5mm.*` | The leaf, flat | 2 per robot, the starting stiffness |
| `pollen_leaf_1p2mm.*`, `pollen_leaf_1p8mm.*` | Softer (about half) and stiffer (about 1.7×) leaves | 2 of each, to try |

| Leaf | Tip stiffness | POLLEN 10 mm off: push back | NECTAR: each leaf presses | Bending strain (PETG yields near 4 %) |
|---|---|---|---|---|
| 1.2 mm | 0.047 N/mm | 0.47 N | 0.6 N | 0.35 % |
| **1.5 mm** | 0.092 N/mm | 0.92 N | 1.2 N | 0.44 % |
| 1.8 mm | 0.159 N/mm | 1.6 N | 2.0 N | 0.53 % |
| `nectar_launch_guide_v3.step` | The guide in the launcher assembly's coordinates: insert at the origin and it lands on the +D v2 guide | |
| `nectar_launch_guide_v3_column_frame.step` | The same, in the column frame above | |
| `nectar_launch_guide_v2_source.step` | v2, cut out of the export, that v3 is built on | |
| `parts.py` | Makes all of them. Every size is a constant at the top | `pip install cadquery` |

**Print:** PETG, 0.2 mm layers. The guide: 4 walls, 40% gyroid, outer face on the bed, no supports (the leaf slot's
roof bridges 40 mm). **The leaves: flat, 100% infill, lines along the leaf's length** (concentric or 0° only; never
across it: a leaf bends along its lines, and one that bends across them snaps). The face that was on the bed goes
toward the ball: it is the smoothest.

## Fitting

On the bench, before the guide goes on (the 3-hole channel covers the set screw once fitted):

1. Press two **M4 heat-set inserts** into the 5.6 mm holes in the outer face, low down. In the export the 3-hole
   lowside channel under the turret plate lies flat on this face (z 30 to 78), and its two M4 × 10 screws reach
   7.5 mm past it, into the space v3 now fills: they now also hold the guide's lower end.
2. Slide a leaf up into the slot from the bottom of the guide, narrow end first, until the T's shoulders stop it.
3. An **M3 × 6 set screw** in the hole in the outer face at the bottom (tap the 2.5 mm hole, or self-tap it) presses
   on the leaf's root, **below the face**. Snug, no more: it holds the leaf from dropping out, the T takes the
   upward drag.
4. Fit the guide where v2 was, the same way, and the two M4 screws through the channel into the inserts.

## Test on the bench (one robot first)

1. **Before printing anything:** check the feeder stacks' offset across the lane on the robot. If they really are
   6.25 mm apart, line them up with spacers first; that alone may be most of the "half the time".
2. Film the column side-on in slow motion (phone, 240 fps), 20 POLLEN and 10 NECTAR, before and after. Score each
   shot by where it crosses the wheels' midline: centred, or touching only one wheel of a pair.
3. **Good:** POLLEN within about 3 mm, NECTAR within 1.5. Exit speed (the launcher's dip and the shot's height on
   video) no lower than before.
4. **Stop:** a NECTAR slows or stalls in the funnel → softer leaf (1.2) or a 95 mm bore. A POLLEN still wanders →
   stiffer leaf (1.8). A leaf cracks → it was printed with lines across it, or switch to 0.5 mm polycarbonate sheet
   cut to the same outline.

**Open numbers:** the leaf's stiffness is sized for a 25 g POLLEN leaving the feeder at about 2 m/s; neither is
measured. A NECTAR's bulge when the flywheels squeeze it 24 mm in U is not known: if it rubs at the midline, open the
bore to 95 mm.
