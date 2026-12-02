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
TOP_SCREWS_DZ = 72.0     # optional upper pair, 72 mm above (the channel's 8 mm grid): heat-set inserts
M4_CLEAR, HEAD_D, HEAD_DEPTH = 4.4, 7.6, 4.2
INSERT_D, INSERT_DEPTH = 5.6, 7.0   # M4 heat-set insert (short), from the back face
CHAMFER = 2.0            # off the face's bottom edge, so an off-centre ball meets a ramp, not a corner


def profile(phi_deg, pollen_off_mm):
    """The side section in the X-Z plane: back face, bottom, the deflector face, a flat top."""
    ph = math.radians(phi_deg)
    L = face_length(phi_deg, pollen_off_mm)
    x_top, z_top = X_B + L * math.sin(ph), Z_B + L * math.cos(ph)
    # the face line extended down to the bottom plane
    x_bot = X_B - (Z_B - Z_BOTTOM) * math.tan(ph)
    return [(BACK_X, Z_BOTTOM), (x_bot - CHAMFER, Z_BOTTOM), (x_bot, Z_BOTTOM + CHAMFER),
            (x_top, z_top), (BACK_X, z_top)], (x_top, z_top)


def hood(phi_deg, pollen_off_mm, top_screws=True):
    pts, _ = profile(phi_deg, pollen_off_mm)
    # sketch on the XZ plane, extruded along Y
    body = (cq.Workplane("XZ").polyline(pts).close().extrude(-HALF_WIDTH * 2).translate((0, Y_MID - HALF_WIDTH, 0)))
    ph = math.radians(phi_deg)
    for y, z in SCREWS:
        # clearance through, counterbore from the face side for the head
        hole = cq.Workplane("YZ").center(y, z).circle(M4_CLEAR / 2).extrude(80).translate((BACK_X - 1, 0, 0))
        cb = cq.Workplane("YZ").center(y, z).circle(HEAD_D / 2).extrude(40).translate((BACK_X + 3.4, 0, 0))   # head pocket from the face side; 3.4 mm of wall under the head
        body = body.cut(hole).cut(cb)
        if top_screws:
            ins = (cq.Workplane("YZ").center(y, z + TOP_SCREWS_DZ).circle(INSERT_D / 2).extrude(INSERT_DEPTH)
                   .translate((BACK_X, 0, 0)))
            body = body.cut(ins)
    return body


if __name__ == "__main__":
    from shot_model import CANDIDATES
    for name, (phi, off) in CANDIDATES.items():
        tag = name.split()[0]
        h = hood(phi, off)
        s = h.val()
        _, (xt, zt) = profile(phi, off)
        print(f"hood {tag}: phi {phi}, face {face_length(phi, off)} mm, POLLEN to +{off:g} mm, top Z {zt:.1f} mm ({zt / 25.4:.2f} in), lip X {xt:.1f}, "
              f"valid {s.isValid()}, volume {s.Volume() / 1000:.0f} cm3")
        cq.exporters.export(h, os.path.join(HERE, f"hood_{tag}.step"))
        # print on its side: the -Y side face down
        flat = h.rotate((0, 0, 0), (1, 0, 0), -90)
        bb = flat.val().BoundingBox()
        flat = flat.translate((-bb.xmin, -bb.ymin, -bb.zmin))
        cq.exporters.export(flat, os.path.join(HERE, f"hood_{tag}.stl"), tolerance=0.05, angularTolerance=0.1)
