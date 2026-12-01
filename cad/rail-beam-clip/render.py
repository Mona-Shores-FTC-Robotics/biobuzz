"""Draws rail_clip.png: the clip alone, the clip and sensor at the end of a goRAIL, and a pair across the lane.

    pip install cadquery trimesh manifold3d matplotlib
    python3 cad/rail-beam-clip/rail_clip.py && python3 cad/rail-beam-clip/render.py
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
import rail_clip as rc            # noqa: E402

LENGTH = 70.0                     # the stretch of rail drawn, from its end
GAP = 100.0                       # face to face across the lane: illustration only, not measured
GREY, BLUE, BLACK, RED, YELLOW = (0.72, 0.74, 0.78), (0.25, 0.45, 0.85), (0.15, 0.15, 0.15), (0.9, 0.15, 0.15), \
    (0.95, 0.85, 0.2)


def mesh(wp, upright=True):
    """A trimesh of wp. Upright: turned as on the robot, the rail's face vertical toward the viewer (-Y) and the
    clip's +Y (up across the face) up."""
    path = os.path.join(HERE, "_tmp.stl")
    cq.exporters.export(wp, path, tolerance=0.02, angularTolerance=0.2)
    m = trimesh.load(path)
    os.remove(path)
    if upright:
        m.apply_transform(trimesh.transformations.rotation_matrix(np.pi / 2, [1, 0, 0]))
    return m


def gorail():
    """goRAIL, simplified from goBILDA's STEP: 24 mm square, one T-slot per face, the 14 mm bore. Its face at Z 0,
    its end at X 0, running along -X."""
    r = cq.Workplane("YZ").rect(24, 24).extrude(LENGTH)
    for ang in (0, 90, 180, 270):
        slot = (cq.Workplane("YZ").center(0, 11).rect(8, 2.2).extrude(LENGTH)
                .union(cq.Workplane("YZ").center(0, 9).rect(11, 2).extrude(LENGTH)))
        r = r.cut(slot.rotate((0, 0, 0), (1, 0, 0), ang))
    r = r.cut(cq.Workplane("YZ").circle(7).extrude(LENGTH))
    return r.translate((-LENGTH, 0, -12))


def sensor():
    L = rc.layout()
    x0, y0 = L["bx0"] + rc.FIT, L["by0"]
    body = cq.Workplane("XY").box(rc.BODY_W, rc.BODY_L, 8.1, centered=False).translate((x0, y0, rc.PLATE_T))
    led = (cq.Workplane("XY").workplane(offset=rc.PLATE_T + 8.1).center(*L["led"]).circle(2.5).extrude(2.3))
    return body, led


def nuts():
    """The two T-nuts in the slot, as plain blocks, for the picture."""
    out = None
    for x in rc.layout()["screws"]:
        n = cq.Workplane("XY").box(7, 10, 2, centered=True).translate((x, 0, -3))
        out = n if out is None else out.union(n)
    return out


def side(hand):
    """One rail with its clip and sensor: [(mesh, colour)]. The left hand is the right mirrored across the lane."""
    body, led = sensor()
    parts = [(gorail(), GREY), (rc.rail_clip("right"), BLUE), (body, BLACK), (led, RED)]
    if hand == "left":
        parts = [(p.mirror("XY").translate((0, 0, GAP)), c) for p, c in parts]
    return [(mesh(p), c) for p, c in parts]


def main():
    L = rc.layout()
    lx, ly = L["led"]
    beam = cq.Workplane("XY").workplane(offset=rc.PLATE_T + 10.4).center(lx, ly).circle(0.6).extrude(
        GAP - 2 * (rc.PLATE_T + 10.4))
    ball = cq.Workplane("XY").sphere(35).translate((lx - 20, ly, GAP / 2))   # a ball, size illustrative only
    fig = plt.figure(figsize=(16, 6))
    show(fig.add_subplot(1, 3, 1), raster([(mesh(rc.rail_clip("right"), upright=False), BLUE)], 35, -60),
         "rail_clip_right (prints plate down)")
    show(fig.add_subplot(1, 3, 2), raster(side("right"), 12, -62),
         "At the end of rail B, seen from the lane: flush with its end,\nhanging past its bottom corner, LED 3 mm below it (DROP)")
    scene = side("right") + side("left") + [(mesh(beam), RED), (mesh(ball), YELLOW)]
    show(fig.add_subplot(1, 3, 3), raster(scene, 60, -100),
         "B and C from above, as in your photo: the beam\nacross the lane under the rails' ends (gap and ball illustrative)")
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "rail_clip.png"), dpi=90)


if __name__ == "__main__":
    main()
