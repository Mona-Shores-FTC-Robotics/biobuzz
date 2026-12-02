"""The flight of both game pieces off each hood into the raised CELL: the exit angle, and how wide a band of wheel
speed scores BOTH pieces. A model for ranking the hoods, not a measurement. See README.md, "The flight".

    pip install numpy
    python3 cad/launcher-hood/flight.py     # prints the tables and writes analysis/flight.json

The chain, for one ball: it leaves the wheels going straight up at some speed, loses speed to gravity up to where
it first touches the face (a NECTAR touches lower than a POLLEN, so arrives faster), bounces once (a sliding impact
with restitution E and friction MU), and flies under gravity and drag. "In" means the ball's centre crosses the
CELL's opening at least one radius inside both lips and then reaches the CELL's floor or back before its roof.
Bounce-outs are not modelled, so every width here is generous; they rank the hoods, they promise no score.
"""
import json
import math
import os

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
G = 9.81
IN = 0.0254

# ---- the hoods (parts.py): the face's lean, and where it is at 345 mm up
HOODS = {"A Balanced, 14°": (14.0, -49.0), "B Close Range, 12.5°": (12.5, -49.0), "C Capture, 15.5°": (15.5, -50.0)}
TOP_H, LEADIN_TOP_H = 449.9, 348.5
# ---- the pieces: radius mm, mass kg, the centre's height where the wheels let go (axles at 267 mm), and how far
# each can sit off the column's centre toward (-) or away from (+) the hood at turret home
PIECES = {"POLLEN": (35.55, 0.0249, 285.4), "NECTAR": (45.7, 0.0413, 313.2)}
CASES = [("POLLEN", -11.45), ("POLLEN", 0.0), ("POLLEN", 6.0), ("NECTAR", -1.3), ("NECTAR", 0.0), ("NECTAR", 1.3)]
E, MU, CD, AIR = 0.45, 0.35, 0.45, 1.2            # not measured for these pieces on printed PETG
RANGES_IN = (30.0, 34.5, 39.2, 43.5, 47.7, 52.5, 55.0)

# ---- the raised CELL (vision/HiveGeometry, and the simulator's FieldSim.aimPointFor), in the rocker's own frame:
# v along the rocker from the axle, w up from it, the rocker tilted 30 degrees
TILT = math.radians(30.0)
PIVOT_H = 43.95 * IN
CELL_BACK, CELL_OPENING = 9.42 * IN, 21.42 * IN                     # 18.84 / 2, and 12 in of depth
CELL_FLOOR = ((53.5 - 43.95) - 21.42 * math.sin(TILT)) / math.cos(TILT) * IN
CELL_ROOF = CELL_FLOOR + 14.0 * IN
AIM_FROM_AXLE = 13.9 * IN       # the aim point: 2.5 in inside the opening, 57.7 in up. Range is measured to it.

SPEEDS = np.arange(3.5, 9.0, 0.01)                                   # speed just after the bounce, m/s


def touch(lean_deg, face_s_at_345, radius, offset):
    """Where a ball rising straight up first touches the face: (centre height, speed kept, exit elevation), or a
    word for why it does not bounce off the face."""
    th = math.radians(lean_deg)
    centre_h = 345.0 + (-face_s_at_345 + offset - radius / math.cos(th)) / math.tan(th)
    touch_h = centre_h + radius * math.sin(th)
    if touch_h > TOP_H - 0.5:
        return "lip" if touch_h < TOP_H + radius * (1 - math.sin(th)) else "clears"
    if touch_h < LEADIN_TOP_H:
        return "lead-in"
    vn, vt = math.sin(th), math.cos(th)
    vt2 = vt - min(MU * (1 + E) * vn, 0.4 * vt)     # sliding friction, capped where a thin shell stops slipping
    return centre_h, math.hypot(vt2, E * vn), 90.0 - lean_deg - math.degrees(math.atan2(E * vn, vt2))


def scoring_band(elev_deg, range_in, radius, mass, z0, x0, e_cell=None):
    """The band of speeds just after the bounce that are "in", for a ball leaving from (x0, z0) m."""
    k = 0.5 * AIR * CD * math.pi * radius ** 2 / mass
    axle_x = range_in * IN + AIM_FROM_AXLE
    ct, st = math.cos(TILT), math.sin(TILT)
    n = len(SPEEDS)
    x, z = np.full(n, x0), np.full(n, z0)
    vx, vz = SPEEDS * math.cos(math.radians(elev_deg)), SPEEDS * math.sin(math.radians(elev_deg))

    def rocker(x, z):
        h, dz = axle_x - x, z - PIVOT_H
        return h * ct + dz * st, -h * st + dz * ct
    v, w = rocker(x, z)
    inside, done, ok = np.zeros(n, bool), np.zeros(n, bool), np.zeros(n, bool)
    dt = 0.001
    for _ in range(4000):
        sp = np.hypot(vx, vz)
        vx = vx - k * sp * vx * dt
        vz = vz + (-G - k * sp * vz) * dt
        xn, zn = x + vx * dt, z + vz * dt
        vn, wn = rocker(xn, zn)
        crossing = ~done & ~inside & (v > CELL_OPENING) & (vn <= CELL_OPENING)
        clean = crossing & (wn >= CELL_FLOOR + radius) & (wn <= CELL_ROOF - radius)
        inside |= clean
        done |= crossing & ~clean
        done |= ~done & ~inside & (zn < 0.5) & (vz < 0)
        done |= ~done & inside & (wn > CELL_ROOF - radius)                 # roof first: not counted
        landed = ~done & inside & ((wn < CELL_FLOOR + radius) | (vn < CELL_BACK + radius))
        ok |= landed
        done |= landed
        x, z, v, w = xn, zn, vn, wn
        if done.all():
            break
    idx = np.where(ok)[0]
    if not len(idx):
        return None
    run = max(np.split(idx, np.where(np.diff(idx) > 1)[0] + 1), key=len)
    return SPEEDS[run[0]], SPEEDS[run[-1]]


def wheel_band(hood, piece, offset, range_in, e=E, mu=MU):
    """The band of speeds OFF THE WHEELS that score, for one piece at one offset."""
    global E, MU
    keep_e, keep_mu = E, MU
    E, MU = e, mu
    try:
        lean, s345 = HOODS[hood]
        radius, mass, release_h = PIECES[piece]
        t = touch(lean, s345, radius, offset)
        if isinstance(t, str):
            return t
        centre_h, kept, elev = t
        band = scoring_band(elev, range_in, radius / 1000, mass, centre_h / 1000, offset / 1000)
        if band is None:
            return "no speed scores"
        climb = 2 * G * (centre_h - release_h) / 1000
        return tuple(math.sqrt((v / kept) ** 2 + climb) for v in band)
    finally:
        E, MU = keep_e, keep_mu


def shared(hood, range_in, nectar_slower=0.0, nectar_e_mu=None):
    """The band of wheel speed that scores every case at once, as (width in percent, middle in m/s)."""
    lo, hi = 0.0, 99.0
    for piece, offset in CASES:
        e, mu = nectar_e_mu if (piece == "NECTAR" and nectar_e_mu) else (E, MU)
        band = wheel_band(hood, piece, offset, range_in, e, mu)
        if isinstance(band, str):
            return None
        scale = 1.0 / (1.0 - nectar_slower) if piece == "NECTAR" else 1.0   # the wheel speed a slower NECTAR needs
        lo, hi = max(lo, band[0] * scale), min(hi, band[1] * scale)
    return None if hi <= lo else (round(200 * (hi - lo) / (hi + lo), 1), round((hi + lo) / 2, 2))


SCENARIOS = {
    "both pieces leave the wheels at one speed": {},
    "a NECTAR leaves the wheels 3% slower": {"nectar_slower": 0.03},
    "a NECTAR bounces livelier (e 0.50, mu 0.30)": {"nectar_e_mu": (0.50, 0.30)},
    "a NECTAR bounces deader (e 0.40, mu 0.40)": {"nectar_e_mu": (0.40, 0.40)},
}

if __name__ == "__main__":
    report = {"assumptions": {"restitution": E, "friction": MU, "drag_coefficient": CD, "cases": CASES,
                              "in": "centre crosses the opening one radius inside both lips, then floor or back before roof"},
              "exit": {}, "shared_window_percent": {}, "single_piece": {}}
    print("exit angle and speed kept by the bounce (restitution 0.30 / 0.45 / 0.60, friction 0.35)")
    for hood, (lean, s345) in HOODS.items():
        row = {}
        for e in (0.30, 0.45, 0.60):
            E = e
            _, kept, elev = touch(lean, s345, 35.55, 0.0)
            row["e %.2f" % e] = {"exit_deg": round(elev, 1), "speed_kept": round(kept, 3)}
        E = 0.45
        row["touch_h"] = {"%s %+.2f" % (p, o): (t if isinstance(t := touch(lean, s345, PIECES[p][0], o), str)
                                              else round(t[0] + PIECES[p][0] * math.sin(math.radians(lean)), 1))
                          for p, o in CASES + [("POLLEN", 9.0), ("POLLEN", 11.45)]}
        report["exit"][hood] = row
        print("  %-22s" % hood, "  ".join("%.1f° keeps %.0f%%" % (row[k]["exit_deg"], 100 * row[k]["speed_kept"])
                                           for k in ("e 0.30", "e 0.45", "e 0.60")))
    for title, kw in SCENARIOS.items():
        print("\nwidth of the wheel-speed band that scores both pieces: " + title)
        print("  %-22s" % "" + "".join("%9s" % ("%g in" % r) for r in RANGES_IN))
        report["shared_window_percent"][title] = {}
        for hood in HOODS:
            row = {}
            for r in RANGES_IN:
                s = shared(hood, r, **kw)
                row["%g in" % r] = None if s is None else {"width_percent": s[0], "middle_m_s": s[1]}
            report["shared_window_percent"][title][hood] = row
            print("  %-22s" % hood + "".join("%9s" % ("none" if v is None else "%.1f%%" % v["width_percent"]) for v in row.values()))
    print("\na centred POLLEN alone: width of its band, and the angle it is falling at when it reaches the opening")
    for hood, (lean, s345) in HOODS.items():
        centre_h, kept, elev = touch(lean, s345, 35.55, 0.0)
        row = {}
        for r in RANGES_IN:
            band = scoring_band(elev, r, 0.03555, 0.0249, centre_h / 1000, 0.0)
            if band is None:
                row["%g in" % r] = None
                continue
            mid = (band[0] + band[1]) / 2
            # fly the middle speed to the opening and read the angle of fall there
            k = 0.5 * AIR * CD * math.pi * 0.03555 ** 2 / 0.0249
            x, z = 0.0, centre_h / 1000
            vx, vz = mid * math.cos(math.radians(elev)), mid * math.sin(math.radians(elev))
            axle_x = r * IN + AIM_FROM_AXLE
            while True:
                sp = math.hypot(vx, vz)
                vx -= k * sp * vx * 0.0005
                vz += (-G - k * sp * vz) * 0.0005
                x += vx * 0.0005
                z += vz * 0.0005
                if (axle_x - x) * math.cos(TILT) + (z - PIVOT_H) * math.sin(TILT) <= CELL_OPENING or z < 0:
                    break
            row["%g in" % r] = {"width_percent": round(200 * (band[1] - band[0]) / (band[1] + band[0]), 1),
                                "falling_deg": round(math.degrees(math.atan2(-vz, vx)), 0)}
        report["single_piece"][hood] = row
        print("  %-22s" % hood + "".join("%14s" % ("none" if v is None else "%.1f%% %+.0f°" % (v["width_percent"], v["falling_deg"]))
                                           for v in row.values()))
    os.makedirs(os.path.join(HERE, "analysis"), exist_ok=True)
    with open(os.path.join(HERE, "analysis", "flight.json"), "w") as f:
        json.dump(report, f, indent=1)
