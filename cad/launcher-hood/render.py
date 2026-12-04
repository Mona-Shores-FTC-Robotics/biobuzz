"""Draws the pictures in this folder from the released solids: section.png (hood A cut on its centre line, with the
other two faces, the Fruitport hood and both pieces), views.png (the three hoods and the print orientation) and
mounting.png (every mounting hole).

    pip install cadquery-ocp numpy scipy trimesh matplotlib
    python3 cad/launcher-hood/render.py
"""
import math
import os
import sys

import matplotlib
import numpy as np

matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402
from matplotlib.patches import Circle, Polygon, Rectangle  # noqa: E402
from mpl_toolkits.mplot3d.art3d import Poly3DCollection  # noqa: E402

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import parts as P  # noqa: E402
from verify import NECTAR_R, POLLEN_R, triangles  # noqa: E402

INK, SUB, BLUE, ORANGE, GREY, BALL = "#191919", "#666666", "#257de0", "#f47230", "#b9bcc2", "#4a4a4a"
NOTE = dict(fontsize=9, color=INK, va="center", arrowprops=dict(arrowstyle="-", color=SUB, lw=0.8))


def cut(tris, l):
    """The outline of a solid where the plane `l` across the hood cuts it: segments of (s, h)."""
    out = []
    for t in tris:
        d = t[:, 1] - l
        pts = [t[i] + (t[j] - t[i]) * d[i] / (d[i] - d[j]) for i, j in ((0, 1), (1, 2), (2, 0)) if d[i] * d[j] < 0]
        if len(pts) == 2:
            out.append((pts[0][[0, 2]], pts[1][[0, 2]]))
    return out


def shaded(ax, tris, colour, alpha=1.0, light=(0.7, -0.45, 0.35)):
    light = np.array(light) / np.linalg.norm(light)
    n = np.cross(tris[:, 1] - tris[:, 0], tris[:, 2] - tris[:, 0])
    n /= np.linalg.norm(n, axis=1)[:, None] + 1e-12
    shade = 0.45 + 0.55 * np.abs(n @ light)
    rgb = np.clip(shade[:, None] * np.array(matplotlib.colors.to_rgb(colour)), 0, 1)
    ax.add_collection3d(Poly3DCollection(tris, facecolors=np.c_[rgb, np.full(len(rgb), alpha)],
                                         edgecolors=np.c_[rgb * 0.9, np.full(len(rgb), alpha)], linewidths=0.05))


def plain(ax):
    ax.set_aspect("equal")
    ax.tick_params(colors=SUB, labelsize=8.5)
    for side in ("top", "right"):
        ax.spines[side].set_visible(False)
    for side in ("left", "bottom"):
        ax.spines[side].set_color("#cfcfcf")
    ax.grid(color="#eeeeee", lw=0.6)
    ax.set_axisbelow(True)


def first_touch(lean, radius, offset=0.0):
    th = math.radians(lean)
    centre_h = 345.0 + (-P.FACE_S_AT_345[lean] + offset - radius / math.cos(th)) / math.tan(th)
    return centre_h, (offset - radius * math.cos(th), centre_h + radius * math.sin(th))


def section(hoods, old, plates, fr):
    fig = plt.figure(figsize=(13.5, 6.9), dpi=200, facecolor="white")
    b = fig.add_axes([0.05, 0.09, 0.50, 0.76])
    plain(b)
    a_tris = hoods[14.0]
    outline = cut(a_tris, 0.2)
    back_h = P.TOP_H - (P.face_s(14.0, P.TOP_H) - P.TOP_FLAT - P.BACK_S) * math.tan(math.radians(P.TOP_SLOPE_DEG))
    b.add_patch(Polygon([(P.BACK_S, P.BOTTOM_H), (P.LEADIN_BOTTOM_S, P.BOTTOM_H), (P.face_s(14.0, P.LEADIN_TOP_H), P.LEADIN_TOP_H),
                         (P.face_s(14.0, P.TOP_H), P.TOP_H), (P.face_s(14.0, P.TOP_H) - P.TOP_FLAT, P.TOP_H), (P.BACK_S, back_h)],
                        closed=True, fc=BLUE, alpha=0.15, ec="none"))
    for p, q in outline:
        b.plot([p[0], q[0]], [p[1], q[1]], color=BLUE, lw=2, solid_capstyle="round", zorder=3)
    for p, q in cut(old, 0.2):
        b.plot([p[0], q[0]], [p[1], q[1]], color=ORANGE, lw=1.6, solid_capstyle="round", zorder=4)
    for lean, label, dx in ((12.5, "B", -7), (15.5, "C", 4)):
        b.plot([P.face_s(lean, P.LEADIN_TOP_H), P.face_s(lean, P.TOP_H)], [P.LEADIN_TOP_H, P.TOP_H], color=BLUE, lw=1.2,
               ls=(0, (4, 3)), zorder=3)
        b.text(P.face_s(lean, P.TOP_H) + dx, 452.5, label, fontsize=9, color=INK, ha="center", va="bottom")
    b.text(P.face_s(14.0, P.TOP_H) - 1.5, 452.5, "A", fontsize=9, color=INK, ha="center", va="bottom", weight="bold")
    for x0, x1 in ((-72.3, -52.5), (52.5, 72.3)):
        b.add_patch(Rectangle((x0, 323.3), x1 - x0, 19.4, fc="#e4e5e8", ec=GREY, lw=1))
    b.text(62, 345.5, "turret gear\nand bearing", fontsize=8.5, color=SUB, ha="center", va="bottom")
    pc, pt = first_touch(14.0, POLLEN_R)
    fc, ft = first_touch(14.0, POLLEN_R, 7.0)
    nc, nt = first_touch(14.0, NECTAR_R)
    b.add_patch(Circle((0, pc), POLLEN_R, fill=False, ec=BALL, lw=1.8))
    b.text(3, pc + 19, "POLLEN on the axis", fontsize=9, color=INK, va="center")
    b.add_patch(Circle((7, fc), POLLEN_R, fill=False, ec=BALL, lw=1.2, ls=(0, (2, 2))))
    b.add_patch(Circle((0, nc), NECTAR_R, fill=False, ec=BALL, lw=1.8, ls=(0, (6, 3))))
    b.text(22, nc - 27, "NECTAR", fontsize=9, color=INK, ha="center")
    for p in (pt, ft, nt):
        b.plot([p[0]], [p[1]], "o", ms=7, mfc=BALL, mec="white", mew=1.5, zorder=6)
    lip = P.face_s(14.0, P.TOP_H)
    b.annotate("hood A's lip: %.1f mm behind\nthe axis, %.1f mm up" % (-lip, P.TOP_H), xy=(lip, P.TOP_H), xytext=(-134, 468), **NOTE)
    b.annotate("a POLLEN 7 mm forward of the axis\ntouches here, %.0f mm below the lip" % (P.TOP_H - ft[1]), xy=ft, xytext=(-134, 440), **NOTE)
    b.annotate("a POLLEN on the axis touches\nhere, %.0f mm below the lip" % (P.TOP_H - pt[1]), xy=pt, xytext=(-134, 414), **NOTE)
    b.annotate("Fruitport hood (orange):\nlip 30.3 mm behind, 432.5 mm up", xy=(-30.3, 432.5), xytext=(10, 471), **NOTE)
    b.annotate("a NECTAR touches here", xy=nt, xytext=(-134, 372), **NOTE)
    b.annotate("hood A's face: flat, 14° from vertical", xy=(P.face_s(14.0, 385), 385), xytext=(-134, 392), **NOTE)
    b.annotate("lead-in, flush with the\nturret's 105 mm bore", xy=(-51.0, 345.3), xytext=(-134, 338), **NOTE)
    b.axvline(0, color=INK, lw=1, ls=(0, (6, 4)))
    b.text(-2, 478, "turret axis", fontsize=9, color=SUB, va="top", ha="right")
    b.axhline(457.2, color=SUB, lw=0.8, ls=":")
    b.text(84, 459, "18 in limit, 457.2 mm", fontsize=8.5, color=SUB, ha="right")
    b.annotate("", xy=(74, 420), xytext=(48, 420), arrowprops=dict(arrowstyle="->", color=INK, lw=1.2))
    b.text(61, 423, "shot", fontsize=9, color=SUB, ha="center")
    b.set_xlim(-137, 86)
    b.set_ylim(318, 480)
    b.set_xlabel("mm from the turret axis, along the shot (negative = behind)", fontsize=9.5, color=SUB)
    b.set_ylabel("mm above the floor", fontsize=9.5, color=SUB)
    fig.text(0.05, 0.94, "Hood A on its centre line, with both pieces", fontsize=13, color=INK, weight="bold")
    fig.text(0.05, 0.905, "Blue: hood A, with the faces of B and C dashed. Orange: the Fruitport hood. Turret at home.", fontsize=9.5, color=SUB)
    a = fig.add_axes([0.56, 0.02, 0.44, 0.86], projection="3d")
    shaded(a, a_tris, BLUE)
    shaded(a, plates, GREY, 0.5)
    a.set_xlim(-70, 20)
    a.set_ylim(-70, 70)
    a.set_zlim(338, 455)
    a.set_box_aspect((90, 140, 117))
    a.view_init(elev=10, azim=-40)
    a.set_axis_off()
    fig.text(0.60, 0.94, "Hood A between the existing side plates", fontsize=13, color=INK, weight="bold")
    fig.text(0.60, 0.905, "Same mounting as the Fruitport hood; 13 mm taller, top sloped back.", fontsize=9.5, color=SUB)
    fig.savefig(os.path.join(P.HERE, "section.png"), facecolor="white")
    plt.close(fig)


def views(hoods):
    fig = plt.figure(figsize=(16, 4.6), dpi=170, facecolor="white")
    for i, lean in enumerate(P.LEANS_DEG):
        a = fig.add_subplot(1, 4, i + 1, projection="3d")
        shaded(a, hoods[lean], BLUE)
        a.set_xlim(-70, 20)
        a.set_ylim(-70, 70)
        a.set_zlim(338, 455)
        a.set_box_aspect((90, 140, 117))
        a.view_init(elev=12, azim=-52)
        a.set_axis_off()
        a.set_title(P.LABELS[lean], fontsize=11, color=INK)
    a = fig.add_subplot(1, 4, 4, projection="3d")
    t = hoods[14.0]
    shaded(a, np.stack([t[:, :, 2] - P.BOTTOM_H, t[:, :, 0] - P.BACK_S, t[:, :, 1] - P.SIDES_L[0]], axis=2), BLUE, light=(0.4, -0.6, 0.6))
    xx, yy = np.meshgrid([-15, 125], [-20, 65])
    a.plot_surface(xx, yy, 0 * xx - 0.3, color="#e4e5e8", alpha=0.6, shade=False)
    a.set_xlim(-15, 125)
    a.set_ylim(-35, 80)
    a.set_zlim(0, 115)
    a.set_box_aspect((140, 115, 115))
    a.view_init(elev=22, azim=-58)
    a.set_axis_off()
    a.set_title("As each prints: lying on its side", fontsize=11, color=INK)
    fig.savefig(os.path.join(P.HERE, "views.png"), facecolor="white", bbox_inches="tight", pad_inches=0.15)
    plt.close(fig)


def mounting():
    fig = plt.figure(figsize=(14, 6.6), dpi=170, facecolor="white")
    b = fig.add_axes([0.05, 0.10, 0.40, 0.74])
    plain(b)
    lip = P.face_s(14.0, P.TOP_H)
    back_h = P.TOP_H - (lip - P.TOP_FLAT - P.BACK_S) * math.tan(math.radians(P.TOP_SLOPE_DEG))
    b.add_patch(Polygon([(-53.8, 342.8), (54.2, 342.8), (54.2, P.TOP_H), (-53.8, P.TOP_H)], closed=True, fc=BLUE, alpha=0.10, ec="none"))
    b.plot([-53.8, 54.2, 54.2, -53.8, -53.8], [342.8, 342.8, P.TOP_H, P.TOP_H, 342.8], color=BLUE, lw=2)
    b.plot([-53.8, 54.2], [back_h, back_h], color=BLUE, lw=1, ls=(0, (4, 3)))
    for x in (-24.5, 24.5):
        b.plot([x, x], [342.8, back_h], color=BLUE, lw=0.8, ls=(0, (2, 3)))
    for l in (16.2, -15.8):
        b.add_patch(Circle((l, 350.8), 4.0, fc="white", ec=INK, lw=1.4))
        b.add_patch(Circle((l, 358.8), 1.9, fc="white", ec=INK, lw=1.4))
        b.add_patch(Circle((l, 406.8), 1.9, fc=INK, ec=INK, lw=1.4))
    for sign, x0, xf in ((1, 54.2, 59.2), (-1, -58.8, -68.5)):
        b.add_patch(Rectangle((x0, 342.8), 5.0, 89.8, fc="#e4e5e8", ec=GREY, lw=1))
        b.add_patch(Rectangle((xf, 342.8), 9.8, 6.0, fc="#e4e5e8", ec=GREY, lw=1))
        for h in (393.8, 423.8):
            b.plot([sign * 40, sign * 59], [h, h], color=ORANGE, lw=1.6)
    b.annotate("two 8 mm bores, 350.8 mm up\n(room for two M4 heads)", xy=(16.2, 350.8), xytext=(78, 352), **NOTE)
    b.annotate("two 3.8 mm holes, 358.8 mm up,\nright through", xy=(16.2, 358.8), xytext=(78, 372), **NOTE)
    b.annotate("two 3.8 mm holes, 406.8 mm up,\n9 mm deep", xy=(16.2, 406.8), xytext=(78, 408), **NOTE)
    b.annotate("side plate screws (orange):\nM4 across, 393.8 and 423.8 mm up", xy=(56, 423.8), xytext=(78, 432), **NOTE)
    b.annotate("side plate and\nits foot (grey)", xy=(-56.5, 388), xytext=(-131, 398), **NOTE)
    b.annotate("top of the back, %.0f mm;\nthe lip is P.TOP_H mm" % back_h, xy=(-30, back_h), xytext=(-131, 452), **NOTE)
    b.annotate("", xy=(16.2, 336), xytext=(-15.8, 336), arrowprops=dict(arrowstyle="<->", color=INK, lw=1))
    b.text(0.2, 331.5, "32 mm", fontsize=9, color=INK, ha="center")
    b.set_xlim(-132, 150)
    b.set_ylim(326, 460)
    b.set_xlabel("mm across the hood", fontsize=9.5, color=SUB)
    b.set_ylabel("mm above the floor", fontsize=9.5, color=SUB)
    fig.text(0.05, 0.93, "The back of the hood, seen from behind (hood A)", fontsize=13, color=INK, weight="bold")
    fig.text(0.05, 0.895, "Every hole is where the Fruitport hood has it, on all three hoods.", fontsize=9.5, color=SUB)
    c = fig.add_axes([0.56, 0.10, 0.42, 0.74])
    plain(c)
    c.add_patch(Circle((0, 0), 71.2, fc="#f1f2f4", ec=GREY, lw=1))
    c.add_patch(Circle((0, 0), 52.5, fc="white", ec=GREY, lw=1))
    arc = [(68.9 * math.cos(t), 68.9 * math.sin(t)) for t in np.linspace(math.atan2(-64.41, 24.5), math.atan2(-43.0, 54.2), 20)]
    face = P.face_s(14.0, P.BOTTOM_H + 6)
    foot = [(-24.5, -64.41)] + arc + [(54.2, -47.5), (38.9, -47.9), (38.9, face), (-38.5, face), (-38.5, -47.9), (-53.8, -47.5)] \
        + [(-x, y) for x, y in arc][::-1]
    c.add_patch(Polygon(foot, closed=True, fc=BLUE, alpha=0.25, ec=BLUE, lw=2))
    c.plot([-53.45, 53.85], [lip, lip], color=BLUE, lw=1.4, ls=(0, (4, 3)))
    c.annotate("hood A's lip,\n%.1f mm behind the axis" % -lip, xy=(-50, lip), xytext=(-128, -30), **NOTE)
    for sign, x0, xf in ((1, 54.2, 59.2), (-1, -58.8, -68.5)):
        c.add_patch(Rectangle((x0, -43.2), 5.0, 58.7, fc="#e4e5e8", ec=GREY, lw=1))
        c.add_patch(Rectangle((xf, -36.0), 9.8, 49.0, fc="#e4e5e8", ec=GREY, lw=1))
        for s in (-8.4, -0.4, 7.6):
            c.add_patch(Circle((sign * 64.0, s), 2.05, fc="white", ec=INK, lw=1.3))
    c.add_patch(Circle((0, 0), NECTAR_R, fill=False, ec=BALL, lw=1.4, ls=(0, (6, 3))))
    c.text(0, 6, "NECTAR", fontsize=9, color=INK, ha="center")
    c.add_patch(Circle((0, 0), POLLEN_R, fill=False, ec=BALL, lw=1.4))
    c.text(0, -12, "POLLEN", fontsize=9, color=INK, ha="center")
    c.plot(0, 0, "+", color=INK, ms=9, mew=1.3)
    c.annotate("three 4.1 mm holes in each foot,\n64 mm either side of the axis:\nsix M4 down into the turret gear", xy=(64, 7.6), xytext=(84, 44), **NOTE)
    c.annotate("side plate, 8 mm clear\nof a NECTAR on the axis", xy=(56.5, -20), xytext=(84, -22), **NOTE)
    c.annotate("turret gear, and its\n105 mm bore", xy=(-45, 55), xytext=(-128, 70), **NOTE)
    c.annotate("hood, flat back\n64.4 mm behind the axis", xy=(-10, -64.4), xytext=(-128, -78), **NOTE)
    c.annotate("", xy=(0, -90), xytext=(0, -108), arrowprops=dict(arrowstyle="<-", color=INK, lw=1.2))
    c.text(4, -104, "behind", fontsize=9, color=SUB)
    c.annotate("", xy=(0, 88), xytext=(0, 70), arrowprops=dict(arrowstyle="->", color=INK, lw=1.2))
    c.text(4, 80, "shot", fontsize=9, color=SUB)
    c.set_xlim(-132, 188)
    c.set_ylim(-112, 92)
    c.set_xlabel("mm across", fontsize=9.5, color=SUB)
    c.set_ylabel("mm along the shot from the turret axis", fontsize=9.5, color=SUB)
    fig.text(0.56, 0.93, "From above, at the turret's top", fontsize=13, color=INK, weight="bold")
    fig.text(0.56, 0.895, "The two side plates hold the hood to the turret by their feet.", fontsize=9.5, color=SUB)
    fig.savefig(os.path.join(P.HERE, "mounting.png"), facecolor="white")
    plt.close(fig)


if __name__ == "__main__":
    source = P.load_solids(P.SOURCE)
    fr = P.Frame(source[0])
    hoods = {lean: triangles(P.load_solids(os.path.join(P.HERE, "cad", P.name(lean) + ".step"))[0], fr) for lean in P.LEANS_DEG}
    old = triangles(source[0], fr)
    plates = np.vstack([triangles(pl, fr) for pl in source[1:]])
    section(hoods, old, plates, fr)
    views(hoods)
    mounting()
