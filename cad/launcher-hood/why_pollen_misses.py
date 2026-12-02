"""First sketch (2 Dec 2026): why centred POLLEN leaves the hood. Reads Hood V59 and the flywheels from the 31 Oct
AdvantageScope model (cad/advantagescope). pip install trimesh matplotlib scipy; python3 why_pollen_misses.py"""
from cad_model import *
import matplotlib; matplotlib.use('Agg'); import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle, Circle, Polygon
from trimesh.intersections import mesh_plane
RP, RN = 71.1/2, 91.4/2
t = meshes('model_0.glb'); hood = [m for n, m in t.items() if 'Hood' in n][0]
segs = mesh_plane(hood, [0, 1, 0], [0, 0, 0])
face = np.array([(-48.0, 343), (-48.0, 352), (-46.8, 362), (-46.3, 368), (-43.9, 373.5), (-9.6, 426.6)])
def dist_to_face(px, pz):
    best = 1e9
    for a, b in zip(face[:-1], face[1:]):
        ab = b - a; tt = np.clip(((px - a[0]) * ab[0] + (pz - a[1]) * ab[1]) / (ab @ ab), 0, 1)
        q = a + tt * ab; best = min(best, np.hypot(px - q[0], pz - q[1]))
    return best
def first_contact(x0, r):
    for z in np.arange(267, 440, 0.25):
        if dist_to_face(x0, z) <= r: return z
cases = [('POLLEN before (20 mm toward hood)', -20, RP, '#b8860b', '--'),
         ('POLLEN centred', 0, RP, '#e0b000', '-'),
         ('NECTAR centred', 0, RN, '#7b3fa0', '-')]
fig, (ax, bx) = plt.subplots(1, 2, figsize=(16, 9.5), gridspec_kw=dict(width_ratios=[1.25, 1]))
ax.add_patch(Rectangle((-24.3, 219), 48.6, 96, fc='#3a9a3a', alpha=0.15, ec='#3a9a3a'))
ax.text(-24, 212, 'flywheel pinch (96 mm wheels, in front of / behind the page)', fontsize=8.5, color='#2a6a2a', va='top')
ax.axhline(267, color='#3a9a3a', lw=0.8, ls=':'); ax.text(-120, 270, 'axle line z 267: ball leaves straight up', fontsize=8.5, color='#2a6a2a')
for sgn in (-1, 1):
    ax.plot([sgn * 47, sgn * 47, sgn * 53.5, sgn * 55.5, sgn * 55.5], [240, 275, 289, 295, 321], color='#4a90c0', lw=2)
ax.text(58, 300, 'launch guide', fontsize=8.5, color='#4a90c0')
for sgm in segs: ax.plot(sgm[:, 0], sgm[:, 2], color='#c0392b', lw=1.2)
ax.add_patch(Polygon(np.vstack([face, [(-9.6, 432), (-56, 432), (-56, 343)]]), fc='#c0392b', alpha=0.15, ec='none'))
ax.plot(face[:, 0], face[:, 1], color='#c0392b', lw=3)
ax.text(-122, 440, 'Hood V59 (31 Oct CAD)\nface 31° off vertical', fontsize=10, color='#c0392b')
ax.axvline(0, color='k', lw=0.6, ls='-.')
ax.annotate('', xy=(110, 470), xytext=(50, 470), arrowprops=dict(arrowstyle='->', lw=2)); ax.text(50, 475, 'shot', fontsize=10)
for label, x0, r, col, ls in cases:
    zc = first_contact(x0, r)
    ax.plot([x0, x0], [267, zc], color=col, ls=':', lw=1)
    ax.add_patch(Circle((x0, zc), r, fill=False, ec=col, ls=ls, lw=2.2))
    ax.plot([x0], [zc], 'o', color=col, ms=4)
ax.text(-122, 395, 'balls drawn where they\nfirst touch the face', fontsize=9, color='#444')
ax.set_xlim(-125, 125); ax.set_ylim(205, 485); ax.set_aspect('equal'); ax.grid(alpha=0.3)
ax.set_xlabel('mm along the shot  (= along the wheel axles at turret home)'); ax.set_ylabel('mm above the floor')
ax.set_title('Side view through the column, turret at home', fontsize=12)
# right: the rule
zz = np.linspace(343, 426.6, 200)
xf = np.interp(zz, face[:, 1], face[:, 0])
bx.plot(-xf, zz, color='#c0392b', lw=3, label='V59 face: distance from column axis')
bx.plot(-xf + 27, zz, color='#c0392b', lw=2, ls='--', label='same face 27 mm further back (illustration)')
for label, x0, r, col, ls in cases:
    reach = r - x0
    bx.axvline(reach, color=col, ls=ls, lw=2)
    bx.text(reach + 0.8, 437, f'{label}\nreaches {reach:.0f} mm', fontsize=8.5, color=col, rotation=90, va='top')
bx.axvspan(RP, RN, color='#e0b000', alpha=0.10)
bx.text(RP + 0.7, 348, 'band only NECTAR\nreaches when centred', fontsize=8.5, color='#7a6000')
bx.set_xlim(0, 80); bx.set_ylim(335, 440); bx.grid(alpha=0.3)
bx.set_xlabel('mm from the column axis, back toward the hood'); bx.set_ylabel('mm above the floor')
bx.set_title('A ball touches the hood only where the face is left of its line', fontsize=11)
bx.legend(loc='lower right', fontsize=8.5)
plt.tight_layout(); plt.savefig('hood_why_pollen_misses.png', dpi=110)
for label, x0, r, col, ls in cases: print(label, first_contact(x0, r), 'reach', r - x0, 'overlap at lip', r - x0 - 9.6)
