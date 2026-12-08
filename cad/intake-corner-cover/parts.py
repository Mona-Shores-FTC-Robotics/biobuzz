"""Corner wheel back walls (mentor, 8 Dec 2026): a flat printed wall just behind each corner wheel, so a ball the
wheel pushes back or sweeps toward the mouth slides along a flat face and does not hang up on the servo mount's
edge, the end of the aluminium angle beside it, or the screw and nut there. The corner wheel does the gathering;
this only stops the geometry behind it working against it.

    pip install cadquery
    python3 cad/intake-corner-cover/parts.py    # writes back_wall_right.* and back_wall_left.* next to this file

One piece per corner, mirrored, drawn where the mentor marked it on the photo of 20245's right corner
(photo-right-corner.jpg): a flange that lies on the floor-facing edge of the corner wheel's servo mount and bolts
into its four tapped holes, and a wall that hangs from the flange's front edge toward the floor, runs on outboard
past the servo mount, and inboard in front of the end of the angle.

The angle's cut end, the servo mount's edge and the surface with the hole under the intake are at three different
heights, and one photo does not give them. So the part does not lie on the angle or bolt to it: the wall passes in
front of the angle's end, taller there to cover it whichever way it stands, and the four screws in the servo mount
hold the part. A tie-in under the intake waits for those heights.

Nothing here is in the robot's CAD. The scale comes from the servo mount's four tapped holes, which are goBILDA's
8 / 16 / 8 mm spacing; everything else is read off that photo against them and is good to a millimetre or two
(FROM_PHOTO below). Print one, hold it up, correct those numbers.

Part frame, millimetres, as the photo shows the right corner from underneath: x along the servo mount toward the
robot's centre line, from its outboard tapped hole; y forward, toward the corner wheel, from the holes' line;
z toward the floor, from the servo mount's floor-facing edge. The left part is the mirror image.
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

# ---- goBILDA ----
HOLES_X = (0, 8, 24, 32)      # the servo mount's four tapped M4 holes
M4 = 4.5

# ---- FROM_PHOTO (mm) ----
MOUNT_X = (-5.5, 37.5)        # the servo mount's ends: 43 mm wide
MOUNT_Y = (-3.5, 3.5)         # its edge is about 7 mm front to back, the holes on its middle
WHEEL_GAP = 4.5               # from the servo mount's front to the corner wheel's back face
ANGLE_X = (37.5, 50.0)        # the angle's cut end, beside the servo mount; the intake's side disc starts past it

# ---- the part (mm) ----
FLANGE_T = 4.0
WALL_T = 2.4                  # the wall stands in front of the servo mount: this much less air behind the wheel
WALL_DROP = 22.0              # how far the wall hangs below the servo mount's edge, toward the floor
WALL_OUTBOARD = 14.0          # how far the wall runs on past the servo mount's outboard end
WALL_RISE = 10.0              # in front of the angle's end the wall also stands this far the other way
RIB_X = (16.0,)               # a rib between the wall and the flange, clear of the screw heads
RIB = 6.0
EDGE_R = 1.0


def box(x0, x1, y0, y1, z0, z1):
    return cq.Workplane("XY").box(x1 - x0, y1 - y0, z1 - z0, centered=False).translate((x0, y0, z0))


def back_wall():
    yf = MOUNT_Y[1]                                   # the servo mount's front
    x0, x1 = MOUNT_X[0] - WALL_OUTBOARD, ANGLE_X[1]
    wall = box(x0, x1, yf, yf + WALL_T, 0, WALL_DROP)
    wall = wall.union(box(ANGLE_X[0] + 1.0, x1, yf, yf + WALL_T, -WALL_RISE, WALL_DROP))
    wall = wall.faces(">Y").edges().fillet(EDGE_R)    # the face a ball meets
    flange = box(MOUNT_X[0], MOUNT_X[1], MOUNT_Y[0], yf, 0, FLANGE_T)
    body = wall.union(flange)
    for x in RIB_X:
        rib = (cq.Workplane("YZ").workplane(offset=x - 1.2)
               .polyline([(yf, FLANGE_T), (yf - RIB, FLANGE_T), (yf, FLANGE_T + RIB)]).close().extrude(2.4))
        body = body.union(rib)
    down = cq.Workplane("XY").workplane(offset=-0.1)
    body = body.cut(down.pushPoints([(x, 0) for x in HOLES_X]).circle(M4 / 2).extrude(FLANGE_T + 0.2))
    return body


def main():
    print(f"wall {ANGLE_X[1] - MOUNT_X[0] + WALL_OUTBOARD:.0f} mm wide, {WALL_DROP:.0f} mm "
          f"tall; {WHEEL_GAP - WALL_T:.1f} mm of air left behind the corner wheel")
    body = back_wall()
    for side, mirror in (("right", False), ("left", True)):
        wp = body.mirror("YZ") if mirror else body
        for ext in ("step", "stl", "3mf"):
            cq.exporters.export(wp, os.path.join(HERE, f"back_wall_{side}.{ext}"))
        bb = wp.val().BoundingBox()
        print(f"back_wall_{side}: {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm, {wp.val().Volume() / 1000:.1f} cm3")


if __name__ == "__main__":
    main()
