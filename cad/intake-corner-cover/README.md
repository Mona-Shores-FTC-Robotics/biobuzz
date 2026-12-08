# Corner wheel back walls

A flat printed wall just behind each corner wheel. The corner wheel does the gathering (mentor, 8 Dec 2026); a ball
it pushes back or sweeps toward the mouth should slide along a flat face, not hang up on the servo mount's edge, the
end of the aluminium angle beside it, or the screw and nut there.

![the right wall](back_wall_right.png)

`back_wall_right` and `back_wall_left` are mirror images, 70 mm long:

- a **flange** that lies on the floor-facing edge of the corner wheel's servo mount and takes four M4 screws up into
  its four tapped holes (goBILDA's 8 / 16 / 8 mm spacing);
- a **wall**, 2.4 mm thick and 22 mm tall, that hangs from the flange's front edge toward the floor, in front of the
  servo mount, runs 14 mm on past the mount's outboard end, and inboard passes in front of the end of the angle,
  where it is 10 mm taller the other way.

The angle's cut end, the servo mount's edge and the surface with the hole under the intake sit at three different
heights, and one photo does not give them. So the part does not lie on the angle or bolt to it; the four screws in
the servo mount hold it. A tie-in under the intake waits for those heights.

## Where the shape comes from

Nothing here is in the robot's CAD. It is drawn where the mentor marked it on `photo-right-corner.jpg` (20245's
right corner from underneath), and scaled from the servo mount's hole spacing. The rest is read off that photo and
is good to a millimetre or two (`FROM_PHOTO` at the top of `parts.py`):

- the servo mount's edge: 43 mm wide, about 7 mm front to back, its holes on the middle;
- about 4.5 mm between the servo mount's front and the corner wheel's back, so the wall leaves about 2 mm of air;
- the angle's cut end: from the servo mount's inboard end to about 12 mm past it, where the intake's side disc is;
- the four tapped holes face the floor. If they face up, the same part fits turned over, wall upward.

Not read off the photo: how far the servo mount's edge is above the floor, so how close the wall's bottom edge comes
to it (`WALL_DROP`), and how far the angle's end stands proud of the servo mount's edge (`WALL_RISE` covers 10 mm).

The first print is the fit check: 20 minutes. Change a number, run `python3 cad/intake-corner-cover/parts.py`.

## Printing

PETG, 0.2 mm layers, 4 walls, 40% infill, lying on the wall's front face, no supports.

Checks waiting on the robot are in `doc/robot-todo.md`.
