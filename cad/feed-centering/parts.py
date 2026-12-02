"""Nectar launch guide v4: the v2 guide extended down to the feeder wheels, with a curved funnel into a 94 mm bore that
centres a NECTAR before the flywheels grab it, and a pair of sprung PETG leaves that centre a POLLEN before they grab
it. Symmetric, so the centre stays the column's at every turret angle. See README.md.

    pip install cadquery
    python3 cad/feed-centering/parts.py     # writes the .step/.stl/.3mf files next to this file

Built in the column frame: origin on the ball column's axis, +Z up the column (the turret's axis), +D outward toward
this guide's side (along the wheel axles), U along the line from one flywheel to the other. Millimetres. The v2 guide
(nectar_launch_guide_v2_source.step, cut out of "new fixed wheel launcher Copy 1 Copy 1.step", 30 Nov 2026) is in
that assembly's coordinates; world_location() maps the column frame into them, so the STEP lands where v2 was when
inserted at the assembly's origin.

Heights that matter (from the 30 Nov export): feeder axles z 6, Simba feeders let go z ~60, the flywheels first grab
a NECTAR's centre at z ~103 and a POLLEN's at z ~132, flywheel midline z 150.
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

NECTAR_D = 91.4              # the team's measurement (30 Nov 2026)
POLLEN_D = 71.1

# ---- the bore (radius from the column axis, by height)
BORE_D_AT_MIDLINE = 94.0     # the team's 93-95 mm: NECTAR +-1.3 mm. Change this one number to try 93 or 95
R_MID = BORE_D_AT_MIDLINE / 2
Z_BOTTOM = 31.5              # bottom of the extension: 1.5 mm above the two channels whose top edges are at z 30
R_ENTRY = 58.0               # funnel mouth radius at Z_BOTTOM (2 mm of lip left at the outer face)
Z_FUNNEL_END = 100.0         # funnel reaches R_MID here, just before the flywheels grab a NECTAR (z ~103)
Z_STRAIGHT_END = 158.0       # R_MID to here, 8 mm past the midline
Z_FLARE_END = 172.0          # then flares back out to the v2 bore, so a ball squeezed by the wheels doesn't drag
R_FLARE_END = 53.5           # v2's own bore is about 53.3 at z 172; above Z_FLARE_END v2's surface is untouched
# The funnel and the flare are curves, not cones: each a parabola meeting the straight bore tangentially, so there is
# no corner. The funnel narrows fastest at its mouth and eases to 0 at Z_FUNNEL_END; the flare leaves the bore the
# same way.

# ---- the v2 guide's footprint (measured from the STEP): flat outer face at D 60, ends at U +-49.6, nothing inside
# D 33.7 (the wheel stacks reach D 28.6 on the tighter side)
D_OUTER = 60.0
D_INNER_LIMIT = 33.7
U_HALF = 49.6
R_V2_BORE = 55.6             # a hair over v2's 55.4 so the fill meets its bore cleanly

# ---- the POLLEN leaf: its ball-side face, as (z, D) points. Straight in its slot and up its ramp, then straight up
# the column at D_LEAF_HOLD (a centred POLLEN, r 35.55, presses each leaf 2 mm), then a short curl out at the tip.
# Printed standing on edge, so this profile is the print's footprint and the layers run along the leaf.
LEAF_T = 1.2                 # PETG. 1.0 / 1.2 / 1.5 printed as variants: about 0.05 / 0.08 / 0.16 N per mm
LEAF_W = 28.0                # along U
Z_LEAF_ROOT = Z_BOTTOM + 2.0 # the leaf's bottom end, resting on the slot's 2 mm floor (an eject can't push it out)
Z_LEAF_EXIT = 52.0           # where it leaves the slot into the pocket (above the two M4 screws below)
D_LEAF_EXIT = 49.0           # the root block's face, SKIN inside this, then clears a centred NECTAR by 1.3 mm
Z_LEAF_HOLD = 105.0          # centring done here...
D_LEAF_HOLD = 33.5
Z_LEAF_HOLD_END = 126.0      # ...held to here...
Z_LEAF_TIP = 132.0           # ...then the tip curls out, ending where the flywheels grab a POLLEN
D_LEAF_TIP = 37.0
POCKET_HALF_U = 15.5
POCKET_D = 53.0              # the leaf swings back into this; a NECTAR presses its face to about 45.7
Z_POCKET_TOP = 140.0
SLOT_CLEAR = 0.15            # per side
LEAF_ROOT_T = 3.0            # every leaf's root, in the slot, is this thick whatever the leaf: one snug slot fits all
LEAF_ROOT_TAPER = 5.0        # thinning from the root to the leaf over this much z, above the slot's mouth
# ---- the snap catch: leaves load from the top of the column (hood off) and click in; pulled up with pliers to change.
# A springy fin in the guide, beside the slot's -U wall, carries a bump that clicks into a notch in the leaf's -U edge.
# The fin is a thin wall attached only along its outer (D) edge, so it flexes in U; it stands upright as the guide
# prints (outer face down), so it needs no support, and the leaf's notch is cut from its top edge as the leaf prints.
FIN_T = 0.8                  # the fin's thickness in U
FIN_GAP = 1.2                # room behind it to flex into
FIN_Z0, FIN_Z1 = 38.0, 50.0  # its extent along the slot
FIN_END_GAP = 0.8            # the cuts freeing its two ends
FIN_TOP_GAP = 0.4            # the cut freeing its ball-side edge (the slot's skin bridges over it)
FIN_ROOT = 2.5               # it is attached this far beyond the slot's back face
BUMP = 0.6                   # how far the bump stands into the slot
BUMP_Z0, BUMP_Z1 = 42.0, 46.0  # its extent along z; its lower face 45 degrees (holds), upper 25 degrees (lets in)
BUMP_D = 2.5                 # its extent in D from the fin's free edge
NOTCH_CLEAR = 0.2
SKIN = 2.0                   # plastic between the slot and the ball side, below Z_LEAF_EXIT
BOSS_HALF_U = 22.0           # covers the slot and the catch's fin (to U -16.2)

# ---- the 3-hole lowside channel bolted flat on the outer face (D 60, z 30..78 in the export): its two M4 x 10 screws
# would reach 7.5 mm in. Swap them for M4 x 6, self-tapping into pilot holes. They only steady the bottom end
SCREW_SPOTS = ((-8.0, 46.4), (16.0, 46.4))      # (U, z), measured from the export
PILOT_D = 3.3
PILOT_DEPTH = 5.0            # stops at D 55, clear of the funnel and the leaf's slot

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


def dz_prism(pts_dz, half_u, u0=None, u1=None):
    """A prism from a polygon in the (D, Z) plane, U from -half_u to +half_u (or from u0 to u1)."""
    if u0 is None:
        u0, u1 = -half_u, half_u
    return cq.Workplane("YZ").polyline(pts_dz).close().extrude(u1 - u0).translate((u0, 0, 0))


# ---- the bore ---------------------------------------------------------------------------------------------------------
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


# ---- the leaf's line --------------------------------------------------------------------------------------------------
RAMP_SLOPE = (D_LEAF_HOLD - D_LEAF_EXIT) / (Z_LEAF_HOLD - Z_LEAF_EXIT)    # D per z, negative: leans in going up


def d_ramp(z):
    """The leaf's ball-side face on its straight root-and-ramp part, extended down through the slot."""
    return D_LEAF_EXIT + (z - Z_LEAF_EXIT) * RAMP_SLOPE


def leaf_face_points(n=120):
    """(z, D) along the leaf's ball-side face, root to tip, with the two bends rounded (a smooth spline through the
    key points, sampled), so the flexure has no sharp corner to crack at."""
    import numpy as np
    from scipy.interpolate import PchipInterpolator
    zs = [Z_LEAF_ROOT, Z_LEAF_EXIT, Z_LEAF_HOLD - 8, Z_LEAF_HOLD + 2, Z_LEAF_HOLD_END - 1, Z_LEAF_HOLD_END + 2, Z_LEAF_TIP]
    ds = [d_ramp(Z_LEAF_ROOT), D_LEAF_EXIT, d_ramp(Z_LEAF_HOLD - 8) + 0.6, D_LEAF_HOLD, D_LEAF_HOLD,
          D_LEAF_HOLD + 0.4, D_LEAF_TIP]
    f = PchipInterpolator(zs, ds)
    z = np.linspace(Z_LEAF_ROOT, Z_LEAF_TIP, n)
    d = f(z)
    d[z <= Z_LEAF_EXIT] = d_ramp(z[z <= Z_LEAF_EXIT])      # exactly straight in the slot
    return list(zip(z, d))


def leaf_thickness(z, t):
    """LEAF_ROOT_T in the slot, easing to t just above the slot's mouth."""
    if z <= Z_LEAF_EXIT:
        return LEAF_ROOT_T
    if z >= Z_LEAF_EXIT + LEAF_ROOT_TAPER:
        return t
    f = (z - Z_LEAF_EXIT) / LEAF_ROOT_TAPER
    return LEAF_ROOT_T + (t - LEAF_ROOT_T) * (3 * f * f - 2 * f ** 3)


def leaf_profile(t):
    """The leaf's outline in the (D, z) plane: the face, then the face offset outward along its normal by the leaf's
    thickness there (thick root, thin flexure)."""
    import numpy as np
    pts = leaf_face_points()
    p = np.array([(d, z) for z, d in pts])
    tt = np.array([leaf_thickness(z, t) for z, d in pts])
    tang = np.gradient(p, axis=0)
    tang /= np.linalg.norm(tang, axis=1)[:, None]
    normal = np.stack([tang[:, 1], -tang[:, 0]], axis=1)           # points to +D for a leaf rising in z
    normal *= np.sign(normal[:, 0])[:, None]
    back = p + tt[:, None] * normal
    return [tuple(x) for x in p] + [tuple(x) for x in back[::-1]]


# ---- the guide --------------------------------------------------------------------------------------------------------
def pocket():
    """Room for the leaf to swing back. Its roof ramps at 45 degrees into the rigid ring, so nothing faces a ball."""
    return dz_prism([(0, Z_LEAF_EXIT), (POCKET_D, Z_LEAF_EXIT), (POCKET_D, Z_POCKET_TOP - (POCKET_D - R_MID)),
                     (R_MID, Z_POCKET_TOP), (0, Z_POCKET_TOP)], POCKET_HALF_U)


def boss():
    """The block that holds the leaf's root, below the pocket. Its ball-side face continues the leaf's line, SKIN
    inboard of it, so the leaf leaves the slot with a step away from the ball, never toward it."""
    return dz_prism([(d_ramp(Z_BOTTOM) - SKIN, Z_BOTTOM), (D_OUTER, Z_BOTTOM), (D_OUTER, Z_LEAF_EXIT),
                     (d_ramp(Z_LEAF_EXIT) - SKIN, Z_LEAF_EXIT)], BOSS_HALF_U)


def shell():
    """The extension's body below v2 and the fill inside v2's bore, before the bore is cut."""
    body = box(-U_HALF, U_HALF, D_INNER_LIMIT, D_OUTER, Z_BOTTOM, 144.4 + 0.2)
    ring = (cq.Workplane().circle(R_V2_BORE).extrude(Z_FLARE_END - 144.0).translate((0, 0, 144.0))
            .intersect(box(-U_HALF, U_HALF, D_INNER_LIMIT, D_OUTER, 144.0, Z_FLARE_END)))
    return body.union(ring)


def slot_screws_pilots():
    lo, hi = Z_BOTTOM - 1, Z_LEAF_EXIT + 0.5
    def face(z, off):
        return d_ramp(z) + off
    # the root's thickness is square to its slanted line; across D it is wider by 1 / cos(slant)
    root_d = LEAF_ROOT_T * (1 + RAMP_SLOPE ** 2) ** 0.5
    def slab(z0, z1, u0, u1):
        return dz_prism([(face(z0, -SLOT_CLEAR), z0), (face(z0, root_d + SLOT_CLEAR), z0),
                         (face(z1, root_d + SLOT_CLEAR), z1), (face(z1, -SLOT_CLEAR), z1)], None, u0, u1)
    c = SLOT_CLEAR
    cut = slab(Z_LEAF_ROOT, hi, -LEAF_W / 2 - c, LEAF_W / 2 + c)
    cut = cut.union(fin_cuts())
    for u, z in SCREW_SPOTS:
        cut = cut.union(cq.Workplane("XZ").circle(PILOT_D / 2).extrude(-(PILOT_DEPTH + 1))
                        .translate((u, D_OUTER - PILOT_DEPTH, z)))
    return cut




def _between(z0, z1, front_off, back_off, u0, u1):
    """A prism between two lines parallel to the leaf's root line (offsets in D from d_ramp), z0..z1, U u0..u1."""
    return dz_prism([(d_ramp(z0) + front_off, z0), (d_ramp(z0) + back_off, z0),
                     (d_ramp(z1) + back_off, z1), (d_ramp(z1) + front_off, z1)], None, u0, u1)


def _root_d():
    return LEAF_ROOT_T * (1 + RAMP_SLOPE ** 2) ** 0.5


def fin_cuts():
    """The cuts that free the catch's fin: behind it, at its two ends, and along its ball-side edge."""
    c = SLOT_CLEAR
    w = LEAF_W / 2 + c                                  # the slot's -U wall is at -w
    front, attach = -c, _root_d() + c + FIN_ROOT
    behind = _between(FIN_Z0 - FIN_END_GAP, FIN_Z1 + FIN_END_GAP, front, attach, -w - FIN_T - FIN_GAP, -w - FIN_T)
    ends = (_between(FIN_Z0 - FIN_END_GAP, FIN_Z0, front, attach, -w - FIN_T - FIN_GAP, -w)
            .union(_between(FIN_Z1, FIN_Z1 + FIN_END_GAP, front, attach, -w - FIN_T - FIN_GAP, -w)))
    top = _between(FIN_Z0, FIN_Z1, front, front + FIN_TOP_GAP, -w - FIN_T - FIN_GAP, -w)
    return behind.union(ends).union(top)


def bump():
    """The catch's bump, on the fin's slot-side face near its free edge. Seen along D: its lower face at 45 degrees
    (a leaf pulled up must push the fin aside: it holds), its upper face at 25 degrees (a leaf pushed down slides in)."""
    import math
    c = SLOT_CLEAR
    w = LEAF_W / 2 + c
    lo = BUMP_Z0 + BUMP / math.tan(math.radians(45))
    hi = BUMP_Z1 - BUMP / math.tan(math.radians(25))
    prof = cq.Workplane("XZ").polyline([(-w - 0.01, BUMP_Z0), (-w + BUMP, lo), (-w + BUMP, hi), (-w - 0.01, BUMP_Z1)]).close()
    solid = prof.extrude(-80).translate((0, -10, 0))      # along +D, wide, then trimmed to the fin's band
    band = _between(BUMP_Z0 - 1, BUMP_Z1 + 1, -c + FIN_TOP_GAP, -c + FIN_TOP_GAP + BUMP_D, -w - 1, -w + BUMP + 1)
    return solid.intersect(band)


def pilots():
    cut = None
    for u, z in SCREW_SPOTS:
        c = cq.Workplane("XZ").circle(PILOT_D / 2).extrude(-(PILOT_DEPTH + 1)).translate((u, D_OUTER - PILOT_DEPTH, z))
        cut = c if cut is None else cut.union(c)
    return cut


def guide(v2_world, leaves=True):
    """v2 + the shell, the bore and the pocket cut through both, then the leaf's boss, then its slot and screws.
    Without leaves: no pocket, boss or slot, just the bore and the channel screws' pilots (the fallback)."""
    g = v2_world.fuse(to_world(shell().val())).cut(to_world(bore().val()))
    if not leaves:
        return g.cut(to_world(pilots().val())).clean()
    g = g.cut(to_world(pocket().val()))
    g = g.fuse(to_world(boss().val())).cut(to_world(slot_screws_pilots().val()))
    g = g.fuse(to_world(bump().val()))
    return g.clean()


# ---- the leaf ---------------------------------------------------------------------------------------------------------
def leaf_in_place(t=LEAF_T):
    """The leaf where it sits in the guide, column frame: its profile extruded along U, the catch's notch in its -U
    edge."""
    body = cq.Workplane("YZ").polyline(leaf_profile(t)).close().extrude(LEAF_W).translate((-LEAF_W / 2, 0, 0))
    notch = _between(BUMP_Z0 - NOTCH_CLEAR, BUMP_Z1 + NOTCH_CLEAR, -1, _root_d() + 1,
                     -LEAF_W / 2 - 1, -LEAF_W / 2 + BUMP - SLOT_CLEAR + NOTCH_CLEAR)
    return body.cut(notch)


def leaf_to_print(shape):
    """Standing on edge: U becomes the print's height (the +U edge on the bed, the notched -U edge on top), the (D, z)
    profile its footprint."""
    s = shape.moved(cq.Location(cq.Vector(0, 0, 0), cq.Vector(0, 1, 0), 90))
    bb = s.BoundingBox()
    return s.moved(cq.Location(cq.Vector(-bb.xmin, -bb.ymin, -bb.zmin)))


def column_to_print(shape):
    """Outer face (D = D_OUTER) down on the bed."""
    return shape.moved(cq.Location(cq.Vector(0, 0, D_OUTER), cq.Vector(1, 0, 0), -90))


if __name__ == "__main__":
    src = cq.importers.importStep(os.path.join(HERE, "nectar_launch_guide_v2_source.step")).val()
    for leaves, name in ((False, "nectar_launch_guide_v4_no_leaves"),):
        g = guide(src, leaves)
        print(name, "valid", g.isValid(), "solids", len(g.Solids()))
        cq.exporters.export(cq.Workplane().add(g), os.path.join(HERE, f"{name}.step"))
        for ext in ("stl", "3mf"):
            cq.exporters.export(cq.Workplane().add(column_to_print(to_column(g))), os.path.join(HERE, f"{name}.{ext}"))
    g = guide(src)
    print("guide valid", g.isValid(), "solids", len(g.Solids()), "volume", round(g.Volume()))
    cq.exporters.export(cq.Workplane().add(g), os.path.join(HERE, "nectar_launch_guide_v4.step"))
    g_col = to_column(g)
    for ext in ("stl", "3mf"):
        cq.exporters.export(cq.Workplane().add(column_to_print(g_col)), os.path.join(HERE, f"nectar_launch_guide_v4.{ext}"))
    for t in (1.0, 1.2, 1.5):
        lf = leaf_in_place(t).val()
        name = f"pollen_leaf_{str(t).replace('.', 'p')}mm"
        if t == LEAF_T:
            cq.exporters.export(cq.Workplane().add(to_world(lf)), os.path.join(HERE, "pollen_leaf_in_place.step"))
        for ext in ("step", "stl", "3mf"):
            cq.exporters.export(cq.Workplane().add(leaf_to_print(lf)), os.path.join(HERE, f"{name}.{ext}"))
