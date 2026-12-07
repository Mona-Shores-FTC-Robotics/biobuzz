"""Draws rail_saddle_snap_lock.png: how the snap-on clip's optional lock screw holds.

    python3 cad/rail-beam-clip/rail_saddle.py && python3 cad/rail-beam-clip/render_lock.py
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
import rail_saddle as rs          # noqa: E402
import render_saddle as r         # noqa: E402

GOLD = (0.85, 0.65, 0.1)


def main():
    rs.FOOT = False
    L = rs.layout()
    clip = rs.rail_saddle()
    zl = (rs.HEIGHT - rs.DROP) / 2
    y_in = L["back"]
    fig = plt.figure(figsize=(13, 7))

    # 2: a cut from above through the screw
    ax = fig.add_subplot(1, 2, 1)
    cut = clip.val().intersect(cq.Solid.makeBox(120, 80, 0.01, cq.Vector(-60, -20, zl - 0.005)))
    for e in cut.Edges():
        pts = [e.positionAt(t / 10).toTuple() for t in range(11)]
        ax.plot([p[0] for p in pts], [p[1] for p in pts], color=r.BLUE, lw=1.6)
    ax.add_patch(plt.Rectangle((-12, 0), 24, 24, fc=r.GREY, ec="0.4"))
    for (sx, sy, w, h) in ((-4, -0.1, 8, 2.1), (-4, 21.9, 8, 2.2), (-12.1, 8, 2.1, 8), (9.9, 8, 2.2, 8)):   # the four slots
        ax.add_patch(plt.Rectangle((sx, sy), w, h, fc="white", ec="0.4", lw=0.6))
    ax.add_patch(plt.Rectangle((-5.5, 20), 11, 2, fc="white", ec="0.4", lw=0.6))                            # back slot's cavity
    ax.add_patch(plt.Circle((0, 12), 7, fc="white", ec="0.4", lw=0.6))
    tip = 20.0                                                                                              # slot floor
    ax.add_patch(plt.Rectangle((-1.5, tip), 3, 16, fc="0.25", ec="k", lw=0.6))                              # the screw
    ax.add_patch(plt.Rectangle((-2.85, tip + 16), 5.7, 1.7, fc="0.25", ec="k", lw=0.6))                     # its head
    def note(text, xy, xytext):
        ax.annotate(text, xy, xytext, fontsize=9, arrowprops=dict(arrowstyle="->", lw=0.9), va="center")
    note("the clip's solid back: the screw cuts\nits own thread in it. No nut", (3, 30), (20, 46))
    note("M3 x 16 screw, from outside", (-1.5, 33), (-56, 46))
    note("its tip pushes on the bottom\nof the rail's back slot", (0, 20.3), (-56, 16))
    note("...which pulls the clip's two tongues\nhard against the rail's slots", (12.0, 13), (20, 4))
    note("", (-12.0, 13), (-20, 8))
    ax.text(0, 12, "goRAIL", ha="center", va="center", fontsize=9, color="0.3")
    ax.text(0, -5, "lane side", ha="center", fontsize=9, color="0.4")
    ax.text(0, 53, "outboard side", ha="center", fontsize=9, color="0.4")
    ax.set_xlim(-58, 58); ax.set_ylim(-9, 56); ax.set_aspect("equal"); ax.axis("off")
    ax.set_title("Cut through the clip and rail at the lock screw, seen from above", fontsize=10)

    # 3: on the rail, the screw going in
    screw = (cq.Workplane("XZ", origin=(0, 56, 0)).center(0, zl).circle(1.5).extrude(16)
             .union(cq.Workplane("XZ", origin=(0, 57.7, 0)).center(0, zl).circle(2.85).extrude(1.7)))
    on = [(r.mesh(p), c) for p, c in [(r.gorail(), r.GREY), (clip, r.BLUE), (screw, r.DARK),
                                     (r.arrow((0, 76, zl), (0, 62, zl)), r.GREEN)] + r.below()]
    show(fig.add_subplot(1, 2, 2), raster(on, 25, 60, size=640),
         "Clip snapped on: the screw goes into the hole in the back\nand is tightened snug. Optional: only if the clip creeps")
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "rail_saddle_snap_lock.png"), dpi=80)


if __name__ == "__main__":
    main()
