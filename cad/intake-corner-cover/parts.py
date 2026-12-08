"""Intake corner covers (mentor, 8 Dec 2026): a flat printed plate that closes the open pocket behind each corner
wheel, between the outer wheel plate and the intake's slanted plate, so a ball the corner wheel pushes back meets a
flat face and not the drive wheel, a screw end or a frame edge. The corner wheel does the gathering; this only stops
the geometry behind it working against it. The slanted plates stay as they are.

    pip install cadquery
    python3 cad/intake-corner-cover/parts.py    # writes cover_right.* and cover_left.* next to this file

One piece per corner, mirrored: a flat face across the front of the wheel well, and at its outboard end a tab that
runs forward along the inside of the outer wheel plate and bolts into it. On the robot that plate runs on forward
to the corner wheel and bends in toward the centre line by 10 to 20 degrees (a goBILDA part no longer sold, not in
the CAD); the tab is drawn at PLATE_ANGLE_DEG, between the two, and 3 mm of PETG takes up the rest when the screws
pull it down. Two M4 screws go in from outside the plate, through its pattern holes and the tab's slots, into nuts
on the inside. The face's long slot takes a third screw into the channel behind it where there is one, and the
zip-tie holes hold the inboard end.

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
PLATE_ANGLE_DEG = 15          # ASSUMED: how far the outer plate bends in ahead of the frame's front (mentor: 10 to 20)
PLATE_GAP = 0.02
SLOPE = math.tan(math.radians(PLATE_ANGLE_DEG))
TAB_T = 3 * MM                # the tab on the plate's inside face
TAB_LEN = 0.75                # how far it runs forward of the face; it must stop short of the corner wheel's back
TAB_SLOT_LEN = 8 * MM         # slots run front to back; the part slides up or down to meet a row of holes
TAB_SLOT_Z = (0.95, 1.58)     # 16 mm apart: two rows of the plate's pattern
Z0, Z1 = 0.40, 2.45           # bottom and top edges off the floor; a POLLEN's middle is at 1.40
M4 = 4.5 * MM
FACE_SLOT_U = (CHANNEL_U[0] + 0.25, CHANNEL_U[1] - 0.25)   # face slot, side to side, into the channel's front
FACE_SLOT_Z, FACE_SLOT_H = CHANNEL_Z0 + 0.30, 9 * MM       # tall, for an M4 with a washer
TIE_HOLE, TIE_GAP = 3.5 * MM, 8 * MM      # zip-tie holes, in pairs one above the other
TIE_U = (RAIL_IN + 0.20,)                 # a column of pairs at the inboard end
TIE_Z = (0.75, 1.35)
EDGE_R = 1.5 * MM             # rounding on the edges a ball can meet

# Cut-outs for whatever on the robot is in the way (the corner wheel's servo, a screw end): (u0, u1, z0, z1) boxes
# through the face. Empty until the first fit says where.
NOTCH = []


def plate_u(f):
    """The outer plate's inside face, less the gap, at a distance f forward: flat to the frame's front, then bent in."""
    return PLATE_IN_FACE - max(0.0, f - FRAME_FRONT) * SLOPE - PLATE_GAP


def cover():
    u0 = RAIL_IN
    f0, f1, f2 = FACE_BACK, FACE_BACK + FACE_T, FACE_BACK + FACE_T + TAB_LEN
    w = TAB_T / math.cos(math.radians(PLATE_ANGLE_DEG))
    plan = [(u0, f0), (plate_u(f0), f0), (plate_u(f2), f2), (plate_u(f2) - w, f2), (plate_u(f1) - w, f1), (u0, f1)]
    body = cq.Workplane("XY").workplane(offset=Z0).polyline(plan).close().extrude(Z1 - Z0)
    body = body.edges("|Z").edges(cq.selectors.BoxSelector((plate_u(f1) - w - 0.05, f1 - 0.05, Z0 - 1),
                                                           (plate_u(f1) - w + 0.05, f1 + 0.05, Z1 + 1))).fillet(4 * MM)
    through = cq.Workplane("XZ").workplane(offset=-(f1 + 0.1))
    body = body.cut(through.center(sum(FACE_SLOT_U) / 2, FACE_SLOT_Z)
                    .slot2D(FACE_SLOT_U[1] - FACE_SLOT_U[0], FACE_SLOT_H).extrude(FACE_T + 0.2))
    ties = [(u, z + dz) for u in TIE_U for z in TIE_Z for dz in (-TIE_GAP / 2, TIE_GAP / 2)]
    body = body.cut(through.pushPoints(ties).circle(TIE_HOLE / 2).extrude(FACE_T + 0.2))
    fm = f1 + 0.12 + (TAB_LEN - 0.12) / 2
    for z in TAB_SLOT_Z:
        body = body.cut(cq.Workplane("YZ").workplane(offset=plate_u(f2) - w - 0.2).center(fm, z)
                        .slot2D(TAB_SLOT_LEN + 5 * MM, 5 * MM).extrude(w + 0.6))
    for (a, b, c, d) in NOTCH:
        body = body.cut(cq.Workplane("XY").box(b - a, FACE_T + 0.2, d - c, centered=False)
                        .translate((a, FACE_BACK - 0.1, c)))
    return body


def main():
    solid = cover().val().scale(IN)
    print(f"face {FACE_BACK:.2f}..{FACE_BACK + FACE_T:.2f} in ahead of the axles' middle "
          f"({FACE_BACK + FACE_T - FRAME_FRONT:.2f} in ahead of the frame's front)")
    print(f"face spans {RAIL_IN:.2f}..{plate_u(FACE_BACK):.2f} in from the centre line; tab to "
          f"{FACE_BACK + FACE_T + TAB_LEN:.2f} in forward at {PLATE_ANGLE_DEG} degrees")
    for side, mirror in (("right", False), ("left", True)):
        wp = cq.Workplane("XY").add(solid)
        wp = wp.mirror("YZ") if mirror else wp
        for ext in ("step", "stl", "3mf"):
            cq.exporters.export(wp, os.path.join(HERE, f"cover_{side}.{ext}"))
        bb = wp.val().BoundingBox()
        print(f"cover_{side}: {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm, {wp.val().Volume() / 1000:.1f} cm3")


if __name__ == "__main__":
    main()
