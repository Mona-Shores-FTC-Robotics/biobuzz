"""Checks the three released hoods (cad/*.step, print/*.stl) against the Fruitport hood they are built from, its two
side plates, and the paths of both game pieces. See README.md, "What was checked".

    pip install cadquery-ocp numpy scipy trimesh
    python3 cad/launcher-hood/verify.py     # prints a summary and writes analysis/verification.json

It reads the released files; it does not rebuild them. Hood frame as in parts.py: s along the shot from the turret
axis, l across, h above the floor, millimetres.
"""
import json
import math
import os
import sys

import numpy as np
import trimesh
from OCP.BRep import BRep_Tool
from OCP.BRepAdaptor import BRepAdaptor_Surface
from OCP.BRepAlgoAPI import BRepAlgoAPI_Common
from OCP.BRepCheck import BRepCheck_Analyzer
from OCP.BRepMesh import BRepMesh_IncrementalMesh
from OCP.GeomAbs import GeomAbs_Cylinder
from OCP.TopAbs import TopAbs_FACE
from OCP.TopExp import TopExp_Explorer
from OCP.TopLoc import TopLoc_Location
from OCP.TopoDS import TopoDS
from scipy.spatial import cKDTree

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import parts as P  # noqa: E402

HERE = P.HERE
POLLEN_R, NECTAR_R = 35.55, 45.7
POLLEN_FLOAT, NECTAR_FLOAT = 11.45, 1.3          # how far each can sit off the column's centre, along the wheel axles
RELEASE_H = {"POLLEN": 285.4, "NECTAR": 313.2}  # the piece's centre where the wheels let go (axles at 267)
TURRET_DEG = (0, 45, 90, 135, 180, 225, 270, 315)
TILTS_DEG = (0, 3, 5)                            # off vertical leaving the wheels: scenarios, not measurements
E, MU = 0.45, 0.35                               # the bounce: restitution, friction (not measured)
# The nearest thing that does not turn with the turret, above the turret gear, in the 30 Nov launcher assembly: an
# M4 screw head 68 mm from the axis, up to 378 mm (encoders and blocks are further out and lower).
FIXED_PART_RADIUS, FIXED_PART_TOP_H = 68.0, 378.0


def triangles(shape, fr):
    BRepMesh_IncrementalMesh(shape, 0.04, False, 0.15, True)
    out, fx = [], TopExp_Explorer(shape, TopAbs_FACE)
    while fx.More():
        loc = TopLoc_Location()
        tri = BRep_Tool.Triangulation_s(TopoDS.Face(fx.Current()), loc)
        if tri is not None:
            t = loc.Transformation()
            nodes = np.array([fr.to_hood([(p := tri.Node(i).Transformed(t)).X(), p.Y(), p.Z()])
                              for i in range(1, tri.NbNodes() + 1)])
            for i in range(1, tri.NbTriangles() + 1):
                k = tri.Triangle(i)
                out.append(nodes[[k.Value(1) - 1, k.Value(2) - 1, k.Value(3) - 1]])
        fx.Next()
    return np.array(out)


def surface_points(tris, step=0.5):
    """Points spread over the surface about every `step` mm, plus every triangle corner."""
    rng = np.random.default_rng(1)
    a, b, c = tris[:, 0], tris[:, 1], tris[:, 2]
    area = 0.5 * np.linalg.norm(np.cross(b - a, c - a), axis=1)
    idx = np.repeat(np.arange(len(tris)), np.maximum(1, (area / step ** 2).astype(int)))
    u, v = rng.random(len(idx)), rng.random(len(idx))
    flip = u + v > 1
    u[flip], v[flip] = 1 - u[flip], 1 - v[flip]
    return np.vstack([a[idx] + u[:, None] * (b[idx] - a[idx]) + v[:, None] * (c[idx] - a[idx]), a, b, c])


def front(tris, l, h):
    """The most forward point of the solid on the line (l, h): where a ball coming from the front meets it."""
    a, b, c = tris[:, 0], tris[:, 1], tris[:, 2]

    def side(p, q):
        return (q[:, 1] - p[:, 1]) * (h - p[:, 2]) - (q[:, 2] - p[:, 2]) * (l - p[:, 1])
    d1, d2, d3 = side(a, b), side(b, c), side(c, a)
    inside = ((d1 >= 0) & (d2 >= 0) & (d3 >= 0)) | ((d1 <= 0) & (d2 <= 0) & (d3 <= 0))
    best = None
    for p, q, r in tris[inside]:
        n = np.cross(q - p, r - p)
        if abs(n[0]) > 1e-9:
            s = p[0] - (n[1] * (l - p[1]) + n[2] * (h - p[2])) / n[0]
            best = s if best is None else max(best, s)
    return best


def small_cylinders(shape, fr):
    """Every hole under 5 mm radius: (radius, which way it runs, where), rounded, for comparing two solids."""
    out, fx = set(), TopExp_Explorer(shape, TopAbs_FACE)
    while fx.More():
        a = BRepAdaptor_Surface(TopoDS.Face(fx.Current()))
        if a.GetType() == GeomAbs_Cylinder and a.Cylinder().Radius() < 5:
            ax = a.Cylinder().Axis()
            d = np.array([ax.Direction().X(), ax.Direction().Y(), ax.Direction().Z()])
            q = fr.to_hood([ax.Location().X(), ax.Location().Y(), ax.Location().Z()])
            r = round(a.Cylinder().Radius(), 2)
            if abs(abs(d @ fr.lat) - 1) < 1e-4:
                out.add((r, "across", round(q[0], 1), round(q[2], 1)))
            elif abs(abs(d @ fr.shot) - 1) < 1e-4:
                out.add((r, "along the shot", round(q[1], 1), round(q[2], 1)))
        fx.Next()
    return out


def bounce(u, n):
    """A sliding impact of a sphere moving along unit vector u on a surface with unit normal n (toward the ball)."""
    vn = u @ n
    tang = u - vn * n
    tv = np.linalg.norm(tang)
    jn = -(1 + E) * vn
    jt = min(MU * jn, 0.4 * tv)                  # 0.4: where a thin shell stops slipping
    return u + jn * n - (jt / tv) * tang if tv > 0 else u + jn * n


class Scene:
    """One hood with the two side plates, as point clouds, for sweeping a sphere through."""

    def __init__(self, lean, hood_tris, plate_pts):
        self.lean = lean
        self.hood = surface_points(hood_tris)
        self.plates = plate_pts
        self.hood_tree, self.plate_tree = cKDTree(self.hood), cKDTree(plate_pts)

    def where(self, p):
        """Which part of the hood a point is on."""
        if abs(p[0] - P.face_s(self.lean, p[2])) < 0.2 and P.LEADIN_TOP_H - 0.3 <= p[2] < P.TOP_H - 0.8:
            return "face"
        if p[2] >= P.TOP_H - 0.8:
            return "lip"
        if p[2] < P.LEADIN_TOP_H and abs(p[1]) < 39:
            return "lead-in"
        return "side land"

    def shot(self, radius, release_h, offset, turret_deg, tilt_deg, tilt_along):
        """One ball. `offset` is along the wheel axles (the chassis); the turret turns the hood about the column.
        The ball leaves the wheels tilted `tilt_deg` from vertical, along the axles ("D") or across them ("U")."""
        c, s = math.cos(math.radians(turret_deg)), math.sin(math.radians(turret_deg))
        hs = np.arange(release_h, 520, 0.2)
        drift = math.tan(math.radians(tilt_deg)) * (hs - release_h)
        d = offset + (drift if tilt_along == "D" else 0 * drift)
        u_ = drift if tilt_along == "U" else 0 * drift
        path = np.c_[d * c + u_ * s, -d * s + u_ * c, hs]
        up = path[1] - path[0]
        up = up / np.linalg.norm(up)
        dist, idx = self.hood_tree.query(path)
        hit = np.nonzero(dist <= radius)[0]
        to_plates = self.plate_tree.query(path)[0] - radius
        plate_hit = np.nonzero(to_plates <= 0)[0]
        # the way in ends where the ball first touches the hood (or, untouched, once it is above the plates)
        way_in = to_plates[:hit[0] + 1] if len(hit) else to_plates[path[:, 2] - radius < 433]
        out = {"plate_clearance_in": float(way_in.min())}
        if len(plate_hit) and (not len(hit) or plate_hit[0] < hit[0]):
            return dict(out, first="side plate")
        reach = path
        if not len(hit):
            out["first"] = "clears"
        else:
            k = hit[0]
            p = self.hood[idx[k]]
            out.update(first=self.where(p), touch_h=float(p[2]))
            reach = path[:k + 1]
            if out["first"] == "face":
                n = (path[k] - p) / np.linalg.norm(path[k] - p)
                v = bounce(up, n)
                v = v / np.linalg.norm(v)
                away = path[k] + np.arange(0, 260, 0.5)[:, None] * v
                out["plate_clearance_out"] = float(self.plate_tree.query(away)[0].min() - radius)
                later = away[24:]                                   # from 12 mm on: has it met the hood again?
                out["hood_clearance_out"] = float(self.hood_tree.query(later)[0].min() - radius)
                out["exit_elevation_deg"] = float(math.degrees(math.asin(v[2])))
                reach = np.vstack([reach, away])
        # how far from the axis the ball reaches at or below the top of the nearest fixed part
        low = reach[reach[:, 2] - radius <= FIXED_PART_TOP_H]
        if len(low):
            above = np.clip(low[:, 2] - FIXED_PART_TOP_H, 0, None)
            out["reach_below_fixed_top"] = float((np.hypot(low[:, 0], low[:, 1])
                                                  + np.sqrt(np.clip(radius ** 2 - above ** 2, 0, None))).max())
        return out


def check_geometry(lean, fr, source_hood, plates, plate_pts):
    name = P.name(lean)
    solids = P.load_solids(os.path.join(HERE, "cad", name + ".step"))
    hood = solids[0]
    tris = triangles(hood, fr)
    pts = surface_points(tris)
    r = {"one_valid_solid": len(solids) == 1 and bool(BRepCheck_Analyzer(hood).IsValid()),
         "volume_cm3": round(P.volume(hood) / 1000, 1),
         "extents": {k: [round(float(pts[:, i].min()), 2), round(float(pts[:, i].max()), 2)]
                     for i, k in enumerate(("s", "l", "h"))}}
    # the face: on its plane across the band, and the full width above the old hood's top
    grid = [(l, h) for h in list(np.arange(349.5, 428, 6.5)) + [436.0, 440.0, P.TOP_H - 2.4] for l in (-36, -25, -8, 0, 8, 25, 36)]
    r["face_worst_off_plane_mm"] = round(max(abs(front(tris, l, h) - P.face_s(lean, h)) for l, h in grid), 3)
    r["face_full_width_above_old_top_mm"] = round(max(abs(front(tris, l, 440.0) - P.face_s(lean, 440.0))
                                                      for l in (-52, -45, 45, 52)), 3)
    r["lip_s"] = round(P.face_s(lean, P.TOP_H), 2)
    r["lip_round_setback_mm"] = round(P.face_s(lean, P.TOP_H - 0.15) - front(tris, 0, P.TOP_H - 0.15), 2)
    r["leadin_bottom_s"] = round(front(tris, 0, P.BOTTOM_H + 0.2), 2)
    top = {s: float(pts[(np.abs(pts[:, 0] - s) < 0.6) & (np.abs(pts[:, 1]) < 3)][:, 2].max()) for s in (-60, -35)}
    r["top_slope_deg"] = round(math.degrees(math.atan((top[-35] - top[-60]) / 25.0)), 1)
    # the mounting: every hole of the source is still there, and the four on the face are open
    r["source_holes_kept"] = small_cylinders(source_hood, fr) <= small_cylinders(hood, fr)
    r["face_holes_open"] = all(front(tris, l, h) is None for l in (16.2, -15.8) for h in (350.8, 358.8))
    # the home switch's two screw holes: open at the back, blind (the face in front of each is whole)
    switch = [(l_, h_) for r_, way, l_, h_ in small_cylinders(hood, fr)
              if way == "along the shot" and abs(r_ - P.SWITCH_HOLE_D / 2) < 0.02]
    r["switch_holes"] = sorted(switch)
    rows = P.switch_hole_heights(lean)
    r["switch_holes_ok"] = (
        len(switch) == 2 * len(rows)
        and all(abs(abs(l_) - P.SWITCH_HOLE_SPACING / 2) < 0.06 and min(abs(h_ - row) for row in rows) < 0.06
                for l_, h_ in switch)
        and all(abs(front(tris, side * P.SWITCH_HOLE_SPACING / 2, row) - P.face_s(lean, row)) < 0.3
                for side in (-1, 1) for row in rows))
    r["side_plate_overlap_mm3"] = [round(abs(P.volume(BRepAlgoAPI_Common(hood, pl).Shape())), 3) for pl in plates]
    # the extension's own side faces, beside the plates' top 4.6 mm (the original hood's sides bear on the plates)
    new_beside_plates = pts[(pts[:, 2] > P.EXTENSION_FROM_H + 0.2) & (pts[:, 2] < 433.5)
                            & ((np.abs(pts[:, 1] - P.EXTENSION_L[1]) < 0.02) | (np.abs(pts[:, 1] - P.EXTENSION_L[0]) < 0.02))]
    r["extension_gap_to_plates_mm"] = round(float(cKDTree(plate_pts).query(new_beside_plates)[0].min()), 2)
    mesh = trimesh.load(os.path.join(HERE, "print", name + ".stl"))
    r["stl"] = {"watertight": bool(mesh.is_watertight), "bodies": len(mesh.split()),
                "volume_cm3": round(float(mesh.volume) / 1000, 1), "size_on_bed_mm": [round(float(x), 1) for x in mesh.extents]}
    return r, tris


def check_paths(scene):
    out = {}
    for piece, radius, float_mm in (("NECTAR", NECTAR_R, NECTAR_FLOAT), ("POLLEN", POLLEN_R, POLLEN_FLOAT)):
        offsets = np.linspace(-float_mm, float_mm, 5 if piece == "NECTAR" else 9)
        for tilt in TILTS_DEG:
            shots = []
            for turret in TURRET_DEG:
                for off in offsets:
                    for sign, along in ((1, "D"),) if tilt == 0 else ((1, "D"), (-1, "D"), (1, "U"), (-1, "U")):
                        shots.append(scene.shot(radius, RELEASE_H[piece], off, turret, sign * tilt, along))
            first = {}
            for sh in shots:
                first[sh["first"]] = first.get(sh["first"], 0) + 1
            faced = [sh for sh in shots if sh["first"] == "face"]
            reach = [sh["reach_below_fixed_top"] for sh in shots if "reach_below_fixed_top" in sh]
            low_exit = [sh for sh in faced if sh["exit_elevation_deg"] < 60]
            out["%s, tilt %d deg" % (piece, tilt)] = {
                "shots": len(shots), "first_touch": first,
                "incoming_side_plate_clearance_min_mm": round(min(sh["plate_clearance_in"] for sh in shots), 1),
                "outgoing_side_plate_clearance_min_mm": round(min(sh["plate_clearance_out"] for sh in faced), 1),
                "outgoing_shots_touching_a_side_plate": sum(sh["plate_clearance_out"] < 0 for sh in faced),
                "outgoing_shots_touching_the_hood_again": sum(sh["hood_clearance_out"] < -0.05 for sh in faced),
                "clearance_to_nearest_fixed_part_min_mm": round(FIXED_PART_RADIUS - max(reach), 1),
                "shots_reaching_the_fixed_part_radius": sum(x >= FIXED_PART_RADIUS for x in reach),
                "shots_leaving_below_60_deg": len(low_exit),
                "lowest_exit_deg": round(min(sh["exit_elevation_deg"] for sh in faced), 1)}
    # a POLLEN going straight up at turret home: how far forward of the axis it still lands on the face
    home = {}
    for off in (-11.45, -6.0, 0.0, 3.0, 6.0, 9.0, 11.45):
        for tilt in TILTS_DEG:
            sh = scene.shot(POLLEN_R, RELEASE_H["POLLEN"], off, 0, tilt, "D")
            home["offset %+.2f mm, tilted %d deg away" % (off, tilt)] = (
                sh["first"] if "touch_h" not in sh else "%s at %.0f mm" % (sh["first"], sh["touch_h"]))
    out["POLLEN at turret home"] = home
    return out


def check_wear_position(scene):
    """Hoods D and E are placed for where hood C's wear marks say the pieces run: both about P.WEAR_OFFSET further
    from the hood than the column's centre, turret near home. Each piece, there and 3 mm either side: which zone it
    touches first, how high, how it leaves, and whether it meets the hood again on the way out."""
    crease = P.TWO_ZONE[scene.lean]["crease"]
    out = {}
    for piece, radius in (("NECTAR", NECTAR_R), ("POLLEN", POLLEN_R)):
        for off in (P.WEAR_OFFSET - 3, P.WEAR_OFFSET - 1.5, P.WEAR_OFFSET, P.WEAR_OFFSET + 1.5, P.WEAR_OFFSET + 3):
            sh = scene.shot(radius, RELEASE_H[piece], off, 0, 0, "D")
            row = {"first": sh["first"]}
            if "touch_h" in sh:
                row.update(touch_h=round(sh["touch_h"], 1), zone="upper" if sh["touch_h"] > crease else "lower",
                           below_lip_mm=round(P.TOP_H - sh["touch_h"], 1))
            if "exit_elevation_deg" in sh:
                row.update(exit_deg=round(sh["exit_elevation_deg"], 1), clear_of_hood_after_mm=round(sh["hood_clearance_out"], 2))
            out["%s, %+.1f mm from the hood" % (piece, off)] = row
    return out


if __name__ == "__main__":
    source = P.load_solids(P.SOURCE)
    fr = P.Frame(source[0])
    plate_pts = np.vstack([surface_points(triangles(pl, fr)) for pl in source[1:]])
    report = {"assumptions": {"restitution": E, "friction": MU, "tilts_deg": TILTS_DEG, "turret_deg": TURRET_DEG,
                              "pollen_float_mm": POLLEN_FLOAT, "nectar_float_mm": NECTAR_FLOAT,
                              "fixed_part": "M4 screw head %g mm from the axis, up to %g mm" % (FIXED_PART_RADIUS, FIXED_PART_TOP_H)}}
    ok = True
    only = sys.argv[1:]                              # e.g. "D E": check just these hoods and leave the report as it is
    for lean in P.HOODS:
        if only and str(lean) not in only:
            continue
        geometry, tris = check_geometry(lean, fr, source[0], source[1:], plate_pts)
        scene = Scene(lean, tris, plate_pts)
        paths = check_paths(scene)
        report[P.name(lean)] = {"geometry": geometry, "paths": paths}
        if lean in P.TWO_ZONE:
            report[P.name(lean)]["at_the_wear_marks"] = check_wear_position(scene)
        good = (geometry["one_valid_solid"] and geometry["face_worst_off_plane_mm"] < 0.05 and geometry["source_holes_kept"]
                and geometry["face_holes_open"] and geometry["switch_holes_ok"] and max(geometry["side_plate_overlap_mm3"]) < 0.001
                and geometry["extension_gap_to_plates_mm"] >= 0.25 and geometry["stl"]["watertight"]
                and geometry["stl"]["bodies"] == 1 and geometry["extents"]["h"][1] <= P.TOP_H + 0.01)
        ok = ok and good
        print("\n%s  %s" % (P.LABELS[lean], "geometry OK" if good else "GEOMETRY CHECK FAILED"))
        print("  ", json.dumps(geometry))
        for k, v in paths.items():
            print("  ", k, json.dumps(v))
        for k, v in report[P.name(lean)].get("at_the_wear_marks", {}).items():
            print("   at the wear marks:", k, json.dumps(v))
    if only:
        raise SystemExit(0 if ok else "a geometry check failed")
    os.makedirs(os.path.join(HERE, "analysis"), exist_ok=True)
    with open(os.path.join(HERE, "analysis", "verification.json"), "w") as f:
        json.dump(report, f, indent=1)
    if not ok:
        raise SystemExit("a geometry check failed")
