"""hood_G_from_video.png: F against G in section, and both pieces at ONE wheel speed (the speed table's) on each.
Bounce calibrated to hood F's slow-motion video (POLLEN e 0.325, mu 0.25; NECTAR meeting the face 5 deg steeper than
drawn); NECTAR leaving the wheels 4% slower than POLLEN, the middle of what the video allows (0 to 8%)."""
import math, sys
import numpy as np, matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
from matplotlib.patches import Polygon
from shot_model import *
E, MU, TILT, DEFICIT, Z0 = 0.325, 0.25, 5.0, 0.04, 17.0
def face(lo, up, s345):
    sc = s345 + math.tan(math.radians(lo)) * 71
    return [(s345, 345), (sc, 416), (sc + math.tan(math.radians(up)) * 29.9, 445.9)]
HOODS = {'F': (15.5, 18.5), 'G': (15.5, 21.0)}
fig = plt.figure(figsize=(16, 8.5)); gs = fig.add_gridspec(2, 2, width_ratios=[1, 1.9])
a = fig.add_subplot(gs[:, 0])
for k, col in (('F', '#888'), ('G', '#c0392b')):
    lo, up = HOODS[k]; a.plot(*zip(*face(lo, up, -50.0)), color=col, lw=3, label=f'hood {k}: {lo:g}° under {up:g}°')
a.axhline(416, color='k', ls=':', lw=0.8); a.text(-58, 417.5, 'crease h 416 (same point on both)', fontsize=8)
a.axvline(0, color='k', lw=0.6, ls='-.'); a.text(1, 447, 'turret axis', fontsize=8)
a.axhline(445.9, color='#555', lw=0.6); a.text(-58, 447, 'lip h 445.9', fontsize=8)
a.axhspan(385, 410, xmin=0, xmax=0.22, color='#7b3fa0', alpha=0.15); a.text(-59, 395, 'NECTAR\n(unchanged)', color='#7b3fa0', fontsize=8)
a.axhspan(420, 445, xmin=0, xmax=0.22, color='#d4a000', alpha=0.18); a.text(-59, 428, 'POLLEN', color='#8a6d00', fontsize=8)
a.annotate('G lip 1.5 mm further forward:\nmore face for POLLEN', xy=face(15.5, 21, -50)[2], xytext=(-12, 430), fontsize=8, arrowprops=dict(arrowstyle='->'))
a.set_xlim(-60, 30); a.set_ylim(340, 452); a.set_aspect('equal'); a.grid(alpha=.3); a.legend(loc='lower right', fontsize=9)
a.set_xlabel('s, mm along the shot from the turret axis'); a.set_ylabel('h, mm above the floor'); a.set_title('F and G in section (turret at home)')
cell = [rocker_to_world(*q) for q in ((OPEN, FLOOR), (BACK, FLOOR), (BACK, ROOF), (OPEN, ROOF))]
def path(piece, R, v, el, dt=0.001):
    p = PIECES[piece]; k = drag_k(p); X = AIM_X + R; Z = Z0; vx = -v * math.cos(math.radians(el)); vz = v * math.sin(math.radians(el)); xs = [X]; zs = [Z]
    for _ in range(4000):
        s = math.hypot(vx, vz); vx += -k * s * vx * dt; vz += (-386.09 - k * s * vz) * dt; X += vx * dt; Z += vz * dt; xs.append(X); zs.append(Z)
        vv, ww = world_to_rocker(X, Z)
        if Z < 0 or (vv < OPEN and (ww < FLOOR + p['d'] / 2 or vv < BACK + p['d'] / 2)): break
    return np.array(xs) - AIM_X, np.array(zs)
for i, R in enumerate((40, 55)):
    b = fig.add_subplot(gs[i, 1])
    b.add_patch(Polygon([(x - AIM_X, z) for x, z in cell], closed=False, fill=False, ec='k', lw=2.5))
    b.axhspan(58, 60, color='#3a9a3a', alpha=0.12)
    for k, ls in (('F', ':'), ('G', '-')):
        lo, up = HOODS[k]; elP, srP = bounce(up, E, MU); elN, srN = bounce(lo + TILT, E, MU)
        wp = speed_window('POLLEN', R, Z0, elP, lo=150, hi=360, step=0.5); wn = speed_window('NECTAR', R, Z0, elN, lo=150, hi=360, step=0.5)
        # the table's one wheel speed: the middle of where both bands overlap, or between their middles
        bp = (wp[0] / srP, wp[1] / srP); bn = (wn[0] / srN / (1 - DEFICIT), wn[1] / srN / (1 - DEFICIT))
        wheel = (max(bp[0], bn[0]) + min(bp[1], bn[1])) / 2
        for pc, el, sr, f, col in (('POLLEN', elP, srP, 1.0, '#d4a000'), ('NECTAR', elN, srN, 1 - DEFICIT, '#7b3fa0')):
            v = wheel * sr * f; xs, zs = path(pc, R, v, el); ok = fly(pc, R, Z0, v, el)
            b.plot(xs, zs, color=col, ls=ls, lw=2, label=f'{k}: {pc} {el:.0f}° → {"in" if ok else "misses"}')
    b.set_xlim(-12, R + 3); b.set_ylim(10, 75); b.set_aspect('equal'); b.invert_xaxis(); b.grid(alpha=.3); b.legend(loc='lower left', fontsize=8, ncol=2)
    b.set_title(f'{R} in, one wheel speed for both pieces (dotted F, solid G)', fontsize=10)
plt.tight_layout(); plt.savefig('hood_G_from_video.png', dpi=100)
