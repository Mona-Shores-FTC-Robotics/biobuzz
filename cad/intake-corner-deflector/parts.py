"""Intake corner deflectors, first prototype (mentor, 8 Dec 2026): one printed wall at each front corner of the
intake, in place of the slanted plate that is zip-tied there today. It steers a POLLEN at the corner into the mouth
and ends in front of the star wheel, where the zip-tied plate ends.

    pip install cadquery
    python3 cad/intake-corner-deflector/parts.py    # writes deflector_*.* and gauge_*.* next to this file

One shape, mirrored for the two corners, and as simple as it can be: a straight wall from the outer wheel plate's
front edge, behind the corner wheel, to in front of the star wheel, with a thin tab on the outer plate. Nothing goes
in front of the corner wheel or outboard of the tab (3 mm outside the plate): the corner wheels reach about as far
out as the plates, and the robot may not get wider.

Where the numbers come from. Robot frame, inches: +X forward, +Y left, +Z up, origin on the floor under the middle of
the drive axles. FROM_CAD values are read off cad/advantagescope/Robot_BIOBUZZ/model.glb (Onshape, read 31 Oct 2026).
ASSUMED values are not in that model: the corner wheels are placed from photos and the mentor's word, and every screw
position is a guess. Print the gauges first (README.md) and correct the ASSUMED block before a real print.

Each part is built in its corner's own frame: u = outboard from the robot's centre line, f = forward, z = up, inches,
then scaled to millimetres. That frame is the right corner's as seen from above; the left part is its mirror image.
"""
import math
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))
IN = 25.4

# ---- FROM_CAD (inches) ----
FRAME_FRONT = 7.57            # front of the drive wheels and of the side rails
RAIL_IN, RAIL_OUT = 4.87, 5.36  # side rail, at ball height (Z 0.95..2.86), runs up to FRAME_FRONT
PLATE_OUT_FACE = 7.72         # outer wheel plate's outboard face; its front edge is at FRAME_FRONT
STAR_U, STAR_F, STAR_R = 2.85, 4.71, 1.75   # star wheel axle and nub radius (3.5 in over the nubs)
RIGHT_CHANNEL_FRONT = 7.87    # the short channel ahead of the right drive wheel (Z 1.73 up), right side only
ROLLER_UNDERSIDE = 2.55

# ---- ASSUMED (inches): measure on the robot, then change here ----
WHEEL_BACK = 9.05             # corner wheel's back face; its rim reaches about as far out as the outer plate
WHEEL_GAP = 0.12              # air between the wall's tip and the wheel

# ---- the part (inches) ----
T = 0.25                      # wall thickness
TAB_T = 3.0 / 25.4            # the tab on the outer plate: all the wider the robot gets, each side
Z0, Z1 = 0.40, 2.00           # wall's bottom and top edges off the floor; a POLLEN's middle is at 1.40
END_U, END_F = 2.10, 6.86     # inner end of the wall, 0.4 in ahead of the star wheel's nubs
TAB_U0 = PLATE_OUT_FACE + 0.02
TIP = (TAB_U0 + TAB_T - T / 2, WHEEL_BACK - WHEEL_GAP - T / 2)

# Wall centre line, (u, f), tip first. The knee clears the side rail's end and the right side's short channel.
LINE = [TIP, (5.10, RIGHT_CHANNEL_FRONT + 0.10 + T / 2 - 0.02), (END_U, END_F)]

# Screws: M4 clearance. Slots along the outer plate, counterbored holes through the inner wall on the 8 mm grid.
M4 = 4.5 / IN
TAB_BACK = 6.75               # the tab lies on the plate's outboard face from here forward
SLOT_F0, SLOT_F1 = 6.90, 7.42
SLOT_Z = (1.02, 1.65)         # 16 mm apart, two rows of the plate's pattern
WALL_HOLES, WALL_HOLE_PITCH, WALL_HOLE_Z = 6, 8 / IN, 1.20
CBORE_D, CBORE_DEPTH = 8.2 / IN, 3.0 / IN


def slab(pts, z0, z1):
    return cq.Workplane("XY").workplane(offset=z0).polyline(pts).close().extrude(z1 - z0)


def wall(line, z0=Z0, z1=Z1):
    """A wall of thickness T along a centre line, with round joints and ends so a ball never meets a corner."""
    out = None
    for (a, b) in zip(line, line[1:]):
        d = math.hypot(b[0] - a[0], b[1] - a[1])
        n = (-(b[1] - a[1]) / d * T / 2, (b[0] - a[0]) / d * T / 2)
        seg = slab([(a[0] + n[0], a[1] + n[1]), (b[0] + n[0], b[1] + n[1]),
                    (b[0] - n[0], b[1] - n[1]), (a[0] - n[0], a[1] - n[1])], z0, z1)
        out = seg if out is None else out.union(seg)
    for p in line:
        out = out.union(cq.Workplane("XY").workplane(offset=z0).center(*p).circle(T / 2).extrude(z1 - z0))
    return out


def f_on(line, u):
    for (a, b) in zip(line, line[1:]):
        if min(a[0], b[0]) <= u <= max(a[0], b[0]):
            return a[1] + (b[1] - a[1]) * (u - a[0]) / (b[0] - a[0])
    raise ValueError(u)


def plate_tab(z0=Z0, z1=Z1, slots=True):
    """The thin tab on the outer wheel plate's outboard face, running forward into the wall's tip."""
    u0, u1 = TAB_U0, TAB_U0 + TAB_T
    tab = slab([(u0, TAB_BACK), (u1, TAB_BACK), (u1, TIP[1]), (u0, TIP[1])], z0, z1)
    if slots:
        for z in SLOT_Z:
            cut = (cq.Workplane("YZ").workplane(offset=u0 - 0.1)
                   .center((SLOT_F0 + SLOT_F1) / 2, z).slot2D(SLOT_F1 - SLOT_F0 + M4, M4).extrude(TAB_T + 0.2))
            tab = tab.cut(cut)
    return tab


def wall_holes(body, line):
    """Counterbored M4 holes through the inner stretch of the wall, heads sunk on the ball side."""
    a, b = line[-2], line[-1]
    d = math.hypot(b[0] - a[0], b[1] - a[1])
    t = ((b[0] - a[0]) / d, (b[1] - a[1]) / d)
    n = (t[1], -t[0])      # the normal that points forward (the line runs inboard)
    mid = ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2)
    for i in range(WALL_HOLES):
        s = (i - (WALL_HOLES - 1) / 2) * WALL_HOLE_PITCH
        c = cq.Vector(mid[0] + t[0] * s, mid[1] + t[1] * s, WALL_HOLE_Z)
        plane = cq.Plane(origin=c + cq.Vector(n[0], n[1], 0) * (T / 2), xDir=(t[0], t[1], 0), normal=(-n[0], -n[1], 0))
        body = body.cut(cq.Workplane(plane).circle(M4 / 2).extrude(T + 0.1))
        body = body.cut(cq.Workplane(plane).circle(CBORE_D / 2).extrude(CBORE_DEPTH))
    return body


def deflector(gauge=False):
    z0, z1 = (0.0, 3.0 / IN) if gauge else (Z0, Z1)
    body = wall(LINE, z0, z1).union(plate_tab(z0, z1, slots=not gauge))
    if gauge:
        # a lug that sits on the side rail's front inner corner, so the gauge has one place to go
        lug = slab([(RAIL_IN - 0.25, FRAME_FRONT - 0.70), (RAIL_IN, FRAME_FRONT - 0.70), (RAIL_IN, FRAME_FRONT),
                    (RAIL_OUT, FRAME_FRONT), (RAIL_OUT, f_on(LINE, RAIL_OUT)),
                    (RAIL_IN - 0.25, f_on(LINE, RAIL_IN - 0.25))], z0, z1)
        return body.union(lug)
    return wall_holes(body, LINE)


def to_mm(body, mirror):
    solid = body.val().scale(IN)
    wp = cq.Workplane("XY").add(solid)
    return wp.mirror("YZ") if mirror else wp


def write(name, wp):
    for ext in ("step", "stl", "3mf"):
        cq.exporters.export(wp, os.path.join(HERE, f"{name}.{ext}"))
    bb = wp.val().BoundingBox()
    print(f"{name}: {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm, {wp.val().Volume() / 1000:.1f} cm3")


def main():
    # clearances the shape depends on
    end_clear = math.hypot(END_U - STAR_U, END_F - STAR_F) - STAR_R - T / 2
    print(f"inner end to the star wheel's nubs: {end_clear:.2f} in")
    print(f"wall top {Z1:.2f} in, roller underside {ROLLER_UNDERSIDE:.2f} in")
    print(f"widest point {TAB_U0 + TAB_T:.2f} in from the centre line; the outer plate's face is at {PLATE_OUT_FACE:.2f}")
    for side, mirror in (("right", False), ("left", True)):
        write(f"deflector_{side}", to_mm(deflector(), mirror))
        write(f"gauge_{side}", to_mm(deflector(gauge=True), mirror))


if __name__ == "__main__":
    main()
