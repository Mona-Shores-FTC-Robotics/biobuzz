"""Draws rail_saddle.png: the pair of clips from above with the two beams and the balls, the clip on a rail, and how
it goes on and the sensors go in.

    pip install cadquery trimesh manifold3d matplotlib
    python3 cad/rail-beam-clip/rail_saddle.py && python3 cad/rail-beam-clip/render_saddle.py
"""
import math
import os
import sys

import cadquery as cq
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import trimesh

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "..", "beam-mount"))
from render import raster, show   # noqa: E402
sys.path.insert(0, HERE)
import rail_saddle as rs          # noqa: E402

HALF_GAP = 60.0                   # each rail's lane face from the lane's middle (31 Oct CAD: faces at Y +-60)
POLLEN_R, NECTAR_R = 35.5, 46.0
GREY, BLUE, BLACK, RED, GREEN, DARK = (0.72, 0.74, 0.78), (0.25, 0.45, 0.85), (0.15, 0.15, 0.15), \
    (0.9, 0.15, 0.15), (0.15, 0.65, 0.3), (0.35, 0.35, 0.38)


def mesh(wp):
    path = os.path.join(HERE, "_tmp.stl")
    cq.exporters.export(wp, path, tolerance=0.02, angularTolerance=0.2)
    m = trimesh.load(path)
    os.remove(path)
    return m


def gorail(z0=0.0, length=48.0):
    """An upright goRAIL in the clip's frame: X -12..12, Y 0..24, from Z z0 up."""
    r = cq.Workplane("XY").rect(24, 24).extrude(length)
    for ang in (0, 90, 180, 270):
        slot = (cq.Workplane("XY").center(0, 11).rect(8, 2.2).extrude(length)
                .union(cq.Workplane("XY").center(0, 9).rect(11, 2).extrude(length)))
        r = r.cut(slot.rotate((0, 0, 0), (0, 0, 1), ang))
    r = r.cut(cq.Workplane("XY").circle(7).extrude(length))
    return r.translate((0, 12, z0))


def below():
    """What hangs under the rail, roughly: the shaft, its spacer and the star wheel (sizes illustrative)."""
    shaft = cq.Workplane("XY").circle(4).extrude(-34).translate((0, 12, 0))
    spacer = cq.Workplane("XY").circle(5).extrude(-12).translate((0, 12, 0))
    wheel = cq.Workplane("XY").circle(43).extrude(-13).translate((0, 12, -13))
    return [(shaft, DARK), (spacer, GREY), (wheel, (0.92, 0.92, 0.9))]


def sensor(side, setback, dy=0.0):
    """One sensor in its pocket (side +1 front, -1 rear), pulled dy out toward the outboard side."""
    setback = setback + dy
    dz = -rs.DROP
    L = rs.layout()
    x0 = L["xp0"] + rs.FIT
    body = cq.Workplane("XY").box(rs.BODY_W, rs.BODY_T, rs.BODY_L, centered=False).translate(
        (x0, L["fy"] + setback, rs.FLOOR + rs.FIT + dz))
    led = cq.Workplane("XZ", origin=(0, L["fy"] + setback, 0)).center(L["led"][0], L["led"][1] + dz).circle(2.5).extrude(
        rs.LED_PROUD)
    wires = cq.Workplane("XY").workplane(offset=rs.FLOOR + rs.BODY_L + dz).center(L["led"][0], L["fy"] + setback + 5).rect(
        4, 1.4).extrude(24)
    parts = [(body, BLACK), (led, RED), (wires, (0.8, 0.1, 0.1))]
    return [(p.mirror("YZ") if side < 0 else p, c) for p, c in parts]


def arrow(p0, p1, r=0.9):
    v = cq.Vector(*p1) - cq.Vector(*p0)
    n = v.normalized()
    e = cq.Vector(*p1) - n * 5
    return cq.Workplane("XY").add(cq.Solid.makeCylinder(r, (e - cq.Vector(*p0)).Length, cq.Vector(*p0), n)
                                  .fuse(cq.Solid.makeCone(2.6 * r, 0, 5, e, n)))


def outline(ax, wp, z, to_robot, **kw):
    """The clip cut at height z, drawn in the robot's plan (to_robot maps the clip's (x, y) to the plot's)."""
    cut = wp.val().intersect(cq.Solid.makeBox(120, 80, 0.01, cq.Vector(-60, -20, z - 0.005)))
    for e in cut.Edges():
        pts = [to_robot(*e.positionAt(t / 10).toTuple()[:2]) for t in range(11)]
        ax.plot([p[0] for p in pts], [p[1] for p in pts], **kw)


def plan(ax):
    """From above, cut at the LEDs. Plot axes: robot Y across (left on the left), robot X up (front up), the
    rails' axis at X 0."""
    L = rs.layout()
    lz, lx = L["led"][1] - rs.DROP, L["led"][0]
    left = lambda x, y: (HALF_GAP + y, x)            # the left rail: lane face at Y +60, outboard is +Y  # noqa: E731
    right = lambda x, y: (-HALF_GAP - y, -x)         # the right rail: the clip turned half a turn        # noqa: E731
    for (to, clip, sb_front, sb_rear) in ((left, rs.rail_saddle(), rs.SETBACK, rs.SETBACK),
                                          (right, rs.rail_saddle(), rs.SETBACK, rs.SETBACK)):
        c = to(0, 12)
        ax.add_patch(plt.Rectangle((c[0] - 12, c[1] - 12), 24, 24, fc=GREY, ec="0.4", lw=0.8))
        ax.add_patch(plt.Circle(c, 4, fc="0.35"))
        outline(ax, clip, lz, to, color=BLUE, lw=1.6)
        for side, sb in ((1, sb_front), (-1, sb_rear)):
            a = to(side * (L["xp0"] + rs.FIT), L["fy"] + sb)
            b = to(side * (L["xp0"] + rs.FIT + rs.BODY_W), L["fy"] + sb + rs.BODY_T)
            ax.add_patch(plt.Rectangle((min(a[0], b[0]), min(a[1], b[1])), abs(a[0] - b[0]), abs(a[1] - b[1]), fc=BLACK))
    # the two beams (robot X = +lx is the front beam on both rails)
    for x, y_left, lab in ((lx, HALF_GAP + rs.SETBACK, "front beam"), (-lx, HALF_GAP + rs.SETBACK, "rear beam")):
        ax.plot([y_left, -HALF_GAP - rs.SETBACK], [x, x], color=RED, lw=1.4)
        ax.text(-HALF_GAP + 3, x + 2, lab, color=RED, fontsize=8)
    ax.add_patch(plt.Circle((0, 0), POLLEN_R, fill=False, ec="#c9a400", lw=1.8, label="POLLEN, mid-lane"))
    ax.add_patch(plt.Circle((0, 0), NECTAR_R, fill=False, ec="#7b3fc4", lw=1.8, label="NECTAR, mid-lane"))
    # a NECTAR hugging the left rail's rear corner, its centre INSIDE mm inside the rail's lane face
    for inside, ls in ((20.0, "--"), (0.0, ":")):
        cy = HALF_GAP - inside
        cx = -12.0 - math.sqrt(NECTAR_R ** 2 - inside ** 2)
        ax.add_patch(plt.Circle((cy, cx), NECTAR_R, fill=False, ec="#7b3fc4", lw=1.3, ls=ls,
                                label=f"NECTAR round the left rail's rear corner, its centre {inside:.0f} mm\ninside the rail's lane face"))
    ax.annotate("both sensors outboard,\nin line with the back wall", (HALF_GAP + rs.SETBACK + 4, 0),
                (HALF_GAP + 22, 48), fontsize=8, arrowprops=dict(arrowstyle="->", lw=0.8))
    ax.text(0, 66, "FRONT of the robot", ha="center", fontsize=9, color="0.3")
    ax.text(HALF_GAP + 12, 70, "LEFT rail", ha="center", fontsize=9)
    ax.text(-HALF_GAP - 12, 70, "RIGHT rail", ha="center", fontsize=9)
    ax.set_xlim(130, -130); ax.set_ylim(-110, 80); ax.set_aspect("equal"); ax.grid(True, lw=0.3)
    ax.set_xlabel("robot Y, mm (left on the left)"); ax.set_ylabel("mm ahead of the rails' axis")
    ax.legend(fontsize=7.5, loc="lower right")
    ax.set_title("From above, cut at the LEDs: the same clip on both rails, the sensors outboard,\nthe beams passing the rails' front and rear faces", fontsize=10)


def main():
    L = rs.layout()
    left_clip = rs.rail_saddle()
    fig = plt.figure(figsize=(17, 13))
    plan(fig.add_subplot(2, 2, 1))
    on = [(mesh(p), c) for p, c in [(gorail(), GREY), (left_clip, BLUE)] + below()
          + sensor(1, rs.SETBACK) + sensor(-1, rs.SETBACK)]
    show(fig.add_subplot(2, 2, 2), raster(on, 14, -70, size=620),
         "On a rail, seen from the lane: only the two thin arms are beside the rail;\nthe sensors look out from behind it")
    bench = [(mesh(p), c) for p, c in [(left_clip, BLUE)] + sensor(1, rs.SETBACK, 16) + sensor(-1, rs.SETBACK)
             + [(arrow((L["led"][0], 44, 11), (L["led"][0], 30, 11)), GREEN)]]
    show(fig.add_subplot(2, 2, 3), raster(bench, 40, 55, size=620),
         "1. On the bench: push each sensor in from the open back, LED end down,\nLED toward the lane, until the hook clicks over it")
    c = rs.RAIL_W / 2
    screws = [(cq.Workplane("XY").workplane(offset=-rs.FOOT_T - 2.8).center(x, c + rs.END_HOLES / 2).polygon(6, 7 / 0.866)
               .extrude(2.8), DARK) for x in (-rs.END_HOLES / 2, rs.END_HOLES / 2)]
    screws += [(q.translate((0, -rs.END_HOLES, 0)), col) for q, col in screws]
    shaft = [(cq.Workplane("XY").circle(4).extrude(-34).translate((0, 12, 0)), DARK),
             (cq.Workplane("XY").circle(5).extrude(-12).translate((0, 12, 0)), GREY)]
    under = [(mesh(p), c2) for p, c2 in [(gorail(), GREY), (left_clip, BLUE)] + shaft + screws
             + sensor(1, rs.SETBACK) + sensor(-1, rs.SETBACK)]
    show(fig.add_subplot(2, 2, 4), raster(under, -42, -75, size=620),
         "2. From below: star wheel and spacer off, slide the clip up over the shaft, up to\nfour M4 x 8 into the rail's end, then the spacer and wheel go back")
    fig.tight_layout()
    fig.savefig(os.path.join(HERE, "rail_saddle.png"), dpi=80)
    # how close a NECTAR wrapped round the rail's rear corner comes to the rear housing, by how far inside the
    # rail's lane face its centre stays (the housing's front corners, at the LED's height)
    for inside in (30.0, 20.0, 10.0, 0.0):
        cx, cy = -12.0 - math.sqrt(NECTAR_R ** 2 - inside ** 2), -inside       # clip frame: lane at -Y
        gap = min(math.hypot(px - cx, rs.SETBACK - cy) for px in (-L["xa"], -L["x_out"])) - NECTAR_R
        print(f"NECTAR's centre {inside:.0f} mm inside the lane face: {gap:+.1f} mm to the rear housing (negative: it hits)")


if __name__ == "__main__":
    main()
