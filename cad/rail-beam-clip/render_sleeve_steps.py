"""Draws rail_sleeve_steps.png: fitting the sleeve to a goRAIL and the sensor into the sleeve, step by step.

    pip install cadquery trimesh manifold3d matplotlib
    python3 cad/rail-beam-clip/rail_sleeve.py && python3 cad/rail-beam-clip/render_sleeve_steps.py
"""
import os
import sys

import cadquery as cq
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "beam-mount"))
from render import raster, show   # noqa: E402
sys.path.insert(0, HERE)
import rail_sleeve as rs          # noqa: E402
from render_sleeve import mesh, gorail, GREY, BLUE, BLACK, RED   # noqa: E402

ORANGE, GREEN, DARK = (0.95, 0.55, 0.1), (0.15, 0.65, 0.3), (0.3, 0.3, 0.32)
WIRE = [(0.85, 0.1, 0.1), (0.1, 0.1, 0.1), (0.95, 0.95, 0.95)]


def arrow(p0, p1, r=0.9):
    """A shaft and a cone from p0 to p1."""
    v = cq.Vector(*p1) - cq.Vector(*p0)
    n = v.normalized()
    shaft_end = cq.Vector(*p1) - n * 5
    shaft = cq.Solid.makeCylinder(r, (shaft_end - cq.Vector(*p0)).Length, cq.Vector(*p0), n)
    head = cq.Solid.makeCone(2.6 * r, 0, 5, shaft_end, n)
    return cq.Workplane("XY").add(shaft.fuse(head))


def tnut(x):
    """A slide-in T-nut in the back face's slot (the back face is Y 24; slot centre Z 12)."""
    return cq.Workplane("XY").box(10, 1.8, 6, centered=True).translate((x, 24 - 2 - 0.9, 12))


def screw(x):
    head = cq.Workplane("XZ", origin=(0, 24 + rs.RAIL_FIT + rs.WALL + 1.6, 0)).center(x, 12).circle(2.85).extrude(1.6)
    shank = cq.Workplane("XZ", origin=(0, 24 + rs.RAIL_FIT + rs.WALL, 0)).center(x, 12).circle(1.5).extrude(6)
    return head.union(shank)


def sensor(dx=0.0):
    """The sensor at its home in the pocket, moved dx along +X (out of the rail's end) while sliding in, with its
    LED dome toward the lane and three wires trailing out of the wire end."""
    L = rs.layout()
    x0 = L["x_led_end"] + rs.FIT + dx
    body = cq.Workplane("XY").box(rs.BODY_L, rs.BODY_T, rs.BODY_W, centered=False).translate(
        (x0, L["face_y"], L["z0"] + rs.FIT))
    led = cq.Workplane("XZ", origin=(0, L["face_y"], 0)).center(L["led"][0] + dx, L["led"][1]).circle(2.5).extrude(
        rs.LED_PROUD)
    wires = []
    zc = (L["z0"] + L["z1"]) / 2
    for i, c in enumerate(WIRE):
        w = cq.Workplane("YZ", origin=(x0 + rs.BODY_L, 0, 0)).center(L["face_y"] + 3 + 1.6 * i, zc).circle(0.6).extrude(30)
        wires.append((w, c))
    return [(body, BLACK), (led, RED)] + wires


def sleeve(dx=0.0):
    return rs.rail_sleeve("right").translate((dx, 0, 0))


def panel(fig, i, parts, elev, azim, title):
    show(fig.add_subplot(2, 3, i), raster([(mesh(p), c) for p, c in parts], elev, azim, size=560), title)


def main():
    L = rs.layout()
    rail = (gorail(), GREY)
    fig = plt.figure(figsize=(18, 12.5))
    back = (25, 50)            # looking at the rail's back face and its end
    under = (-28, -150)        # from the lane, below: the pocket's mouth at the rail's end

    panel(fig, 1, [rail, (tnut(-17 + 25), ORANGE), (arrow((14, 21, 12), (-9, 21, 12)), GREEN)], *back,
          "1. Slide an M3 T-nut into the BACK face's slot\nfrom the rail's end, about 17 mm in")
    panel(fig, 2, [rail, (tnut(-17), ORANGE), (sleeve(28), BLUE), (arrow((38, 12, 32), (14, 12, 32)), GREEN)], *back,
          "2. Slide the sleeve onto the rail's end: its tongues\nride in the top and bottom slots, lane face left bare")
    panel(fig, 3, [rail, (tnut(-17), ORANGE), (sleeve(), BLUE), (screw(rs.SCREW_X), DARK),
                   (arrow((rs.SCREW_X, 46, 12), (rs.SCREW_X, 33, 12)), GREEN)], *back,
          "3. Flush with the rail's end, M3 x 6 button head\nthrough the back wall into the T-nut. Snug, not crushed")
    panel(fig, 4, [rail, (sleeve(), BLUE)] + sensor(26) + [(arrow((40, L["face_y"] + 4.5, L["z0"] - 6),
                                                                (8, L["face_y"] + 4.5, L["z0"] - 6)), GREEN)], *under,
          "4. Sensor: LED end first, LED face toward the lane,\nwires trailing. Into the pocket under the rail, at its end")
    panel(fig, 5, [rail, (sleeve(), BLUE)] + sensor(9) + [(arrow((22, L["face_y"] + 4.5, L["z0"] - 6),
                                                               (2, L["face_y"] + 4.5, L["z0"] - 6)), GREEN)], *under,
          "5. Push it straight in. The LED's dome runs in its groove;\nthe ribs top and bottom get stiff near the end: keep pushing")
    panel(fig, 6, [rail, (sleeve(), BLUE)] + sensor(0), 8, -100,
          "6. Home: it stops against the far wall and the LED\nsits centred in the window. Zip-tie the wires to the rail")
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "rail_sleeve_steps.png"), dpi=80)


if __name__ == "__main__":
    main()
