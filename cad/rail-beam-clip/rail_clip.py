"""A clip that holds one Adafruit 2168 beam-break half at the end of a goBILDA goRAIL (1109 series): the sensor
flush with the rail's end, hanging past the rail's bottom corner, its LED looking straight out of the rail's face
across the lane. Two of them, on the two rails either side of the lane (one each hand), make the beam across the
lane through the ball. The mentor's photo of 1 Dec 2026 (the sensor held at the end of B, an M3 T-nut in its slot)
is the layout.

    pip install cadquery
    python3 cad/rail-beam-clip/rail_clip.py      # writes rail_clip_{right,left}.step, .stl and .3mf next to this file

Right and left are mirror images. Looking at a rail's face from the lane, a rail whose end is on your right takes
`right`; the rail across the lane, seen from the lane, has the same end on your left, so it takes `left`. Either
holds the emitter or the receiver.

It bolts into the T-slot down the middle of the rail's face with two x 6 button heads (RAIL_SCREW: M3 into slide-in
M3 T-nuts, the mentor's pick, or M4 into goRAIL nuts). Both in the one slot keep it square; one alone lets it turn.
The nuts slide: line the clip's end up with the rail's end, then tighten.

The sensor lies on the plate, LED face out, along the rail's end (behind a 1.6 mm side wall flush with it), LED end
down past the rail's bottom face by DROP. Crush ribs on both side walls grip its sides, as beam_fit_test's pockets do (the mentor's
pick of its grips, 1 Dec 2026), and it snaps in: LED end first under the lip on the
bottom wall, then pressed flat, the two side walls flexing out on their hooks' ramps and clicking back over the
body's long edges. The side walls are cantilevers off the plate, slit from the bottom wall, so they flex. The M2 x 12
through the body's hole into a nut in the plate's underside is a backup, not needed to hold it.

goRAIL profile, from goBILDA's own STEP (1109-0024-0048) and drawing: 24 mm square; on each face one T-slot, 8 mm
wide at the face, under a 2 mm lip, then a cavity 11 mm wide and 2 mm deep (4 mm below the face to its floor). So a
rail screw can reach at most 4 mm past the face: 2.5 mm of ear under the head and an x 6 reach 3.5 mm.

Sensor, from the mentor's model in PR #768 (cad/beam-mount/ref/ir_break_beam_5mm.step): 20 x 10 x 8.1 mm, the LED
5 mm from one end with a d8 ring 0.5 mm proud round it, the mounting hole 10 mm from the LED. BODY_T is 9, the
datasheet's, as in #768 (the mentor's choice): an 8.1 body has 0.9 mm under the lip, which 1 mm foam tape on its
back takes up.

Millimetres. Frame (the right hand): origin at the rail's end, on its face, on the slot's centre line; the rail runs
along -X, +Y is up across the face (the rail's bottom face at Y = -12), +Z out of the face toward the lane. Prints
plate down, as exported: no supports.
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

# ---- the sensor (Adafruit 2168, the mentor's model in #768) ----
BODY_L = 20.0
BODY_W = 10.0
BODY_T = 9.0                 # the datasheet's 9 (the model measures 8.1): the lip sits this high
LED_FROM_END = 5.0
LED_TO_SCREW = 10.0
FIT = 0.15                   # clearance, wall to body
# ---- its screw: M2 x 12 into an M2 nut in the plate's underside ----
S_CLEAR = 2.4
S_NUT_AF = 4.0
S_NUT_T = 2.0                # pocket depth from the underside (a 1.6 mm M2 nut)
# ---- goRAIL (goBILDA's STEP and drawing for 1109) ----
RAIL_W = 24.0
SLOT_DEPTH = 4.0             # face to the cavity's floor: a rail screw must end short of it
# ---- where the sensor sits ----
DROP = 8.0                   # the body's LED end this far below the rail's bottom face: the LED 3 mm below it.
                             # From the mentor's photo, by eye: set it to where the beam should cross the ball
# ---- the print ----
PLATE_T = 4.0                # under the sensor: an M2 x 12 through an 8.1 body ends flush with the underside
EAR_T = 2.5                  # under the rail screws' heads: an x 6 ends 3.5 mm past the face, 0.5 short of the floor
RAIL_SCREW = "M3"            # "M3" (slide-in M3 T-nuts, the mentor's pick, 1 Dec 2026) or "M4" (goRAIL nuts)
RAIL_CLEAR = {"M3": 3.4, "M4": 4.4}[RAIL_SCREW]
EAR_R = {"M3": 4.0, "M4": 5.0}[RAIL_SCREW]      # button heads: M3 5.7, M4 7.6 across
RAIL_SCREW_LEN = 6.0
SCREW_PITCH = 16.0           # the two rail screws, this far apart along the slot
WALL = 2.0                   # the bottom wall (the LED end)
SIDE_WALL = 1.6              # the two side walls: thin, so they flex out as the body snaps in
SLIT = 0.6                   # the slit between each side wall and the bottom wall, so they flex freely
HOOK_OVER = 0.7              # each side wall's hook reaches this far over the body's top edge: short of the
                             # LED's d8 ring, which is 1 mm in from each side
HOOK_LAND = 0.4              # the hook's flat face before its lead-in ramp
HOOK_H = 1.6                 # the hook's height: the ramp the body's edge pushes the wall out on
RIB_CRUSH = 0.35             # each crush rib reaches this far into the body's side: beam_fit_test's grips (PR #768,
                             # 0.15 / 0.25 / 0.35, one notch per 0.1 on its wall); 0.35, the 3-notch pocket, the mentor's pick, 1 Dec 2026
RIB_BASE = 1.2               # a rib's width where it meets the wall (a triangle in plan, the wall's full height)
RIB_FROM_LED_END = (3.0, 11.0)   # the ribs along each side wall: clear of the body's side grooves (0.5 deep, 4 to 6 mm
                             # from its wire end, so 14 to 16 from its LED end)
GROOVES_FROM_LED_END = (14.0, 16.0)
LIP = 0.8                    # the lip over the LED end: short of the LED's ring (1 mm in)
LIP_T = 1.2
LIP_GAP = 0.1                # the lip's and the hooks' undersides this far above the body's top (at BODY_T)

assert RAIL_SCREW_LEN - EAR_T < SLOT_DEPTH      # the rail screw's tip stops short of the cavity's floor
for _r in RIB_FROM_LED_END:                      # no rib in a side groove, none on the slit
    assert not (GROOVES_FROM_LED_END[0] - RIB_BASE / 2 - 0.3 < _r < GROOVES_FROM_LED_END[1] + RIB_BASE / 2 + 0.3)
    assert _r - RIB_BASE / 2 > SLIT


def box(x0, x1, y0, y1, z0, z1):
    return cq.Workplane("XY").box(x1 - x0, y1 - y0, z1 - z0, centered=False).translate((x0, y0, z0))


def z_hole(x, y, z0, z1, d):
    return cq.Workplane("XY").workplane(offset=z0).center(x, y).circle(d / 2).extrude(z1 - z0)


def hex_pocket(x, y, z0, z1, af):
    return cq.Workplane("XY").workplane(offset=z0).center(x, y).polygon(6, af / 0.866).extrude(z1 - z0)


def layout():
    """The sizes every other piece is placed from (right hand)."""
    bx1 = -SIDE_WALL - FIT                            # the body's side at the rail's end, behind the outer wall
    bx0 = bx1 - BODY_W                                # ...and its inner side
    by0 = -RAIL_W / 2 - DROP                          # the body's LED end
    by1 = by0 + BODY_L + FIT
    cx = (bx0 + bx1) / 2
    led = (cx, by0 + LED_FROM_END)
    m2 = (cx, by0 + LED_FROM_END + LED_TO_SCREW)
    wall_x = bx0 - FIT - SIDE_WALL                    # the clip's inner edge
    s1 = wall_x - 1.0 - EAR_R                         # the rail screws, on the slot's centre line
    return dict(bx0=bx0, bx1=bx1, by0=by0, by1=by1, led=led, m2=m2, wall_x=wall_x,
                screws=(s1, s1 - SCREW_PITCH))


def hook(x_face, toward, y0, y1, zh):
    """A snap hook along a side wall's top: flat underside at zh reaching HOOK_OVER from the wall's inner face
    x_face in direction toward (+1 or -1), then a ramp back up to the wall's top for the lead-in."""
    pts = [(x_face, zh), (x_face + toward * HOOK_OVER, zh), (x_face + toward * HOOK_OVER, zh + HOOK_LAND),
           (x_face, zh + HOOK_H)]
    return cq.Workplane("XZ", origin=(0, y1, 0)).polyline(pts).close().extrude(y1 - y0)


def rib(x_face, side, y, z0, z1):
    """A vertical crush rib on the side wall whose inner face is x_face (side +1: the wall is at +X), its tip
    RIB_CRUSH into the body's side (FIT plus the crush past the wall's face)."""
    tip = x_face - side * (FIT + RIB_CRUSH)
    pts = [(x_face + side * 0.1, y - RIB_BASE / 2), (tip, y), (x_face + side * 0.1, y + RIB_BASE / 2)]
    return cq.Workplane("XY").workplane(offset=z0).polyline(pts).close().extrude(z1 - z0)


def rail_clip(hand="right"):
    L = layout()
    bx0, bx1, by0, by1, wall_x = L["bx0"], L["bx1"], L["by0"], L["by1"], L["wall_x"]
    s1, s2 = L["screws"]
    part = box(wall_x, 0, by0 - WALL, max(by1, EAR_R), 0, PLATE_T)          # under the sensor
    part = part.union(box(s2, wall_x, -EAR_R, EAR_R, 0, EAR_T))           # the arm along the slot
    for x in (s1, s2):
        part = part.union(z_hole(x, 0, 0, EAR_T, 2 * EAR_R))
    zh = PLATE_T + BODY_T + LIP_GAP                                       # the hooks' and the lip's undersides
    wy0 = by0 + SLIT                                                      # the side walls start past the slit
    for x0, x1, face, toward in ((wall_x, bx0 - FIT, bx0 - FIT, 1), (bx1 + FIT, 0, bx1 + FIT, -1)):
        part = part.union(box(x0, x1, wy0, by1, PLATE_T, zh + HOOK_H))   # the side walls, cantilevers off the plate
        part = part.union(hook(face, toward, wy0, by1, zh))
        for r in RIB_FROM_LED_END:
            part = part.union(rib(face, -toward, by0 + r, PLATE_T, zh))
    part = part.union(box(wall_x, 0, by0 - WALL, by0, PLATE_T, zh + LIP_T))              # the bottom wall
    part = part.union(box(bx0 - FIT, bx1 + FIT, by0 - WALL, by0 + LIP, zh, zh + LIP_T))  # ...and its lip
    for c in (z_hole(*L["m2"], -1, PLATE_T + 1, S_CLEAR),
              hex_pocket(*L["m2"], -1, S_NUT_T, S_NUT_AF),
              z_hole(s1, 0, -1, PLATE_T + 1, RAIL_CLEAR),
              z_hole(s2, 0, -1, PLATE_T + 1, RAIL_CLEAR)):
        part = part.cut(c)
    if hand == "left":
        part = part.mirror("YZ")
    return part


def main():
    L = layout()
    for hand in ("right", "left"):
        part = rail_clip(hand)
        solid = part.val()
        assert solid.isValid()
        name = f"rail_clip_{hand}"
        cq.exporters.export(part, os.path.join(HERE, f"{name}.step"))
        for ext in ("stl", "3mf"):
            cq.exporters.export(part, os.path.join(HERE, f"{name}.{ext}"), tolerance=0.01, angularTolerance=0.1)
        bb = solid.BoundingBox()
        print(f"{name}.step/.stl/.3mf  {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm  {solid.Volume() / 1000:.1f} cm3")
    print(f"LED {-RAIL_W / 2 - L['led'][1]:.1f} mm below the rail's bottom face, {-L['led'][0]:.1f} mm in from its end, "
          f"{PLATE_T + 8.1:.1f} mm off the face (8.1 body); rail screws {-L['screws'][0]:.1f} and "
          f"{-L['screws'][1]:.1f} mm from the end")


if __name__ == "__main__":
    main()
