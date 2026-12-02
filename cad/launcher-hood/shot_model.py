"""Side-view shot model for the turret hood: a piece leaves the flywheels straight up the column, bounces once off a
flat deflector, and flies to the raised CELL. Inches and seconds unless a name says mm. See README.md for every
assumption. python3 shot_model.py prints the tables the README quotes."""
import math
import numpy as np

G = 386.09
MM = 1 / 25.4
# ---- pieces (FieldSim: AndyMark masses; diameters: the team's NECTAR 91.4 mm, POLLEN 71.1 mm) ----
PIECES = {"POLLEN": dict(d=71.1 * MM, m=0.0249), "NECTAR": dict(d=91.4 * MM, m=0.0413)}
RHO, CD = 1.2, 0.45          # FieldSim's pickleball drag (placeholder there too)

def drag_k(p):
    """a = -k |v| v, per inch"""
    area = math.pi * (p["d"] * 0.0254 / 2) ** 2
    return 0.5 * RHO * CD * area / p["m"] * 0.0254

# ---- the CELL (HiveGeometry / FieldSim), in the vertical plane through the shot, robot on the +X side ----
PIVOT_Z, TILT = 43.95, math.radians(30)
BACK, OPEN = 18.84 / 2, 18.84 / 2 + 12.0
FLOOR = (53.5 - PIVOT_Z - OPEN * math.sin(TILT)) / math.cos(TILT)
ROOF = FLOOR + 14.0

def rocker_to_world(v, w):
    """v outward along the raised rocker, w across it; world X outward from the axle (toward the robot), Z up"""
    return v * math.cos(TILT) - w * math.sin(TILT), PIVOT_Z + v * math.sin(TILT) + w * math.cos(TILT)

def world_to_rocker(X, Z):
    z = Z - PIVOT_Z
    return X * math.cos(TILT) + z * math.sin(TILT), -X * math.sin(TILT) + z * math.cos(TILT)

AIM_X = rocker_to_world(OPEN - 2.5, FLOOR + 0.45 * 14.0)[0]   # FieldSim.aimPointFor: what "range" is measured to

# ---- launcher (31 Oct CAD): exit point above the floor at the bounce; range is from the turret axis ----
def fly(piece, range_in, exit_z_in, speed, elev_deg, exit_fwd_in=0.0, dt=0.0005):
    """True if the piece's centre enters the CELL opening and it is inside, below the roof, moving in."""
    p = PIECES[piece]; r = p["d"] / 2; k = drag_k(p)
    X = AIM_X + range_in - exit_fwd_in; Z = exit_z_in
    vx = -speed * math.cos(math.radians(elev_deg)); vz = speed * math.sin(math.radians(elev_deg))
    prev_v = world_to_rocker(X, Z)[0]
    for _ in range(int(3 / dt)):
        s = math.hypot(vx, vz)
        vx += -k * s * vx * dt; vz += (-G - k * s * vz) * dt
        X += vx * dt; Z += vz * dt
        v, w = world_to_rocker(X, Z)
        if prev_v >= OPEN > v:                          # crossing the opening plane, inward
            return FLOOR + r <= w <= ROOF - r
        if (Z < 10 and vz < 0) or X < -20: return False
        prev_v = v
    return False

def speed_window(piece, range_in, exit_z_in, elev_deg, lo=120, hi=420, step=0.5):
    ok = [s for s in np.arange(lo, hi, step) if fly(piece, range_in, exit_z_in, s, elev_deg)]
    return (min(ok), max(ok)) if ok else None

# ---- the bounce: rigid-body impact of a sphere on a flat plate (Brach / Cross model) ----
def bounce(phi_deg, e, mu, shell=True):
    """Piece rising straight up hits a flat face leaning phi from vertical over the column. Returns (elevation deg of
    the exit, speed ratio, spin). e: normal restitution; mu: sliding friction; the tangential impulse is capped where
    the contact point stops slipping (rolling), alpha = I/(m r^2): 2/3 for a thin shell (a holed ball), 2/5 solid."""
    a = 2 / 3 if shell else 2 / 5
    ph = math.radians(phi_deg)
    vn, vt = math.sin(ph), math.cos(ph)                 # into the face, along it (up the face)
    jn = (1 + e) * vn
    jt = min(mu * jn, vt * a / (1 + a))                 # slip stops at vt' = vt / (1 + a)
    vn2, vt2 = e * vn, vt - jt
    # face tangent t = (sin phi, cos phi) (up and forward), normal off the face n = (cos phi, -sin phi)
    x = vt2 * math.sin(ph) + vn2 * math.cos(ph)
    z = vt2 * math.cos(ph) - vn2 * math.sin(ph)
    return math.degrees(math.atan2(z, x)), math.hypot(x, z)

if __name__ == "__main__":
    print(f"aim point {AIM_X:.1f} in out from the axle; CELL floor w {FLOOR:.2f}, roof {ROOF:.2f}")
    print("\nbounce: exit elevation (deg) / speed ratio, thin shell")
    for phi in (10, 12.5, 15, 17.5, 20, 25, 31):
        row = []
        for e, mu in ((0.3, 0.2), (0.3, 0.5), (0.5, 0.2), (0.5, 0.5), (0.7, 0.3)):
            el, sr = bounce(phi, e, mu); row.append(f"{el:5.1f}/{sr:.2f}")
        print(f"phi {phi:5.1f}: " + "  ".join(row))

# ---- the hood candidates: a flat face leaning PHI from vertical, its bottom edge X_B mm behind the column axis at
# Z_B mm above the floor (just above the turret plate), long enough that a POLLEN up to POLLEN_OFF_MM off centre
# (away from the hood) still lands on the flat. Column frame of the 31 Oct CAD, turret at home.
X_B, Z_B, BACK_X = -50.0, 345.0, -55.8
POLLEN_OFF_MM = 8.0
# name: (face angle from vertical, deg; how far off centre, mm away from the hood, a POLLEN may be and still land on the flat)
# A is the steepest face whose top stays under 450 mm (17.7 in) while catching a POLLEN 4.5 mm off centre: steep enough
# that the shot is falling at the CELL from 34.5 in (RIGHT_AUTO_FIX_TIP, the CLOSE Square spots) across the bounce band.
CANDIDATES = {"A 11.5°": (11.5, 4.5), "B 15°": (15.0, 8.0), "C 10.5°": (10.5, 2.5)}
TABLE = [(35, 1495), (37, 1495), (39, 1495), (42, 1495), (45, 1500), (48, 1505), (51, 1520), (55, 1550), (58, 1590),
         (63, 1635), (67, 1755), (74, 1795)]

def contact_s(phi, r_mm, x0_mm):
    """distance up the face (mm, from its bottom edge) where a ball centred x0 first touches it"""
    ph = math.radians(phi)
    return (x0_mm - r_mm * math.cos(ph) - X_B) / math.sin(ph)

def face_length(phi, pollen_off_mm=POLLEN_OFF_MM):
    """long enough for a POLLEN pollen_off_mm off centre (away from the hood) to touch 8 mm or more below the top"""
    return math.ceil(contact_s(phi, 71.1 / 2, pollen_off_mm) + 8)

def exit_height_in(phi, r_mm, x0_mm=0.0):
    ph = math.radians(phi); s = contact_s(phi, r_mm, x0_mm)
    return (Z_B + s * math.cos(ph) + r_mm * math.sin(ph)) * MM

E_RANGE, MU_RANGE = (0.3, 0.45, 0.6), (0.2, 0.35, 0.5)
POLLEN_NOMINAL = (0.45, 0.35)

def evaluate(phi, ranges=(35, 42, 50, 58, 66, 74)):
    """Tune each range's speed for POLLEN at its nominal bounce (the middle of its window, as the table is), then
    fire every (e, mu) of either piece at that speed. Returns rows of (range, POLLEN in/9, NECTAR in/9)."""
    ep, mp = POLLEN_NOMINAL
    elp, srp = bounce(phi, ep, mp)
    zp = exit_height_in(phi, 71.1 / 2)
    rows = []
    for R in ranges:
        w = speed_window("POLLEN", R, zp, elp, step=0.5)
        if not w: rows.append((R, 0, 0)); continue
        wheel = (w[0] + w[1]) / 2 / srp            # speed off the wheels that the table would pick
        counts = []
        for piece, rmm in (("POLLEN", 71.1 / 2), ("NECTAR", 91.4 / 2)):
            n = 0
            for e in E_RANGE:
                for mu in MU_RANGE:
                    el, sr = bounce(phi, e, mu)
                    n += fly(piece, R, exit_height_in(phi, rmm), wheel * sr, el)
            counts.append(n)
        rows.append((R, *counts))
    return rows

RANGES = (35, 42, 50, 58, 66, 74)

def tuned_wheel_speeds(phi, ranges=RANGES):
    """Per range: the speed off the wheels the table would hold, tuned on POLLEN at its nominal bounce."""
    elp, srp = bounce(phi, *POLLEN_NOMINAL)
    zp = exit_height_in(phi, 71.1 / 2)
    out = {}
    for R in ranges:
        w = speed_window("POLLEN", R, zp, elp, step=0.5)
        out[R] = (w[0] + w[1]) / 2 / srp
    return out

def nectar_tolerance(phi, which, values):
    """Which NECTAR bounce values (e or mu, the other held at POLLEN's) go in at every range at POLLEN's speeds."""
    wheels = tuned_wheel_speeds(phi)
    ok = []
    for x in values:
        e, mu = (x, POLLEN_NOMINAL[1]) if which == "e" else (POLLEN_NOMINAL[0], x)
        el, sr = bounce(phi, e, mu)
        z = exit_height_in(phi, 91.4 / 2)
        if all(fly("NECTAR", R, z, wheels[R] * sr, el) for R in RANGES): ok.append(round(float(x), 3))
    return (min(ok), max(ok)) if ok else None
