"""Dimensioned sections, renders and the leaf model's plots for DESIGN.md.

    python3 cad/feed-centering/drawings.py OUT_DIR [--v3 v3.step] [--v4-parts parts_v4.py]
"""
import argparse
import math
import os
import sys

import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt  # noqa: E402
from matplotlib.collections import PolyCollection  # noqa: E402
from matplotlib.patches import Circle, Polygon  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import cadquery as cq  # noqa: E402
import trimesh  # noqa: E402
import geometry as G  # noqa: E402
import parts as P  # noqa: E402
import leaf_model as LM  # noqa: E402

BLUE, GREY, ORANGE, RED, GOLD = "#2a5d8f", "#999999", "#ff8c00", "#d22222", "#e0a800"


def mesh(shape, tol=0.08):
    vs, fs = shape.tessellate(tol, 0.15)
    return trimesh.Trimesh(np.array([v.toTuple() for v in vs]), np.array(fs))


def section_lines(m, u=0.0):
    s = m.section(plane_origin=[u, 0, 0], plane_normal=[1, 0, 0])
    return [] if s is None else s.discrete


def dim(ax, p0, p1, text, off=(0, 0), color="k", fs=8):
    ax.annotate("", xy=p0, xytext=p1, arrowprops=dict(arrowstyle="<->", lw=0.8, color=color))
    ax.text((p0[0] + p1[0]) / 2 + off[0], (p0[1] + p1[1]) / 2 + off[1], text, fontsize=fs, ha="center", color=color,
            bbox=dict(fc="white", ec="none", alpha=0.8, pad=0.5))


def heights(ax, x=62):
    for z, t, c in ((60, "POLLEN leaves the feeders", GOLD), (75, "NECTAR leaves the feeders", RED),
                    (103, "flywheels grab a NECTAR", RED), (132, "flywheels grab a POLLEN", GOLD),
                    (150, "flywheel midline", "#4682b4")):
        ax.axhline(z, color=c, lw=0.6, ls=":")
        ax.text(x, z + 0.8, f"z {z}: {t}", fontsize=7, color=c, ha="left")


def fig_section_v5(out, g5, v3=None):
    fig, ax = plt.subplots(figsize=(11, 11))
    m = mesh(g5)
    for d in section_lines(m):
        for s in (1, -1):
            ax.plot(s * d[:, 1], d[:, 2], color=BLUE, lw=2)
    if v3 is not None:
        for d in section_lines(mesh(v3)):
            for s in (1, -1):
                ax.plot(s * d[:, 1], d[:, 2], color=GREY, lw=1, ls="--")
    ax.add_patch(Circle((0, 150), G.NECTAR_D / 2, fill=False, color=RED, lw=1.5))
    ax.add_patch(Circle((0, 150), G.POLLEN_D / 2, fill=False, color=GOLD, lw=1.5, ls="--"))
    ax.text(0, 150 + G.NECTAR_D / 2 - 7, "NECTAR 91.4", color=RED, ha="center", fontsize=9)
    ax.text(0, 150 - G.POLLEN_D / 2 + 3, "POLLEN 71.1", color="#b38600", ha="center", fontsize=9)
    dim(ax, (-G.R_ENTRY, G.Z_BOTTOM + 1), (G.R_ENTRY, G.Z_BOTTOM + 1), "116 mouth, z 31.5", off=(0, 1.5))
    dim(ax, (-G.R_MID, 100), (G.R_MID, 100), "95.0 from z 100 (1.8 a side for NECTAR)", off=(0, 1.5))
    dim(ax, (-G.R_MID, 158), (G.R_MID, 158), "95.0 to z 158", off=(0, 1.5))
    dim(ax, (-G.R_FLARE_END, G.Z_FLARE_END), (G.R_FLARE_END, G.Z_FLARE_END), "107 at z 172 (v2's bore above)", off=(0, 1.5))
    dim(ax, (0, 205), (60, 205), "60.0 to the flat outer face", off=(0, 1.5))
    heights(ax)
    ax.plot([], [], color=BLUE, lw=2, label="v5 (competition): rigid, no leaves")
    ax.plot([], [], color=GREY, ls="--", label="v3 (on the robot)")
    ax.legend(loc="lower right", fontsize=8)
    ax.set_xlim(-75, 120); ax.set_ylim(20, 215); ax.set_aspect("equal"); ax.grid(alpha=0.25)
    ax.set_xlabel("D: across the lane (along the wheel axles), mm from the column's axis")
    ax.set_ylabel("z: up the column, mm (the launcher export's datum)")
    ax.set_title("Launch guide v5: section through the column's axis (U = 0), both guides of a pair")
    fig.tight_layout(); fig.savefig(os.path.join(out, "1-section-v5.png"), dpi=110); plt.close(fig)


def fig_section_leaf(out, gL):
    fig, axs = plt.subplots(1, 2, figsize=(15, 10), gridspec_kw=dict(width_ratios=[1.25, 1]))
    m = mesh(gL)
    lf = LM.build(G.LEAF_T)
    for ax in axs:
        for d in section_lines(m):
            ax.plot(d[:, 1], d[:, 2], color=BLUE, lw=1.8)
        prof = P.leaf_profile(G.LEAF_T)
        ax.add_patch(Polygon([(d, z) for d, z in prof], color=ORANGE, alpha=0.9))
    ax = axs[0]
    # the leaf pushed back by a NECTAR at the hold
    for zc, col in ((120, RED),):
        f, disp, _ = lf.contact((0.0, zc), G.NECTAR_D / 2)
        face = lf.face + disp
        ax.plot(face[:, 0], face[:, 1], color=col, lw=1, ls="--")
        ax.add_patch(Circle((0, zc), G.NECTAR_D / 2, fill=False, color=col, lw=1))
        ax.text(20, zc - 18, f"NECTAR at z {zc}: the leaf\npushed back (dashed), {f.sum():.1f} N", color=col, fontsize=8)
    ax.add_patch(Circle((0, 123), G.POLLEN_D / 2, fill=False, color=GOLD, lw=1.2, ls="--"))
    ax.axvline(G.POCKET_D, color=GREY, lw=0.6, ls=":")
    ax.text(G.POCKET_D + 0.3, 70, "pocket floor\nD 57.5", fontsize=7, color=GREY)
    dim(ax, (0, 123), (G.D_HOLD, 123), "35.0: leaves 70.0 apart", off=(-1, 1.5))
    heights(ax, x=-40)
    ax.set_xlim(-40, 62); ax.set_ylim(25, 160); ax.set_aspect("equal"); ax.grid(alpha=0.25)
    ax.set_xlabel("D, mm"); ax.set_ylabel("z, mm")
    ax.set_title("Leaf test: one guide, U = 0. The 1.0 mm leaf at rest (orange);\n"
                 "it stays behind the funnel's surface until z 95, then reaches in")
    ax = axs[1]
    ax.set_xlim(46, 61); ax.set_ylim(44, 66); ax.set_aspect("equal"); ax.grid(alpha=0.25)
    r = [G.bore_radius(z) for z in np.linspace(44, 66, 50)]
    ax.plot(r, np.linspace(44, 66, 50), color="k", lw=0.6, ls=":")
    ax.text(52.5, 45, "funnel surface", fontsize=7, rotation=80)
    dim(ax, (G.bore_radius(55), 55), (G.d_root(55) - G.SLOT_CLEAR, 55), f"lip {G.d_root(55) - G.SLOT_CLEAR - G.bore_radius(55):.1f}", off=(0, 0.6), fs=7)
    dim(ax, (G.root_back(52) + G.SLOT_CLEAR, 52), (60, 52), f"{60 - G.root_back(52) - G.SLOT_CLEAR:.1f} wall", off=(0, 0.6), fs=7)
    ax.text(47, 63, "slot mouth z 60: the leaf leaves\nthe wall here, 1.3 mm behind\nthe funnel's surface", fontsize=7)
    ax.axhline(G.Z_ROOT_BOTTOM, color=GREY, lw=0.5, ls=":"); ax.text(46.2, G.Z_ROOT_BOTTOM + 0.2, "slot floor z 49.5", fontsize=7)
    ax.axhline(48.05, color=RED, lw=0.5, ls=":"); ax.text(46.2, 47.4, "top of the M4 pilots z 48.05", fontsize=7, color=RED)
    ax.set_title("The root, buried behind the funnel (zoom)")
    ax.set_xlabel("D, mm")
    fig.tight_layout(); fig.savefig(os.path.join(out, "2-section-leaf-test.png"), dpi=110); plt.close(fig)


def fig_lock(out):
    """The lock seen from the column, in the slot's plane (U across, z up)."""
    fig, axs = plt.subplots(1, 3, figsize=(15, 4.4))
    H, s, st, gap = G.LEAF_W / 2, G.SLIDE, G.STEP, G.LEDGE_GAP
    zb, tz, tu, c = G.Z_ROOT_BOTTOM, G.TAB_Z, G.TAB_U, G.SLOT_CLEAR
    def guide(ax):
        ax.add_patch(Polygon([(-25, 44), (25, 44), (25, 61), (H + s + c, 61), (H + s + c, zb + st), (H + c, zb + st),
                              (H + c, zb), (-H - tu - c, zb), (-H - tu - c, zb + tz + gap), (-H - c, zb + tz + gap),
                              (-H - c, 61), (-25, 61)], closed=True, fc="#cfdbe8", ec=BLUE, lw=1.2))
        ax.add_patch(Polygon([(-H - c, 61), (H + s + c, 61), (H + s + c, zb + st), (H + c, zb + st), (H + c, zb),
                              (-H - tu - c, zb), (-H - tu - c, zb + tz + gap), (-H - c, zb + tz + gap)], closed=True,
                             fc="white", ec=BLUE, lw=1.2))
    def leaf(ax, du, dz, col=ORANGE):
        ax.add_patch(Polygon([(-H + du, zb + dz), (H + du, zb + dz), (H + du, 64), (-H + du, 64),
                              (-H + du, zb + dz + tz), (-H - tu + du, zb + dz + tz), (-H - tu + du, zb + dz),
                              ], closed=True, fc=col, ec="k", lw=0.8, alpha=0.85))
    for ax, (du, dz, t) in zip(axs, ((s, st, "1. Lower it down the slot\noffset +3 mm (U); it rests on the step"),
                                    (0, 0, "2. Slide it 3 mm across: it drops 1 mm.\nLocked: the tab is under the ledge"),
                                    (0, st, "Pulled up by a ball: it lifts 1 mm,\nthe ledge stops it. Out = lift + slide back"))):
        guide(ax); leaf(ax, du, dz)
        ax.set_xlim(-24, 24); ax.set_ylim(46, 62); ax.set_aspect("equal"); ax.set_title(t, fontsize=10)
        ax.set_xlabel("U, mm (seen from the column)"); ax.set_ylabel("z, mm")
    dim(axs[1], (H + c, zb + st + 0.2), (H + s + c, zb + st + 0.2), "3.0", off=(0, 0.4), fs=7)
    dim(axs[1], (H + s / 2, zb), (H + s / 2, zb + st), "1.0", off=(1.2, 0), fs=7)
    dim(axs[1], (-H - tu / 2, zb + tz), (-H - tu / 2, zb + tz + gap), "1.2", off=(-1.8, 0), fs=7)
    fig.suptitle("The drop-and-slide lock: nothing flexes; a vertical force alone cannot free the leaf")
    fig.tight_layout(); fig.savefig(os.path.join(out, "3-lock.png"), dpi=110); plt.close(fig)


def fig_dynamics(out, v4parts=None):
    fig, axs = plt.subplots(1, 2, figsize=(15, 6))
    Rp, mp, Rn, mn = G.POLLEN_D / 2, G.POLLEN_MASS_KG, G.NECTAR_D / 2, G.NECTAR_MASS_KG
    designs = [("no leaves (v3, v5)", LM.no_leaf(), GREY), ("v5 leaf test 1.0 mm", LM.build(1.0), ORANGE),
               ("v5 leaf test 1.2 mm", LM.build(1.2), RED)]
    ax = axs[0]
    for name, lf, col in designs:
        for x0 in (3, 6, 11):
            r = LM.run(lf, Rp, mp, 2.5, x0)
            ax.plot(r["path"][:, 1], r["path"][:, 0], color=col, lw=1.2, label=name if x0 == 3 else None)
    ax.axhline(132, color=GOLD, ls=":", lw=0.8); ax.text(4, 133, "flywheels grab a POLLEN", fontsize=8, color="#b38600")
    ax.axvspan(-3, 3, color="#d8ead8", alpha=0.6); ax.text(0, 62, "the hood's\nhoped-for ±3", fontsize=7, ha="center")
    ax.set_xlabel("POLLEN's offset along D, mm"); ax.set_ylabel("z, mm")
    ax.set_title("POLLEN leaving the feeders 3, 6 and 11 mm off centre at 2.5 m/s")
    ax.legend(fontsize=8); ax.grid(alpha=0.25)
    ax = axs[1]
    zs = np.arange(70, 150, 1.0)
    for name, lf, col in designs[1:]:
        F = [lf.contact((0.0, z), Rn)[0].sum() for z in zs]
        ax.plot(zs, F, color=col, label=name)
    if v4parts is not None:
        lf4 = LM.Leaf(np.array(v4parts.leaf_face_points()), v4parts.leaf_thickness, 1.2, v4parts.LEAF_W,
                      v4parts.Z_LEAF_EXIT, v4parts.POCKET_D)
        F = [lf4.contact((0.0, z), Rn)[0].sum() for z in zs]
        ax.plot(zs, F, color="k", ls="--", label="v4 1.2 mm")
    ax.axvspan(75, 103, color="#f3d9d9", alpha=0.6); ax.text(89, ax.get_ylim()[1] * 0.92, "NECTAR coasting:\nno wheel drives it", ha="center", fontsize=8)
    ax.set_xlabel("NECTAR's centre, z (mm)"); ax.set_ylabel("force on each leaf, N (centred NECTAR)")
    ax.set_yscale("log"); ax.set_title("How hard a NECTAR presses each leaf on its way up"); ax.legend(fontsize=8); ax.grid(alpha=0.25)
    fig.tight_layout(); fig.savefig(os.path.join(out, "4-leaf-dynamics.png"), dpi=110); plt.close(fig)


def render(ax, items, az, el):
    a, e = math.radians(az), math.radians(el)
    Rz = np.array([[math.cos(a), -math.sin(a), 0], [math.sin(a), math.cos(a), 0], [0, 0, 1]])
    Rx = np.array([[1, 0, 0], [0, math.cos(e), -math.sin(e)], [0, math.sin(e), math.cos(e)]])
    M = Rx @ Rz
    Lv = np.array([0.35, -1.0, 0.55]); Lv /= np.linalg.norm(Lv)
    polys, cols, depth = [], [], []
    for m, rgb in items:
        v = m.vertices @ M.T; tri = v[m.faces]
        n = np.cross(tri[:, 1] - tri[:, 0], tri[:, 2] - tri[:, 0]); n /= np.linalg.norm(n, axis=1)[:, None] + 1e-12
        vis = n[:, 1] < 0
        sh = 0.45 + 0.55 * np.clip(n @ Lv, 0, 1)
        for t, sv in zip(tri[vis], sh[vis]):
            polys.append(t[:, [0, 2]]); cols.append(np.clip(np.array(rgb) * sv, 0, 1)); depth.append(t[:, 1].mean())
    o = np.argsort(depth)[::-1]
    ax.add_collection(PolyCollection([polys[i] for i in o], facecolors=[cols[i] for i in o],
                                     edgecolors=[cols[i] for i in o], linewidths=0.3))
    ax.autoscale(); ax.set_aspect("equal"); ax.axis("off")


def fig_renders(out, g5, gL):
    blue, orange = (0.55, 0.68, 0.82), (1.0, 0.55, 0.1)
    fig, axs = plt.subplots(1, 3, figsize=(18, 8))
    render(axs[0], [(mesh(g5, 0.2), blue)], 20, 15); axs[0].set_title("v5 (competition): from the ball's side")
    render(axs[1], [(mesh(gL, 0.2), blue), (mesh(P.leaf(G.LEAF_T).val(), 0.1), orange)], 20, 15)
    axs[1].set_title("v5 leaf test, leaf locked in (bench only)")
    render(axs[2], [(mesh(P.leaf_to_print(P.leaf(G.LEAF_T).val()), 0.05), orange)], -30, 20)
    axs[2].set_title("A leaf as it prints: on its edge, tab up, no supports")
    fig.tight_layout(); fig.savefig(os.path.join(out, "5-renders.png"), dpi=100); plt.close(fig)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("out")
    ap.add_argument("--v3")
    ap.add_argument("--v4-parts")
    a = ap.parse_args()
    os.makedirs(a.out, exist_ok=True)
    g5 = P.to_column(cq.importers.importStep(os.path.join(HERE, "launch_guide_v5.step")).val())
    gL = P.to_column(cq.importers.importStep(os.path.join(HERE, "launch_guide_v5_leaf_test.step")).val())
    v3 = P.to_column(cq.importers.importStep(a.v3).val()) if a.v3 else None
    v4p = None
    if a.v4_parts:
        import importlib.util
        spec = importlib.util.spec_from_file_location("parts_v4", a.v4_parts)
        v4p = importlib.util.module_from_spec(spec); spec.loader.exec_module(v4p)
    fig_section_v5(a.out, g5, v3)
    fig_section_leaf(a.out, gL)
    fig_lock(a.out)
    fig_dynamics(a.out, v4p)
    fig_renders(a.out, g5, gL)
    print("written to", a.out)


if __name__ == "__main__":
    main()
