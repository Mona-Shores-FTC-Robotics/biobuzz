"""Launcher hoods A, B and C: the Fruitport hood with a flat face carried up to 450 mm, in three leans
(A Balanced 14 degrees, the one to fit first; B Close Range 12.5; C Capture 15.5), and the two-zone hoods D and E,
whose face is one lean under NECTAR and another under POLLEN. See README.md for why.

    pip install cadquery-ocp numpy
    python3 cad/launcher-hood/parts.py      # writes cad/*.step and print/*.stl under this folder

It is built FROM the Fruitport hood (fruitport_hood_source.step, "Hood 13 deg", exported from the Robot assembly on
2 Dec 2026), so everything that touches the robot is that part's own: the flat back, the bottom, the four M4 pilot
holes, the two 8 mm bores, the side lands and the side plates' screw holes. Only the face changes, and the top.

Hood frame (millimetres), turret at home: s along the shot from the turret axis (negative = behind the column),
l across, h above the floor. The turret axis is the axis of the hood's own 68.9 mm curved back; h assumes the hood's
bottom sits on the turret gear at 342.8 (cad/feed-centering/README.md has the same hood at column z 226 to 316).
"""
import math
import os
import sys

import numpy as np
from OCP.BRep import BRep_Builder, BRep_Tool
from OCP.BRepAdaptor import BRepAdaptor_Curve, BRepAdaptor_Surface
from OCP.BRepAlgoAPI import BRepAlgoAPI_Common, BRepAlgoAPI_Cut, BRepAlgoAPI_Fuse
from OCP.BRepBuilderAPI import BRepBuilderAPI_MakeFace, BRepBuilderAPI_MakePolygon, BRepBuilderAPI_Transform
from OCP.BRepCheck import BRepCheck_Analyzer
from OCP.BRepFilletAPI import BRepFilletAPI_MakeFillet
from OCP.BRepGProp import BRepGProp
from OCP.BRepMesh import BRepMesh_IncrementalMesh
from OCP.BRepPrimAPI import BRepPrimAPI_MakeCylinder, BRepPrimAPI_MakePrism
from OCP.GeomAbs import GeomAbs_Cylinder, GeomAbs_Plane
from OCP.GProp import GProp_GProps
from OCP.gp import gp_Ax2, gp_Dir, gp_Pnt, gp_Trsf, gp_Vec
from OCP.IFSelect import IFSelect_RetDone
from OCP.ShapeUpgrade import ShapeUpgrade_UnifySameDomain
from OCP.STEPControl import STEPControl_AsIs, STEPControl_Reader, STEPControl_Writer
from OCP.StlAPI import StlAPI_Writer
from OCP.TopAbs import TopAbs_EDGE, TopAbs_FACE, TopAbs_REVERSED, TopAbs_SOLID
from OCP.TopExp import TopExp_Explorer
from OCP.TopoDS import TopoDS, TopoDS_Compound

HERE = os.path.dirname(os.path.abspath(__file__))
SOURCE = os.path.join(HERE, "cad", "fruitport_hood_source.step")

# ---- the face: one flat plane
# The three hoods, by the lean of the face from vertical, over the column toward the shot (the Fruitport hood: 13.06)
LEANS_DEG = (14.0, 12.5, 15.5)
NAMES = {14.0: "A_balanced_14deg", 12.5: "B_close_range_12p5deg", 15.5: "C_capture_15p5deg"}
LABELS = {14.0: "A Balanced, 14°", 12.5: "B Close Range, 12.5°", 15.5: "C Capture, 15.5°"}
# Each face passes through (this far behind the axis, 345 mm up). 49 mm for the two steeper faces (a NECTAR still
# touches 15 mm above the lead-in), 50 mm for the 15.5 degree face, whose lean already brings it in fastest.
FACE_S_AT_345 = {12.5: -49.0, 14.0: -49.0, 15.5: -50.0}
FACE_H_REF = 345.0
# ---- hoods D, E and F: two flat zones, one under the other, meeting at a crease (4 Dec 2026)
# On hood C the team found two separate wear marks: NECTAR's at the centre of the face, POLLEN's near the top.
# So the face below the crease is NECTAR's and the face above it is POLLEN's, each with its own lean. The hood is
# fitted where the drawing puts it (mentor, 4 Dec 2026), so it is the pieces that are not where the drawing has
# them: both marks sit about 30 mm higher than a piece rising up the column's centre line would leave them, which
# is each piece reaching the face about 8 mm forward of that line (WEAR_OFFSET, the piece's offset along the shot,
# never a move of the hood). The crease is placed between the marks, not between the drawing's contacts.
# lower/upper: the leans; crease: its height; upper_through: a point (s, h) the upper zone passes through.
WEAR_OFFSET = 8.0
CREASE_H = 416.0
H_CREASE_H = 395.9      # hood H: 50 mm under the lip (TOP_H, 445.9)
H2_CREASE_H = 385.9     # hood H2: 60 mm under the lip
J_CREASE_H = 390.9      # hood J: 55 mm under the lip
TWO_ZONE = {
    # POLLEN's zone is hood C's face exactly, so POLLEN flies as it does today; NECTAR's is 2 degrees more upright
    "D": dict(lower=13.5, upper=15.5, crease=416.0, upper_through=(-50.0, 345.0)),
    # POLLEN's zone leans 1.5 degrees further, placed to touch a POLLEN at the height hood C does (431.5)
    "E": dict(lower=13.5, upper=17.0, crease=416.0, upper_through=(-26.0, 431.5)),
    # NECTAR's zone is hood C's face exactly, so NECTAR flies as it does today; POLLEN's leans 3 degrees further,
    # from the point of C's face at the crease. The one of the three that does not depend on how upright the
    # pieces rise: a NECTAR 8 mm forward in a lane that holds it within 1.3 mm is rising at a lean, a lean makes
    # every exit steeper than flight.py has it, and a steeper zone under NECTAR (D, E) then costs speed.
    "F": dict(lower=15.5, upper=18.5, crease=CREASE_H,
              upper_through=(FACE_S_AT_345[15.5] + math.tan(math.radians(15.5)) * (CREASE_H - FACE_H_REF), CREASE_H)),
    # From slow-motion video of hood F on 20245 and its results at the CELL (4-5 Dec 2026): at one wheel speed POLLEN
    # lands middle to high and NECTAR low, and the video has NECTAR leaving no steeper than POLLEN (about 61 to 62
    # degrees against POLLEN's 61 to 65). G keeps F's NECTAR zone exactly and leans POLLEN's 2.5 degrees further,
    # from the same crease point: POLLEN leaves about 3.5 degrees flatter and a little slower, so at one wheel speed
    # it comes down onto NECTAR's arc, and one speed table can serve both pieces. No NECTAR boost. The lip is 1.5 mm
    # further forward than F's, so POLLEN has more face, not less.
    "G": dict(lower=15.5, upper=21.0, crease=CREASE_H,
              upper_through=(FACE_S_AT_345[15.5] + math.tan(math.radians(15.5)) * (CREASE_H - FACE_H_REF), CREASE_H)),
    # F with its crease 20 mm lower, 50 mm under the lip at 445.9 (mentor, 5 Dec 2026, from the slow-motion video of F:
    # NECTAR comes off low and the same every time, POLLEN comes off near the crease and changes). A POLLEN on the
    # lane's centre line first touches F about 44 mm under the lip and bounces about 15 mm up the face, so on F its
    # bounce crosses the crease at 30. NECTAR, which fills the lane, rises in the same place every shot (0.6 mm apart
    # in IMG_2508) and touches about 50 to 55 mm under the lip. So the crease goes under every POLLEN that is not
    # leaning back toward the hood by more than about 2 mm; NECTAR's touch stays on C's face, and only the end of its
    # bounce reaches the upper face, the same way each shot. The leans are F's: the Hood Ballistics model gives the
    # two pieces one shared wheel setting about 100 ticks/s wide at 40 to 55 in with 18.5, and less with 20 or more.
    "H": dict(lower=15.5, upper=18.5, crease=H_CREASE_H,
              upper_through=(FACE_S_AT_345[15.5] + math.tan(math.radians(15.5)) * (H_CREASE_H - FACE_H_REF), H_CREASE_H)),
    # H with its crease 10 mm lower again, 60 mm under the lip: supersedes H. H's 50 mm guarded against NECTAR riding
    # 8 mm forward of the lane's centre line, which the turret's 180 degree shots rule out (a fixed offset would flip
    # to 8 mm back there, and the pieces still scored). For centred pieces 50 mm left a POLLEN only about 1.5 mm of
    # room toward the hood before it fell onto the lower face (the game-piece centring session, 5 Dec 2026). At 60 mm
    # the Hood Ballistics model has POLLEN on the upper face from 4 mm toward the hood to 10 mm away, and NECTAR first
    # touching the lower face up to 5 mm away (a centred one about 79 mm down), with the same shared band as H.
    "H2": dict(lower=15.5, upper=18.5, crease=H2_CREASE_H,
               upper_through=(FACE_S_AT_345[15.5] + math.tan(math.radians(15.5)) * (H2_CREASE_H - FACE_H_REF), H2_CREASE_H)),
    # H with its crease 5 mm lower again, 55 mm under the lip (5 Dec 2026). On H a POLLEN on the lane's centre line
    # first touches about 43.5 mm under the lip, only 1.5 to 2 mm of offset back toward the hood from dropping under
    # the crease, while it has about 9 mm the other way before it runs off the lip: the centre sits at the edge of
    # H's POLLEN zone, so a centred POLLEN with any scatter lands on either face, F's problem again. On J POLLEN keeps
    # the upper face from 3 mm toward the hood to 9.5 mm away (Hood Ballistics model): with POLLEN within +-3 mm the
    # model's shared setting is about 45 / 90 / 110 / 105 ticks/s wide at 40 / 45 / 50 / 55 in, against 0 / 20 / 50 / 45
    # on H. The cost is on NECTAR's side: its whole bounce (about 15 mm up the face) must stay under the crease, so
    # its first touch must be at least about 70 mm under the lip (the model has 79 for a centred NECTAR and 73 for
    # one 1.8 mm out, the edge of the launch guide v5's bore). Print J only after that check (README, hood J).
    "J": dict(lower=15.5, upper=18.5, crease=J_CREASE_H,
              upper_through=(FACE_S_AT_345[15.5] + math.tan(math.radians(15.5)) * (J_CREASE_H - FACE_H_REF), J_CREASE_H)),
    # J with both faces 1 degree more upright (mentor team, 5 Dec 2026, after fitting F on 19429: "Hood F is too
    # aggressive of an angle, maybe make it shoot slightly higher"; both robots needed about +115 ticks/s over the speed
    # table on F). Same crease height as J. In the Hood Ballistics model K sends POLLEN off at 62.9 degrees and NECTAR at
    # 67.9 (J: 61.2 and 66.2), needs about 20 to 50 ticks/s less than J at 40 to 55 in, and shares a setting band of
    # about 85 / 105 / 100 / 85 ticks/s at 40 / 45 / 50 / 55 in (J: 50 / 100 / 110 / 105). NECTAR's bounce stays under
    # the crease: a NECTAR 1.8 mm out touches 72 mm under the lip and bounces to 57. POLLEN keeps the upper face from
    # 3 mm toward the hood to 8 mm away. The backup to J if J's POLLEN is steady but needs too much speed.
    "K": dict(lower=14.5, upper=17.5, crease=J_CREASE_H,
              upper_through=(FACE_S_AT_345[15.5] + math.tan(math.radians(14.5)) * (J_CREASE_H - FACE_H_REF), J_CREASE_H)),
    # J with NECTAR's face 2 degrees more upright and POLLEN's 0.5 degrees more upright, same crease (6 Dec 2026). From the
    # Hood Ballistics model fitted to 20245's 5 Dec sheet on J at 52 in (LAUNCHING DATA: POLLEN 88%, NECTAR 86% at 1665;
    # POLLEN's top edge about 1695; NECTAR's misses low whatever the speed): NECTAR carries about 0 to 1% over POLLEN,
    # not the 3% the model had, POLLEN's ranges sit about 20 ticks/s above the model's, and the piece after a NECTAR meets
    # wheels about 35 ticks/s fast. Fitted, the model gives J about 91-95% POLLEN and 82-88% NECTAR at 52 in (the sheet:
    # 88/86 with side misses) and flat C almost no NECTAR (as seen). Searched for 40 to 52 in, Q gives about 86/95, 97/90,
    # 95/81, 91/81 % (POLLEN/NECTAR) at 40/45/50/52 in with carry 0, and 86/94, 98/93, 97/88, 95/87 with carry 1%; J gives
    # 67/86, 95/81, 91/82, 91/82 and 67/88, 95/90, 95/88, 95/88. K (both faces up) comes out below J. Letters N, O and P
    # are skipped: N and P mean NECTAR and POLLEN in the team's sheets, and O reads as 0.
    "Q": dict(lower=13.5, upper=18.0, crease=J_CREASE_H,
              upper_through=(FACE_S_AT_345[15.5] + math.tan(math.radians(13.5)) * (J_CREASE_H - FACE_H_REF), J_CREASE_H)),
}
REVISIONS = {"G": "5 DEC 2026", "H": "5 DEC 2026", "H2": "5 DEC 2026", "J": "5 DEC 2026", "K": "6 DEC 2026", "Q": "6 DEC 2026"}   # a hood added after REVISION was set carries its own date
NAMES.update({"D": "D_two_zone_13p5_under_15p5deg", "E": "E_two_zone_13p5_under_17deg",
              "F": "F_two_zone_15p5_under_18p5deg", "G": "G_two_zone_15p5_under_21deg",
              "H": "H_two_zone_15p5_under_18p5deg_low_crease",
              "H2": "H2_two_zone_15p5_under_18p5deg_crease_60",
              "J": "J_two_zone_15p5_under_18p5deg_crease_55mm",
              "K": "K_two_zone_14p5_under_17p5deg_crease_55mm",
              "Q": "Q_two_zone_13p5_under_18deg_crease_55mm"})
LABELS.update({"D": "D Two-zone, 13.5° under 15.5°", "E": "E Two-zone, 13.5° under 17°",
               "F": "F Two-zone, 15.5° under 18.5°", "G": "G Two-zone, 15.5° under 21°",
               "H": "H Two-zone, 15.5° under 18.5°, crease 50 mm under the lip",
               "H2": "H2 Two-zone, 15.5° under 18.5°, crease 60 mm under the lip",
               "J": "J Two-zone, 15.5° under 18.5°, crease 55 mm under the lip",
               "K": "K Two-zone, 14.5° under 17.5°, crease 55 mm under the lip",
               "Q": "Q Two-zone, 13.5° under 18°, crease 55 mm under the lip"})
HOODS = LEANS_DEG + tuple(TWO_ZONE)   # every hood this file builds: a flat hood is named by its lean
# The lip. The 18 in limit is 457.2 mm and the CAD had the lip 7.3 mm under it at 449.9, but with hood C fitted
# the robot measured 18.0 to 18.1 in at the lip (mentor, 4 Dec 2026): 7 to 10 mm more than the CAD, cause not
# found (the wheels are not in the CAD). So the lip comes down 4 mm, to measure about 17.85 to 17.95 in. No more
# than that in the print: a POLLEN 8 mm forward touches 15 to 16 mm below this lip and rubs about 15 mm up the
# face, so every millimetre off the top is face a POLLEN may be using, and a lip still too tall can be sanded.
TOP_H = 445.9
# ---- the lead-in under the face, so a NECTAR still ringing from the wheels meets a ramp, not a corner
LEADIN_TOP_H = 348.5
LEADIN_BOTTOM_S = -52.5       # the turret gear's bore is 52 to 52.5 mm in radius: the hood never overhangs it
# ---- the top: no shelf. A 1.5 mm flat at the lip, then it falls away to the back, so a ball that comes down on
# the hood rolls off behind the turret, not back into the column
TOP_FLAT = 1.5
TOP_SLOPE_DEG = 15.0         # was 20 with the lip 4 mm higher: the slope must still clear the old hood's top
# ---- two blind holes in the back for the turret's magnetic home switch (mentor, 4 Dec 2026: screws, not tape):
# for M3 screws cutting their own thread, 16 mm apart about the centre, between the two 3.8 mm holes
SWITCH_HOLE_D = 2.7
SWITCH_HOLE_SPACING = 16.0
SWITCH_HOLE_H = 358.8
SWITCH_HOLE_DEPTH = 10.0     # the hood is 18 mm thick there: 8 mm is left to the face
# ---- lettering, engraved (mentor, 4 Dec 2026). On the top, the team's name as the Fruitport hood has it, read
# from in front of the robot, centred on the sloped top. On the back, small and out of the way, which hood this
# is, its lean and its revision. A change to any hood's shape changes REVISION.
REVISION = "4 DEC 2026"
TEXT_DEPTH = 1.0
TEXT_TOLERANCE = 0.02        # how far a letter's flats may stand off its true curve
LETTER = {14.0: "A", 12.5: "B", 15.5: "C", "D": "D", "E": "E", "F": "F", "G": "G", "H": "H", "H2": "H2", "J": "J", "K": "K", "Q": "Q"}
# the top's lines, back one first: the text, its capital height and the widest it may be; and the gap between them
TOP_NAME = (("MONA SHORES", 9.0, 72.0), ("FTC", 8.0, 30.0))
TOP_NAME_GAP = 3.0
# the back's lines, top one first: the height of each line's middle, its capital height and the widest it may be.
# All between the holes at h 358.8 and 406.8 and inside the back's flat middle (21 mm either side of centre).
BACK_TEXT_DEPTH = 0.6
BACK_LINES = ((393.0, 4.5, 30.0), (386.0, 3.2, 30.0), (380.5, 3.2, 30.0))
LIP_FILLET_R = 0.6           # the lip's front edge, rounded so it prints and wears as a bead, not a knife edge
# ---- where the flat face is, across the hood, below the old hood's top: the old flat centre and its two curved
# flanks. Outside it the old side lands stay as they are (they hold the side plates' screws).
BAND_L = (-38.5, 38.9)
OLD_TOP_H = 432.6            # the Fruitport hood's top; above it the new face is the hood's full width
EXTENSION_FROM_H = 428.0     # the extension starts inside the old body, below its sloped top
# ---- from the Fruitport hood (measured from the STEP by measure())
BOTTOM_H = 342.76
BACK_S = -64.41
SIDES_L = (-53.8, 54.2)
# The extension stands 0.3 mm inside the side plates' inner faces (l -53.77 and +54.18), so the new material
# beside the plates' top 4.6 mm never bears on them
EXTENSION_L = (-53.45, 53.85)
BACK_CORNER_R = 68.9
# The holes that run through to the old face (the two 8 mm bores at h 350.8 and the two 3.8 mm screw holes at
# h 358.8, all along the shot at l about +-16) are found in the source by through_holes() and kept open to the new face.
THROUGH_HOLES_BELOW_H = 365.0
REOPEN_EXTRA_R = 0.2


def load_solids(path):
    reader = STEPControl_Reader()
    if reader.ReadFile(path) != IFSelect_RetDone:
        raise SystemExit("cannot read " + path)
    reader.TransferRoots()
    out, ex = [], TopExp_Explorer(reader.OneShape(), TopAbs_SOLID)
    while ex.More():
        out.append(ex.Current())
        ex.Next()
    return out


def volume(shape):
    g = GProp_GProps()
    BRepGProp.VolumeProperties_s(shape, g)
    return g.Mass()


class Frame:
    """The hood frame, found from the Fruitport hood itself: its leaning face gives up and the shot direction, the
    axis of its curved back gives the turret axis."""

    def __init__(self, hood):
        best, axis = None, None
        fx = TopExp_Explorer(hood, TopAbs_FACE)
        while fx.More():
            f = TopoDS.Face(fx.Current())
            a = BRepAdaptor_Surface(f)
            if a.GetType() == GeomAbs_Plane:
                g = GProp_GProps()
                BRepGProp.SurfaceProperties_s(f, g)
                d = a.Plane().Axis().Direction()
                n = np.array([d.X(), d.Y(), d.Z()])
                if f.Orientation() == TopAbs_REVERSED:
                    n = -n
                if 0.15 < abs(n[1]) < 0.4 and (best is None or g.Mass() > best[0]):
                    c = g.CentreOfMass()
                    best = (g.Mass(), n, np.array([c.X(), c.Y(), c.Z()]))
            elif a.GetType() == GeomAbs_Cylinder and abs(a.Cylinder().Radius() - BACK_CORNER_R) < 0.1:
                lo = a.Cylinder().Axis().Location()
                axis = np.array([lo.X(), lo.Y(), lo.Z()])
            fx.Next()
        _, n, centre = best
        self.up = -np.sign(n[1]) * np.array([0.0, 1.0, 0.0])   # the face looks down
        shot = n - np.dot(n, self.up) * self.up
        self.shot = shot / np.linalg.norm(shot)
        self.lat = np.cross(self.up, self.shot)
        self.old_lean = math.asin(abs(np.dot(n, self.up)))
        # the bottom plane's y in the file, from the lowest point of the solid
        ys = mesh_points(hood)[:, 1] * self.up[1]
        y_bottom = ys.min() * self.up[1]
        self.origin = np.array([axis[0], y_bottom, axis[2]])    # on the axis, at the hood's bottom
        c = self.to_hood(centre)
        self.old_face = (c[0], c[2])                            # a point (s, h) on the old face's centre line

    def to_hood(self, p):
        d = np.asarray(p, float) - self.origin
        return np.array([d @ self.shot, d @ self.lat, BOTTOM_H + d @ self.up])

    def to_file(self, s, l, h):
        return self.origin + s * self.shot + l * self.lat + (h - BOTTOM_H) * self.up

    def old_s(self, h):
        return self.old_face[0] + math.tan(self.old_lean) * (h - self.old_face[1])


def mesh_points(shape):
    BRepMesh_IncrementalMesh(shape, 0.05, False, 0.2, True)
    from OCP.TopLoc import TopLoc_Location
    pts, fx = [], TopExp_Explorer(shape, TopAbs_FACE)
    while fx.More():
        loc = TopLoc_Location()
        tri = BRep_Tool.Triangulation_s(TopoDS.Face(fx.Current()), loc)
        if tri is not None:
            t = loc.Transformation()
            for i in range(1, tri.NbNodes() + 1):
                p = tri.Node(i).Transformed(t)
                pts.append((p.X(), p.Y(), p.Z()))
        fx.Next()
    return np.array(pts)


def name(lean):
    return NAMES[lean]


def face_s(lean, h):
    """How far behind the axis the face is at height h. `lean` names the hood: a flat hood's lean, or a two-zone hood's letter."""
    if lean in TWO_ZONE:
        z = TWO_ZONE[lean]
        s0, h0 = z["upper_through"]
        upper = lambda hh: s0 + math.tan(math.radians(z["upper"])) * (hh - h0)
        if h >= z["crease"]:
            return upper(h)
        return upper(z["crease"]) - math.tan(math.radians(z["lower"])) * (z["crease"] - h)
    return FACE_S_AT_345[lean] + math.tan(math.radians(lean)) * (h - FACE_H_REF)


def face_corners(lean, low, high):
    """The face's corners strictly between two heights, bottom first: a two-zone hood's crease, else none."""
    if lean in TWO_ZONE and low < TWO_ZONE[lean]["crease"] < high:
        return [(face_s(lean, TWO_ZONE[lean]["crease"]), TWO_ZONE[lean]["crease"])]
    return []


def prism(fr, profile, l0, l1):
    """A profile of (s, h) points, extruded across the hood from l0 to l1."""
    poly = BRepBuilderAPI_MakePolygon()
    for s, h in profile:
        poly.Add(gp_Pnt(*fr.to_file(s, l0, h)))
    poly.Close()
    face = BRepBuilderAPI_MakeFace(poly.Wire()).Face()
    return BRepPrimAPI_MakePrism(face, gp_Vec(*((l1 - l0) * fr.lat))).Shape()


def revision_lines(lean):
    """Which hood, its lean and its revision, as the back's three lines: "HOOD F", "15.5°/18.5°", "4 DEC 2026"."""
    z = TWO_ZONE.get(lean)
    return ("HOOD " + LETTER[lean], "%g°/%g°" % (z["lower"], z["upper"]) if z else "%g°" % lean, REVISIONS.get(lean, REVISION))


def fewer_points(loop, tolerance):
    """A closed outline with the points that are within `tolerance` of the line between their neighbours dropped
    (Douglas-Peucker), so a letter's curve is a few dozen flats and not hundreds."""
    def keep(a, b):
        if b - a < 2:
            return []
        d = loop[b % len(loop)] - loop[a]
        rest = loop[a + 1:b] - loop[a]
        off = np.abs(rest[:, 0] * d[1] - rest[:, 1] * d[0]) / max(float(np.hypot(*d)), 1e-9) if np.hypot(*d) > 1e-9 \
            else np.hypot(rest[:, 0], rest[:, 1])
        k = int(off.argmax())
        return keep(a, a + 1 + k) + [a + 1 + k] + keep(a + 1 + k, b) if off[k] > tolerance else []
    far = int(np.hypot(*(loop - loop[0]).T).argmax())
    return loop[sorted({0, far, *keep(0, far), *keep(far, len(loop))})]


def text_loops(text, cap, max_width):
    """The outlines of a line of text, baseline at y = 0 and centred on x = 0, capitals `cap` tall, squeezed to
    `max_width` if wider: [(outline, [holes])], each a list of (x, y). The font is the bold DejaVu Sans that
    matplotlib carries, so the same letters come out on any machine."""
    from matplotlib.font_manager import FontProperties
    from matplotlib.path import Path
    from matplotlib.textpath import TextPath
    font = FontProperties(family="DejaVu Sans", weight="bold")
    scale = cap / TextPath((0, 0), "H", size=100, prop=font).get_extents().height
    loops = [np.asarray(q[:-1]) * scale for q in TextPath((0, 0), text, size=100, prop=font).to_polygons(closed_only=True)
             if len(q) > 3]
    lo, hi = min(q[:, 0].min() for q in loops), max(q[:, 0].max() for q in loops)
    squeeze = min(1.0, max_width / (hi - lo))
    loops = [fewer_points(np.column_stack(((q[:, 0] - (lo + hi) / 2) * squeeze, q[:, 1])), TEXT_TOLERANCE) for q in loops]
    inside = [sum(Path(o).contains_point(q[0]) for o in loops if o is not q) for q in loops]
    out = []
    for q, depth in zip(loops, inside):
        if depth % 2 == 0:
            out.append((q, [h for h, d in zip(loops, inside) if d == depth + 1 and Path(q).contains_point(h[0])]))
    return out


def lettering(fr, lines, place, start_to_end):
    """Every letter of `lines` as one compound of prisms. place(x, y, line) gives a letter's point in the file;
    start_to_end is the vector each outline is swept along."""
    def swept(outline, line):
        poly = BRepBuilderAPI_MakePolygon()
        for x, y in outline:
            poly.Add(gp_Pnt(*place(x, y, line)))
        poly.Close()
        return BRepPrimAPI_MakePrism(BRepBuilderAPI_MakeFace(poly.Wire()).Face(), gp_Vec(*start_to_end)).Shape()
    letters, builder = TopoDS_Compound(), BRep_Builder()
    builder.MakeCompound(letters)
    for line in lines:
        for outline, holes in text_loops(line[0], line[2], line[3]):
            solid = swept(outline, line)
            for hole in holes:
                solid = op(BRepAlgoAPI_Cut, solid, swept(hole, line))
            builder.Add(letters, solid)
    return letters


def engrave(hood, fr, lean):
    """The lettering: the name cut TEXT_DEPTH into the sloped top, the designation BACK_TEXT_DEPTH into the back."""
    # the top: read from in front of the robot, so a line runs along +l and its capitals stand toward the back.
    # The two lines together sit midway between the lip's flat and the back edge.
    flat_s = face_s(lean, TOP_H) - TOP_FLAT
    slope = math.tan(math.radians(TOP_SLOPE_DEG))
    deep = sum(cap for _, cap, _ in TOP_NAME) + TOP_NAME_GAP * (len(TOP_NAME) - 1)
    back_edge = (flat_s + BACK_S) / 2 - deep / 2
    lines = []
    for text, cap, width in TOP_NAME:
        lines.append((text, back_edge + cap / 2, cap, width))
        back_edge += cap + TOP_NAME_GAP
    low = OLD_TOP_H - 6
    letters = lettering(fr, lines, lambda x, y, line: fr.to_file(line[1] + line[2] / 2 - y, x, low), (TOP_H + 4 - low) * fr.up)
    skin = prism(fr, [(BACK_S - 2, TOP_H - (flat_s - BACK_S + 2) * slope - TEXT_DEPTH), (flat_s, TOP_H - TEXT_DEPTH),
                      (flat_s, TOP_H + 4), (BACK_S - 2, TOP_H + 4)], SIDES_L[0] - 2, SIDES_L[1] + 2)
    hood = op(BRepAlgoAPI_Cut, hood, op(BRepAlgoAPI_Common, letters, skin))
    # the back: read from behind the robot, so a line runs along -l and stands up
    lines = [(text, h, cap, width) for text, (h, cap, width) in zip(revision_lines(lean), BACK_LINES)]
    letters = lettering(fr, lines, lambda x, y, ln: fr.to_file(BACK_S - 1, -x, ln[1] - ln[2] / 2 + y), (1 + BACK_TEXT_DEPTH) * fr.shot)
    return op(BRepAlgoAPI_Cut, hood, letters)


def cylinder_along(fr, start, direction, radius, length):
    return BRepPrimAPI_MakeCylinder(gp_Ax2(gp_Pnt(*start), gp_Dir(*direction)), radius, length).Shape()


def through_holes(old, fr):
    """The old hood's holes along the shot that open on its face: (radius, a point on the axis, in the file)."""
    found, fx = {}, TopExp_Explorer(old, TopAbs_FACE)
    while fx.More():
        a = BRepAdaptor_Surface(TopoDS.Face(fx.Current()))
        if a.GetType() == GeomAbs_Cylinder and a.Cylinder().Radius() < 5:
            ax = a.Cylinder().Axis()
            d = np.array([ax.Direction().X(), ax.Direction().Y(), ax.Direction().Z()])
            lo = np.array([ax.Location().X(), ax.Location().Y(), ax.Location().Z()])
            h = fr.to_hood(lo)
            if abs(abs(d @ fr.shot) - 1) < 1e-6 and h[2] < THROUGH_HOLES_BELOW_H:
                found[(round(a.Cylinder().Radius(), 3), round(h[1], 2), round(h[2], 2))] = (a.Cylinder().Radius(), lo)
        fx.Next()
    return list(found.values())


def lip_spans(edges, fr):
    out = []
    for e in edges:
        c = BRepAdaptor_Curve(e)
        out.append([fr.to_hood([(q := c.Value(t)).X(), q.Y(), q.Z()]) for t in (c.FirstParameter(), c.LastParameter())])
    return out


def op(cls, a, b):
    o = cls(a, b)
    o.Build()
    if not o.IsDone():
        raise SystemExit(cls.__name__ + " failed")
    return o.Shape()


def build(lean=14.0):
    old = load_solids(SOURCE)[0]                 # "Hood 13 deg"; the other two solids are the side plates
    fr = Frame(old)

    def new_s(h):
        return face_s(lean, h)

    lead_slope = (new_s(LEADIN_TOP_H) - LEADIN_BOTTOM_S) / (LEADIN_TOP_H - BOTTOM_H)
    corners = face_corners(lean, LEADIN_TOP_H, OLD_TOP_H)
    if face_corners(lean, EXTENSION_FROM_H - 0.01, TOP_H):
        raise SystemExit("a crease in the extension is not built: keep it below %.0f" % EXTENSION_FROM_H)

    # 1. fill from just inside the old face out to the new plane, across the band
    fill = prism(fr, [(fr.old_s(BOTTOM_H) - 4, BOTTOM_H), (LEADIN_BOTTOM_S, BOTTOM_H),
                      (new_s(LEADIN_TOP_H), LEADIN_TOP_H), *corners, (new_s(OLD_TOP_H), OLD_TOP_H),
                      (fr.old_s(OLD_TOP_H) - 4, OLD_TOP_H)], *BAND_L)
    hood = op(BRepAlgoAPI_Fuse, old, fill)
    # 2. shave whatever of the old flanks stands in front of the new plane and its lead-in, across the band
    shave = prism(fr, [(LEADIN_BOTTOM_S - lead_slope, BOTTOM_H - 1), (40, BOTTOM_H - 1), (40, OLD_TOP_H),
                       (new_s(OLD_TOP_H), OLD_TOP_H), *reversed(corners), (new_s(LEADIN_TOP_H), LEADIN_TOP_H)], *BAND_L)
    hood = op(BRepAlgoAPI_Cut, hood, shave)
    # 3. the extension: the old outline (flat back, rounded back corners, flat sides) carried up to the lip
    back_h = TOP_H - (new_s(TOP_H) - TOP_FLAT - BACK_S) * math.tan(math.radians(TOP_SLOPE_DEG))
    if back_h < OLD_TOP_H + 1:
        raise SystemExit("the sloped top would uncover the old hood's top")
    ext = prism(fr, [(BACK_S, EXTENSION_FROM_H), (new_s(EXTENSION_FROM_H), EXTENSION_FROM_H),
                     (new_s(TOP_H), TOP_H), (new_s(TOP_H) - TOP_FLAT, TOP_H), (BACK_S, back_h)], *EXTENSION_L)
    round_back = cylinder_along(fr, fr.to_file(0, 0, EXTENSION_FROM_H - 5), fr.up, BACK_CORNER_R,
                                TOP_H - EXTENSION_FROM_H + 10)
    hood = op(BRepAlgoAPI_Fuse, hood, op(BRepAlgoAPI_Common, ext, round_back))
    # 4. reopen the holes the fill closed, on their own axes, through to the new face as they were to the old. The
    # reopened front end is 0.4 mm wider than the old hole, so the tool never lies on the old wall; it starts
    # 5.5 mm behind the old face, so the back of each screw hole, where the M4 threads in, keeps its 3.8 mm.
    holes = through_holes(old, fr)
    if len(holes) != 4:
        raise SystemExit("expected the 2 bores and 2 screw holes on the face, found %d" % len(holes))
    for r, on_axis in holes:
        h = fr.to_hood(on_axis)[2]
        start = on_axis + ((fr.to_file(fr.old_s(h) - 5.5, 0, BOTTOM_H) - on_axis) @ fr.shot) * fr.shot
        hood = op(BRepAlgoAPI_Cut, hood, cylinder_along(fr, start, fr.shot, r + REOPEN_EXTRA_R, 40))
    # the switch's two screw holes, in from the flat back
    for side in (-1, 1):
        start = fr.to_file(BACK_S - 1, side * SWITCH_HOLE_SPACING / 2, SWITCH_HOLE_H)
        hood = op(BRepAlgoAPI_Cut, hood, cylinder_along(fr, start, fr.shot, SWITCH_HOLE_D / 2, SWITCH_HOLE_DEPTH + 1))
    unify = ShapeUpgrade_UnifySameDomain(hood, True, True, True)
    unify.Build()
    hood = unify.Shape()
    # 5. round the lip's front edge: the one straight edge at the top of the face
    lip_edges, ex = [], TopExp_Explorer(hood, TopAbs_EDGE)
    while ex.More():
        e = TopoDS.Edge(ex.Current())
        c = BRepAdaptor_Curve(e)
        ends = [fr.to_hood([(q := c.Value(t)).X(), q.Y(), q.Z()]) for t in (c.FirstParameter(), c.LastParameter())]
        if all(abs(q[2] - TOP_H) < 0.01 and abs(q[0] - new_s(TOP_H)) < 0.01 for q in ends) \
                and abs(ends[0][1] - ends[1][1]) > 1 and not any(e.IsSame(k) for k in lip_edges):
            lip_edges.append(e)
        ex.Next()
    if not lip_edges or abs(sum(abs(a[1] - b[1]) for a, b in lip_spans(lip_edges, fr)) - (EXTENSION_L[1] - EXTENSION_L[0])) > 0.1:
        raise SystemExit("the lip edge was not found whole (%d pieces)" % len(lip_edges))
    fillet = BRepFilletAPI_MakeFillet(hood)
    for e in lip_edges:
        fillet.Add(LIP_FILLET_R, e)
    fillet.Build()
    if not fillet.IsDone():
        raise SystemExit("the lip fillet failed")
    hood = engrave(fillet.Shape(), fr, lean)
    solids, ex = [], TopExp_Explorer(hood, TopAbs_SOLID)
    while ex.More():
        solids.append(ex.Current())
        ex.Next()
    if len(solids) != 1 or not BRepCheck_Analyzer(hood).IsValid():
        raise SystemExit("the hood is not one valid solid (%d solids)" % len(solids))
    return old, hood, fr


def write(hood, fr, lean):
    w = STEPControl_Writer()
    w.Transfer(hood, STEPControl_AsIs)
    if w.Write(os.path.join(HERE, "cad", name(lean) + ".step")) != IFSelect_RetDone:
        raise SystemExit("STEP not written")
    # The print: on its side, so the layers run along the ball's path and the face is a wall, not a stair.
    # Print frame: X = height, Y = along the shot, Z = across the hood (a right-handed turn, not a mirror).
    t = gp_Trsf()
    o = fr.to_file(BACK_S, SIDES_L[0], BOTTOM_H)
    rows = [fr.up, fr.shot, fr.lat]
    t.SetValues(*[v for row in rows for v in (*row, -float(row @ o))])
    printed = BRepBuilderAPI_Transform(hood, t, True).Shape()
    BRepMesh_IncrementalMesh(printed, 0.03, False, 0.15, True)
    stl = StlAPI_Writer()
    stl.ASCIIMode = False
    if not stl.Write(printed, os.path.join(HERE, "print", name(lean) + ".stl")):
        raise SystemExit("STL not written")


def write_spare_side_plates():
    """The Fruitport hood's two side plates, unchanged, as spares: each lying on its inner face."""
    solids = load_solids(SOURCE)
    fr = Frame(solids[0])
    for plate in solids[1:]:
        pts = np.array([fr.to_hood(p) for p in mesh_points(plate)])
        side = 1.0 if pts[:, 1].mean() > 0 else -1.0
        rows = [fr.up, side * fr.shot, side * fr.lat]          # a half turn about "up" for the other plate: no mirror
        low = np.array([min(pts @ np.array(axis)) for axis in ((0, 0, 1), (side, 0, 0), (0, side, 0))])
        t = gp_Trsf()
        o = fr.to_file(0, 0, BOTTOM_H)
        t.SetValues(*[v for row, lo, ref in zip(rows, low, (BOTTOM_H, 0, 0)) for v in (*row, -float(row @ o) - (lo - ref))])
        printed = BRepBuilderAPI_Transform(plate, t, True).Shape()
        BRepMesh_IncrementalMesh(printed, 0.03, False, 0.15, True)
        stl = StlAPI_Writer()
        stl.ASCIIMode = False
        if not stl.Write(printed, os.path.join(HERE, "print", "side_plate_spare_%s.stl" % ("left" if side > 0 else "right"))):
            raise SystemExit("side plate STL not written")


if __name__ == "__main__":
    os.makedirs(os.path.join(HERE, "print"), exist_ok=True)
    only = [a for a in sys.argv[1:]]          # e.g. "python3 parts.py G" builds only hood G
    if not only:
        write_spare_side_plates()
    for lean in (HOODS if not only else [h for h in HOODS if str(h) in only]):
        old, hood, fr = build(lean)
        write(hood, fr, lean)
        pts = np.array([fr.to_hood(p) for p in mesh_points(hood)])
        print("%s: old face lean %.2f deg; volume old %.1f cm3, new %.1f cm3" % (
            name(lean), math.degrees(fr.old_lean), volume(old) / 1000, volume(hood) / 1000))
        print("   s %.2f..%.2f  l %.2f..%.2f  h %.2f..%.2f; lip s %.2f at h %.1f" % (
            pts[:, 0].min(), pts[:, 0].max(), pts[:, 1].min(), pts[:, 1].max(), pts[:, 2].min(), pts[:, 2].max(),
            face_s(lean, TOP_H), TOP_H))
