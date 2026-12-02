"""Hood A, range by range: does each piece go in, and how it arrives. python3 range_check.py"""
import math
import numpy as np
from shot_model import *

def arrive(piece, R, z0, speed, el, dt=0.0005):
    """At the opening: (crosses between the lips?, centre's height in the opening (0 floor .. 14 roof), descent angle
    deg (+ falling), ever touches the roof inside before the floor/back?)"""
    p = PIECES[piece]; r = p["d"] / 2; k = drag_k(p)
    X, Z = AIM_X + R, z0
    vx, vz = -speed * math.cos(math.radians(el)), speed * math.sin(math.radians(el))
    prev = world_to_rocker(X, Z)[0]; crossed = None
    for _ in range(int(3 / dt)):
        s = math.hypot(vx, vz); vx += -k * s * vx * dt; vz += (-G - k * s * vz) * dt; X += vx * dt; Z += vz * dt
        v, w = world_to_rocker(X, Z)
        if crossed is None and prev >= OPEN > v:
            ok = FLOOR + r <= w <= ROOF - r
            crossed = (ok, w - FLOOR, math.degrees(math.atan2(-vz, -vx)))
            if not ok: return crossed + (None,)
        if crossed is not None:
            if w > ROOF - r: return crossed + (True,)        # hits the roof inside
            if w < FLOOR + r or v < BACK + r: return crossed + (False,)
        if Z < 0: break
        prev = v
    return (False, None, None, None) if crossed is None else crossed + (False,)

phi, off = CANDIDATES["A 11.5°"]
el, sr = bounce(phi, *POLLEN_NOMINAL)
print(f"Hood A: exit {el:.1f} deg")
print("range | piece  | speed window (in/s, off the hood) | width | at mid speed: height in opening, descent, hits roof inside | angle tolerance at mid speed")
for R in (30, 35, 40, 45, 50, 55, 60, 66, 74, 80):
    for piece, rmm in (("POLLEN", 35.55), ("NECTAR", 45.7)):
        z = exit_height_in(phi, rmm)
        ok = [s for s in np.arange(120, 420, 0.5) if arrive(piece, R, z, s, el)[0] and arrive(piece, R, z, s, el)[3] is False]
        allin = [s for s in np.arange(120, 420, 0.5) if arrive(piece, R, z, s, el)[0]]
        if not ok:
            print(f"{R:5} | {piece} | none clean (crossing only: {('%.0f-%.0f' % (min(allin), max(allin))) if allin else 'none'})"); continue
        lo, hi = min(ok), max(ok); mid = (lo + hi) / 2
        a = arrive(piece, R, z, mid, el)
        els = [e for e in np.arange(el - 10, el + 10, 0.25) if arrive(piece, R, z, mid, e)[0] and arrive(piece, R, z, mid, e)[3] is False]
        print(f"{R:5} | {piece} | {lo:.0f}-{hi:.0f} | {100 * (hi - lo) / mid:4.1f}% | {a[1]:4.1f} in, {a[2]:5.1f} deg | "
              f"{min(els) - el:+.1f} / {max(els) - el:+.1f} deg")
