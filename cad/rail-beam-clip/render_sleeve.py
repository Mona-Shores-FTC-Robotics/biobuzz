"""Draws rail_sleeve.png: the sleeve and sensor on the end of a goRAIL, a cut across it beside the old rail clip, and
a pair across the lane with a NECTAR.

    pip install cadquery trimesh manifold3d matplotlib
    python3 cad/rail-beam-clip/rail_sleeve.py && python3 cad/rail-beam-clip/render_sleeve.py
"""
import os
import sys

import cadquery as cq
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import numpy as np
import trimesh

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "beam-mount"))
from render import raster, show   # noqa: E402  the z-buffer renderer cad/beam-mount draws with
sys.path.insert(0, HERE)
import rail_sleeve as rs          # noqa: E402

LENGTH = 70.0                     # the stretch of rail drawn
GAP = 110.0                       # lane face to lane face: illustration only, not measured
NECTAR_R = 46.0
GREY, BLUE, BLACK, RED, PURPLE = (0.72, 0.74, 0.78), (0.25, 0.45, 0.85), (0.15, 0.15, 0.15), (0.9, 0.15, 0.15), \
    (0.55, 0.32, 0.85)


def mesh(wp):
    path = os.path.join(HERE, "_tmp.stl")
    cq.exporters.export(wp, path, tolerance=0.02, angularTolerance=0.2)
    m = trimesh.load(path)
    os.remove(path)
    return m


def gorail():
    """goRAIL in the sleeve's frame: Y 0..24 (lane face at Y 0), Z 0..24, from X 0 back along -X."""
    r = cq.Workplane("YZ").rect(24, 24).extrude(LENGTH)
    for ang in (0, 90, 180, 270):
        slot = (cq.Workplane("YZ").center(0, 11).rect(8, 2.2).extrude(LENGTH)
                .union(cq.Workplane("YZ").center(0, 9).rect(11, 2).extrude(LENGTH)))
        r = r.cut(slot.rotate((0, 0, 0), (1, 0, 0), ang))
    r = r.cut(cq.Workplane("YZ").circle(7).extrude(LENGTH))
    return r.translate((-LENGTH, 12, 12))


def sensor():
    L = rs.layout()
    body = cq.Workplane("XY").box(rs.BODY_L, rs.BODY_T, rs.BODY_W, centered=False).translate(
        (L["x_led_end"] + rs.FIT, L["face_y"], L["z0"] + rs.FIT))
    led = (cq.Workplane("XZ", origin=(0, L["face_y"], 0)).center(*L["led"]).circle(2.5).extrude(rs.LED_PROUD))
    return body, led


def side(hand):
    body, led = sensor()
    parts = [(gorail(), GREY), (rs.rail_sleeve("right"), BLUE), (body, BLACK), (led, RED)]
    if hand == "left":   # the rail across the lane: turned half a turn about Z, its lane face at Y -GAP
        parts = [(p.rotate((0, 0, 0), (0, 0, 1), 180).translate((0, -GAP, 0)), c) for p, c in parts]
    return [(mesh(p), c) for p, c in parts]


def section(ax):
    """Cut across at the LED: the sleeve stays behind the lane face; the old clip reached 14.3 mm past it."""
    L = rs.layout()
    x = L["led"][0]
    cut = rs.rail_sleeve("right").val().intersect(cq.Solid.makeBox(0.01, 80, 80, cq.Vector(x - 0.005, -20, -40)))
    for e in cut.Edges():
        pts = [e.positionAt(t / 12).toTuple() for t in range(13)]
        ax.plot([p[1] for p in pts], [p[2] for p in pts], color=BLUE, lw=1.6)
    ax.add_patch(plt.Rectangle((0, 0), 24, 24, fc=GREY, ec="0.4", lw=0.8))
    ax.add_patch(plt.Rectangle((L["face_y"], L["z0"] + rs.FIT), rs.BODY_T, rs.BODY_W, fc=BLACK))
    ax.add_patch(plt.Rectangle((L["face_y"] - rs.LED_PROUD, L["led"][1] - 2.5), rs.LED_PROUD, 5, fc=RED))
    # the old rail clip, for comparison: 14.3 mm off the lane face, down to 14 mm under the rail
    ax.add_patch(plt.Rectangle((-14.3, -14.0), 14.3, 26.0, fill=False, ec=RED, lw=1.2, ls="--",
                               label="the old rail clip: 14.3 mm into the lane"))
    # a NECTAR riding the rail's lane face, its equator at the rail's mid-height (illustrative)
    ax.add_patch(plt.Circle((-NECTAR_R, 12), NECTAR_R, fill=False, ec=PURPLE, lw=1.4, label="a NECTAR against the rail"))
    ax.axvline(0, color="0.4", lw=0.8, ls=":")
    ax.text(0.4, -30, "lane face", fontsize=8, color="0.3", rotation=90)
    ax.plot([-60, -2], [L["led"][1]] * 2, color=RED, lw=1.0)
    ax.text(-58, L["led"][1] + 1.2, "beam", fontsize=8, color=RED)
    ax.set_xlim(-60, 32); ax.set_ylim(-34, 34); ax.set_aspect("equal"); ax.legend(fontsize=8, loc="lower left")
    ax.set_xlabel("mm from the rail's lane face (lane to the left)"); ax.set_ylabel("mm above the rail's bottom face")
    ax.set_title("Cut across at the LED: nothing past the lane face", fontsize=10)


def main():
    L = rs.layout()
    lx, lz = L["led"]
    beam = cq.Workplane("XZ", origin=(0, 0, 0)).center(lx, lz).circle(0.6).extrude(GAP)
    ball = cq.Workplane("XY").sphere(NECTAR_R).translate((lx - 30, -GAP / 2, lz))
    fig = plt.figure(figsize=(17, 6.4))
    show(fig.add_subplot(1, 3, 1), raster(side("right"), 18, -125),
         "On the rail's end, seen from the lane:\nthe lane face stays bare")
    section(fig.add_subplot(1, 3, 2))
    scene = side("right") + side("left") + [(mesh(beam), RED), (mesh(ball), PURPLE)]
    show(fig.add_subplot(1, 3, 3), raster(scene, 55, -150),
         f"A pair across the lane, a NECTAR passing\n(gap {GAP:.0f} mm, illustrative)")
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "rail_sleeve.png"), dpi=90)


if __name__ == "__main__":
    main()
