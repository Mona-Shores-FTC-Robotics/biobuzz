"""Intake corner deflectors, first prototype (mentor, 8 Dec 2026): one printed wall at each front corner of the
intake, in place of the slanted plate that is zip-tied there today. It steers a POLLEN at the corner into the mouth
and ends in front of the star wheel, where the zip-tied plate ends.

    pip install cadquery
    python3 cad/intake-corner-deflector/parts.py    # writes deflector_*.* and gauge_*.* next to this file

Two shapes, to try against each other on the robot:

- right: the wedge. A 45 degree tip behind the corner wheel, and a rigid 45 degree fender IN FRONT of the outer strip
  of the corner wheel, held by a low strap that passes outboard of the wheel. The outer half of that wheel moves down,
  so a ball in the corner is pressed into the floor and the soft wheel folds over it; the fender meets that ball first
  and pushes it inward, onto the part of the wheel that sweeps the right way.
- left: plain. One shallow wall behind the corner wheel, nothing in front of it. The comparison.

Where the numbers come from. Robot frame, inches: +X forward, +Y left, +Z up, origin on the floor under the middle of
the drive axles. FROM_CAD values are read off cad/advantagescope/Robot_BIOBUZZ/model.glb (Onshape, read 31 Oct 2026).
ASSUMED values are not in that model: the corner wheels are placed from doc/corner-wheels.md's photo estimate, and
every screw position is a guess. Print the gauges first (README.md) and correct the ASSUMED block before a real print.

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
WHEEL_AXLE_U = 6.90           # corner wheel's axle, outboard of the centre line
WHEEL_BACK, WHEEL_FRONT = 9.05, 9.55   # its back and front faces (0.5 in wide)
WHEEL_R, WHEEL_AXLE_Z = 1.75, 1.80
WHEEL_GAP = 0.12              # air between any printed face and the wheel
FENDER_FRONT = 10.20          # the fender's tip; the CAD's foremost part is at 10.30, the 18 in cube's face at 10.43
STRAP_TOP = 0.95              # the strap passes outboard of the wheel below this height

# ---- the part (inches) ----
T = 0.25                      # wall thickness
Z0, Z1 = 0.40, 2.00           # wall's bottom and top edges off the floor; a POLLEN's middle is at 1.40
FENDER_Z1 = 2.20
END_U, END_F = 2.10, 6.86     # inner end of the wall, 0.4 in ahead of the star wheel's nubs
TIP = (8.45, WHEEL_BACK - WHEEL_GAP - T / 2)

# Wall centre lines, (u, f), tip first.
WEDGE = [TIP, (TIP[0] - 0.73, TIP[1] - 0.73), (5.10, RIGHT_CHANNEL_FRONT + 0.04 + T / 2), (4.60, 7.60), (END_U, END_F)]
PLAIN = [TIP, (5.10, FRAME_FRONT + 0.18 + T / 2), (END_U, END_F)]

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


def plate_tab(line, z0=Z0, z1=Z1, slots=True):
    """The tab on the outer wheel plate's outboard face, running forward into the wall."""
    u0, u1 = PLATE_OUT_FACE + 0.02, PLATE_OUT_FACE + 0.02 + T
    tab = slab([(u0, TAB_BACK), (u1, TAB_BACK), (u1, f_on(line, u1)), (u0, f_on(line, u0))], z0, z1)
    if slots:
        for z in SLOT_Z:
            cut = (cq.Workplane("YZ").workplane(offset=u0 - 0.1)
                   .center((SLOT_F0 + SLOT_F1) / 2, z).slot2D(SLOT_F1 - SLOT_F0 + M4, M4).extrude(T + 0.2))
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


def fender(z0=Z0, z1=FENDER_Z1, strap_top=STRAP_TOP, root_top=Z1):
    """The rigid 45 degree face ahead of the corner wheel's outer strip, and the strap that carries it."""
    f0 = WHEEL_FRONT + WHEEL_GAP
    # the strap clears the wheel's rim at its own top edge
    reach = WHEEL_AXLE_U + math.sqrt(WHEEL_R ** 2 - (WHEEL_AXLE_Z - strap_top) ** 2)
    s0 = reach + 0.10
    s1 = s0 + 0.22
    run = FENDER_FRONT - f0
    block = slab([(s1, FENDER_FRONT), (s1 - 0.20, FENDER_FRONT), (s1 - 0.20 - run + 0.03, f0 + 0.03),
                  (s1 - 0.20 - run + 0.03, f0), (s1, f0)], z0, z1)
    strap = slab([(s0, TIP[1] - T / 2), (s1, TIP[1] - T / 2), (s1, f0), (s0, f0)], z0, strap_top)
    # behind the wheel the strap is full height and runs into the wall's tip
    root = slab([(TIP[0], TIP[1] - T / 2), (s1, TIP[1] - T / 2), (s1, WHEEL_BACK - WHEEL_GAP),
                 (TIP[0], WHEEL_BACK - WHEEL_GAP)], z0, root_top)
    return block.union(strap).union(root), s1


def deflector(kind, gauge=False):
    line = WEDGE if kind == "wedge" else PLAIN
    z0, z1 = (0.0, 3.0 / IN) if gauge else (Z0, Z1)
    body = wall(line, z0, z1).union(plate_tab(line, z0, z1, slots=not gauge))
    widest = TIP[0] + T / 2
    if kind == "wedge":
        fz1, st = (z1, z1) if gauge else (FENDER_Z1, STRAP_TOP)
        fen, widest = fender(z0, fz1, st, z1)
        if gauge:   # the gauge shows the fender's outline but leaves the wheel's own footprint open
            fen = fen.cut(slab([(WHEEL_AXLE_U - WHEEL_R, WHEEL_BACK), (fender_strap_inner(), WHEEL_BACK),
                                (fender_strap_inner(), WHEEL_FRONT), (WHEEL_AXLE_U - WHEEL_R, WHEEL_FRONT)], z0, z1))
        body = body.union(fen)
    if gauge:
        # a lug that sits on the side rail's front inner corner, so the gauge has one place to go
        f_wall = f_on(line, RAIL_IN - 0.12)
        lug = slab([(RAIL_IN - 0.25, FRAME_FRONT - 0.70), (RAIL_IN, FRAME_FRONT - 0.70), (RAIL_IN, FRAME_FRONT),
                    (RAIL_OUT, FRAME_FRONT), (RAIL_OUT, f_on(line, RAIL_OUT)), (RAIL_IN - 0.25, f_wall)], z0, z1)
        body = body.union(lug)
    else:
        body = wall_holes(body, line)
    return body, widest


def fender_strap_inner():
    return WHEEL_AXLE_U + math.sqrt(WHEEL_R ** 2 - (WHEEL_AXLE_Z - STRAP_TOP) ** 2) + 0.10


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
    for name, kind, mirror in (("deflector_right_wedge", "wedge", False), ("deflector_left_plain", "plain", True)):
        body, widest = deflector(kind)
        print(f"{name}: widest point {widest:.2f} in from the centre line")
        write(name, to_mm(body, mirror))
        write(name.replace("deflector", "gauge"), to_mm(deflector(kind, gauge=True)[0], mirror))


if __name__ == "__main__":
    main()
