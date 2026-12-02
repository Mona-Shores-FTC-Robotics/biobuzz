"""hood_design.png: the recommended hood (A) in side view with both pieces, their paths to the CELL, and the three
candidates side by side. python3 figure.py (needs matplotlib, trimesh, scipy for the turret parts)."""
import math
import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Circle, Polygon, Rectangle
from shot_model import *
from parts import profile, cap_top, CHANNEL_TOP, CHANNEL_BACK, CAP_GAP, LIP_T, LIP_DEPTH, BACK_X

GOLD, PURPLE, RED, BLUE, GREEN = "#d4a000", "#7b3fa0", "#c0392b", "#4a90c0", "#3a9a3a"

def path(piece, R, z0, speed, el, dt=0.002):
    p = PIECES[piece]; k = drag_k(p)
    X, Z = AIM_X + R, z0; vx, vz = -speed * math.cos(math.radians(el)), speed * math.sin(math.radians(el))
    xs, zs = [X], [Z]
    scores = fly(piece, R, z0, speed, el)
    for _ in range(2000):
        s = math.hypot(vx, vz); vx += -k * s * vx * dt; vz += (-G - k * s * vz) * dt; X += vx * dt; Z += vz * dt
        xs.append(X); zs.append(Z)
        v, w = world_to_rocker(X, Z)
        r = p["d"] / 2
        if not scores and v < OPEN + r: break                 # a miss: stop where it meets the CELL's mouth
        if Z < 0 or (v < OPEN and (w < FLOOR + r or v < BACK + r)): break   # lands on the CELL's floor or back
    return np.array(xs), np.array(zs), scores

fig = plt.figure(figsize=(17, 10.5))
gs = fig.add_gridspec(2, 3, width_ratios=[1.05, 1.6, 0.0001], height_ratios=[1, 0.55])
ax = fig.add_subplot(gs[:, 0]); bx = fig.add_subplot(gs[0, 1]); tx = fig.add_subplot(gs[1, 1]); tx.axis("off")

# ---- left: hood A, side view ----
phi, off = CANDIDATES["A 11.5°"]
pts, (xt, zt) = profile(phi, off)
ax.add_patch(Polygon(pts, fc=RED, alpha=0.22, ec=RED, lw=1.5))
ax.plot([p[0] for p in pts[2:4]], [p[1] for p in pts[2:4]], color=RED, lw=4)
ax.add_patch(Rectangle((-67.8, 342.8), 12, 96, fc="#888", alpha=0.35, ec="none"))
_ct = cap_top(*CANDIDATES["A 11.5°"]); _xl = CHANNEL_BACK - CAP_GAP - LIP_T
ax.add_patch(Polygon([(_xl, CHANNEL_TOP - LIP_DEPTH), (_xl, _ct), (BACK_X, _ct), (BACK_X, CHANNEL_TOP + CAP_GAP),
                      (_xl + LIP_T, CHANNEL_TOP + CAP_GAP), (_xl + LIP_T, CHANNEL_TOP - LIP_DEPTH)], fc=RED, alpha=0.4, ec=RED, lw=1))
ax.text(-63.5, 395, "channel (existing)", fontsize=7.5, color="#444", rotation=90, ha="center", va="center")
for x0 in (-75, 61): ax.add_patch(Rectangle((x0, 323), 14, 19.8, fc="#999", alpha=0.35, ec="none"))
ax.text(64, 312, "turret\nbearing", fontsize=8, color="#666")
for sgn in (-1, 1):
    ax.plot([sgn * 47, sgn * 47, sgn * 53.5, sgn * 55.5, sgn * 55.5], [240, 275, 289, 295, 321], color=BLUE, lw=2)
ax.add_patch(Rectangle((-24.3, 219), 48.6, 96, fc=GREEN, alpha=0.13, ec=GREEN))
ax.text(-23, 225, "flywheel pinch", fontsize=8, color=GREEN)
ax.axvline(0, color="k", lw=0.6, ls="-.")
ax.axhline(457.2, color="k", lw=1, ls="--"); ax.text(10, 459, "18 in start limit", fontsize=8)
ph = math.radians(phi); n = np.array([math.cos(ph), -math.sin(ph)])
for piece, x0, r, col, ls in (("NECTAR", 0, 45.7, PURPLE, "-"), ("POLLEN", 0, 35.55, GOLD, "-"),
                               ("POLLEN", 4.5, 35.55, GOLD, "--"), ("POLLEN", -4.5, 35.55, GOLD, ":")):
    s = contact_s(phi, r, x0)
    c = np.array([X_B + s * math.sin(ph), Z_B + s * math.cos(ph)]) + r * n
    ax.add_patch(Circle(c, r, fill=False, ec=col, ls=ls, lw=2))
    ax.plot([x0, x0], [267, c[1]], color=col, ls=":", lw=0.8)
    el, _ = bounce(phi, *POLLEN_NOMINAL)
    ax.annotate("", xy=(c[0] + 45 * math.cos(math.radians(el)), c[1] + 45 * math.sin(math.radians(el))), xytext=c,
                arrowprops=dict(arrowstyle="->", color=col, lw=1.6))
ax.text(-123, 455, f"Hood A\nflat face {phi:g}° off vertical\nface {int(round(math.hypot(xt - X_B, zt - Z_B)))} mm long, 100 mm wide\n"
        f"bottom edge {-X_B:g} mm behind the axis\ntop {cap_top(phi, off):.0f} mm ({cap_top(phi, off) / 25.4:.1f} in) up\nhooks over the channel's top;\n2 screws at the bottom", fontsize=9, color=RED, va="top")
ax.text(-123, 290, "NECTAR (purple) and POLLEN\ncentred (gold), 4.5 mm off\neither way (dashed, dotted):\nall land on the flat face,\nso all leave at one angle", fontsize=8.5)
ax.set_xlim(-125, 125); ax.set_ylim(215, 470); ax.set_aspect("equal"); ax.grid(alpha=0.25)
ax.set_xlabel("mm along the shot (turret axis at 0)"); ax.set_ylabel("mm above the floor")
ax.set_title("Hood A, side view (turret at home)", fontsize=12)

# ---- right top: paths to the CELL ----
def hive_pt(v, w):
    X, Z = rocker_to_world(v, w)
    return X - AIM_X, Z        # plotted, like the paths, from the CELL's aim point
for end, lw, label in ((1, 2.5, "raised CELL (ours)"), (-1, 1.5, "lowered CELL")):
    cell = [hive_pt(end * a, b) for a, b in ((OPEN, FLOOR), (BACK, FLOOR), (BACK, ROOF), (OPEN, ROOF))]
    bx.add_patch(Polygon(cell, closed=False, fill=False, ec="k", lw=lw))
    top = max(cell, key=lambda q: q[1])
    bx.text(top[0] + (4 if end > 0 else -2), top[1] + 2, label, fontsize=8.5)
ax_x, ax_z = hive_pt(0, 0)
bx.plot([ax_x], [ax_z], "ko", ms=5); bx.text(ax_x + 1.5, ax_z - 3.5, "axle", fontsize=8)
bx.plot(*zip(hive_pt(-BACK, (FLOOR + ROOF) / 2), hive_pt(BACK, (FLOOR + ROOF) / 2)), color="k", lw=1, ls=":")
bx.axhline(0, color="#999", lw=1)
bx.text(-10, 1, "tiles", fontsize=8, color="#777")
el_p, sr_p = bounce(phi, *POLLEN_NOMINAL)
wheels = tuned_wheel_speeds(phi, (34.5, 39, 52.5, 74))
for R in (34.5, 39, 52.5, 74):
    zp = exit_height_in(phi, 35.55); zn = exit_height_in(phi, 45.7)
    xs, zs, ok = path("POLLEN", R, zp, wheels[R] * sr_p, el_p); bx.plot(xs - AIM_X, zs, color=GOLD, lw=2)
    if not ok: bx.plot(xs[-1] - AIM_X, zs[-1], "x", color=GOLD, ms=9, mew=2)
    for e in (0.3, 0.55):
        el, sr = bounce(phi, e, POLLEN_NOMINAL[1])
        xs, zs, ok = path("NECTAR", R, zn, wheels[R] * sr, el); bx.plot(xs - AIM_X, zs, color=PURPLE, lw=1, ls="--")
        if not ok: bx.plot(xs[-1] - AIM_X, zs[-1], "x", color=PURPLE, ms=9, mew=2)
    bx.plot([R], [zp], "o", color="k", ms=4); bx.text(R + 1, zp - 4, f"{R:g} in", fontsize=8)
bx.set_xlim(-42, 80); bx.set_ylim(0, 92)
bx.set_aspect("equal"); bx.grid(alpha=0.25)
bx.set_xlabel("inches from the CELL's aim point (the robot's launch range)"); bx.set_ylabel("inches above the floor")
bx.set_title(f"Hood A from 34.5 (FIX_TIP, CLOSE Square), 39 (AUTO_HIVE), 52.5 (START, WALL Square), 74 in:\nPOLLEN (gold) at {el_p:.0f}°; NECTAR (dashed) bouncing e 0.30 and 0.55 at the same wheel speed (x: misses)",
             fontsize=10)
bx.invert_xaxis()

# ---- right bottom: the three candidates ----
rows = [["", "Face angle\n(off vertical)", "Top\n(in)", "Exit angle\nnominal (band)", "Speed kept\nby the bounce",
         "POLLEN may be\noff centre", "NECTAR still in at\nPOLLEN's speed if"]]
for name, (ph_, off_) in CANDIDATES.items():
    _, (xt_, zt_) = profile(ph_, off_)
    els = [bounce(ph_, e, m)[0] for e in E_RANGE for m in MU_RANGE]; srs = [bounce(ph_, e, m)[1] for e in E_RANGE for m in MU_RANGE]
    te = nectar_tolerance(ph_, "e", np.arange(0.1, 0.81, 0.025)); tm = nectar_tolerance(ph_, "mu", np.arange(0.05, 0.81, 0.025))
    rows.append([name.split()[0] + (" (build)" if name.startswith("A") else ""), f"{ph_:g}°", f"{cap_top(ph_, off_) / 25.4:.1f}",
                 f"{bounce(ph_, *POLLEN_NOMINAL)[0]:.0f}° ({min(els):.0f}–{max(els):.0f})", f"{min(srs):.0%}–{max(srs):.0%}",
                 f"±{off_:g} mm", f"e {te[0]:.2f}–{te[1]:.2f}, μ {tm[0]:.2f}–{tm[1]:.2f}"])
t = tx.table(cellText=rows[1:], colLabels=rows[0], loc="center", cellLoc="center")
t.auto_set_font_size(False); t.set_fontsize(9); t.scale(1, 2.3)
t.auto_set_column_width(list(range(len(rows[0]))))
for j in range(len(rows[0])): t[1, j].set_facecolor("#fbeaea")
tx.set_title("Candidates (assumed: POLLEN bounces e 0.45, μ 0.35; bands over e 0.3–0.6, μ 0.2–0.5)", fontsize=10)
plt.tight_layout(); plt.savefig("hood_design.png", dpi=105)
