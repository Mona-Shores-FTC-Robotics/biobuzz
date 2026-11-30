"""Nectar launch guide v3: the v2 guide extended down to the feeder wheels, a 94 mm bore at the flywheels' midline,
a funnel below it, and a sprung PETG leaf that centres a POLLEN. See README.md.

    pip install cadquery
    python3 cad/feed-centering/parts.py     # writes the .step/.stl/.3mf files next to this file

Built in the column frame: origin on the ball column's axis at the height of the launcher STEP's z = 0 for this
frame, +Z up the column (the turret's axis), +D outward toward this guide's side (along the wheel axles), U along
the line from one flywheel to the other. Millimetres. The v2 guide (nectar_launch_guide_v2_source.step, cut out of
"new fixed wheel launcher Copy 1 Copy 1.step", 30 Nov 2026) is in that assembly's coordinates; WORLD_FROM_COLUMN
maps the column frame into them, so the v3 STEP lands where v2 was when inserted at the assembly's origin.
"""
import math
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

# ---- the balls ----------------------------------------------------------------------------------------------------
NECTAR_D = 91.4              # the team's measurement (30 Nov 2026)
POLLEN_D = 71.1              # 2.80 in

# ---- the bore (radius from the column axis, by height). Heights in the launcher STEP's column frame: the feeder
# wheels' axles are at z 6, the flywheels' at z 150 (the midline), the v2 guide spans z 144.4..204.4.
BORE_D_AT_MIDLINE = 94.0     # the team's 93-95 mm: NECTAR +-1.3 mm. Change this one number to try 93 or 95
R_MID = BORE_D_AT_MIDLINE / 2
Z_BOTTOM = 30.0              # bottom of the extension (clear of everything below to z 26)
R_ENTRY = 60.0               # funnel mouth radius at Z_BOTTOM
Z_FUNNEL_END = 85.0          # funnel reaches R_MID here: 13 mm in over 55 mm, about 13 degrees
Z_STRAIGHT_END = 158.0       # R_MID from Z_FUNNEL_END to here, 8 mm past the midline
Z_FLARE_END = 172.0          # then flares back out to the v2 bore, so a ball squeezed by the wheels doesn't drag
R_FLARE_END = 53.5           # v2's own bore is about 53.3 at z 172; above Z_FLARE_END v2's surface is untouched

# ---- the v2 guide's footprint (measured from the STEP): flat outer face at D 60, ends at U +-49.6, nothing inside
# D 33.7 (the wheel stacks reach D 28.6 on the tighter side)
D_OUTER = 60.0
D_INNER_LIMIT = 33.7
U_HALF = 49.6
R_V2_BORE = 55.6             # a hair over v2's 55.4 so the fill meets its bore cleanly

# ---- the POLLEN leaf ------------------------------------------------------------------------------------------------
LEAF_T = 1.5                 # PETG. 1.2 / 1.5 / 1.8 are printed as variants: about 0.035 / 0.07 / 0.12 N per mm at the tip
LEAF_W = 28.0
LEAF_T_HEAD_W = 40.0         # the T at the root: its shoulders take the ball's upward drag
LEAF_T_HEAD_LEN = 6.0
Z_LEAF_ROOT = 30.0           # the leaf's bottom end, in its slot
Z_LEAF_EXIT = 52.0           # where it leaves the slot into the pocket (above the two M4 screws below)
D_LEAF_EXIT = 47.1           # its inner face there
Z_LEAF_TIP = 132.0           # POLLEN is first gripped by the flywheels at about z 132 (centre), NECTAR at about 103
D_LEAF_TIP = 33.15           # inner face at the tip: a centred POLLEN (r 35.55) presses it 2.4 mm
POCKET_HALF_U = 15.5
POCKET_D = 52.0              # the leaf swings back into this; a NECTAR presses it to about 45.7 (back face 47.2)
Z_POCKET_TOP = 140.0
SLOT_CLEAR = 0.15            # per side
SET_SCREW_Z = 33.0           # M3 set screw from the outer face onto the leaf's root: tap a 2.5 mm hole. Under the
                             # 3-hole channel once fitted, so it must sit below the face: fit the leaves on the bench
# ---- the 3-hole lowside channel bolted flat on the outer face (D 60, z 30..78 in the export): its two M4 x 10 screws
# reach 7.5 mm into the guide. They hold its lower end, in heat-set inserts
INSERT_SPOTS = ((-8.0, 46.4), (16.0, 46.4))     # (U, z), measured from the export
INSERT_D = 5.6               # M4 heat-set insert hole (check the insert's own number)
INSERT_DEPTH = 7.5
SKIN = 2.0                   # plastic between the slot and the ball side, below Z_LEAF_EXIT
BOSS_HALF_U = 22.0

# ---- placement: column frame -> launcher STEP coordinates (from the STEP: turret-bearing axis, wheel axles) --------
COLUMN_ORIGIN_COLFRAME = (-21.3, -95.4)   # the column's axis in the intermediate frame used to measure
ROWS = None


def _frame():
    import numpy as np
    up = np.array([0.915, 0.319, -0.247]); up /= np.linalg.norm(up)
    ax = np.array([0.329, -0.944, 0.0]); ax -= up * (ax @ up); ax /= np.linalg.norm(ax)
    along = np.cross(ax, up)
    return np.vstack([along, ax, up])     # rows: U, D, Z expressed in world coordinates


def world_location():
    """world_from_column for the v2 guide on the +D side (the one away from the turret's encoder side)."""
    import numpy as np
    R = _frame()
    t = R.T @ np.array([COLUMN_ORIGIN_COLFRAME[0], COLUMN_ORIGIN_COLFRAME[1], 0.0])
    plane = cq.Plane(origin=tuple(t), xDir=tuple(R[0]), normal=tuple(R[2]))
    return cq.Location(plane)


def to_world(shape):
    return shape.moved(world_location())


def to_column(shape):
    return shape.moved(world_location().inverse)


def d_leaf(z):
    return D_LEAF_EXIT + (z - Z_LEAF_EXIT) * (D_LEAF_TIP - D_LEAF_EXIT) / (Z_LEAF_TIP - Z_LEAF_EXIT)


LEAF_ANGLE = math.degrees(math.atan((D_LEAF_EXIT - D_LEAF_TIP) / (Z_LEAF_TIP - Z_LEAF_EXIT)))


def bore():
    pts = [(0, Z_BOTTOM - 5), (R_ENTRY, Z_BOTTOM - 5), (R_ENTRY, Z_BOTTOM), (R_MID, Z_FUNNEL_END),
           (R_MID, Z_STRAIGHT_END), (R_FLARE_END, Z_FLARE_END), (R_FLARE_END, Z_FLARE_END + 0.01), (0, Z_FLARE_END + 0.01)]
    return cq.Workplane("XZ").polyline(pts).close().revolve(360, (0, 0, 0), (0, 1, 0))


def box(u0, u1, d0, d1, z0, z1):
    return cq.Workplane().box(u1 - u0, d1 - d0, z1 - z0, centered=False).translate((u0, d0, z0))


def dz_prism(pts_dz, half_u):
    """A prism from a polygon in the (D, Z) plane, U from -half_u to +half_u."""
    return (cq.Workplane("YZ").polyline(pts_dz).close().extrude(2 * half_u).translate((-half_u, 0, 0)))


def pocket():
    """Room for the leaf to swing back. Its roof ramps at 45 degrees into the rigid ring, so nothing faces a ball."""
    return dz_prism([(0, Z_LEAF_EXIT), (POCKET_D, Z_LEAF_EXIT), (POCKET_D, Z_POCKET_TOP - (POCKET_D - R_MID)),
                     (R_MID, Z_POCKET_TOP), (0, Z_POCKET_TOP)], POCKET_HALF_U)


def boss():
    """The block that holds the leaf's root, below the pocket. Its ball-side face continues the leaf's line, SKIN
    inboard of it, so the leaf leaves the slot with a step away from the ball, never toward it."""
    return dz_prism([(d_leaf(Z_BOTTOM) - SKIN, Z_BOTTOM), (D_OUTER, Z_BOTTOM), (D_OUTER, Z_LEAF_EXIT),
                     (d_leaf(Z_LEAF_EXIT) - SKIN, Z_LEAF_EXIT)], BOSS_HALF_U)


def shell():
    """The extension's body below v2 and the fill inside v2's bore, before the bore is cut."""
    body = box(-U_HALF, U_HALF, D_INNER_LIMIT, D_OUTER, Z_BOTTOM, 144.4 + 0.2)
    ring = (cq.Workplane().circle(R_V2_BORE).extrude(Z_FLARE_END - 144.0).translate((0, 0, 144.0))
            .intersect(box(-U_HALF, U_HALF, D_INNER_LIMIT, D_OUTER, 144.0, Z_FLARE_END)))
    return body.union(ring)


def slot_and_screw():
    lo, hi = Z_BOTTOM - 1, Z_LEAF_EXIT + 2
    def face(z, off):
        return d_leaf(z) + off
    narrow = dz_prism([(face(lo, -SLOT_CLEAR), lo), (face(lo, LEAF_T + SLOT_CLEAR), lo),
                       (face(hi, LEAF_T + SLOT_CLEAR), hi), (face(hi, -SLOT_CLEAR), hi)], LEAF_W / 2 + SLOT_CLEAR)
    zt = Z_LEAF_ROOT + LEAF_T_HEAD_LEN
    head = dz_prism([(face(lo, -SLOT_CLEAR), lo), (face(lo, LEAF_T + SLOT_CLEAR), lo),
                     (face(zt, LEAF_T + SLOT_CLEAR), zt), (face(zt, -SLOT_CLEAR), zt)], LEAF_T_HEAD_W / 2 + SLOT_CLEAR)
    screw = (cq.Workplane("XZ").circle(1.25).extrude(-(D_OUTER + 1 - d_leaf(SET_SCREW_Z)))
             .translate((0, d_leaf(SET_SCREW_Z), SET_SCREW_Z)))
    cut = narrow.union(head).union(screw)
    for u, z in INSERT_SPOTS:
        cut = cut.union(cq.Workplane("XZ").circle(INSERT_D / 2).extrude(-(INSERT_DEPTH + 1))
                        .translate((u, D_OUTER - INSERT_DEPTH, z)))
    return cut


def guide_v3(v2_world):
    """v2 + the shell, the new bore and the pocket cut through both, then the leaf's boss, then its slot and screw."""
    g = v2_world.fuse(to_world(shell().val()))
    g = g.cut(to_world(bore().val())).cut(to_world(pocket().val()))
    g = g.fuse(to_world(boss().val())).cut(to_world(slot_and_screw().val()))
    return g.clean()


def leaf(t=LEAF_T):
    """Printed flat. Length along the leaf from root to tip; the T head at the root."""
    length = (Z_LEAF_TIP - Z_LEAF_ROOT) / math.cos(math.radians(LEAF_ANGLE))
    head = LEAF_T_HEAD_LEN / math.cos(math.radians(LEAF_ANGLE))
    s = (cq.Workplane("XY").rect(LEAF_W, length - head, centered=(True, False)).extrude(t).translate((0, head, 0))
         .edges("|Z and >Y").fillet(6))
    h = cq.Workplane("XY").rect(LEAF_T_HEAD_W, head + 0.5, centered=(True, False)).extrude(t)
    return s.union(h)


def column_to_print(shape):
    """Outer face (D = D_OUTER) down on the bed."""
    return shape.moved(cq.Location(cq.Vector(0, 0, D_OUTER), cq.Vector(1, 0, 0), -90))


if __name__ == "__main__":
    src = cq.importers.importStep(os.path.join(HERE, "nectar_launch_guide_v2_source.step")).val()
    g = guide_v3(src)
    print("guide valid", g.isValid(), "solids", len(g.Solids()), "volume", round(g.Volume()))
    cq.exporters.export(cq.Workplane().add(g), os.path.join(HERE, "nectar_launch_guide_v3.step"))
    # print orientation: back into the column frame, then outer face down
    g_col = to_column(g)
    g_print = column_to_print(g_col)
    for ext in ("stl", "3mf"):
        cq.exporters.export(cq.Workplane().add(g_print), os.path.join(HERE, f"nectar_launch_guide_v3.{ext}"))
    cq.exporters.export(cq.Workplane().add(g_col), os.path.join(HERE, "nectar_launch_guide_v3_column_frame.step"))
    for t in (1.2, 1.5, 1.8):
        lf = leaf(t)
        name = f"pollen_leaf_{str(t).replace('.', 'p')}mm"
        for ext in ("step", "stl", "3mf"):
            cq.exporters.export(lf, os.path.join(HERE, f"{name}.{ext}"))
    print("leaf angle", round(LEAF_ANGLE, 2), "deg; leaf length", round((Z_LEAF_TIP - Z_LEAF_ROOT) / math.cos(math.radians(LEAF_ANGLE)), 1))
