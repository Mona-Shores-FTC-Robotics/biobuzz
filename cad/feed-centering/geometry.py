"""Launch guide v5: every dimension, and the profiles built from them. Pure Python (numpy, scipy), no CAD, so the
CAD build (parts.py), the leaf model (leaf_model.py) and the checks (verify.py) all read the same numbers.

Column frame, millimetres: z up the ball column (the turret's axis, the launcher export's datum along it), D across
the lane along the wheel axles (+D toward this guide), U from one flywheel toward the other. Heights that matter, from
the 30 Nov 2026 export: feeder axles z 6, the Simba feeders let go z ~60, the flywheels first grab a NECTAR's centre
at z ~103 and a POLLEN's at z ~132, flywheel midline z 150. The two M4 screws of the 3-hole channel on the guide's
outer face are at (U -8, z 46.4) and (U +16, z 46.4).
"""
import math

import numpy as np

# ---- the balls (the team's measurements)
NECTAR_D, NECTAR_MASS_KG = 91.4, 0.0413
POLLEN_D, POLLEN_MASS_KG = 71.1, 0.0249

# ---- the rigid bore
BORE_D = 95.0                # 1.8 mm a side for an undeformed NECTAR (v4: 94, 1.3 mm)
R_MID = BORE_D / 2
Z_BOTTOM = 31.5              # bottom of the extension: 1.5 mm above the two channels whose top edges are at z 30
R_ENTRY = 58.0               # funnel mouth radius at Z_BOTTOM
Z_FUNNEL_END = 100.0         # the funnel reaches R_MID here, before the flywheels grab a NECTAR (z ~103)
Z_STRAIGHT_END = 158.0       # R_MID to here, 8 mm past the midline
Z_FLARE_END = 172.0          # then a flare back out to v2's own bore
R_FLARE_END = 53.5

# ---- the guide's envelope (v2's, measured from the STEP)
D_OUTER = 60.0               # v2's flat outer face
D_OUTER_EXT = 60.0           # one flat outer face with v2 (the print's bed face). The 3-hole channel's face is at 59.95 in
                             # the export: a genuine 0.05 mm overlap, as v2's and the robot's v3 have, below print tolerance
D_INNER_LIMIT = 33.7
U_HALF = 49.6
R_V2_BORE = 57.0              # the fill inside v2's bore reaches past it, so they fuse with no hairline (v2: 55.4)

# ---- the leaf: its ball-side face as (z, D). A straight root in a slot buried behind the funnel's surface, a 1 mm lip
# of the funnel in front of it at the slot's mouth, then a ramp in to the hold, the hold, and an outward curl.
LEAF_W = 28.0                # along U
LEAF_TS = (1.0, 1.2)         # printed; 1.5 dropped: in leaf_model it about doubles a NECTAR's drag and stalls POLLEN
LEAF_T = 1.0                 # the one to start with (the leaf model's best)
Z_ROOT_BOTTOM = 49.5         # above the channel's M4 screws (their pilots reach up to z 48.05)
Z_MOUTH = 60.0               # where the leaf leaves its slot through the funnel's surface
LIP = 1.3                    # funnel wall left in front of the slot at the mouth
ROOT_SLOPE = 0.207           # dD/dz of the root line (it leans in going up, 11.7 degrees from vertical)
LEAF_ROOT_T = 3.0            # the root's thickness in the slot, every leaf
Z_TAPER = (57.0, 60.5)       # where the root thins to the leaf's thickness (inside the slot's top)
Z_HOLD, Z_HOLD_END = 120.0, 127.0
D_HOLD = 35.0                # resting opening between the two leaves 70.0 mm (POLLEN 71.1): see leaf_model.py and DESIGN
Z_TIP, D_TIP = 130.0, 36.0   # the curl's end (short: a longer curl swings into the pocket floor under a NECTAR)
SLOT_CLEAR = 0.15

# ---- the drop-and-slide lock: the leaf goes down the slot offset +SLIDE in U, then slides -SLIDE so a tab on its -U
# edge goes under a ledge; it drops STEP onto the slot's lower floor, so to come out it must be lifted STEP and slid
# back. Vertical forces alone cannot free it; nothing flexes.
SLIDE = 3.0
TAB_U = 3.0                  # the tab stands this far out from the leaf's -U edge
TAB_Z = 3.0                  # and is this long along z (from the root's bottom)
STEP = 1.0                   # the entry floor is this much higher than the locked floor
LEDGE_GAP = 1.2              # tab top to ledge, locked: room to lift STEP and slide back (0.2 spare)

# ---- the pocket the leaf swings back into
POCKET_U = (-15.5, 15.5 + SLIDE)   # widened on +U for the leaf's entry position
POCKET_D = 57.5
Z_POCKET_TOP = 143.0               # the pocket's roof ramps at 45 degrees from POCKET_D down to R_MID at this z

# ---- the 3-hole channel's screws: M4 x 6 into 3.3 mm pilots
SCREW_SPOTS = ((-8.0, 46.4), (16.0, 46.4))
PILOT_D = 3.3
PILOT_DEPTH = 5.0
CHANNEL_WEB = (60.0, 62.5)   # the channel's web, D (outer face of the web 62.5: the screw head bears there)
M4_LEN = 6.0                 # the screws to fit: tips reach D 62.5 - 6 = 56.5

COLUMN_ORIGIN_COLFRAME = (-21.3, -95.4)   # the column's axis in the intermediate frame used to measure the export


def bore_radius(z):
    if z <= Z_BOTTOM:
        return R_ENTRY
    if z <= Z_FUNNEL_END:
        t = (Z_FUNNEL_END - z) / (Z_FUNNEL_END - Z_BOTTOM)
        return R_MID + (R_ENTRY - R_MID) * t * t
    if z <= Z_STRAIGHT_END:
        return R_MID
    if z <= Z_FLARE_END:
        t = (z - Z_STRAIGHT_END) / (Z_FLARE_END - Z_STRAIGHT_END)
        return R_MID + (R_FLARE_END - R_MID) * t * t
    return R_FLARE_END


D_MOUTH = bore_radius(Z_MOUTH) + LIP + SLOT_CLEAR


def d_root(z):
    """The root's ball-side face line, in the slot (and extended)."""
    return D_MOUTH + (Z_MOUTH - z) * ROOT_SLOPE


# the leaf's shape past the mouth: it lies along the funnel and bore, WALL_GAP behind their surface (out of a NECTAR's
# reach while the NECTAR coasts between the feeders and the flywheels), until Z_IN, then ramps in to the hold
WALL_GAP = 1.0
Z_IN = 95.0


def leaf_face_points(n=200, z_in=None, z_hold=None, d_hold=None, z_hold_end=None, z_tip=None, d_tip=None,
                     wall_gap=None):
    """(z, D) along the leaf's ball-side face, root to tip: straight in the slot, along the wall, a smooth ramp in,
    the hold, the curl. Keyword arguments override the design's values (the leaf model's search uses them)."""
    from scipy.interpolate import PchipInterpolator
    z_in = Z_IN if z_in is None else z_in
    z_hold = Z_HOLD if z_hold is None else z_hold
    d_hold = D_HOLD if d_hold is None else d_hold
    z_hold_end = Z_HOLD_END if z_hold_end is None else z_hold_end
    z_tip = Z_TIP if z_tip is None else z_tip
    d_tip = D_TIP if d_tip is None else d_tip
    gap = WALL_GAP if wall_gap is None else wall_gap
    wall = lambda z: bore_radius(z) + gap
    zs = [Z_MOUTH]
    for z in np.linspace(Z_MOUTH + 4, z_in, 6):
        zs.append(z)
    ds = [D_MOUTH] + [min(D_MOUTH, wall(z)) for z in zs[1:]]
    zs += [z_hold, z_hold_end, z_hold_end + 0.45 * (z_tip - z_hold_end), z_tip]
    ds += [d_hold, d_hold, d_hold + 0.25 * (d_tip - d_hold), d_tip]
    f = PchipInterpolator(zs, ds)
    z = np.linspace(Z_ROOT_BOTTOM, z_tip, n)
    d = np.where(z <= Z_MOUTH, d_root(z), f(np.maximum(z, Z_MOUTH)))
    return np.stack([z, d], 1)


def leaf_thickness(z, t):
    a, b = Z_TAPER
    if z <= a:
        return LEAF_ROOT_T
    if z >= b:
        return t
    f = (z - a) / (b - a)
    return LEAF_ROOT_T + (t - LEAF_ROOT_T) * (3 * f * f - 2 * f ** 3)


def leaf_outline(t, pts=None):
    """The leaf's outline in the (D, z) plane: face points, then the back offset along the normal by the thickness."""
    p = leaf_face_points() if pts is None else pts
    zd = np.array([(d, z) for z, d in p])
    tang = np.gradient(zd, axis=0)
    tang /= np.linalg.norm(tang, axis=1)[:, None]
    normal = np.stack([tang[:, 1], -tang[:, 0]], 1)
    normal *= np.sign(normal[:, 0])[:, None]
    tt = np.array([leaf_thickness(z, t) for z, d in p])
    back = zd + tt[:, None] * normal
    return zd, back, normal


def root_back(z):
    """The root's back face along the slot (the root's thickness is square to its slant)."""
    return d_root(z) + LEAF_ROOT_T * math.sqrt(1 + ROOT_SLOPE ** 2)
