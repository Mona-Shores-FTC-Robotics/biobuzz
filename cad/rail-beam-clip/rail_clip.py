"""A clip that holds one Adafruit 2168 beam-break half on a goBILDA goRAIL (1109 series), its LED looking straight
out of the rail's face. Two of them, on two rails facing each other across the lane, make a beam across the lane.

    pip install cadquery
    python3 cad/rail-beam-clip/rail_clip.py      # writes rail_clip.step, .stl and .3mf next to this file

The same print holds the emitter or the receiver: print two.

It bolts into the T-slot down the middle of any goRAIL face with two x 6 button heads (RAIL_SCREW: M3 into slide-in
M3 T-nuts, the mentor's pick, or M4 into goRAIL nuts) slid into the slot, so it slides anywhere along the rail before it is tightened: line the two LEDs
up, then tighten. Both screws in the one slot keep it square to the rail.

The sensor lies on the plate, LED face out. Its LED end tucks under a lip on the end wall, and an M2 x 12 through the
hole in its body pulls its other end down onto a nut in the plate's underside: held at both ends, it sits flat (the
lesson of cad/beam-mount's first receiver mount). The M2 sits over the rail's slot opening, so its tip, if it pokes
out under the plate, goes into the slot and not into the aluminium.

goRAIL profile, from goBILDA's own STEP (1109-0024-0048): 24 mm square; on each face one T-slot, 8 mm wide at the
face, under a 2 mm lip, then a cavity 11 mm wide and 2 mm deep (4 mm below the face to its floor). So an M4 can go
at most 4 mm past the face: 2.5 mm of plate under the head and an M4 x 6 reach 3.5 mm.

Sensor, from the mentor's model in PR #768 (cad/beam-mount/ref/ir_break_beam_5mm.step): 20 x 10 x 8.1 mm, the LED
5 mm from one end with a d8 ring 0.5 mm proud round it, the mounting hole 10 mm from the LED. BODY_T is 9, the
datasheet's, as in #768 (the mentor's choice): an 8.1 body has 0.9 mm under the lip, which a strip of 1 mm foam
tape on its back takes up.

Millimetres. Frame: origin on the rail's face at the slot's centre line, +X along the rail, +Y across the face
(the LED is at -Y), +Z out of the face. Prints plate down, as exported: no supports.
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
RING_FROM_END = 1.0          # the d8 ring round the LED starts this far from the end: the lip stays short of it
FIT = 0.15                   # clearance per side, walls to body
# ---- its screw: M2 x 12 into an M2 nut in the plate's underside ----
S_CLEAR = 2.4
S_NUT_AF = 4.0
S_NUT_T = 1.8                # pocket depth from the underside (a 1.6 mm M2 nut)
# ---- goRAIL (goBILDA's STEP for 1109-0024-0048) ----
RAIL_W = 24.0
SLOT_OPEN = 8.0              # slot width at the face
SLOT_DEPTH = 4.0             # face to the cavity's floor: an M4 must end short of it
# ---- the print ----
PLATE_T = 3.0                # under the sensor: the M2 nut pocket leaves 1.2 mm over it
EAR_T = 2.5                  # under the screw heads: a x 6 screw ends 3.5 mm past the face, 0.5 short of the floor
RAIL_SCREW = "M3"            # what goes into the slot: "M3" (the mentor's slide-in M3 T-nut, 1 Dec 2026) or "M4"
M4_CLEAR = {"M3": 3.4, "M4": 4.4}[RAIL_SCREW]   # (the name kept: the clearance for RAIL_SCREW)
M4_X = 12.0                  # the two rail screws, this far along the rail either side of the sensor's centre
EAR_R = {"M3": 4.0, "M4": 5.0}[RAIL_SCREW]      # the ears round them (button heads: M3 5.7, M4 7.6 across)
WALL = 2.0
WALL_H = 7.0                 # side walls: most of the body, so a knock lands on plastic
LIP = 0.8                    # the lip over the LED end: short of the LED's ring (1 mm in)
LIP_T = 1.2
LIP_GAP = 0.1
TAIL = 2.0                   # plate past the body's wire end

M4_LEN = 6.0
assert M4_LEN - EAR_T < SLOT_DEPTH              # the screw's tip stops short of the cavity's floor


def box(x0, x1, y0, y1, z0, z1):
    return cq.Workplane("XY").box(x1 - x0, y1 - y0, z1 - z0, centered=False).translate((x0, y0, z0))


def z_hole(x, y, z0, z1, d):
    return cq.Workplane("XY").workplane(offset=z0).center(x, y).circle(d / 2).extrude(z1 - z0)


def hex_pocket(x, y, z0, z1, af):
    return cq.Workplane("XY").workplane(offset=z0).center(x, y).polygon(6, af / 0.866).extrude(z1 - z0)


def rail_clip():
    screw_y = 0.0                                   # the body's hole over the slot's centre line
    led_y = screw_y - LED_TO_SCREW                  # -10: the LED, 2 mm in from the rail's edge
    y0 = led_y - LED_FROM_END - FIT                 # the body's LED end
    y1 = screw_y + LED_FROM_END + FIT               # ...and its wire end
    sx = BODY_W / 2 + FIT                           # the side walls' inner faces
    part = box(-sx - WALL, sx + WALL, y0 - WALL, y1 + TAIL, 0, PLATE_T)
    for x in (-M4_X, M4_X):                         # the ears, over the slot
        part = part.union(z_hole(x, screw_y, 0, EAR_T, 2 * EAR_R))
        part = part.union(box(min(x, 0), max(x, 0), screw_y - EAR_R, screw_y + EAR_R, 0, EAR_T))
    for x0, x1 in ((-sx - WALL, -sx), (sx, sx + WALL)):
        part = part.union(box(x0, x1, y0 - WALL, y1, PLATE_T, PLATE_T + WALL_H))
    lip_z = PLATE_T + BODY_T + LIP_GAP
    part = part.union(box(-sx - WALL, sx + WALL, y0 - WALL, y0, PLATE_T, lip_z + LIP_T))
    part = part.union(box(-sx - WALL, sx + WALL, y0 - WALL, y0 + LIP, lip_z, lip_z + LIP_T))
    for c in (z_hole(0, screw_y, -1, PLATE_T + 1, S_CLEAR),
              hex_pocket(0, screw_y, -1, S_NUT_T, S_NUT_AF),
              z_hole(-M4_X, screw_y, -1, PLATE_T + 1, M4_CLEAR),
              z_hole(M4_X, screw_y, -1, PLATE_T + 1, M4_CLEAR)):
        part = part.cut(c)
    return part


def main():
    part = rail_clip()
    solid = part.val()
    assert solid.isValid()
    cq.exporters.export(part, os.path.join(HERE, "rail_clip.step"))
    for ext in ("stl", "3mf"):
        cq.exporters.export(part, os.path.join(HERE, f"rail_clip.{ext}"), tolerance=0.01, angularTolerance=0.1)
    bb = solid.BoundingBox()
    print(f"rail_clip.step/.stl/.3mf  {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm  "
          f"y {bb.ymin:.1f}..{bb.ymax:.1f} (rail face {-RAIL_W / 2:.0f}..{RAIL_W / 2:.0f})  {solid.Volume() / 1000:.1f} cm3")


if __name__ == "__main__":
    main()
