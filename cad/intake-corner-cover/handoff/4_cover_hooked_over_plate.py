"""Intake corner covers (mentor, 8 Dec 2026): a flat printed face that closes the open pocket behind each corner
wheel, between the outer wheel plate and the intake's slanted plate, so a ball the corner wheel pushes back meets a
flat face and not the drive wheel, a screw end or a frame edge. The corner wheel does the gathering; this only stops
the geometry behind it working against it. The slanted plates stay as they are.

    pip install cadquery
    python3 cad/intake-corner-cover/parts.py    # writes cover_right.* and cover_left.* next to this file

One piece per corner, mirrored. The face stands across the front of the wheel well, in the gap between the drive
wheel and the corner wheel. At its outboard end a strap passes UNDER the outer wheel plate's bottom edge and turns
up into a tab on the plate's OUTSIDE face, so the part hooks over the plate and two M4 screws go through the tab
and the plate from outside. The plate's front is bent in toward the centre line, so a tab on its outside is still
inside the robot's widest point.

Where the numbers come from. Robot frame, inches: +X forward, +Y left, +Z up, origin on the floor under the middle of
the drive axles. FROM_CAD values are read off cad/advantagescope/Robot_BIOBUZZ/model.glb (Onshape, read 31 Oct 2026).
FROM_PHOTOS values are read off the mentor's photos and videos of 20245 (8 Dec 2026): the outer plate is not the
CAD's flat one, and the corner wheel is not in the CAD at all. They are estimates, good to a few millimetres.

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
FRAME_FRONT = 7.57            # front of the drive wheels and the side rails
RAIL_IN = 4.87                # side rail's inner face: the pocket's inboard edge, where the slanted plate starts
PLATE_IN_FACE = 7.62          # outer wheel plate's inboard face, where it is flat
PLATE_T = 0.10                # its thickness
PLATE_BOTTOM = 0.96           # its bottom edge off the floor
CHANNEL_FRONT = 7.87          # short channel across the right wheel well, u 5.36..7.25, from Z 1.73 up
CHANNEL_U = (5.36, 7.25)
CHANNEL_Z0 = 1.73

# ---- FROM_PHOTOS (inches) ----
BEND_START = 4.6              # the plate's bend starts about here, beside the drive wheel, not at its front
PLATE_TIP = 8.25              # the plate runs forward to here, the corner wheel's back
TIP_INSET = 0.35              # at its tip the plate is this far in from where a flat plate would be (about 5 degrees)
WHEEL_BACK = 8.25             # corner wheel's back face: only about 0.7 in ahead of the drive wheel

# ---- the part ----
FACE_T = 4 * MM               # the flat face
FACE_BACK = CHANNEL_FRONT + 0.03   # the face's back lies on the channel's front
SLOPE = TIP_INSET / (PLATE_TIP - BEND_START)
PLATE_GAP = 0.03              # air between the print and the plate
TAB_T = 3 * MM                # the tab on the plate's outside face
TAB_BACK = 7.00               # the tab and the strap under the plate run back to here
TAB_TOP = 2.20
STRAP_Z = (0.66, PLATE_BOTTOM - 0.05)     # the strap under the plate's bottom edge
TAB_SLOT_F = (7.18, 7.80)     # tab slots, front to back
TAB_SLOT_Z = (1.25, 1.88)     # 16 mm apart; drill the tab where a slot misses the plate's holes
Z0, Z1 = 0.66, 2.45           # bottom and top edges off the floor; a POLLEN's middle is at 1.40
M4 = 4.5 * MM
FACE_SLOT_U = (CHANNEL_U[0] + 0.25, CHANNEL_U[1] - 0.25)   # face slot, side to side, into the channel's front
FACE_SLOT_Z, FACE_SLOT_H = CHANNEL_Z0 + 0.30, 9 * MM       # tall, for an M4 with a washer
TIE_HOLE, TIE_GAP = 3.5 * MM, 8 * MM      # zip-tie holes, in pairs one above the other
TIE_U = (RAIL_IN + 0.20,)                 # a column of pairs at the inboard end
TIE_Z = (1.00, 1.50)
EDGE_R = 1.5 * MM             # rounding on the edges a ball can meet

# Cut-outs for whatever on the robot is in the way (the corner wheel's servo, a screw end): (u0, u1, z0, z1) boxes
# through the face. Empty until the first fit says where.
NOTCH = []


def plate_in(f):
    """The outer plate's inboard face at a distance f forward: flat, then bent in from BEND_START."""
    return PLATE_IN_FACE - max(0.0, f - BEND_START) * SLOPE


def slab(pts, z0, z1):
    return cq.Workplane("XY").workplane(offset=z0).polyline(pts).close().extrude(z1 - z0)


def cover():
    u0, f0, f1 = RAIL_IN, FACE_BACK, FACE_BACK + FACE_T
    inner = lambda f: plate_in(f) - PLATE_GAP                    # just inside the plate
    outer = lambda f: plate_in(f) + PLATE_T + PLATE_GAP          # just outside it
    w = TAB_T / math.cos(math.atan(SLOPE))
    # the face, up to the plate's inside
    body = slab([(u0, f0), (inner(f0), f0), (inner(f1), f1), (u0, f1)], Z0, Z1)
    body = body.faces(">Y").edges("|Z or |X").fillet(EDGE_R)
    # the strap under the plate, from the face's foot out to the tab
    body = body.union(slab([(inner(TAB_BACK) - 0.12, TAB_BACK), (outer(TAB_BACK) + w, TAB_BACK),
                            (outer(f1) + w, f1), (inner(f1) - 0.12, f1)], *STRAP_Z))
    body = body.union(slab([(inner(f0) - 0.12, f0), (outer(f0) + w, f0), (outer(f1) + w, f1), (inner(f1) - 0.12, f1)],
                           Z0, STRAP_Z[1]))
    # the tab on the plate's outside
    body = body.union(slab([(outer(TAB_BACK), TAB_BACK), (outer(TAB_BACK) + w, TAB_BACK),
                            (outer(f1) + w, f1), (outer(f1), f1)], STRAP_Z[0], TAB_TOP))
    through = cq.Workplane("XZ").workplane(offset=-(f1 + 0.1))
    body = body.cut(through.center(sum(FACE_SLOT_U) / 2, FACE_SLOT_Z)
                    .slot2D(FACE_SLOT_U[1] - FACE_SLOT_U[0], FACE_SLOT_H).extrude(FACE_T + 0.2))
    ties = [(u, z + dz) for u in TIE_U for z in TIE_Z for dz in (-TIE_GAP / 2, TIE_GAP / 2)]
    body = body.cut(through.pushPoints(ties).circle(TIE_HOLE / 2).extrude(FACE_T + 0.2))
    for z in TAB_SLOT_Z:
        body = body.cut(cq.Workplane("YZ").workplane(offset=outer(f1) - 0.1).center(sum(TAB_SLOT_F) / 2, z)
                        .slot2D(TAB_SLOT_F[1] - TAB_SLOT_F[0], 5 * MM).extrude(w + 0.6))
    for (a, b, c, d) in NOTCH:
        body = body.cut(cq.Workplane("XY").box(b - a, FACE_T + 0.2, d - c, centered=False)
                        .translate((a, FACE_BACK - 0.1, c)))
    return body


def main():
    solid = cover().val().scale(IN)
    print(f"face {FACE_BACK:.2f}..{FACE_BACK + FACE_T:.2f} in ahead of the axles' middle "
          f"({FACE_BACK + FACE_T - FRAME_FRONT:.2f} in ahead of the frame's front)")
    print(f"plate bend {math.degrees(math.atan(SLOPE)):.1f} degrees; face ends {WHEEL_BACK - FACE_BACK - FACE_T:.2f} in "
          f"behind the corner wheel; widest point {plate_in(TAB_BACK) + PLATE_T + PLATE_GAP + TAB_T:.2f} in from the "
          f"centre line (the flat plate's outside is at {PLATE_IN_FACE + PLATE_T:.2f})")
    for side, mirror in (("right", False), ("left", True)):
        wp = cq.Workplane("XY").add(solid)
        wp = wp.mirror("YZ") if mirror else wp
        for ext in ("step", "stl", "3mf"):
            cq.exporters.export(wp, os.path.join(HERE, f"cover_{side}.{ext}"))
        bb = wp.val().BoundingBox()
        print(f"cover_{side}: {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm, {wp.val().Volume() / 1000:.1f} cm3")


if __name__ == "__main__":
    main()
