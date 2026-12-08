# Intake corner covers

A flat printed plate that closes the open pocket behind each corner wheel, between the outer wheel plate and the
intake's slanted plate. The corner wheel does the gathering (mentor, 8 Dec 2026); a ball it pushes back should meet
a flat face, not the drive wheel, a screw end or a frame edge. The slanted plates stay as they are.

![the right cover](cover_right.png)

`cover_right` and `cover_left` are mirror images: a flat face, 4 mm thick, 2.64 in wide and 2.05 in tall, across the
front of the wheel well, and at its outboard end a 3 mm tab that runs 0.75 in forward along the inside of the outer
wheel plate and bolts into it. The robot gets no wider.

On the robot the outer plate runs on forward to the corner wheel and bends in toward the centre line by 10 to 20
degrees (a goBILDA part no longer sold, not in the CAD). The tab is drawn at 15 degrees; the screws pull it flat
onto the plate if the plate is a few degrees either way.

## Fastening

- **Two M4 screws into the outer plate:** from outside the plate, through two of its pattern holes and the tab's two
  slots (16 mm apart, one above the other, each 8 mm of travel front to back), into nyloc nuts on the inside. Slide
  the cover up or down to meet a row of holes; it clears the floor by 0.40 in as drawn.
- **A third M4 screw with a washer** through the face's long slot into the channel behind it, where there is one.
- **Zip ties** through the hole pairs at the inboard end, round the upright angle.

## It is drawn from the CAD and the photos, not fitted to the robot

The corner wheel, its servo, the angled outer plate and the screws in the pocket are not in the Onshape model, so
the first print is the fit check. At the top of `parts.py`:

- the tab does not lie on the plate: change `PLATE_ANGLE_DEG`;
- the tab reaches the corner wheel: shorten `TAB_LEN`;
- something is in the way of the face (the servo, a screw end): add its box to `NOTCH`;

and run `python3 cad/intake-corner-cover/parts.py` again. It assumes the plate's bend starts at the frame's front,
that the face sits 0.33 in ahead of the frame's front, and that the corner wheel's back is at least 1.3 in ahead of
the frame's front.

## Printing

PETG, 0.2 mm layers, 4 walls, 40% infill, standing as modelled (bottom edge on the bed), no supports.

Checks waiting on the robot are in `doc/robot-todo.md`.
