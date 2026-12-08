# Intake corner covers

A flat printed plate that closes the open pocket behind each corner wheel, between the outer wheel plate and the
intake's slanted plate. The corner wheel does the gathering (mentor, 8 Dec 2026); a ball it pushes back should meet
a flat face, not the drive wheel, a screw end or a frame edge. The slanted plates stay as they are.

![the right cover](cover_right.png)

`cover_right` and `cover_left` are mirror images: a 4 mm face, 2.85 in wide and 2.05 in tall, across the front of the
wheel well, and a 3 mm tab that lies on the outer wheel plate's outboard face. The robot gets 3 mm wider each side.

## It is drawn from the CAD, not from the robot

The corner wheel, its servo and the screws in the pocket are not in the Onshape model, so the first print is the fit
check. It takes about 40 minutes. Where something is in the way, measure it from the cover's edges, add a box to
`NOTCH` at the top of `parts.py`, run it and print again.

    python3 cad/intake-corner-cover/parts.py

What it assumes:

- The face sits 0.33 in ahead of the frame's front, flat on the short channel across the right wheel well; the left
  side has no such channel in the CAD, so the left face may stand off the frame.
- The corner wheel's back face is ahead of that, with room for the 4 mm face.
- The outer plate's outboard face is 7.72 in from the centre line and has 8 mm pattern holes near its front edge.

## Fastening

Every hole is a slot, because no hole position is known:

- Two M4 screws through the tab's slots (front to back, 15 mm of travel) into the outer plate.
- One M4 screw with a washer through the face's long slot into the channel behind it (right side), or a zip tie
  through that slot round whatever is behind it (left side).
- The part may sit up to 4 mm higher or lower to meet a row of holes; it clears the floor by 0.40 in as drawn.

## Printing

PETG, 0.2 mm layers, 4 walls, 40% infill, standing as modelled (bottom edge on the bed), no supports.

Checks waiting on the robot are in `doc/robot-todo.md`.
