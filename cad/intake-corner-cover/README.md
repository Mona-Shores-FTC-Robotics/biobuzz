# Intake corner covers

A flat printed plate that closes the open pocket behind each corner wheel, between the outer wheel plate and the
intake's slanted plate. The corner wheel does the gathering (mentor, 8 Dec 2026); a ball it pushes back should meet
a flat face, not the drive wheel, a screw end or a frame edge. The slanted plates stay as they are.

![the right cover](cover_right.png)

`cover_right` and `cover_left` are mirror images: one flat plate, 4 mm thick, 2.69 in wide and 2.05 in tall, across
the front of the wheel well. It does not touch the outer wheel plate, which on the robot is angled at its front (a
goBILDA part no longer sold, not in the CAD): the cover stops 0.06 in short of where that plate's flat part is, and
the robot gets no wider.

## It is drawn from the CAD, not from the robot

The corner wheel, its servo, the angled outer plate and the screws in the pocket are not in the Onshape model, so
the first print is the fit check. It takes about 25 minutes lying flat. Then, at the top of `parts.py`:

- the outer plate angles in and the cover is too wide: lower `OUTER_U` (or trim the print's outboard end);
- something is in the way (the servo, a screw end): add its box to `NOTCH`;

and run `python3 cad/intake-corner-cover/parts.py` again.

What it assumes:

- The face sits 0.33 in ahead of the frame's front, flat on the short channel across the right wheel well; the left
  side has no such channel in the CAD, so the left cover may need a spacer or only zip ties.
- The corner wheel's back face is ahead of that, with room for the 4 mm face.

## Fastening

No hole position is known, so nothing is a plain hole:

- One M4 screw with a washer through the long slot (36 mm side to side, 9 mm tall) into the channel behind it.
- Zip ties through the pairs of holes at each end, round the frame behind: the upright angle at the inboard end.
- It clears the floor by 0.40 in as drawn and may sit a few mm higher or lower.

## Printing

PETG, 0.2 mm layers, 4 walls, 40% infill, lying on its back face (the rounded front face up), no supports.

Checks waiting on the robot are in `doc/robot-todo.md`.
