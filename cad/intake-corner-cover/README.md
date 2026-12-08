# Intake corner covers

A flat printed plate that closes the open pocket behind each corner wheel, between the outer wheel plate and the
intake's slanted plate. The corner wheel does the gathering (mentor, 8 Dec 2026); a ball it pushes back should meet
a flat face, not the drive wheel, a screw end or a frame edge. The slanted plates stay as they are.

![the right cover](cover_right.png)

`cover_right` and `cover_left` are mirror images. A 4 mm face, 2.7 in wide, stands across the front of the wheel well
in the gap between the drive wheel and the corner wheel. At its outboard end a strap passes under the outer wheel
plate's bottom edge and turns up into a 3 mm tab on the plate's outside face, so the part hooks over the plate. The
plate's front is bent in toward the centre line, so the tab is still inside the robot's widest point.

## Fastening

- **Two M4 screws into the outer plate:** through the tab's two slots (16 mm apart, one above the other, 16 mm of
  travel front to back) and the plate's holes, nyloc nuts on the inside. Where a slot misses the plate's holes, mark
  through and drill the tab.
- **A third M4 screw with a washer** through the face's long slot into the channel behind it, where there is one.
- **Zip ties** through the hole pairs at the inboard end, round the upright angle.

## Where the shape comes from

The frame is from the Onshape model. The outer plate and the corner wheel are not in it as built, so they are read
off the photos and videos of 20245 (8 Dec 2026), good to a few millimetres (`FROM_PHOTOS` at the top of `parts.py`):

- the plate's bend starts beside the drive wheel, about 3 in behind the wheel's front, not at its front;
- at its tip the plate is about 0.35 in in from where a flat plate would be: a bend of about 5 degrees;
- the plate runs forward to the corner wheel's back, about 0.7 in ahead of the drive wheel;
- the plate's bottom edge is taken from the CAD's plate, 0.96 in off the floor. This is the least certain number:
  the strap under it sits 0.66 in off the floor.

The first print is the fit check. Change a number there, run `python3 cad/intake-corner-cover/parts.py`, print again.

## Printing

PETG, 0.2 mm layers, 4 walls, 40% infill, standing as modelled (bottom edge on the bed), no supports.

Checks waiting on the robot are in `doc/robot-todo.md`.
