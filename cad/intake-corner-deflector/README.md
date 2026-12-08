# Intake corner deflectors (first prototype)

One printed wall for each front corner of the intake, in place of the slanted plate that is zip-tied there on 20245.
It steers a POLLEN at the corner into the mouth, and its inner end sits in front of the star wheel, so two POLLEN
arriving side by side meet a slope before they meet the star wheels. One piece per corner, no extra geometry around
the star wheels or the rail beam clips.

![top view](plan.png)

Two shapes, to try against each other on the robot (mentor, 8 Dec 2026):

| File | Shape | Meant for |
|---|---|---|
| `deflector_right_wedge` | A 45 degree tip behind the corner wheel, plus a rigid 45 degree fender in front of the outer strip of the corner wheel, carried by a low strap that passes outboard of the wheel | Driving along a wall into a second wall with 4 across it. The fender meets the corner ball before the wheel's outer, downward-moving half can fold over it |
| `deflector_left_plain` | One shallow wall behind the corner wheel, nothing in front of it | 4 in line along the wall. The comparison |
| `gauge_right_wedge`, `gauge_left_plain` | The same outlines, 3 mm thick, with a lug that sits on the side rail's front inner corner | Checking the fit before a real print |

If one shape gathers better in both cases, print its mirror image for the other corner: in `parts.py`, swap the
`"wedge"` / `"plain"` words in `main()`.

## Print the gauges first

The corner wheels, the real outer plate and every screw hole are **not** in the robot's CAD, so their numbers in
`parts.py` (the `ASSUMED` block) are estimates from photos. A gauge prints in about 15 minutes.

1. Lay the gauge flat at the corner with its lug against the side rail's front end and inner face.
2. Check, and write down the gap or overlap in mm: the tab lies along the outer plate's outboard face; the tip sits
   just behind the corner wheel without touching it; on the right, the corner wheel's footprint falls inside the
   gauge's open window and the fender sits just ahead of the wheel; nothing is past the robot's widest point or the
   18 in cube; the inner end is clear of the star wheel.
3. Mark the gauge through the holes you want to use (the outer plate's, the angle by the roller end), measure them
   from the lug, and put them in `SLOT_*` and `WALL_HOLE*`.
4. Change the `ASSUMED` numbers, run `python3 cad/intake-corner-deflector/parts.py`, print the parts.

## Fastening

- Two M4 screws through the slotted tab into the outer plate's front holes (slots run front to back, 13 mm).
- One or two M4 screws through the row of six counterbored holes in the inner wall (8 mm apart, heads sunk on the
  ball side) into the aluminium angle by the roller end. Use whichever holes line up; drill one if none does.

## Printing

PETG, 0.2 mm layers, 4 walls, 40% infill, standing as modelled (the wall's bottom edge on the bed), no supports.
Each part is about 170 mm long, so it needs a bed at least 180 mm one way.

## What the shape assumes

- The wall is vertical and 0.25 in thick, from 0.40 to 2.00 in off the floor (a POLLEN's middle is at 1.40 in), and
  passes under the roller (2.55 in).
- Only about 1.3 in separates the frame's front from the corner wheel's back face, so the long run of the wall is
  shallow (about 20 degrees on the left part); only the tip and the fender are at 45 degrees.
- The fender's tip is 10.20 in ahead of the drive axles' middle; the 18 in cube's face is at 10.43 in.
- The right part reaches 8.75 in from the centre line (17.5 in across if both corners had it).

Checks waiting on the robot are in `doc/robot-todo.md`.
