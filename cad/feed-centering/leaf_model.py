"""The POLLEN leaf as a structure, and a ball moving up (or down) between two of them.

    python3 cad/feed-centering/leaf_model.py          # prints the tables DESIGN quotes, writes plots to ./leaf_model_out

Why not a simple cantilever formula: the leaf is curved, thick at its root, and the ball touches it at different
places as it rises, so its stiffness where the ball touches changes by a factor of a hundred along it. This models it as
a 2D frame (Euler-Bernoulli beam elements along its centreline, axial and bending, clamped where it leaves its slot),
with the actual curve and thickness. A ball is a rigid circle in the (D, z) plane through the column's axis, which is
where it touches a leaf 28 mm wide. Contact is solved exactly for that model (no penetration, no pull), with the
pocket's floor behind the leaf as a second, rigid contact.

Then a ball moving up the column at a steady speed: its sideways (D) motion under both leaves' forces and the rigid
bore, stepped in time. The leaves are taken as massless (a leaf weighs about 4 g against a POLLEN's 25) and undamped
(PETG's own damping and the friction would only help), so the sideways error it reports is an upper bound in that
respect. What it does not model is listed in DESIGN.

Assumptions, all stated in DESIGN: E = 2000 MPa (printed PETG); friction 0.3 (for the leaf's lift force and spin);
ball speed up the column 1.5 to 3.5 m/s (not measured); balls rigid (a POLLEN's or NECTAR's own give would soften every
contact, so forces here are upper bounds).
"""
import math
import os
import sys

import numpy as np
from scipy.optimize import nnls

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import geometry as G  # noqa: E402

E_MPA = 2000.0
MU = 0.3


class Leaf:
    """A leaf from its face points (z, D), thickness function and width, clamped at z_clamp (the slot's mouth)."""

    def __init__(self, face_pts, thick_fn, t, width, z_clamp, pocket_d, n=90):
        p = np.asarray(face_pts)
        keep = p[:, 0] >= z_clamp - 1e-9
        p = p[keep]
        s = np.concatenate([[0], np.cumsum(np.hypot(np.diff(p[:, 0]), np.diff(p[:, 1])))])
        si = np.linspace(0, s[-1], n)
        z = np.interp(si, s, p[:, 0]); d = np.interp(si, s, p[:, 1])
        face = np.stack([d, z], 1)                                   # (D, z)
        tang = np.gradient(face, axis=0); tang /= np.linalg.norm(tang, axis=1)[:, None]
        nrm = np.stack([tang[:, 1], -tang[:, 0]], 1); nrm *= np.sign(nrm[:, 0])[:, None]   # +D-ish: into the leaf
        tt = np.array([thick_fn(zz, t) for zz in z])
        self.face, self.n, self.t, self.width = face, nrm, tt, width
        self.centre = face + 0.5 * tt[:, None] * nrm
        self.back = face + tt[:, None] * nrm
        self.pocket_d = pocket_d
        self.s = si
        self._assemble()

    def _assemble(self):
        x = self.centre
        nn = len(x)
        K = np.zeros((3 * nn, 3 * nn))
        self.elems = []
        for i in range(nn - 1):
            dx = x[i + 1] - x[i]
            L = float(np.hypot(*dx)); c, s = dx / L
            t = 0.5 * (self.t[i] + self.t[i + 1])
            A, I = self.width * t, self.width * t ** 3 / 12
            EA, EI = E_MPA * A, E_MPA * I
            k = np.array([[EA / L, 0, 0, -EA / L, 0, 0],
                          [0, 12 * EI / L ** 3, 6 * EI / L ** 2, 0, -12 * EI / L ** 3, 6 * EI / L ** 2],
                          [0, 6 * EI / L ** 2, 4 * EI / L, 0, -6 * EI / L ** 2, 2 * EI / L],
                          [-EA / L, 0, 0, EA / L, 0, 0],
                          [0, -12 * EI / L ** 3, -6 * EI / L ** 2, 0, 12 * EI / L ** 3, -6 * EI / L ** 2],
                          [0, 6 * EI / L ** 2, 2 * EI / L, 0, -6 * EI / L ** 2, 4 * EI / L]])
            T = np.zeros((6, 6))
            for b in (0, 3):
                T[b:b + 3, b:b + 3] = [[c, s, 0], [-s, c, 0], [0, 0, 1]]
            kg = T.T @ k @ T
            idx = [3 * i, 3 * i + 1, 3 * i + 2, 3 * i + 3, 3 * i + 4, 3 * i + 5]
            K[np.ix_(idx, idx)] += kg
            self.elems.append((i, L, T, k, t, I))
        free = np.arange(3, 3 * nn)                                  # node 0 clamped
        Kf = K[np.ix_(free, free)]
        self.free = free
        Kinv = np.linalg.inv(Kf)
        # displacement (D, z) of every node for a unit force at node j along its face normal
        B = np.zeros((3 * nn, nn))                                   # load vectors
        for j in range(nn):
            B[3 * j:3 * j + 2, j] = self.n[j]
        U = np.zeros((3 * nn, nn))
        U[free] = Kinv @ B[free]
        self.U = U
        self.C = np.array([[U[3 * i:3 * i + 2, j] @ self.n[i] for j in range(nn)] for i in range(nn)])  # normal compliance
        self.Kinv = Kinv

    def contact(self, centre_dz, R, backstop=True, tol=0.01, iters=40):
        """Forces at the leaf's nodes (along each node's normal, pushing the leaf back) that keep a rigid circle of
        radius R, centred at (D, z) = centre_dz, outside the leaf's DEFORMED face, to within tol mm; and the pocket's
        floor as a rigid stop behind the leaf (a node whose back would pass it gets a reaction that holds it there).
        Returns (forces on the leaf from the ball, displacements (n x 2), floor reactions).

        Solved by repeating: measure how far each node of the deformed face is still inside the circle, add that to
        the displacement it needs along its normal, and re-solve the non-negative forces (NNLS on the compliance).
        The first version solved once from the undeformed face and could leave up to 2 mm of penetration where the
        leaf curls (reported by the independent review, 3 Dec 2026)."""
        c = np.asarray(centre_dz)
        nn = len(self.face)
        zero = (np.zeros(nn), np.zeros((nn, 2)), np.zeros(nn))
        rel = self.face - c
        if (R - np.hypot(rel[:, 0], rel[:, 1])).max() <= 0:
            return zero
        need = np.zeros(nn)                  # displacement along each node's normal it must reach
        f = np.zeros(nn); fl = np.zeros(nn)
        floor_dirs = np.zeros((nn, 2)); floor_dirs[:, 0] = -1.0   # the floor pushes the leaf back toward the column
        for _ in range(iters):
            # combined system: ball forces along the normals, floor forces along -D at the nodes
            disp = np.stack([self.U[3 * i:3 * i + 2] @ f for i in range(nn)])
            if backstop and fl.any():
                disp = disp + self._floor_disp(fl)
            face = self.face + disp
            rel = face - c
            dist = np.hypot(rel[:, 0], rel[:, 1])
            pen = R - dist
            back_over = (self.back + disp)[:, 0] - self.pocket_d if backstop else np.full(nn, -1.0)
            if pen.max() <= tol and back_over.max() <= tol:
                break
            dirn = rel / np.maximum(dist[:, None], 1e-9)
            cosang = np.maximum(np.einsum("ij,ij->i", dirn, self.n), 0.2)
            need = np.maximum(need + np.where(pen > 0, pen / cosang, 0.0), 0.0)
            act = need > 0
            idx = np.where(act)[0]
            if backstop and (back_over > 0).any() or fl.any():
                # solve ball and floor together: unknowns [f_idx, fl_jdx]; floor nodes held at the floor
                jdx = np.where((back_over > -tol) | (fl > 0))[0]
                A = np.zeros((len(idx) + len(jdx), len(idx) + len(jdx)))
                rhs = np.zeros(len(idx) + len(jdx))
                Ff = self._floor_matrix()                         # normal disp at i from unit floor force at j; D disp at i from floor force at j
                A[:len(idx), :len(idx)] = self.C[np.ix_(idx, idx)]
                A[:len(idx), len(idx):] = Ff[0][np.ix_(idx, jdx)]
                A[len(idx):, :len(idx)] = -self.Cd[np.ix_(jdx, idx)]
                A[len(idx):, len(idx):] = -Ff[1][np.ix_(jdx, jdx)]
                rhs[:len(idx)] = need[idx]
                rhs[len(idx):] = -(self.pocket_d - self.back[jdx, 0])
                sol, _r = nnls(A, rhs)
                f = np.zeros(nn); f[idx] = sol[:len(idx)]
                fl = np.zeros(nn); fl[jdx] = sol[len(idx):]
            else:
                sol, _r = nnls(self.C[np.ix_(idx, idx)], need[idx])
                f = np.zeros(nn); f[idx] = sol
        disp = np.stack([self.U[3 * i:3 * i + 2] @ f for i in range(nn)])
        if fl.any():
            disp = disp + self._floor_disp(fl)
        return f, disp, fl

    def _floor_matrix(self):
        """For floor forces (along -D) at nodes j: their effect on each node's normal displacement, and on its D
        displacement. Cached."""
        if not hasattr(self, "_ff"):
            nn = len(self.face)
            B = np.zeros((3 * nn, nn))
            for j in range(nn):
                B[3 * j, j] = -1.0
            Uf = np.zeros((3 * nn, nn)); Uf[self.free] = self.Kinv @ B[self.free]
            n_disp = np.array([[Uf[3 * i:3 * i + 2, j] @ self.n[i] for j in range(nn)] for i in range(nn)])
            d_disp = np.array([[Uf[3 * i, j] for j in range(nn)] for i in range(nn)])
            self._ff = (n_disp, d_disp)
            self._Uf = Uf
            self.Cd = np.array([[self.U[3 * i, j] for j in range(nn)] for i in range(nn)])  # D disp at i, unit ball force at j
        return self._ff

    def _floor_disp(self, fl):
        self._floor_matrix()
        nn = len(self.face)
        return np.stack([self._Uf[3 * i:3 * i + 2] @ fl for i in range(nn)])

    def max_strain(self, f):
        """Peak bending strain in the leaf under node forces f (from element end moments)."""
        nn = len(self.face)
        load = np.zeros(3 * nn)
        for j in range(nn):
            load[3 * j:3 * j + 2] += f[j] * self.n[j]
        u = np.zeros(3 * nn); u[self.free] = self.Kinv @ load[self.free]
        peak = 0.0
        for i, L, T, k, t, I in self.elems:
            idx = [3 * i, 3 * i + 1, 3 * i + 2, 3 * i + 3, 3 * i + 4, 3 * i + 5]
            fl = k @ (T @ u[idx])
            M = max(abs(fl[2]), abs(fl[5]))
            peak = max(peak, M * (t / 2) / (E_MPA * I))
        return peak

    def stiffness_at(self, z):
        j = int(np.argmin(abs(self.face[:, 1] - z)))
        return 1.0 / self.C[j, j]


def build(t, face=None, thick=None, z_clamp=None, pocket_d=None):
    return Leaf(G.leaf_face_points() if face is None else face, G.leaf_thickness if thick is None else thick, t,
                G.LEAF_W, G.Z_MOUTH if z_clamp is None else z_clamp, G.POCKET_D if pocket_d is None else pocket_d)


# ---- forces on the ball from both leaves and the rigid bore ------------------------------------------------------------
def ball_force(leaf, x, z, R, dirz=+1):
    """Sideways force (N) on a ball centred at D = x, height z, from the +D leaf and the mirrored -D leaf; and the
    force each leaf takes along z (positive = up), with friction for a ball moving dirz (+1 up)."""
    out, lift, normal_sum = 0.0, [], []
    for side in (+1, -1):
        f, disp, floor = leaf.contact((side * x, z), R)
        if f.sum() == 0:
            lift.append(0.0); normal_sum.append(0.0); continue
        F = (f[:, None] * leaf.n).sum(0)            # force on the leaf (D, z), in that leaf's own frame
        tang = np.stack([-leaf.n[:, 1], leaf.n[:, 0]], 1); tang *= np.sign(tang[:, 1])[:, None]  # up along the face
        Ffric = (MU * f[:, None] * tang).sum(0) * dirz
        out += -side * F[0]                          # the ball is pushed toward the column's centre
        lift.append(F[1] + Ffric[1]); normal_sum.append(f.sum())
    return out, lift, normal_sum


def rigid_limit(z, R):
    """How far (D) a ball's centre can be off the axis before it touches the rigid guide at height z (bore arcs at
    |U| >= the pocket's half width above the mouth, the full funnel below; a ball touches the funnel above its centre
    where the funnel narrows, so the narrowest of the surface within the ball's height is used)."""
    zs = np.linspace(z - R, z + R, 41)
    best = 1e9
    for zz in zs:
        h = abs(zz - z)
        if h >= R:
            continue
        rs = math.sqrt(R * R - h * h)                # the ball's radius at that height
        r = G.bore_radius(zz)
        if zz > G.Z_MOUTH and zz < G.Z_POCKET_TOP:
            u = min(abs(G.POCKET_U[0]), abs(G.POCKET_U[1]))
            r = math.sqrt(max(r * r - u * u, 0)) + (r - math.sqrt(max(r * r - u * u, 0))) * 0  # arc's D at |U| = u
            # a ball off-centre by x touches the arc at |U| = u: allowed x = sqrt(r^2 - u^2) - sqrt(rs^2 - u^2)
            if rs > u:
                best = min(best, math.sqrt(max(G.bore_radius(zz) ** 2 - u * u, 0)) - math.sqrt(rs * rs - u * u))
            continue
        best = min(best, r - rs)
    return best


G_MS2 = 9.81


def forces_on_ball(leaf, x, z, R, vz):
    """Sideways (D) and vertical forces (N) on a ball centred at (x, z) moving at vz (mm/s), from both leaves (the
    -D one mirrored), with friction opposing the ball's motion along each leaf's face. Also each leaf's total normal
    force, and the force each leaf takes upward (what its lock must hold)."""
    FD = FZ = 0.0
    normals, lifts = [], []
    sgn = 1.0 if vz >= 0 else -1.0
    for side in (+1, -1):
        f, disp, floor = leaf.contact((side * x, z), R)
        tot = f.sum()
        normals.append(tot)
        if tot == 0:
            lifts.append(0.0)
            continue
        Fleaf = (f[:, None] * leaf.n).sum(0)                    # on the leaf, this leaf's (D, z) frame
        tang = np.stack([-leaf.n[:, 1], leaf.n[:, 0]], 1)
        tang *= np.sign(tang[:, 1])[:, None]                    # along the face, upward
        fr = MU * (f[:, None] * tang).sum(0) * sgn              # friction on the leaf: dragged the way the ball goes
        lifts.append(Fleaf[1] + fr[1])
        FD += -side * (Fleaf[0] + fr[0])
        FZ += -(Fleaf[1] + fr[1])
    return FD, FZ, normals, lifts


def run(leaf, R, mass, v0, x0, vx0=0.0, z0=None, z_end=None, dt=2e-5, rigid=True):
    """A ball leaving the feeders at height z0, offset x0 (mm), moving up at v0 (m/s): step its sideways and vertical
    motion under gravity, both leaves and the rigid bore until it reaches z_end (the flywheels' grab) or stops."""
    pollen = R < 40
    z0 = (60.0 if pollen else 75.0) if z0 is None else z0
    z_end = (132.0 if pollen else 103.0) if z_end is None else z_end
    x, z = x0, z0
    vx, vz = vx0 * 1000.0, v0 * 1000.0                          # mm/s
    m = mass
    nmax = lift = 0.0
    spin = 0.0
    I = 2.0 / 3.0 * m * (R / 1000) ** 2
    path = []
    while z < z_end:
        FD, FZ, normals, lifts = forces_on_ball(leaf, x, z, R, vz)
        if rigid:
            lim = rigid_limit(z, R)
            if abs(x) > lim:
                pen = abs(x) - lim
                FD += -math.copysign(1, x) * (5e3 * pen + (0.05 * abs(vx) if vx * x > 0 else 0.0))
        ax = FD / m * 1000.0                                    # mm/s^2
        az = FZ / m * 1000.0 - G_MS2 * 1000.0
        vx += ax * dt
        vz += az * dt
        x += vx * dt
        z += vz * dt
        nmax = max(nmax, *normals)
        lift = max(lift, *lifts)
        spin += MU * (normals[0] - normals[1]) * (R / 1000) / I * dt
        path.append((z, x))
        if vz <= 0:
            return dict(reached=False, z=z, x=x, vx=vx / 1000, vz=0.0, nmax=nmax, lift=lift, spin=spin, path=np.array(path))
    return dict(reached=True, z=z, x=x, vx=vx / 1000, vz=vz / 1000, nmax=nmax, lift=lift, spin=spin, path=np.array(path))


def min_speed(leaf, R, mass, x0, lo=0.3, hi=6.0, tol=0.02):
    """The lowest speed out of the feeders (m/s) at which the ball still reaches its grab, by bisection."""
    if not run(leaf, R, mass, hi, x0)["reached"]:
        return float("inf")
    while hi - lo > tol:
        mid = 0.5 * (lo + hi)
        if run(leaf, R, mass, mid, x0)["reached"]:
            hi = mid
        else:
            lo = mid
    return hi


def strain_and_lift_scan(leaf, R, x_offsets=(0.0,), z_range=(60, 136, 1.0)):
    """Quasi-static: the ball held at each height (and offset): peak leaf force, lift (up along z) and strain."""
    rows = []
    for x in x_offsets:
        for z in np.arange(*z_range):
            f, disp, floor = leaf.contact((x, z), R)
            if f.sum() == 0:
                continue
            F = (f[:, None] * leaf.n).sum(0)
            tang = np.stack([-leaf.n[:, 1], leaf.n[:, 0]], 1); tang *= np.sign(tang[:, 1])[:, None]
            lift = F[1] + (MU * f[:, None] * tang).sum(0)[1]
            back_over = (leaf.back + disp)[:, 0].max() - leaf.pocket_d
            rows.append((x, z, f.sum(), lift, leaf.max_strain(f), back_over))
    return np.array(rows)


def no_leaf():
    """The rigid guide alone: a 'leaf' far outside every ball."""
    face = np.stack([np.linspace(G.Z_ROOT_BOTTOM, 135, 50), np.full(50, 75.0)], 1)
    return Leaf(face, G.leaf_thickness, 1.0, G.LEAF_W, G.Z_MOUTH, 90.0)


def report(name, lf, speeds=(1.5, 2.5, 3.5), offsets=(0.0, 3.0, 6.0, 9.0, 11.0)):
    Rn, mn, Rp, mp = G.NECTAR_D / 2, G.NECTAR_MASS_KG, G.POLLEN_D / 2, G.POLLEN_MASS_KG
    sc = strain_and_lift_scan(lf, Rn, x_offsets=(0.0, 1.8), z_range=(70, 150, 1.0))
    vn = max(min_speed(lf, Rn, mn, x0) for x0 in (0.0, 1.8))
    vp = max(min_speed(lf, Rp, mp, x0) for x0 in offsets)
    line = (f"  {name}: NECTAR min feed speed {vn:.2f} m/s; POLLEN min feed speed {vp:.2f} m/s (worst offset)")
    if len(sc):
        line += (f"; NECTAR presses each leaf up to {sc[:, 2].max():.2f} N, lifts it up to {sc[:, 3].max():.2f} N;"
                 f" strain {100 * sc[:, 4].max():.2f} %; leaf back to pocket floor {-sc[:, 5].max():+.2f} mm")
    print(line)
    for v in speeds:
        cells = []
        for x0 in offsets:
            r = run(lf, Rp, mp, v, x0)
            cells.append(f"{x0:>4.0f}->{abs(r['x']):4.1f}/{abs(r['vx']):.2f}" if r["reached"] else f"{x0:>4.0f}->STALLED")
        print(f"     POLLEN at {v} m/s, offset at the feeders -> at the grab (mm) / sideways speed (m/s): " + "  ".join(cells))
    return dict(nectar_vmin=vn, pollen_vmin=vp)


def main():
    import argparse
    ap = argparse.ArgumentParser()
    ap.add_argument("--v4", help="path to v4's parts.py, to put v4's leaves through the same model")
    a = ap.parse_args()
    print(f"Leaf model: E {E_MPA:.0f} MPa, friction {MU}, leaves {G.LEAF_W:.0f} mm wide; balls rigid; feed speeds not measured")
    print("\n== Stiffness along the v5 leaf (N/mm, a load square to its face at that height)")
    for t in G.LEAF_TS:
        lf = build(t)
        print(f"  {t} mm: " + ", ".join(f"z {z}: {lf.stiffness_at(z):.3g}" for z in (70, 90, 100, 110, 120, 127)))
    print("\n== Each design, a ball leaving the feeders (NECTAR at z 75, POLLEN at z 60) to the flywheels' grab"
          " (NECTAR z 103, POLLEN z 132)")
    report("v5, no leaves (rigid guide only; also v3)", no_leaf())
    for t in G.LEAF_TS:
        report(f"v5 leaf test, {t} mm leaves", build(t))
    if a.v4:
        import importlib.util
        spec = importlib.util.spec_from_file_location("parts_v4", a.v4)
        V4 = importlib.util.module_from_spec(spec); spec.loader.exec_module(V4)
        saved = (G.bore_radius, G.Z_MOUTH, G.POCKET_U, G.Z_POCKET_TOP)
        G.bore_radius, G.Z_MOUTH = V4.bore_radius, V4.Z_LEAF_EXIT
        G.POCKET_U, G.Z_POCKET_TOP = (-V4.POCKET_HALF_U, V4.POCKET_HALF_U), V4.Z_POCKET_TOP
        for t in (1.0, 1.2, 1.5):
            lf = Leaf(np.array(V4.leaf_face_points()), V4.leaf_thickness, t, V4.LEAF_W, V4.Z_LEAF_EXIT, V4.POCKET_D)
            report(f"v4, {t} mm leaves (on v4's own 94 mm bore)", lf)
        G.bore_radius, G.Z_MOUTH, G.POCKET_U, G.Z_POCKET_TOP = saved


if __name__ == "__main__":
    main()
