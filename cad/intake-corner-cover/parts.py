"""Intake corner covers (mentor, 8 Dec 2026): a flat printed plate that closes the open pocket behind each corner
wheel, between the outer wheel plate and the intake's slanted plate, so a ball the corner wheel pushes back meets a
flat face and not the drive wheel, a screw end or a frame edge. The corner wheel does the gathering; this only stops
the geometry behind it working against it. The slanted plates stay as they are.

    pip install cadquery
    python3 cad/intake-corner-cover/parts.py    # writes cover_right.* and cover_left.* next to this file

One flat piece per corner, mirrored, across the front of the wheel well. It does not touch the outer wheel plate,
which on the robot runs on forward to the corner wheel and bends in toward the centre line by 10 to 20 degrees (a
goBILDA part no longer sold, not in the CAD): the cover's outboard end is cut to clear it at PLATE_ANGLE_DEG. No hole position on the robot is in the CAD, so it fastens through one long, tall slot (an M4 with a
washer into the channel behind it) and pairs of zip-tie holes at each end.

Robot frame, inches: +X forward, +Y left, +Z up, origin on the floor under the middle of the drive axles. FROM_CAD
values are read off cad/advantagescope/Robot_BIOBUZZ/model.glb (Onshape, read 31 Oct 2026). The corner wheel, its
servo and the screws in the pocket are not in that model: the face is put just ahead of the frame's foremost part in
the pocket, and NOTCH cuts it back where something on the robot is in the way.

Built in the right corner's frame as seen from above: u = outboard from the centre line, f = forward, z = up,
inches, then scaled to millimetres. The left part is the mirror image.
"""
import math
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))
IN = 25.4
MM = 1 / IN

# ---- FROM_CAD (inches) ----
FRAME_FRONT = 7.57            # front of the drive wheels, the side rails and the outer plates
RAIL_IN = 4.87                # side rail's inner face: the pocket's inboard edge, where the slanted plate starts
PLATE_IN_FACE = 7.62          # outer wheel plate's inboard face, where it is flat
CHANNEL_FRONT = 7.87          # short channel across the right pocket, u 5.36..7.25, from Z 1.73 up
CHANNEL_U = (5.36, 7.25)
CHANNEL_Z0 = 1.73

# ---- the part ----
FACE_T = 4 * MM               # the flat face
FACE_BACK = CHANNEL_FRONT + 0.03   # the face's back lies on the channel's front
PLATE_ANGLE_DEG = 20          # ASSUMED: how far the outer plate bends in ahead of the frame's front (mentor: 10 to 20).
PLATE_GAP = 0.04              #   The steepest is drawn; at 10 degrees it leaves a 0.1 in gap, far too small for a ball
SLOPE = math.tan(math.radians(PLATE_ANGLE_DEG))
OUTER_U = PLATE_IN_FACE - (FACE_BACK - FRAME_FRONT) * SLOPE - PLATE_GAP   # the outboard end, at the face's back
Z0, Z1 = 0.40, 2.45           # bottom and top edges off the floor; a POLLEN's middle is at 1.40
M4 = 4.5 * MM
FACE_SLOT_U = (CHANNEL_U[0] + 0.25, CHANNEL_U[1] - 0.25)   # face slot, side to side, into the channel's front
FACE_SLOT_Z, FACE_SLOT_H = CHANNEL_Z0 + 0.30, 9 * MM       # tall, for an M4 with a washer
TIE_HOLE, TIE_GAP = 3.5 * MM, 8 * MM      # zip-tie holes, in pairs one above the other
TIE_U = (RAIL_IN + 0.20, OUTER_U - 0.28)  # a column of pairs near each end
TIE_Z = (0.75, 1.35)
EDGE_R = 1.5 * MM             # rounding on the edges a ball can meet

# Cut-outs for whatever on the robot is in the way (the corner wheel's servo, a screw end): (u0, u1, z0, z1) boxes
# through the face. Empty until the first fit says where.
NOTCH = []


def cover():
    u0, u1 = RAIL_IN, OUTER_U
    body = cq.Workplane("XY").box(u1 - u0, FACE_T, Z1 - Z0, centered=False).translate((u0, FACE_BACK, Z0))
    body = body.edges("|Y").fillet(3 * MM)                                   # the four corners of the outline
    body = body.faces(">Y").edges().fillet(EDGE_R)                           # the front face's rim, where a ball meets it
    through = cq.Workplane("XZ").workplane(offset=-(FACE_BACK + FACE_T + 0.1))
    body = body.cut(through.center(sum(FACE_SLOT_U) / 2, FACE_SLOT_Z)
                    .slot2D(FACE_SLOT_U[1] - FACE_SLOT_U[0], FACE_SLOT_H).extrude(FACE_T + 0.2))
    ties = [(u, z + dz) for u in TIE_U for z in TIE_Z for dz in (-TIE_GAP / 2, TIE_GAP / 2)]
    body = body.cut(through.pushPoints(ties).circle(TIE_HOLE / 2).extrude(FACE_T + 0.2))
    # the outboard end, cut parallel to the angled outer plate
    f0, f1 = FACE_BACK - 0.1, FACE_BACK + FACE_T + 0.1
    line = lambda f: OUTER_U - (f - FACE_BACK) * SLOPE
    body = body.cut(cq.Workplane("XY").workplane(offset=Z0 - 0.1)
                    .polyline([(line(f0), f0), (u1 + 1, f0), (u1 + 1, f1), (line(f1), f1)]).close()
                    .extrude(Z1 - Z0 + 0.2))
    for (a, b, c, d) in NOTCH:
        body = body.cut(cq.Workplane("XY").box(b - a, FACE_T + 0.2, d - c, centered=False)
                        .translate((a, FACE_BACK - 0.1, c)))
    return body


def main():
    solid = cover().val().scale(IN)
    print(f"face {FACE_BACK:.2f}..{FACE_BACK + FACE_T:.2f} in ahead of the axles' middle "
          f"({FACE_BACK + FACE_T - FRAME_FRONT:.2f} in ahead of the frame's front)")
    print(f"face spans {RAIL_IN:.2f}..{OUTER_U:.2f} in from the centre line, its end cut at {PLATE_ANGLE_DEG} degrees; "
          f"the outer plate's flat part is at {PLATE_IN_FACE:.2f}")
    for side, mirror in (("right", False), ("left", True)):
        wp = cq.Workplane("XY").add(solid)
        wp = wp.mirror("YZ") if mirror else wp
        for ext in ("step", "stl", "3mf"):
            cq.exporters.export(wp, os.path.join(HERE, f"cover_{side}.{ext}"))
        bb = wp.val().BoundingBox()
        print(f"cover_{side}: {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm, {wp.val().Volume() / 1000:.1f} cm3")


if __name__ == "__main__":
    main()
