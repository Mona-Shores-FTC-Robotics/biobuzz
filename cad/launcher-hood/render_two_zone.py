"""section_D_E.png: hoods C, D, E and F in section, with each piece drawn where hood C's wear marks put it.

    python3 cad/launcher-hood/render_two_zone.py
"""
import math
import os
import sys

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402
import numpy as np  # noqa: E402

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import parts as P  # noqa: E402

RADIUS = {"NECTAR": 45.7, "POLLEN": 35.55}
COLOUR = {"NECTAR": "#2a66c9", "POLLEN": "#b97a00"}


def first_touch(hood, radius, offset):
    """A piece rising straight up, `offset` from the axis: its centre height and the point where it meets the face."""
    hs = np.arange(P.LEADIN_TOP_H, P.TOP_H, 0.1)
    ss = np.array([P.face_s(hood, h) for h in hs])
    for c in np.arange(300, 460, 0.05):
        d = np.hypot(ss - offset, hs - c)
        k = d.argmin()
        if d[k] <= radius:
            return c, ss[k], hs[k]
    raise SystemExit("the piece never meets the face")


if __name__ == "__main__":
    fig, axs = plt.subplots(1, 4, figsize=(17.5, 5.6), sharey=True)
    for ax, hood in zip(axs, (15.5, "D", "E", "F")):
        corners = P.face_corners(hood, P.LEADIN_TOP_H, P.TOP_H)
        face = [(P.LEADIN_BOTTOM_S, P.BOTTOM_H), (P.face_s(hood, P.LEADIN_TOP_H), P.LEADIN_TOP_H), *corners,
                (P.face_s(hood, P.TOP_H), P.TOP_H)]
        lip = P.face_s(hood, P.TOP_H)
        back_h = P.TOP_H - (lip - P.TOP_FLAT - P.BACK_S) * math.tan(math.radians(P.TOP_SLOPE_DEG))
        body = [(P.BACK_S, P.BOTTOM_H), *face, (lip - P.TOP_FLAT, P.TOP_H), (P.BACK_S, back_h)]
        ax.fill([p[0] for p in body], [p[1] for p in body], color="#76838f")
        ax.axvline(0, color="#bbbbbb", ls="--", lw=0.8)
        for piece, dy in (("NECTAR", -30), ("POLLEN", 14)):
            c, ts, th = first_touch(hood, RADIUS[piece], P.WEAR_OFFSET)
            ax.add_patch(plt.Circle((P.WEAR_OFFSET, c), RADIUS[piece], fc=COLOUR[piece], alpha=0.15, ec=COLOUR[piece], lw=1.2))
            ax.plot([ts], [th], "o", color=COLOUR[piece], ms=7)
            ax.annotate("%s touches %.0f mm\nbelow the lip" % (piece, P.TOP_H - th), (ts, th), xytext=(4, c + dy),
                        fontsize=8.5, color="#17212b")
        for cs, ch in corners:
            ax.plot([cs - 10, cs + 3], [ch, ch], color="#c0402b", lw=1.2)
            ax.annotate("crease %.0f mm\nbelow the lip" % (P.TOP_H - ch), (cs - 10, ch), xytext=(-63, ch - 12),
                        fontsize=8.5, color="white")
        ax.set_title(P.LABELS[hood] + (" (fitted now)" if hood == 15.5 else ""), fontsize=11)
        ax.set_aspect("equal")
        ax.set_xlim(-68, 60)
        ax.set_ylim(336, 456)
        ax.set_xlabel("mm from the turret axis, along the shot")
    axs[0].set_ylabel("mm above the floor")
    fig.suptitle("Section through the turret, hood by the drawing. Pieces drawn %.0f mm forward of the column's centre "
                 "line, where hood C's wear marks put them" % P.WEAR_OFFSET, fontsize=10.5)
    fig.tight_layout()
    fig.savefig(os.path.join(P.HERE, "section_D_E.png"), dpi=140)
