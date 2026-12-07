"""section_T.png: hoods K, F and T in section, each piece rising up the lane's centre line.

    python3 cad/launcher-hood/render_T.py

K is drawn here only for the comparison (it is built on branch claude/launcher-hood-g): T's leans, creased 55 mm
under the lip.
"""
import math
import os
import sys

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import parts as P  # noqa: E402
from render_two_zone import COLOUR, RADIUS, first_touch  # noqa: E402

K_CREASE_H = P.TOP_H - 55.0
RUB_SEEN_TO = 55.0   # mm under the lip: on J and K a NECTAR leaves as off the upper face, so its rub reaches the crease
TITLES = {"K": "K, 14.5° under 17.5°, crease 55 mm (on 20245)", "F": "F, 15.5° under 18.5°, crease 30 mm (on 19429)",
          "T": "T, 14.5° under 17.5°, crease 30 mm"}

if __name__ == "__main__":
    P.TWO_ZONE["K"] = dict(lower=14.5, upper=17.5, crease=K_CREASE_H, upper_through=(
        -50.0 + math.tan(math.radians(14.5)) * (K_CREASE_H - P.FACE_H_REF), K_CREASE_H))
    fig, axs = plt.subplots(1, 3, figsize=(14.5, 6.0), sharey=True)
    for ax, hood in zip(axs, ("K", "F", "T")):
        corners = P.face_corners(hood, P.LEADIN_TOP_H, P.TOP_H)
        lip = P.face_s(hood, P.TOP_H)
        face = [(P.LEADIN_BOTTOM_S, P.BOTTOM_H), (P.face_s(hood, P.LEADIN_TOP_H), P.LEADIN_TOP_H), *corners, (lip, P.TOP_H)]
        back_h = P.TOP_H - (lip - P.TOP_FLAT - P.BACK_S) * math.tan(math.radians(P.TOP_SLOPE_DEG))
        body = [(P.BACK_S, P.BOTTOM_H), *face, (lip - P.TOP_FLAT, P.TOP_H), (P.BACK_S, back_h)]
        ax.fill([p[0] for p in body], [p[1] for p in body], color="#76838f")
        ax.axvline(0, color="#bbbbbb", ls="--", lw=0.8)
        for piece, label_h in (("NECTAR", 346.0), ("POLLEN", 0.0)):
            c, ts, th = first_touch(hood, RADIUS[piece], 0.0)
            ax.add_patch(plt.Circle((0.0, c), RADIUS[piece], fc=COLOUR[piece], alpha=0.15, ec=COLOUR[piece], lw=1.2))
            ax.plot([ts], [th], "o", color=COLOUR[piece], ms=7)
            ax.annotate("%s first touches\n%.0f mm under the lip" % (piece, P.TOP_H - th), (ts, th), xytext=(-8, label_h or c + 16),
                        fontsize=8.5, color="#17212b")
        # the stretch of face a NECTAR is known to rub: from its first touch to at least 55 mm under the lip
        _, _, n_h = first_touch(hood, RADIUS["NECTAR"], 0.0)
        hs = [n_h, P.TOP_H - RUB_SEEN_TO]
        ax.plot([P.face_s(hood, h) + 1.2 for h in hs], hs, color=COLOUR["NECTAR"], lw=4, solid_capstyle="butt")
        for cs, ch in corners:
            ax.plot([cs - 12, cs + 4], [ch, ch], color="#c0402b", lw=1.4)
            ax.annotate("crease %.0f mm\nunder the lip" % (P.TOP_H - ch), (cs - 12, ch), xytext=(-63, ch - 4),
                        fontsize=8.5, color="white", va="center")
        ax.set_title(TITLES[hood], fontsize=10.5)
        ax.set_aspect("equal")
        ax.set_xlim(-68, 50)
        ax.set_ylim(336, 456)
        ax.set_xlabel("mm from the turret axis, along the shot")
    axs[0].set_ylabel("mm above the floor")
    fig.suptitle("Section through the turret, pieces rising up the lane's centre. Blue bar: the face a NECTAR rubs, from its "
                 "first touch to at least 55 mm under the lip (LAUNCHING DATA, J and K).\nOn K that reaches the crease, so "
                 "NECTAR leaves off POLLEN's face. On F and T the crease is 25 mm higher.", fontsize=10)
    fig.tight_layout()
    fig.savefig(os.path.join(P.HERE, "section_T.png"), dpi=140)
