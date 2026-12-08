"""Intake corner covers (mentor, 8 Dec 2026): a flat printed plate that closes the open pocket behind each corner
wheel, between the outer wheel plate and the intake's slanted plate, so a ball the corner wheel pushes back meets a
flat face and not the drive wheel, a screw end or a frame edge. The corner wheel does the gathering; this only stops
the geometry behind it working against it. The slanted plates stay as they are.

    pip install cadquery
    python3 cad/intake-corner-cover/parts.py    # writes cover_right.* and cover_left.* next to this file

One L-shaped piece per corner, mirrored: a flat face across the front of the wheel well, and a thin tab that lies on
the outer wheel plate's outboard face. Every hole is a slot, because no hole position on the robot is in the CAD:
the tab's two slots run front to back, the face's one slot runs side to side and is tall, and the part may sit up to
4 mm higher or lower to meet a row of the 8 mm hole pattern.

Robot frame, inches: +X forward, +Y left, +Z up, origin on the floor under the middle of the drive axles. FROM_CAD
values are read off cad/advantagescope/Robot_BIOBUZZ/model.glb (Onshape, read 31 Oct 2026). The corner wheel, its
servo and the screws in the pocket are not in that model: the face is put just ahead of the frame's foremost part in
the pocket, and NOTCH cuts it back where something on the robot is in the way.

Built in the right corner's frame as seen from above: u = outboard from the centre line, f = forward, z = up,
inches, then scaled to millimetres. The left part is the mirror image.
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))
IN = 25.4
MM = 1 / IN

# ---- FROM_CAD (inches) ----
FRAME_FRONT = 7.57            # front of the drive wheels, the side rails and the outer plates
RAIL_IN = 4.87                # side rail's inner face: the pocket's inboard edge, where the slanted plate starts
PLATE_OUT_FACE = 7.72         # outer wheel plate's outboard face
CHANNEL_FRONT = 7.87          # short channel across the right pocket, u 5.36..7.25, from Z 1.73 up
CHANNEL_U = (5.36, 7.25)
CHANNEL_Z0 = 1.73

# ---- the part ----
FACE_T = 4 * MM               # the flat face
TAB_T = 3 * MM                # the tab on the outer plate: all the wider the robot gets, each side
FACE_BACK = CHANNEL_FRONT + 0.03   # the face's back lies on the channel's front
Z0, Z1 = 0.40, 2.45           # bottom and top edges off the floor; a POLLEN's middle is at 1.40
TAB_BACK = 6.60               # the tab reaches this far back along the outer plate
M4 = 4.5 * MM
TAB_SLOT_F = (6.80, 7.40)     # tab slots, front to back
TAB_SLOT_Z = (1.02, 1.65)     # 16 mm apart: two rows of the plate's pattern
FACE_SLOT_U = (CHANNEL_U[0] + 0.25, CHANNEL_U[1] - 0.25)   # face slot, side to side, into the channel's front
FACE_SLOT_Z, FACE_SLOT_H = CHANNEL_Z0 + 0.30, 9 * MM       # tall, for an M4 with a washer
EDGE_R = 1.5 * MM             # rounding on the edges a ball can meet

# Cut-outs for whatever on the robot is in the way (the corner wheel's servo, a screw end): (u0, u1, z0, z1) boxes
# through the face. Empty until the first fit says where.
NOTCH = []


def cover():
    u0, u1 = RAIL_IN, PLATE_OUT_FACE + 0.02 + TAB_T
    face = cq.Workplane("XY").box(u1 - u0, FACE_T, Z1 - Z0, centered=False).translate((u0, FACE_BACK, Z0))
    tab = (cq.Workplane("XY").box(TAB_T, FACE_BACK + FACE_T - TAB_BACK, Z1 - Z0, centered=False)
           .translate((u1 - TAB_T, TAB_BACK, Z0)))
    body = face.union(tab)
    # round the two front corners and the top and bottom of the front face
    body = body.edges(cq.selectors.BoxSelector((u0 - 1, FACE_BACK + FACE_T - 0.01, Z0 - 1),
                                               (u1 + 1, FACE_BACK + FACE_T + 0.01, Z1 + 1))).fillet(EDGE_R)
    for z in TAB_SLOT_Z:
        body = body.cut(cq.Workplane("YZ").workplane(offset=u1 - TAB_T - 0.1)
                        .center(sum(TAB_SLOT_F) / 2, z).slot2D(TAB_SLOT_F[1] - TAB_SLOT_F[0] + M4, M4)
                        .extrude(TAB_T + 0.2))
    body = body.cut(cq.Workplane("XZ").workplane(offset=-(FACE_BACK + FACE_T + 0.1))
                    .center(sum(FACE_SLOT_U) / 2, FACE_SLOT_Z)
                    .slot2D(FACE_SLOT_U[1] - FACE_SLOT_U[0], FACE_SLOT_H).extrude(FACE_T + 0.2))
    for (a, b, c, d) in NOTCH:
        body = body.cut(cq.Workplane("XY").box(b - a, FACE_T + 0.2, d - c, centered=False)
                        .translate((a, FACE_BACK - 0.1, c)))
    return body


def main():
    solid = cover().val().scale(IN)
    print(f"face {FACE_BACK:.2f}..{FACE_BACK + FACE_T:.2f} in ahead of the axles' middle "
          f"({FACE_BACK + FACE_T - FRAME_FRONT:.2f} in ahead of the frame's front)")
    print(f"widest point {PLATE_OUT_FACE + 0.02 + TAB_T:.2f} in from the centre line; the outer plate's face is at "
          f"{PLATE_OUT_FACE:.2f}")
    for side, mirror in (("right", False), ("left", True)):
        wp = cq.Workplane("XY").add(solid)
        wp = wp.mirror("YZ") if mirror else wp
        for ext in ("step", "stl", "3mf"):
            cq.exporters.export(wp, os.path.join(HERE, f"cover_{side}.{ext}"))
        bb = wp.val().BoundingBox()
        print(f"cover_{side}: {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm, {wp.val().Volume() / 1000:.1f} cm3")


if __name__ == "__main__":
    main()
