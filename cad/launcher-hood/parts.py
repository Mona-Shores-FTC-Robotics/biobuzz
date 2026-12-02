"""The flat deflector hood for the turret: candidates A (15°, recommended), B (17.5°) and C (12.5°). One print each.

    pip install cadquery
    python3 cad/launcher-hood/parts.py      # writes hood_<x>.step / .stl next to this file

Built in the hood frame (the frame of shot_model.py and why_pollen_misses.py): millimetres, origin on the turret axis
at floor level, +X the shot direction, +Z up, +Y to the left of the shot. Placement and mounting are V59's in the
31 Oct CAD: the back face flat on the 3-hole lowside channel's web (X -56), the bottom on the turret at Z 342.8, two
M4 x 10 at Y 16.5 and -15.5, Z 350.8, heads inside the hood, threading into the Dual Block behind the web, as V59's do.
"""
import math
import os

import cadquery as cq

from shot_model import X_B, Z_B, face_length

HERE = os.path.dirname(os.path.abspath(__file__))

BACK_X = -56.0           # V59's back face, on the channel web
Z_BOTTOM = 342.8         # V59's bottom, on the turret
Y_MID, HALF_WIDTH = 0.5, 50.0     # V59 spans Y -49.6 .. 50.6
SCREWS = ((16.5, 350.8), (-15.5, 350.8))   # (Y, Z), from V59's two M4 x 10
# The top hooks over the channel: a cap across the channel's top end (Z 438.8 in the CAD) and a lip down behind its
# flanges' open ends (X -67.8), so the top needs no screws and no new holes. The Mini Quad Block V59 used comes off.
CHANNEL_TOP, CHANNEL_BACK, CHANNEL_Y = 438.8, -67.8, (-23.3, 24.6)
CAP_GAP, CAP_TOP, LIP_T, LIP_DEPTH, SIDE_GAP = 0.5, 444.0, 2.5, 10.0, 1.0
M4_CLEAR, HEAD_D, HEAD_DEPTH = 4.4, 7.6, 4.2
CHAMFER = 2.0            # off the face's bottom edge, so an off-centre ball meets a ramp, not a corner


def profile(phi_deg, pollen_off_mm):
    """The side section in the X-Z plane: back face, bottom, the deflector face, a flat top."""
    ph = math.radians(phi_deg)
    L = face_length(phi_deg, pollen_off_mm)
    x_top, z_top = X_B + L * math.sin(ph), Z_B + L * math.cos(ph)
    top = cap_top(phi_deg, pollen_off_mm)
    # the face line extended down to the bottom plane
    x_bot = X_B - (Z_B - Z_BOTTOM) * math.tan(ph)
    return [(BACK_X, Z_BOTTOM), (x_bot - CHAMFER, Z_BOTTOM), (x_bot, Z_BOTTOM + CHAMFER),
            (x_top, z_top), (x_top, top), (BACK_X, top)], (x_top, z_top)


def cap_top(phi_deg, pollen_off_mm):
    """The hood's flat top: CAP_TOP, or the face's lip if that stands higher."""
    ph = math.radians(phi_deg)
    return max(CAP_TOP, Z_B + face_length(phi_deg, pollen_off_mm) * math.cos(ph))


def cap(top=CAP_TOP):
    """Over the channel's top end and down behind its flanges, as wide as the channel plus SIDE_GAP each side."""
    y0, y1 = CHANNEL_Y[0] - SIDE_GAP, CHANNEL_Y[1] + SIDE_GAP
    x_lip = CHANNEL_BACK - CAP_GAP - LIP_T
    lid = cq.Workplane().box(BACK_X + 0.5 - x_lip, y1 - y0, top - CHANNEL_TOP - CAP_GAP, centered=False) \
        .translate((x_lip, y0, CHANNEL_TOP + CAP_GAP))
    lip = cq.Workplane().box(LIP_T, y1 - y0, LIP_DEPTH + top - CHANNEL_TOP, centered=False) \
        .translate((x_lip, y0, CHANNEL_TOP - LIP_DEPTH))
    return lid.union(lip)


def hood(phi_deg, pollen_off_mm):
    pts, _ = profile(phi_deg, pollen_off_mm)
    pts = [q for i, q in enumerate(pts) if i == 0 or math.dist(q, pts[i - 1]) > 1e-3]   # the face may end at the top
    # sketch on the XZ plane, extruded along Y
    body = (cq.Workplane("XZ").polyline(pts).close().extrude(-HALF_WIDTH * 2).translate((0, Y_MID - HALF_WIDTH, 0)))
    ph = math.radians(phi_deg)
    for y, z in SCREWS:
        # clearance through, counterbore from the face side for the head
        hole = cq.Workplane("YZ").center(y, z).circle(M4_CLEAR / 2).extrude(80).translate((BACK_X - 1, 0, 0))
        cb = cq.Workplane("YZ").center(y, z).circle(HEAD_D / 2).extrude(40).translate((BACK_X + 3.4, 0, 0))   # head pocket from the face side; 3.4 mm of wall under the head
        body = body.cut(hole).cut(cb)
    return body.union(cap(cap_top(phi_deg, pollen_off_mm)))


if __name__ == "__main__":
    from shot_model import CANDIDATES
    for name, (phi, off) in CANDIDATES.items():
        tag = name.split()[0]
        h = hood(phi, off)
        s = h.val()
        _, (xt, zt) = profile(phi, off)
        ct = cap_top(phi, off)
        print(f"hood {tag}: phi {phi}, face {face_length(phi, off)} mm, POLLEN to +{off:g} mm, lip X {xt:.1f} Z {zt:.1f}, top Z {ct:.1f} mm ({ct / 25.4:.2f} in), "
              f"valid {s.isValid()}, volume {s.Volume() / 1000:.0f} cm3")
        cq.exporters.export(h, os.path.join(HERE, f"hood_{tag}.step"))
        # print on its side: the -Y side face down
        flat = h.rotate((0, 0, 0), (1, 0, 0), -90)
        bb = flat.val().BoundingBox()
        flat = flat.translate((-bb.xmin, -bb.ymin, -bb.zmin))
        cq.exporters.export(flat, os.path.join(HERE, f"hood_{tag}.stl"), tolerance=0.05, angularTolerance=0.1)
