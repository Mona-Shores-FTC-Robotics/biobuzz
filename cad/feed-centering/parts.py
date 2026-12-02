"""Launch guide v5: builds the guide, the leaves and their print files from geometry.py. See DESIGN.md.

Two guides: launch_guide_v5 (the competition part: rigid, no leaves) and launch_guide_v5_leaf_test (the same with the
leaves' pockets and slots, for a bench test only: see DESIGN, "The leaves").

    pip install cadquery scipy numpy trimesh networkx
    python3 cad/feed-centering/parts.py      # writes the .step/.stl/.3mf files next to this file

Column frame (geometry.py): z up the column, D across the lane toward this guide, U flywheel to flywheel, mm. The v2
guide (nectar_launch_guide_v2_source.step, cut from "new fixed wheel launcher Copy 1 Copy 1.step", 30 Nov 2026) is in
that assembly's coordinates; world_location() maps the column frame into them, so the STEPs land where v2 was when
inserted at the assembly's origin. The other side is the same part turned half a turn about the column.

Every STL and 3MF is written from a mesh cleaned of zero-area triangles and checked watertight before it is saved: a
file that fails is not written and the build stops.
"""
import math
import os
import sys

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import geometry as G  # noqa: E402
from geometry import *  # noqa: E402,F401,F403  (the dimensions, for anyone reading this file)


# ---- placement ----------------------------------------------------------------------------------------------------------
def _frame():
    import numpy as np
    up = np.array([0.915, 0.319, -0.247]); up /= np.linalg.norm(up)
    ax = np.array([0.329, -0.944, 0.0]); ax -= up * (ax @ up); ax /= np.linalg.norm(ax)
    along = np.cross(ax, up)
    return np.vstack([along, ax, up])     # rows: U, D, Z in world coordinates


def world_location():
    import numpy as np
    R = _frame()
    t = R.T @ np.array([G.COLUMN_ORIGIN_COLFRAME[0], G.COLUMN_ORIGIN_COLFRAME[1], 0.0])
    return cq.Location(cq.Plane(origin=tuple(t), xDir=tuple(R[0]), normal=tuple(R[2])))


def to_world(shape):
    return shape.moved(world_location())


def to_column(shape):
    return shape.moved(world_location().inverse)


# ---- helpers ------------------------------------------------------------------------------------------------------------
def box(u0, u1, d0, d1, z0, z1):
    return cq.Workplane().box(u1 - u0, d1 - d0, z1 - z0, centered=False).translate((u0, d0, z0))


def dz_prism(pts_dz, u0, u1):
    """A prism from a polygon in the (D, z) plane, U from u0 to u1."""
    return cq.Workplane("YZ").polyline(pts_dz).close().extrude(u1 - u0).translate((u0, 0, 0))


def root_band(z0, z1, front_off, back_off, u0, u1):
    """A prism between two lines parallel to the leaf's root line (offsets in D from d_root), z0..z1."""
    return dz_prism([(G.d_root(z0) + front_off, z0), (G.d_root(z0) + back_off, z0),
                     (G.d_root(z1) + back_off, z1), (G.d_root(z1) + front_off, z1)], u0, u1)


ROOT_D = G.LEAF_ROOT_T * math.sqrt(1 + G.ROOT_SLOPE ** 2)   # the root's thickness measured across D
HALF = G.LEAF_W / 2
C = G.SLOT_CLEAR


# ---- the guide ----------------------------------------------------------------------------------------------------------
def bore():
    n = 32
    def pts(z0, z1):
        return [(G.bore_radius(z0 + i * (z1 - z0) / n), z0 + i * (z1 - z0) / n) for i in range(n + 1)]
    funnel, flare = pts(G.Z_BOTTOM, G.Z_FUNNEL_END), pts(G.Z_STRAIGHT_END, G.Z_FLARE_END)
    wp = (cq.Workplane("XZ").moveTo(0, G.Z_BOTTOM - 5).lineTo(G.R_ENTRY, G.Z_BOTTOM - 5).lineTo(*funnel[0])
          .spline(funnel[1:], includeCurrent=True).lineTo(*flare[0]).spline(flare[1:], includeCurrent=True)
          .lineTo(G.R_FLARE_END, G.Z_FLARE_END + 0.01).lineTo(0, G.Z_FLARE_END + 0.01).close())
    return wp.revolve(360, (0, 0, 0), (0, 1, 0))


def shell():
    body = box(-G.U_HALF, G.U_HALF, G.D_INNER_LIMIT, G.D_OUTER_EXT, G.Z_BOTTOM, 145.5)
    ring = (cq.Workplane().circle(G.R_V2_BORE).extrude(G.Z_FLARE_END - 144.0).translate((0, 0, 144.0))
            .intersect(box(-G.U_HALF, G.U_HALF, G.D_INNER_LIMIT, G.D_OUTER, 144.0, G.Z_FLARE_END)))
    return body.union(ring)


def pocket():
    """Where the leaf swings back, from the slot's mouth up; widened on +U for the leaf's entry position. Its roof
    ramps at 45 degrees into the rigid bore, so nothing faces a ball going up."""
    roof0 = G.Z_POCKET_TOP - (G.POCKET_D - G.R_MID)
    return dz_prism([(0, G.Z_MOUTH), (G.POCKET_D, G.Z_MOUTH), (G.POCKET_D, roof0), (G.R_MID, G.Z_POCKET_TOP),
                     (0, G.Z_POCKET_TOP)], G.POCKET_U[0], G.POCKET_U[1])


def slot():
    """The root's slot, buried behind the funnel's surface: the locked width; the entry lane on +U, its floor STEP
    higher; and the tab's room under the ledge on -U."""
    top = G.Z_MOUTH + 0.5
    locked = root_band(G.Z_ROOT_BOTTOM, top, -C, ROOT_D + C, -HALF - C, HALF + C)
    lane = root_band(G.Z_ROOT_BOTTOM + G.STEP, top, -C, ROOT_D + C, HALF + C - 0.01, HALF + G.SLIDE + C)
    tab = root_band(G.Z_ROOT_BOTTOM, G.Z_ROOT_BOTTOM + G.TAB_Z + G.LEDGE_GAP, -C, ROOT_D + C,
                    -HALF - G.TAB_U - C, -HALF - C + 0.01)
    return locked.union(lane).union(tab)


def pilots():
    cut = None
    for u, z in G.SCREW_SPOTS:
        c = (cq.Workplane("XZ").circle(G.PILOT_D / 2).extrude(-(G.PILOT_DEPTH + 1))
             .translate((u, G.D_OUTER_EXT - G.PILOT_DEPTH, z)))
        cut = c if cut is None else cut.union(c)
    return cut


def guide(v2_world, leaves=True):
    g = v2_world.fuse(to_world(shell().val())).cut(to_world(bore().val())).cut(to_world(pilots().val()))
    if leaves:
        g = g.cut(to_world(pocket().val())).cut(to_world(slot().val()))
    return g.clean()


# ---- the leaf -----------------------------------------------------------------------------------------------------------
def leaf_profile(t):
    """The leaf's outline in the (D, z) plane, its tip end rounded."""
    import numpy as np
    face, back, normal = G.leaf_outline(t)
    tip_c = 0.5 * (face[-1] + back[-1])
    r = 0.5 * float(np.linalg.norm(back[-1] - face[-1]))
    a0 = math.atan2(*(face[-1] - tip_c)[::-1])
    arc = [tuple(tip_c + r * np.array([math.cos(a0 + k * math.pi / 8), math.sin(a0 + k * math.pi / 8)]))
           for k in range(1, 8)]
    # the arc must run from the face round the far end to the back: pick the direction that goes away from the leaf
    mid = tip_c + r * np.array([math.cos(a0 + math.pi / 2), math.sin(a0 + math.pi / 2)])
    if mid[1] < tip_c[1]:
        arc = [tuple(tip_c + r * np.array([math.cos(a0 - k * math.pi / 8), math.sin(a0 - k * math.pi / 8)]))
               for k in range(1, 8)]
    return [tuple(p) for p in face] + arc + [tuple(p) for p in back[::-1]]


def leaf(t=G.LEAF_T):
    """The leaf where it sits locked in the guide (column frame)."""
    body = cq.Workplane("YZ").polyline(leaf_profile(t)).close().extrude(G.LEAF_W).translate((-HALF, 0, 0))
    tab = root_band(G.Z_ROOT_BOTTOM, G.Z_ROOT_BOTTOM + G.TAB_Z, 0, ROOT_D, -HALF - G.TAB_U, -HALF + 0.01)
    return body.union(tab)


def leaf_to_print(shape):
    """Standing on edge: U is the print's height, the +U edge on the bed, the tab on top."""
    s = shape.moved(cq.Location(cq.Vector(0, 0, 0), cq.Vector(0, 1, 0), 90))
    bb = s.BoundingBox()
    return s.moved(cq.Location(cq.Vector(-bb.xmin, -bb.ymin, -bb.zmin)))


def column_to_print(shape):
    """Outer face (D = 60) down on the bed."""
    return shape.moved(cq.Location(cq.Vector(0, 0, G.D_OUTER), cq.Vector(1, 0, 0), -90))


# ---- export: clean, check, write -----------------------------------------------------------------------------------------
def clean_mesh(shape, tol=0.02, ang=0.1):
    import numpy as np
    import trimesh
    vs, fs = shape.tessellate(tol, ang)
    m = trimesh.Trimesh(np.array([v.toTuple() for v in vs]), np.array(fs), process=True)
    m.update_faces(m.nondegenerate_faces())
    m.remove_unreferenced_vertices()
    m.merge_vertices()
    m.fix_normals()
    return m


def write_mesh(shape, base):
    m = clean_mesh(shape)
    if not (m.is_watertight and m.is_winding_consistent and m.volume > 0):
        raise SystemExit(f"{base}: mesh not watertight after cleaning; nothing written")
    m.export(base + ".stl")
    m.export(base + ".3mf")
    return m


def main():
    src = cq.importers.importStep(os.path.join(HERE, "nectar_launch_guide_v2_source.step")).val()
    for leaves, name in ((False, "launch_guide_v5"), (True, "launch_guide_v5_leaf_test")):
        g = guide(src, leaves)
        if not (g.isValid() and len(g.Solids()) == 1):
            raise SystemExit(f"{name}: not one valid solid")
        cq.exporters.export(cq.Workplane().add(g), os.path.join(HERE, f"{name}.step"))
        m = write_mesh(column_to_print(to_column(g)), os.path.join(HERE, name))
        print(f"{name}: valid solid, mesh watertight, {len(m.faces)} triangles, {m.extents.round(1).tolist()} mm as printed")
    for t in G.LEAF_TS:
        lf = leaf(t).val()
        if not (lf.isValid() and len(lf.Solids()) == 1):
            raise SystemExit(f"leaf {t}: not one valid solid")
        name = f"pollen_leaf_v5_{str(t).replace('.', 'p')}mm"
        if t == G.LEAF_T:
            cq.exporters.export(cq.Workplane().add(to_world(lf)), os.path.join(HERE, "pollen_leaf_v5_in_place.step"))
        pr = leaf_to_print(lf)
        cq.exporters.export(cq.Workplane().add(pr), os.path.join(HERE, f"{name}.step"))
        m = write_mesh(pr, os.path.join(HERE, name))
        print(f"{name}: valid solid, mesh watertight, {m.extents.round(1).tolist()} mm as printed")


if __name__ == "__main__":
    main()
