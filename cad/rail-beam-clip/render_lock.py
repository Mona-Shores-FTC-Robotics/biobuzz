"""Draws rail_saddle_snap_lock.png: where the lock screw's nut sits in the snap-on clip, and how the screw holds.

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
    nut = (cq.Workplane("XZ", origin=(0, y_in + rs.M3_NUT_T, 0)).center(0, zl).polygon(6, 5.5 / 0.866).extrude(2.4)
           .cut(cq.Workplane("XZ", origin=(0, y_in + rs.M3_NUT_T + 0.1, 0)).center(0, zl).circle(1.5).extrude(3)))
    fig = plt.figure(figsize=(18, 7))

    # 1: the clip alone, seen from where the rail will be: the hex pocket in the back wall's inner face
    ax = fig.add_subplot(1, 3, 1)
    show(ax, raster([(r.mesh(clip), r.BLUE), (r.mesh(nut.translate((0, -14, 0))), GOLD),
                     (r.mesh(r.arrow((0, y_in - 13, zl - 9), (0, y_in - 2, zl - 9))), r.GREEN)], 22, -90, size=640),
         "1. The clip alone, looking at the face that will sit against the rail.\n"
         "The hex pocket is in the middle of it: drop an ordinary M3 nut in (gold)")

    # 2: a cut from above through the screw
    ax = fig.add_subplot(1, 3, 2)
    cut = clip.val().intersect(cq.Solid.makeBox(120, 80, 0.01, cq.Vector(-60, -20, zl - 0.005)))
    for e in cut.Edges():
        pts = [e.positionAt(t / 10).toTuple() for t in range(11)]
        ax.plot([p[0] for p in pts], [p[1] for p in pts], color=r.BLUE, lw=1.6)
    ax.add_patch(plt.Rectangle((-12, 0), 24, 24, fc=r.GREY, ec="0.4"))
    for (sx, sy, w, h) in ((-4, -0.1, 8, 2.1), (-4, 21.9, 8, 2.2), (-12.1, 8, 2.1, 8), (9.9, 8, 2.2, 8)):   # the four slots
        ax.add_patch(plt.Rectangle((sx, sy), w, h, fc="white", ec="0.4", lw=0.6))
    ax.add_patch(plt.Rectangle((-5.5, 20), 11, 2, fc="white", ec="0.4", lw=0.6))                            # back slot's cavity
    ax.add_patch(plt.Circle((0, 12), 7, fc="white", ec="0.4", lw=0.6))
    ax.add_patch(plt.Rectangle((-2.75, y_in + 0.2), 5.5, 2.4, fc=GOLD, ec="k", lw=0.8))                     # the nut
    tip = 20.0                                                                                              # slot floor
    ax.add_patch(plt.Rectangle((-1.5, tip), 3, 10 - 0.0, fc="0.25", ec="k", lw=0.6))                        # the screw
    ax.add_patch(plt.Rectangle((-2.85, tip + 10), 5.7, 1.7, fc="0.25", ec="k", lw=0.6))                     # its head
    def note(text, xy, xytext):
        ax.annotate(text, xy, xytext, fontsize=9, arrowprops=dict(arrowstyle="->", lw=0.9), va="center")
    note("M3 nut, in its pocket in the CLIP\n(not in the rail)", (2.8, y_in + 1.4), (20, 44))
    note("M3 x 10 screw, from outside,\nthreads through the nut", (1.5, 29), (-52, 44))
    note("its tip pushes on the bottom\nof the rail's back slot", (0, 20.3), (-52, 16))
    note("...which pulls the clip's two tongues\nhard against the rail's slots", (12.0, 13), (20, 4))
    note("", (-12.0, 13), (-20, 8))
    ax.text(0, 12, "goRAIL", ha="center", va="center", fontsize=9, color="0.3")
    ax.text(0, -5, "lane side", ha="center", fontsize=9, color="0.4")
    ax.text(0, 49, "outboard side", ha="center", fontsize=9, color="0.4")
    ax.set_xlim(-55, 55); ax.set_ylim(-9, 52); ax.set_aspect("equal"); ax.axis("off")
    ax.set_title("2. Cut through the clip and rail at the screw, seen from above", fontsize=10)

    # 3: on the rail, the screw going in
    screw = (cq.Workplane("XZ", origin=(0, 52, 0)).center(0, zl).circle(1.5).extrude(10)
             .union(cq.Workplane("XZ", origin=(0, 53.7, 0)).center(0, zl).circle(2.85).extrude(1.7)))
    on = [(r.mesh(p), c) for p, c in [(r.gorail(), r.GREY), (clip, r.BLUE), (screw, r.DARK),
                                     (r.arrow((0, 72, zl), (0, 58, zl)), r.GREEN)] + r.below()]
    show(fig.add_subplot(1, 3, 3), raster(on, 25, 60, size=640),
         "3. Clip snapped on (the nut now trapped against the rail):\nthe screw goes down the hole in the back and is tightened snug")
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "rail_saddle_snap_lock.png"), dpi=80)


if __name__ == "__main__":
    main()
