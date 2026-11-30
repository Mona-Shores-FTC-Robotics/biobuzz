"""Nectar launch guide v3: the v2 guide extended down to the feeder wheels, with a curved funnel into a 94 mm bore just
below the flywheels' midline, then a curved flare. Centres a NECTAR; a POLLEN passes through untouched. See README.md.

    pip install cadquery
    python3 cad/feed-centering/parts.py     # writes the .step/.stl/.3mf files next to this file

Built in the column frame: origin on the ball column's axis, +Z up the column (the turret's axis), +D outward toward
this guide's side (along the wheel axles), U along the line from one flywheel to the other. Millimetres. The v2 guide
(nectar_launch_guide_v2_source.step, cut out of "new fixed wheel launcher Copy 1 Copy 1.step", 30 Nov 2026) is in
that assembly's coordinates; world_location() maps the column frame into them, so the v3 STEP lands where v2 was
when inserted at the assembly's origin.
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

NECTAR_D = 91.4              # the team's measurement (30 Nov 2026)

# ---- the bore (radius from the column axis, by height). Heights in the column frame: the feeder wheels' axles are
# at z 6, the flywheels' at z 150 (the midline); v2 spans z 144.4..204.4
BORE_D_AT_MIDLINE = 94.0     # the team's 93-95 mm: NECTAR +-1.3 mm. Change this one number to try 93 or 95
R_MID = BORE_D_AT_MIDLINE / 2
Z_BOTTOM = 30.0              # bottom of the extension (the CAD is clear below it to z 26)
R_ENTRY = 58.0               # funnel mouth radius at Z_BOTTOM (2 mm of lip left at the outer face)
Z_FUNNEL_END = 140.0         # funnel reaches R_MID here, 10 mm below the midline: 11 mm in over 110 mm
Z_STRAIGHT_END = 158.0       # R_MID from Z_FUNNEL_END to here, 8 mm past the midline
Z_FLARE_END = 172.0          # then flares back out to the v2 bore, so a ball squeezed by the wheels doesn't drag
R_FLARE_END = 53.5           # v2's own bore is about 53.3 at z 172; above Z_FLARE_END v2's surface is untouched
# The funnel and the flare are curves, not cones: each a parabola meeting the straight bore tangentially, so there is
# no corner. The funnel narrows fastest at its mouth (11 degrees) and eases to 0 at Z_FUNNEL_END; the flare leaves
# the bore the same way.

# ---- the v2 guide's footprint (measured from the STEP): flat outer face at D 60, ends at U +-49.6, nothing inside
# D 33.7 (the wheel stacks reach D 28.6 on the tighter side)
D_OUTER = 60.0
D_INNER_LIMIT = 33.7
U_HALF = 49.6
R_V2_BORE = 55.6             # a hair over v2's 55.4 so the fill meets its bore cleanly

# ---- the 3-hole lowside channel bolted flat on the outer face (D 60, z 30..78 in the export): its two M4 x 10 screws
# would reach 7.5 mm in, through the funnel's wall. Swap them for M4 x 6, self-tapping into pilot holes that stop
# PILOT_SKIN short of the funnel. They only steady the bottom end; v2's mounting holds the guide
SCREW_SPOTS = ((-8.0, 46.4), (16.0, 46.4))      # (U, z), measured from the export
PILOT_D = 3.3                # M4 self-tapping into PETG
PILOT_SKIN = 1.2

# ---- placement: column frame -> launcher STEP coordinates (from the STEP: turret-bearing axis, wheel axles) --------
COLUMN_ORIGIN_COLFRAME = (-21.3, -95.4)   # the column's axis in the intermediate frame used to measure


def _frame():
    import numpy as np
    up = np.array([0.915, 0.319, -0.247]); up /= np.linalg.norm(up)
    ax = np.array([0.329, -0.944, 0.0]); ax -= up * (ax @ up); ax /= np.linalg.norm(ax)
    along = np.cross(ax, up)
    return np.vstack([along, ax, up])     # rows: U, D, Z expressed in world coordinates


def world_location():
    """world_from_column, for the v2 guide on the +D side. The other side is the same part turned half a turn."""
    import numpy as np
    R = _frame()
    t = R.T @ np.array([COLUMN_ORIGIN_COLFRAME[0], COLUMN_ORIGIN_COLFRAME[1], 0.0])
    return cq.Location(cq.Plane(origin=tuple(t), xDir=tuple(R[0]), normal=tuple(R[2])))


def to_world(shape):
    return shape.moved(world_location())


def to_column(shape):
    return shape.moved(world_location().inverse)


def box(u0, u1, d0, d1, z0, z1):
    return cq.Workplane().box(u1 - u0, d1 - d0, z1 - z0, centered=False).translate((u0, d0, z0))


def bore_radius(z):
    if z <= Z_BOTTOM:
        return R_ENTRY
    if z <= Z_FUNNEL_END:
        t = (Z_FUNNEL_END - z) / (Z_FUNNEL_END - Z_BOTTOM)      # 1 at the mouth, 0 where it meets the bore
        return R_MID + (R_ENTRY - R_MID) * t * t
    if z <= Z_STRAIGHT_END:
        return R_MID
    if z <= Z_FLARE_END:
        t = (z - Z_STRAIGHT_END) / (Z_FLARE_END - Z_STRAIGHT_END)
        return R_MID + (R_FLARE_END - R_MID) * t * t
    return R_FLARE_END


def bore():
    """The bore as a solid of revolution about the column: the (radius, z) profile, its curves as splines."""
    n = 24
    def pts(z0, z1):
        return [(bore_radius(z0 + i * (z1 - z0) / n), z0 + i * (z1 - z0) / n) for i in range(n + 1)]
    funnel, flare = pts(Z_BOTTOM, Z_FUNNEL_END), pts(Z_STRAIGHT_END, Z_FLARE_END)
    wp = (cq.Workplane("XZ").moveTo(0, Z_BOTTOM - 5).lineTo(R_ENTRY, Z_BOTTOM - 5).lineTo(*funnel[0])
          .spline(funnel[1:], includeCurrent=True)
          .lineTo(*flare[0])
          .spline(flare[1:], includeCurrent=True)
          .lineTo(R_FLARE_END, Z_FLARE_END + 0.01).lineTo(0, Z_FLARE_END + 0.01).close())
    return wp.revolve(360, (0, 0, 0), (0, 1, 0))


def shell():
    """The extension's body below v2 and the fill inside v2's bore, before the bore is cut."""
    body = box(-U_HALF, U_HALF, D_INNER_LIMIT, D_OUTER, Z_BOTTOM, 144.4 + 0.2)
    ring = (cq.Workplane().circle(R_V2_BORE).extrude(Z_FLARE_END - 144.0).translate((0, 0, 144.0))
            .intersect(box(-U_HALF, U_HALF, D_INNER_LIMIT, D_OUTER, 144.0, Z_FLARE_END)))
    return body.union(ring)


def pilot_depth(u, z):
    """From the outer face to PILOT_SKIN short of the funnel, the pilot's own radius off to the side included."""
    r = bore_radius(z)
    return D_OUTER - (r * r - (abs(u) + PILOT_D / 2) ** 2) ** 0.5 - PILOT_SKIN


def pilots():
    cut = None
    for u, z in SCREW_SPOTS:
        depth = pilot_depth(u, z)
        c = cq.Workplane("XZ").circle(PILOT_D / 2).extrude(-(depth + 1)).translate((u, D_OUTER - depth, z))
        cut = c if cut is None else cut.union(c)
    return cut


def guide_v3(v2_world):
    """v2 + the shell, with the new bore and the screw pilots cut through both."""
    g = v2_world.fuse(to_world(shell().val()))
    return g.cut(to_world(bore().val())).cut(to_world(pilots().val())).clean()


def column_to_print(shape):
    """Outer face (D = D_OUTER) down on the bed."""
    return shape.moved(cq.Location(cq.Vector(0, 0, D_OUTER), cq.Vector(1, 0, 0), -90))


if __name__ == "__main__":
    src = cq.importers.importStep(os.path.join(HERE, "nectar_launch_guide_v2_source.step")).val()
    g = guide_v3(src)
    print("guide valid", g.isValid(), "solids", len(g.Solids()), "volume", round(g.Volume()))
    print("pilot depths", [round(pilot_depth(u, z), 1) for u, z in SCREW_SPOTS])
    cq.exporters.export(cq.Workplane().add(g), os.path.join(HERE, "nectar_launch_guide_v3.step"))
    g_col = to_column(g)
    cq.exporters.export(cq.Workplane().add(g_col), os.path.join(HERE, "nectar_launch_guide_v3_column_frame.step"))
    for ext in ("stl", "3mf"):
        cq.exporters.export(cq.Workplane().add(column_to_print(g_col)), os.path.join(HERE, f"nectar_launch_guide_v3.{ext}"))
