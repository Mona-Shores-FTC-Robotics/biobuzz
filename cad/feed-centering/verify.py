"""Check the launch guide v5 files: solids, meshes, ball clearances with COMPLETE spheres, the leaf lock, the screws, and
(given the launcher export) every part of the robot near either guide.

    python3 cad/feed-centering/parts.py                   # build first
    python3 cad/feed-centering/verify.py                  # all checks but the assembly (about a minute)
    python3 cad/feed-centering/verify.py --refs DIR       # also v3 and v4 for comparison (their STEPs in DIR)
    python3 cad/feed-centering/verify.py --assembly "new fixed wheel launcher Copy 1 Copy 1.step"   # + robot (slow)

Note on spheres: CadQuery's Solid.makeSphere() builds only the upper half by default (angleDegrees1=0). Every ball
here is made by full_sphere(), which passes -90..90 and asserts the volume. Checks before 3 Dec 2026 used the default
and so tested half-balls; their numbers below the ball's centre were wrong.
"""
import argparse
import math
import os
import sys

import cadquery as cq
from OCP.BRepExtrema import BRepExtrema_DistShapeShape

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import geometry as G  # noqa: E402
import parts as P  # noqa: E402

RN, RP = G.NECTAR_D / 2, G.POLLEN_D / 2


def full_sphere(r, centre):
    s = cq.Solid.makeSphere(r, cq.Vector(*centre), angleDegrees1=-90, angleDegrees2=90)
    assert abs(s.Volume() - 4 / 3 * math.pi * r ** 3) < 1e-3 * r ** 3, "not a complete sphere"
    return s


def gap(a, b):
    d = BRepExtrema_DistShapeShape(a.wrapped, b.wrapped)
    d.Perform()
    return d.Value()


def load(name):
    return P.to_column(cq.importers.importStep(os.path.join(HERE, name)).val())


def check_meshes():
    import trimesh
    import numpy as np
    print("== Print files (STL and 3MF as written)")
    for base in ("launch_guide_v5", "launch_guide_v5_leaf_test") + tuple(
            f"pollen_leaf_v5_{str(t).replace('.', 'p')}mm" for t in G.LEAF_TS):
        for ext in ("stl", "3mf"):
            m = trimesh.load(os.path.join(HERE, f"{base}.{ext}"), force="mesh", process=False)
            zero = int((m.area_faces < 1e-9).sum())
            m2 = m.copy(); m2.merge_vertices()
            print(f"  {base}.{ext}: {len(m.faces)} triangles, zero-area {zero}, watertight {m2.is_watertight},"
                  f" consistent winding {m2.is_winding_consistent}, volume {m2.volume:.0f} mm3")


def play(g, R, z, hi=20.0):
    """How far a ball of radius R centred at height z can sit off the axis along +D before it touches g."""
    if gap(g, full_sphere(R, (0, 0, z))) <= 1e-6:
        return -1.0
    lo = 0.0
    while hi - lo > 0.02:
        mid = 0.5 * (lo + hi)
        if gap(g, full_sphere(R, (0, mid, z))) > 1e-6:
            lo = mid
        else:
            hi = mid
    return lo


def ball_table(guides, label):
    print(f"\n== {label}")
    print("   (complete spheres; 'gap' = centred ball to the rigid guide, 'play' = how far it can sit off the axis along D)")
    zs = (35, 40, 45, 50, 55, 60, 65, 70, 75, 80, 90, 100, 103, 110, 120, 132, 140, 150, 158, 165, 172, 180, 190)
    names = list(guides)
    print("  z    " + "".join(f"{n + ' gap':>11s}{n + ' play':>11s}" for n in names))
    for z in zs:
        row = f"  {z:<5}"
        for n in names:
            g = guides[n]
            b = full_sphere(RN, (0, 0, z))
            ov = g.intersect(b).Volume()
            row += f"{(-ov if ov > 1e-6 else gap(g, b)):>11.2f}{play(g, RN, z):>11.2f}"
        print(row)


def pollen_play(guides):
    """How far a POLLEN can sit off the axis along D at each height before touching the rigid guide (its play)."""
    print("\n== POLLEN's play along D (toward this guide) before it touches the rigid guide, mm")
    for n, g in guides.items():
        out = []
        for z in (60, 80, 100, 120, 132, 150):
            lo, hi = 0.0, 20.0
            while hi - lo > 0.05:
                mid = 0.5 * (lo + hi)
                if gap(g, full_sphere(RP, (0, mid, z))) > 1e-6:
                    lo = mid
                else:
                    hi = mid
            out.append(f"z {z}: {lo:.1f}")
        print(f"  {n}: " + ", ".join(out))


def check_leaf_lock(g):
    print(f"\n== The leaf and its drop-and-slide lock ({G.LEAF_T} mm leaf; every case: overlap with the guide, mm3)")
    lf = P.leaf(G.LEAF_T).val()
    def moved(du=0.0, lift=0.0):
        """Slid du along U, and lifted along its slot until its height has risen by lift (mm)."""
        return lf.moved(cq.Location(cq.Vector(du, -G.ROOT_SLOPE * lift, lift)))
    cases = [("locked, resting on the lower floor", moved()),
             ("locked, lifted 1.05 (a ball dragging it up)", moved(lift=G.STEP + 0.05)),
             ("locked, lifted 1.4: the ledge must stop it", moved(lift=G.STEP + 0.4)),
             ("slid +3 without lifting: the step must stop it", moved(du=G.SLIDE)),
             ("lifted 1.05 and slid +3: free to come out", moved(du=G.SLIDE, lift=G.STEP + 0.05)),
             ("slid +3, lifted 15: on its way out", moved(du=G.SLIDE, lift=15.0))]
    for name, s in cases:
        ov = g.intersect(s).Volume()
        print(f"  {name:48s}: overlap {ov:7.3f}" + ("" if ov > 1e-3 else f", gap {gap(g, s):.3f} mm"))


def check_screws(g):
    print("\n== The 3-hole channel's screws, as fitted (M4 x 6: from the web's outer face D 62.5 to D 56.5)")
    for u, z in G.SCREW_SPOTS:
        screw = cq.Workplane("XZ").circle(2.0).extrude(-G.M4_LEN).translate((u, G.CHANNEL_WEB[1] - G.M4_LEN, z)).val()
        pil = cq.Workplane("XZ").circle(G.PILOT_D / 2).extrude(-(G.PILOT_DEPTH + 1)).translate(
            (u, G.D_OUTER_EXT - G.PILOT_DEPTH, z)).val()
        thread = g.intersect(screw).Volume()
        slot = P.slot().val()
        print(f"  U {u:+.0f}, z {z}: tip at D {G.CHANNEL_WEB[1] - G.M4_LEN:.1f}, pilot to D {G.D_OUTER_EXT - G.PILOT_DEPTH:.1f};"
              f" thread engagement (screw in plastic) {thread:.1f} mm3; gap from screw to the leaf slot {gap(screw, slot):.2f} mm,"
              f" to the pocket {gap(screw, P.pocket().val()):.2f} mm")


def no_rigid_inside_funnel(g):
    print("\n== Nothing rigid inside the nominal funnel and bore surface")
    nominal = P.bore().val()
    print(f"  guide inside the nominal surface: {g.intersect(nominal).Volume():.4f} mm3")


def assembly(path, g4):
    from OCP.STEPCAFControl import STEPCAFControl_Reader
    from OCP.TDocStd import TDocStd_Document
    from OCP.TCollection import TCollection_ExtendedString
    from OCP.XCAFDoc import XCAFDoc_DocumentTool
    from OCP.TDF import TDF_LabelSequence, TDF_Label
    from OCP.TDataStd import TDataStd_Name
    from OCP.TopLoc import TopLoc_Location
    print("\n== Against every part of the launcher export, both sides (v5 placed, and turned half a turn)")
    doc = TDocStd_Document(TCollection_ExtendedString("doc"))
    r = STEPCAFControl_Reader(); r.SetNameMode(True); r.ReadFile(path); r.Transfer(doc)
    st = XCAFDoc_DocumentTool.ShapeTool_s(doc.Main())
    def name(l):
        a = TDataStd_Name()
        return a.Get().ToExtString() if l.FindAttribute(TDataStd_Name.GetID_s(), a) else "?"
    shapes = []
    def walk(label, loc):
        if st.IsReference_s(label):
            ref = TDF_Label(); st.GetReferredShape_s(label, ref)
            walk(ref, loc.Multiplied(st.GetLocation_s(label))); return
        if st.IsAssembly_s(label):
            seq = TDF_LabelSequence(); st.GetComponents_s(label, seq)
            for i in range(1, seq.Length() + 1):
                walk(seq.Value(i), loc)
            return
        shapes.append((name(label), P.to_column(cq.Shape.cast(st.GetShape_s(label).Moved(loc)))))
    roots = TDF_LabelSequence(); st.GetFreeShapes(roots)
    for i in range(1, roots.Length() + 1):
        walk(roots.Value(i), TopLoc_Location())
    sides = (("+D side", g4), ("-D side", g4.rotate((0, 0, 0), (0, 0, 1), 180)))
    for side, g in sides:
        bb = g.BoundingBox()
        for nm, sh in shapes:
            if "Nectar launch guide" in nm:
                continue
            b = sh.BoundingBox()
            if (b.xmin > bb.xmax + 1 or b.xmax < bb.xmin - 1 or b.ymin > bb.ymax + 1 or b.ymax < bb.ymin - 1
                    or b.zmin > bb.zmax + 1 or b.zmax < bb.zmin - 1):
                continue
            d = gap(g, sh)
            if d >= 0.5:
                continue
            ov = g.intersect(sh)
            v = ov.Volume()
            note = ""
            if v > 1e-6:
                ob = ov.BoundingBox()
                thick = min(ob.xlen, ob.ylen, ob.zlen)
                # moved 0.1 mm apart along the thin direction: a genuine but tiny overlap disappears, a real one stays
                axis = [ob.xlen, ob.ylen, ob.zlen].index(thick)
                sgn = 1 if (ob.center.toTuple()[axis] > g.Center().toTuple()[axis]) else -1
                shift = [0, 0, 0]; shift[axis] = -sgn * 0.1
                v2 = g.moved(cq.Location(cq.Vector(*shift))).intersect(sh).Volume()
                note = (f"overlap {v:.1f} mm3, {thick:.3f} mm deep; with the guide moved 0.1 mm away: {v2:.1f} mm3"
                        + (" (a real but shallow overlap)" if v2 < 1e-3 else " (DEEPER THAN 0.1 mm)"))
            print(f"  {side}: {nm[:44]:44s} gap {d:.3f} mm {note}")
    print("  (the export's two M4 x 10 screws are the ones the fitting replaces with M4 x 6: see the screw check above)")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--refs", help="a folder with v3.step and v4.step to compare")
    ap.add_argument("--assembly", help="the launcher export, to check against every part")
    a = ap.parse_args()
    g5 = load("launch_guide_v5.step")
    g5L = load("launch_guide_v5_leaf_test.step")
    print("== Solids")
    for n, g in (("v5", g5), ("v5 leaf test", g5L)):
        print(f"  {n}: valid {g.isValid()}, {len(g.Solids())} solid(s), volume {g.Volume():.0f} mm3")
    for t in G.LEAF_TS:
        lf = P.leaf(t).val()
        print(f"  leaf {t} mm: valid {lf.isValid()}, {len(lf.Solids())} solid(s)")
    check_meshes()
    guides = {"v5": g5, "v5 leaf test": g5L}
    if a.refs:
        guides = {"v3": P.to_column(cq.importers.importStep(os.path.join(a.refs, "v3.step")).val()),
                  "v4": P.to_column(cq.importers.importStep(os.path.join(a.refs, "v4.step")).val()),
                  "v5": g5, "v5 leaf test": g5L}
    ball_table(guides, "NECTAR (rigid guide only; the leaves are flexible and are checked in leaf_model.py)")
    pollen_play(guides)
    for n, g in (("v5", g5), ("v5 leaf test", g5L)):
        print(f"\n[{n}]", end="")
        no_rigid_inside_funnel(g)
    check_leaf_lock(g5L)
    check_screws(g5L)
    if a.assembly:
        for n, g in (("v5", g5), ("v5 leaf test", g5L)):
            print(f"\n[{n}]", end="")
            assembly(a.assembly, g)


if __name__ == "__main__":
    main()
