"""Re-derive the numbers the launch guide's README and design notes quote, from the generated STEP files.

    pip install cadquery scipy numpy
    python3 cad/feed-centering/parts.py          # build the files first
    python3 cad/feed-centering/verify.py         # prints every check
    python3 cad/feed-centering/verify.py path/to/"new fixed wheel launcher Copy 1 Copy 1.step"   # also: clearance
                                                 # against every part of the launcher export (slow, ~10 min)

Everything is in the column frame of parts.py (z up the column, D across the lane, U flywheel to flywheel, mm).
"""
import math
import os
import sys

import cadquery as cq
from OCP.BRepExtrema import BRepExtrema_DistShapeShape

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import parts as p  # noqa: E402

NECTAR_R = p.NECTAR_D / 2
POLLEN_R = p.POLLEN_D / 2
E_PETG = 2000.0              # MPa, a typical printed-PETG figure: an assumption, not measured


def gap(a, b):
    d = BRepExtrema_DistShapeShape(a.wrapped, b.wrapped)
    d.Perform()
    return d.Value()


def load(name):
    return p.to_column(cq.importers.importStep(os.path.join(HERE, name)).val())


def main():
    g4 = load("nectar_launch_guide_v4.step")
    gn = load("nectar_launch_guide_v4_no_leaves.step")
    print("== Solids")
    for name, g in (("v4", g4), ("v4 no leaves", gn)):
        print(f"  {name}: valid {g.isValid()}, {len(g.Solids())} solid, volume {g.Volume():.0f} mm3")

    print("\n== A centred NECTAR (d %.1f) against the rigid guide: gap each side, mm" % p.NECTAR_D)
    print("  z      bore   v4     no leaves")
    for z in (35, 40, 45, 50, 52, 55, 60, 80, 100, 103, 120, 132, 150, 158, 165, 172):
        b = cq.Solid.makeSphere(NECTAR_R, cq.Vector(0, 0, z))
        print(f"  {z:5.0f}  {2 * p.bore_radius(z):5.1f}  {gap(g4, b):5.2f}  {gap(gn, b):5.2f}"
              + ("   <- flywheels first grab a NECTAR (~103)" if z == 103 else "")
              + ("   <- flywheel midline" if z == 150 else ""))

    print("\n== Leaves in their slots (no overlap; the smallest gap is the slot's clearance)")
    for t in (1.0, 1.2, 1.5):
        lf = p.leaf_in_place(t).val()
        print(f"  {t} mm leaf: valid {lf.isValid()}, overlap {g4.intersect(lf).Volume():.3f} mm3, closest {gap(g4, lf):.3f} mm")

    print("\n== The leaf's ball-side face (distance from the column axis), and what it does to a POLLEN (r %.2f)" % POLLEN_R)
    pts = p.leaf_face_points()
    for zz in (52, 60, 70, 80, 90, 100, 105, 115, 126, 129, 132):
        z, d = min(pts, key=lambda q: abs(q[0] - zz))
        print(f"  z {z:6.1f}: face at {d:5.1f} mm" + (f"   a centred POLLEN presses it {POLLEN_R - d:.2f} mm" if d < POLLEN_R else ""))
    for off in (5, 10):
        reach = POLLEN_R + off
        z_hit = next(z for z, d in pts if z > p.Z_LEAF_EXIT and d <= reach)
        print(f"  a POLLEN {off} mm off centre first meets its near leaf at about z {z_hit:.0f}")

    print("\n== Leaf stiffness, a cantilever from the slot's mouth (z %.0f) loaded at z 115 (simple beam estimate,"
          " E = %.0f MPa assumed)" % (p.Z_LEAF_EXIT, E_PETG))
    L = math.hypot(115 - p.Z_LEAF_EXIT, p.D_LEAF_EXIT - p.D_LEAF_HOLD)
    for t in (1.0, 1.2, 1.5):
        k = 3 * E_PETG * (p.LEAF_W * t ** 3 / 12) / L ** 3
        nectar_defl = NECTAR_R - p.D_LEAF_HOLD
        strain = 3 * t * nectar_defl / (2 * L ** 2)
        print(f"  {t} mm: {k:.3f} N/mm; POLLEN 10 mm off pushed back {10 * k:.2f} N; a NECTAR presses each leaf "
              f"{nectar_defl:.1f} mm, {nectar_defl * k:.2f} N; strain {100 * strain:.2f} % (PETG yields near 4 %)")
    print(f"  a NECTAR pushes the leaf's face to {NECTAR_R:.1f} mm; the pocket behind it is {p.POCKET_D} mm deep")

    print("\n== Screws")
    print("  (the leaves have no screw: see the snap catch below)")
    for u, z in p.SCREW_SPOTS:
        back = p.d_ramp(z) + p.LEAF_ROOT_T * (1 + p.RAMP_SLOPE ** 2) ** 0.5 + p.SLOT_CLEAR
        print(f"  M4 pilot at U {u:+.0f}, z {z}: ends at D {p.D_OUTER - p.PILOT_DEPTH:.1f}; the leaf slot's back is at D {back:.2f}")

    catch_check(g4)
    if len(sys.argv) > 1:
        assembly_check(sys.argv[1], g4)


def catch_check(g4):
    """The snap catch: a seated leaf is clear; a leaf partway in rides over the bump; the fin's forces and strain."""
    print("\n== The snap catch (leaves load from the top and click in)")
    lf = p.leaf_in_place(p.LEAF_T).val()
    print(f"  seated: overlap {g4.intersect(lf).Volume():.3f} mm3 (resting on the slot's floor, the bump in its notch)")
    for up in (1.5, 4.0, 10.0):
        dz = up / math.sqrt(1 + p.RAMP_SLOPE ** 2)
        moved = lf.moved(cq.Location(cq.Vector(0, p.RAMP_SLOPE * dz, dz)))
        ov = g4.intersect(moved)
        bb = ov.BoundingBox() if ov.Volume() > 0 else None
        print(f"  lifted {up} mm along the slot: overlap {ov.Volume():.2f} mm3" +
              (f" at U {bb.xmin:.2f} to {bb.xmax:.2f}, z {bb.zmin:.1f} to {bb.zmax:.1f} (the bump pressing the leaf's edge: the fin must"
                 f" flex {bb.xmax - bb.xmin:.2f} mm)" if bb else ""))
    mu = 0.3                                          # PETG on PETG, assumed
    t, L = p.FIN_T, p.FIN_Z1 - p.FIN_Z0
    h = (p.LEAF_ROOT_T * math.sqrt(1 + p.RAMP_SLOPE ** 2) + p.SLOT_CLEAR + p.FIN_ROOT) - (-p.SLOT_CLEAR + p.FIN_TOP_GAP)
    k = 3 * E_PETG * (L * t ** 3 / 12) / h ** 3
    defl = p.BUMP - p.SLOT_CLEAR
    f = k * defl
    def axial(deg):
        a = math.tan(math.radians(deg))
        return f * (a + mu) / (1 - mu * a)
    strain = 3 * t * defl / (2 * h ** 2)
    print(f"  fin {t} mm thick, {L:.0f} mm long, flexing from {h:.1f} mm away: {k:.1f} N/mm; it moves {defl:.2f} mm as a"
          f" leaf passes: {f:.1f} N sideways, strain {100 * strain:.1f} % (PETG yields near 4 %)")
    print(f"  push a leaf in (25 degree face): about {axial(25):.0f} N; pull it out (45 degree face): about {axial(45):.0f} N"
          f" (friction {mu} assumed)")


def assembly_check(path, g4_col):
    """Every part of the launcher export within 0.5 mm of either side's guide (v4 placed, and turned half a turn)."""
    from OCP.STEPCAFControl import STEPCAFControl_Reader
    from OCP.TDocStd import TDocStd_Document
    from OCP.TCollection import TCollection_ExtendedString
    from OCP.XCAFDoc import XCAFDoc_DocumentTool
    from OCP.TDF import TDF_LabelSequence, TDF_Label
    from OCP.TDataStd import TDataStd_Name
    from OCP.TopLoc import TopLoc_Location
    print("\n== Against the launcher export (slow)")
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
        shapes.append((name(label), cq.Shape.cast(st.GetShape_s(label).Moved(loc))))
    roots = TDF_LabelSequence(); st.GetFreeShapes(roots)
    for i in range(1, roots.Length() + 1):
        walk(roots.Value(i), TopLoc_Location())
    right = p.to_world(g4_col)
    left = p.to_world(g4_col.rotate((0, 0, 0), (0, 0, 1), 180))
    for side, g in (("+D side", right), ("-D side", left)):
        bb = g.BoundingBox()
        hits = []
        for nm, sh in shapes:
            if "Nectar launch guide" in nm:
                continue
            b = sh.BoundingBox()
            if (b.xmin > bb.xmax + 1 or b.xmax < bb.xmin - 1 or b.ymin > bb.ymax + 1 or b.ymax < bb.ymin - 1
                    or b.zmin > bb.zmax + 1 or b.zmax < bb.zmin - 1):
                continue
            d = gap(g, sh)
            if d < 0.5:
                hits.append((nm, round(d, 2), round(g.intersect(sh).Volume(), 1)))
        print(f"  {side}: parts within 0.5 mm (name, gap, overlap mm3): {hits}")


if __name__ == "__main__":
    main()
