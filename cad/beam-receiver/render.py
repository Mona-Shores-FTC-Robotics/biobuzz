"""Draws receiver_drop_in.png: the part alone, and on a patch of 2.5 mm plate with the receiver in it, cut through.

    pip install cadquery trimesh manifold3d matplotlib
    python3 cad/beam-receiver/receiver_drop_in.py && python3 cad/beam-receiver/render.py
"""
import os
import sys

import cadquery as cq
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import trimesh

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "beam-mount"))
from render import raster, show   # noqa: E402  the z-buffer renderer cad/beam-mount draws with
sys.path.insert(0, HERE)
import receiver_drop_in as rd     # noqa: E402

BLUE, GREY, BLACK, RED = (0.25, 0.45, 0.85), (0.72, 0.74, 0.78), (0.15, 0.15, 0.15), (0.9, 0.15, 0.15)


def mesh(wp):
    path = os.path.join(HERE, "_tmp.stl")
    cq.exporters.export(wp, path, tolerance=0.02, angularTolerance=0.2)
    m = trimesh.load(path)
    os.remove(path)
    return m


def main():
    part = rd.receiver_drop_in()
    plate = cq.Workplane("XY").box(44, 50, 2.5, centered=(True, True, False)).translate((0, 5, -2.5))
    plate = plate.cut(cq.Workplane("XY").workplane(offset=-3).circle(rd.HOLE_D / 2).extrude(4))
    y0 = -rd.LED_FROM_END
    body = cq.Workplane("XY").box(rd.BODY_W, rd.BODY_L, 8.1, centered=False).translate((-rd.BODY_W / 2, y0, rd.BASE_T))
    led = cq.Workplane("XY").workplane(offset=rd.BASE_T - 2.3).circle(rd.DOME_D / 2).extrude(2.3)
    cutter = cq.Workplane("XY").box(100, 100, 100, centered=(False, True, True)).translate((0, 0, 0))
    halves = [(plate.cut(cutter), GREY), (part.cut(cutter), BLUE), (body.cut(cutter), BLACK), (led.cut(cutter), RED)]
    fig = plt.figure(figsize=(12, 5.5))
    show(fig.add_subplot(1, 2, 1), raster([(mesh(part), BLUE)], 35, -60), "receiver_drop_in: snap the receiver in,\nLED face down")
    show(fig.add_subplot(1, 2, 2), raster([(mesh(p), c) for p, c in halves], 15, -20),
         "Cut through: the 2 mm boss in the plate's 14 mm hole,\nthe LED looking down through it; VHB under the base")
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "receiver_drop_in.png"), dpi=90)


if __name__ == "__main__":
    main()
