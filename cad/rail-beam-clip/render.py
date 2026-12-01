"""Draws rail_clip.png: the clip alone, the clip with a sensor on a goRAIL, and two clips facing across a lane.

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
import rail_clip as rc            # noqa: E402

LENGTH = 60.0                     # the patch of rail drawn


def mesh(wp):
    path = os.path.join(HERE, "_tmp.stl")
    cq.exporters.export(wp, path, tolerance=0.02, angularTolerance=0.2)
    m = trimesh.load(path); os.remove(path)
    return m


def gorail():
    """goRAIL's section from goBILDA's STEP, simplified: 24 mm square, one T-slot per face, the 14 mm bore."""
    r = cq.Workplane("YZ").rect(24, 24).extrude(LENGTH).translate((-LENGTH / 2, 0, -12))
    for ang in (0, 90, 180, 270):
        slot = (cq.Workplane("YZ").center(0, 11).rect(8, 2.2).extrude(LENGTH)
                .union(cq.Workplane("YZ").center(0, 9).rect(11, 2).extrude(LENGTH)))
        r = r.cut(slot.rotate((0, 0, 0), (1, 0, 0), ang).translate((-LENGTH / 2, 0, -12)))
    return r.cut(cq.Workplane("YZ").circle(7).extrude(LENGTH).translate((-LENGTH / 2, 0, -12)))


def sensor():
    y0 = -rc.LED_TO_SCREW - rc.LED_FROM_END
    body = cq.Workplane("XY").box(rc.BODY_W, rc.BODY_L, 8.1, centered=False).translate(
        (-rc.BODY_W / 2, y0, rc.PLATE_T))
    led = cq.Workplane("XY").workplane(offset=rc.PLATE_T + 8.1).center(0, -rc.LED_TO_SCREW).circle(2.5).extrude(2.3)
    return body, led


def main():
    clip = mesh(rc.rail_clip())
    body, led = sensor()
    grey, blue, black, red = (0.72, 0.74, 0.78), (0.25, 0.45, 0.85), (0.15, 0.15, 0.15), (0.85, 0.2, 0.2)
    scene = [(mesh(gorail()), grey), (clip, blue), (mesh(body), black), (mesh(led), red)]
    fig = plt.figure(figsize=(15, 5.4))
    show(fig.add_subplot(1, 3, 1), raster([(clip, blue)], 35, -60), "The clip (prints plate down)")
    show(fig.add_subplot(1, 3, 2), raster(scene, 30, -55),
         "On a goRAIL face: two M4 x 6 into the T-slot,\nthe sensor's M2 x 12 over the slot")
    ax = fig.add_subplot(1, 3, 3)
    gap = 100.0                    # illustration only: measure the real face-to-face gap
    for zc, sgn in ((0.0, 1), (gap + 24.0, -1)):
        ax.add_patch(plt.Rectangle((-12, zc - 12), 24, 24, color=grey))
        face = zc + 12 * sgn
        ax.add_patch(plt.Rectangle((-17.2, face if sgn > 0 else face - 3), 24.4, 3, color=blue))
        ax.add_patch(plt.Rectangle((-15, face + 3 * sgn if sgn > 0 else face - 3 - 8.1), 20, 8.1, color=black))
    led_y = -rc.LED_TO_SCREW
    ax.plot([led_y, led_y], [12 + 11.1, gap + 12 - 11.1], color=red, lw=2, ls="--")
    ax.add_patch(plt.Circle((led_y + 4, (gap + 24) / 2), 30, fill=False, color="goldenrod", lw=2))
    ax.text(led_y + 1.5, (gap + 24) / 2 + 36, "the beam: LED 10 mm off the rail's\ncentre, toward the clip's lip end",
            fontsize=8, color=red)
    ax.set_aspect("equal"); ax.set_xlim(-60, 60); ax.set_ylim(-20, gap + 44); ax.set_axis_off()
    ax.set_title("End-on: two clips, lip ends the same way, LEDs in line\n(gap and ball drawn to illustrate only)",
                 fontsize=10)
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "rail_clip.png"), dpi=90)


if __name__ == "__main__":
    main()
