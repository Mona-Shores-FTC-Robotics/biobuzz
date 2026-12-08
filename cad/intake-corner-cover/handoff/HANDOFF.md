# Intake corner part: handoff (8 Dec 2026)

Five attempts at a printed part for the front corners of 20245's intake. **None has been fitted to the robot and
none is known to fit.** This folder is everything a person needs to carry on: what the part is for, what the
photos show, each attempt with its STEP file and the script that made it, and what is still unknown.

![all five attempts](all-attempts.png)

## What the part is for

- Two POLLEN arriving side by side jam on the two star wheels, or slow enough to trip "full".
- In a GARDEN gather the corner ball sometimes hangs up behind the corner wheel. The corner wheel itself does the
  gathering well (the gather videos show three balls in within half a second); the geometry behind it works
  against it: no flat surface there, and a screw and a beam end stick out.
- Wanted: a flat or slanted wall behind the corner wheel so balls do not hang up, bolted on 2 or 3 screws, one
  piece per corner, no wider than the robot is now, easy to take on and off.
- Two gather cases to handle: 4 balls in line along a wall, and 4 across a wall the robot drives into.

## What the photos show (photos/)

The robot's CAD (Onshape, "Chassis concept 59 tooth belt"; mesh in `cad/advantagescope/Robot_BIOBUZZ/model.glb`)
has the frame, drive wheels, roller and star wheels, but **not** the corner wheels, their servos, the real outer
plates or the zip-tied slanted plates. So the photos are the only source for the corner.

- `front-with-tape.jpg`: the front, robot on its back, tape across the width. The two slanted plates span
  about 3.4 to 7.0 in and 11.0 to 14.6 in on the tape; the mouth between them is about 4 in.
- `right-corner-underside.jpg`: the right front corner from underneath, corner wheel at the top. The best photo.
  - The corner wheel sits directly on a servo; the servo body runs back from the wheel almost to the mecanum wheel.
    Nothing can stand in the gap between the two wheels where the servo is.
  - The servo mount's edge faces the camera with four tapped M4 holes at goBILDA's 8 / 16 / 8 mm spacing. That
    spacing is the only reliable scale in any photo (about 12.5 px per mm in the full-size image).
  - Right of the servo mount: the cut end of an aluminium angle, a screw and nut pointing sideways off it, a hole
    "under the intake", and further back two socket screws. These sit at **different heights** from the servo
    mount's edge; no photo gives those heights.
  - Left: the outer plate, then the mecanum wheel.
- `right-corner-fastening-spots.jpg`: the same photo with the mentor's four candidate fastening spots circled.
- `mentor-sketch-of-the-wall.jpg`: where the mentor wants the wall: along the servo mount's edge, carried on to the
  right over the angle, tied in at the servo mount and under the intake. Note the step drawn at the right end.
- `outer-plate.jpg`: the outer plate. Per the coach it is a stock flat goBILDA plate sold only for a couple of
  months; it could not be found online. On the robot its front end is bent in toward the centre line, by the
  mentor's eye 10 to 20 degrees, and it reaches forward to about the corner wheel. The corner wheel's rim comes
  out about as far as the plate.
- `right-corner-slanted-plate.jpg`, `left-corner.jpg`: the zip-tied slanted plates and the blue beam clips behind them.

## The attempts

Each `N_*.py` is the CadQuery script as it was (`pip install cadquery`, run it, it writes STEP/STL/3MF beside
itself). Numbers 1 to 4 are in the robot's frame in inches inside the script, exported in millimetres.

| # | File | Idea | Why it was dropped |
|---|---|---|---|
| 1 | `1_ramp_wall_with_fender_right.step`, `1_ramp_wall_plain_left.step` | A slanted wall from the outer plate, behind the corner wheel, to in front of the star wheel; the right one adds a 45 degree fender in front of the corner wheel | The fender made the robot about an inch wider each side. Drawn from the CAD only |
| 2 | `2_ramp_wall_simple_right.step` | The same wall with no fender, a thin tab on the outer plate | Still drawn from the CAD; ignores the servo and the real plate. **The closest thing here to the original "ramp/wall" idea** |
| 3 | `3_flat_pocket_cover_right.step` | A flat plate across the front of the wheel well | Runs straight through the corner wheel's servo |
| 4 | `4_cover_hooked_over_plate_right.step` | The flat plate with a strap under the outer plate and a tab on its outside | Same: through the servo |
| 5 | `5_back_wall_on_servo_mount_right.step` (current: `../parts.py`) | A wall hung from the servo mount's four tapped holes, passing in front of the angle's end | Scaled from the hole spacing, so the screw holes should fit. Unfitted. No tie-in under the intake, because of the unknown heights |

## What is still unknown (measure these first)

1. Which way the servo mount's four tapped holes face (floor or up), and how far that edge is above the floor.
2. The gap between the servo mount's front and the back of the corner wheel (read as about 4.5 mm).
3. The three heights at the right end: the angle's cut end, the servo mount's edge, the surface with the hole.
4. The outer plate: where its bend starts, the bend angle, and how far forward it reaches.
5. Where the stuck ball actually sits in a failed gather (which surface it is touching).

## Suggested next step

Take one straight-on photo of each corner from underneath and one from the front, each with a ruler in the plane
of the servo mount, then either correct attempt 5's `FROM_PHOTO` numbers or model the corner's real parts in the
Onshape assembly (servo, servo mount, angle, bent plate) and design the wall there against real geometry.
