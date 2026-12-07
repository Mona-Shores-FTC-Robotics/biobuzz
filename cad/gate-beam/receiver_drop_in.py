"""The gate beam's receiver on the top plate, with no screws: four fingers under it snap into the plate's 14 mm hole
over the emitter, pushed from above (mentor, 1 Dec 2026: two hours could not fit the screwed beam_mount, the Control
Hub and its wires in the way; "way simpler", and no tape). HOLD = "tape" gives a plain boss held by VHB instead.

    pip install cadquery
    python3 cad/gate-beam/receiver_drop_in.py      # writes receiver_drop_in.step, .stl and .3mf next to this file

A cradle holds the Adafruit 2168 receiver LED face down: pressed straight down between crush ribs on both long walls
at 0.35 mm (beam_fit_test's 3-notch pocket, the mentor's pick), an end wall to stop it. No hooks and no lip by
default (HOOKS, END_LIP): the ribs hold it, and nothing makes the dome go in at an angle. Its own M2 screw is
optional: an M2 nut drops into a pocket in the base under the body's hole before the sensor goes in, and an M2 x 10
from above, through the body, ends inside the base: nothing reaches the underside, so the part still sits flat. Under
the cradle, centred on the LED, the fingers fit the plate's 14 mm hole: pushed in, the hole places the LED on its
centre, so nothing is measured or slid. The window runs through the boss, with a counterbore for the
LED's ring, so the receiver looks straight down through the hole at the emitter in the floor sled below.

Millimetres. Frame: origin on the plate's top face at the hole's centre, +Z up (away from the lane), +Y along the
sensor from its LED toward its wire end. Prints as exported, the fingers down on the bed: no supports (the hooks lean out
at 20 degrees, the cradle's hooks and lip overhang 0.9 and 1.5 mm, the grooves bridge 1.2 mm).
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

# ---- the sensor (Adafruit 2168; the mentor's model in PR #768) ----
BODY_L = 20.0
BODY_W = 10.0
BODY_T = 9.0                 # the datasheet's 9 (the model measures 8.1): the hooks sit this high
LED_FROM_END = 5.0
RING_D = 8.0                 # the d8 ring round the LED, 0.5 mm proud of the LED face
RING_H = 0.5
DOME_D = 5.0
FIT = 0.15
# ---- the plate's hole ----
HOLE_D = 14.0                # goBILDA's big hole
BOSS_D = 13.6                # drops in with 0.2 mm a side
BOSS_H = 2.0                 # under the plate's 2.5 mm (goBILDA 1123 grid plate, measured in Onshape 1 Dec 2026),
                             # so the base sits flat on the plate and nothing reaches below it
# ---- how it holds to the plate ----
HOLD = "snap"                # "snap": four springy fingers through the 14 mm hole, hooks under the plate (mentor,
                             # 1 Dec 2026: no tape); "tape": a plain 2 mm boss, held by VHB
FINGER_T = 1.0               # each finger's wall: thin, so it bends in as it passes the hole
FINGER_GAP = 0.8             # the gap inside the fingers, so they bend from inside the base: 6.5 mm of finger,
                             # about 2 % strain in PETG; it leaves 0.5 mm of wall round the ring's recess
OUTER_GAP = 0.8              # the groove outside them in the base's underside: room to bend 0.5 mm, and clear of
                             # the M2 nut's pocket
HOOK_R = 7.5                 # the hooks reach 0.5 mm past the 14 mm hole's edge
HOOK_TOP_DEG = 30            # the hook's top slopes 30 degrees: it pulls the base down on any plate near 2.5 mm,
                             # and a firm pull lifts it back out
SLOTS = 4
SLOT_W = 1.5
PLATE_T = 2.5                # goBILDA 1123 grid plate, measured in Onshape (1 Dec 2026)
# ---- the print ----
BASE_T = 3.5                 # under the sensor; with "snap" the fingers' root sits 1 mm under its top, below the
                             # ring's recess
WINDOW_D = 6.5               # the LED's dome looks through this
RING_POCKET_D = 9.0          # the LED's ring: 8 mm across on Adafruit's drawing (product-files/2167/2167diagram.jpg),
RING_POCKET_T = 1.8          # its height on no drawing (the model says 0.5; the photos look nearer 1): a recess this
                             # deep takes any of them, so the body's flat face, never the ring, rests on the cradle
                             # (Tim, 1 Dec 2026: the old 6 mm window kept the sensor off flush until drilled out)
MARGIN = 3.0                 # base past the cradle all round: tape area
WALL = 1.6
RIB_CRUSH = 0.35             # beam_fit_test's 3-notch pocket
RIB_BASE = 1.2
RIB_FROM_LED_END = (3.0, 11.0)   # clear of the body's side grooves (14 to 16 mm from its LED end)
HOOKS = False                # hooks over the body's back edges. Off (mentor, 1 Dec 2026: a hook and lip get in the
                             # way of pressing the sensor in, and tilting it under a lip drags the LED's dome over the
                             # base): the crush ribs alone hold it, the sensor pressed straight down, its dome straight
                             # into the window; the fit test's 3-notch ribs were snug
END_LIP = False              # the lip over the LED end of the body's back (needs the body tilted in under it)
HOOK_OVER = 0.9              # over the body's back: no LED there, so a firmer catch than the rail clip's
HOOK_LAND = 0.4
HOOK_H = 1.8
SLIT = 0.6
LIP = 1.5                    # over the LED end of the body's back
LIP_T = 1.2
GAP = 0.1
# ---- the sensor's own M2 screw, optional (mentor, 1 Dec 2026: nothing may stick out of the bottom) ----
LED_TO_SCREW = 10.0          # the body's 2.4 mm hole, 10 mm from the LED
S_NUT_AF = 4.1               # an M2 nut (4.0 across flats), dropped into its pocket in the base before the sensor
S_NUT_T = 1.8                # the pocket's depth from the base's top (a 1.6 mm nut)
S_HOLE_D = 2.2               # the screw's hole under the nut: blind, so no screw can poke out of the bottom
S_HOLE_FLOOR = 0.6           # base left under the hole: an M2 x 10 through an 8.1 mm body ends 0.3 mm above it


def box(x0, x1, y0, y1, z0, z1):
    return cq.Workplane("XY").box(x1 - x0, y1 - y0, z1 - z0, centered=False).translate((x0, y0, z0))


def z_cyl(x, y, z0, z1, d):
    return cq.Workplane("XY").workplane(offset=z0).center(x, y).circle(d / 2).extrude(z1 - z0)


def rib(x_face, side, y, z0, z1):
    tip = x_face - side * (FIT + RIB_CRUSH)
    pts = [(x_face + side * 0.1, y - RIB_BASE / 2), (tip, y), (x_face + side * 0.1, y + RIB_BASE / 2)]
    return cq.Workplane("XY").workplane(offset=z0).polyline(pts).close().extrude(z1 - z0)


def hook(x_face, toward, y0, y1, zh):
    pts = [(x_face, zh), (x_face + toward * HOOK_OVER, zh), (x_face + toward * HOOK_OVER, zh + HOOK_LAND),
           (x_face, zh + HOOK_H)]
    return cq.Workplane("XZ", origin=(0, y1, 0)).polyline(pts).close().extrude(y1 - y0)


def snap_fingers(part):
    """Four fingers round the window, through the 14 mm hole, each with a hook under the plate. A groove inside and
    outside them, up into the base, lets them bend from 2 mm above the plate."""
    import math
    r_out = BOSS_D / 2                                   # 6.8: the hole is 7.0
    r_in = r_out - FINGER_T
    root = BASE_T - 1.0
    z_catch = -PLATE_T                                   # the hole's bottom edge
    z_tip = z_catch - 1.6
    rise = (HOOK_R - r_out) * math.tan(math.radians(HOOK_TOP_DEG))
    profile = [(r_in, z_tip), (r_out - 0.2, z_tip), (HOOK_R, z_catch - 0.15), (r_out, z_catch - 0.15 + rise),
               (r_out, root), (r_in, root)]
    ring = cq.Workplane("XZ").polyline(profile).close().revolve(360, (0, 0, 0), (0, 1, 0))
    # Free the fingers: a groove inside them and one outside, from the base's underside up to their root.
    part = part.cut(z_cyl(0, 0, -1, root, 2 * (r_out + OUTER_GAP)))
    part = part.union(z_cyl(0, 0, -1, root + 0.01, 2 * (r_in - FINGER_GAP)))    # the core round the window
    part = part.union(ring)
    for i in range(SLOTS // 2):                          # each box cuts two slots, opposite each other
        slot = cq.Workplane("XY").box(2 * (r_out + OUTER_GAP), SLOT_W, root - z_tip + 0.5, centered=(True, True, False)) \
            .translate((0, 0, z_tip - 0.5)).rotate((0, 0, 0), (0, 0, 1), 360.0 / SLOTS * i)   # inside the outer groove
        slot = slot.cut(z_cyl(0, 0, z_tip - 1, root + 1, 2 * (r_in - FINGER_GAP)))   # the fingers only, not the core
        part = part.cut(slot)
    # The core is joined to the base above the groove; the fingers to the base at their root.
    return part


def receiver_drop_in():
    sx = BODY_W / 2 + FIT                       # the side walls' inner faces
    y0 = -LED_FROM_END - FIT                    # the body's LED end (the LED on the hole's axis)
    y1 = y0 + BODY_L + 2 * FIT                  # its wire end: open
    z0 = BASE_T                                 # the body's LED face rests here
    zh = z0 + BODY_T + GAP                      # the hooks' and the lip's undersides
    part = box(-sx - WALL - MARGIN, sx + WALL + MARGIN, y0 - WALL - MARGIN, y1 + MARGIN, 0, BASE_T)
    if HOLD == "tape":
        part = part.union(z_cyl(0, 0, -BOSS_H, 0, BOSS_D))
    else:
        part = snap_fingers(part)
    for x0, x1, face, toward in ((-sx - WALL, -sx, -sx, 1), (sx, sx + WALL, sx, -1)):
        part = part.union(box(x0, x1, y0 + SLIT, y1, z0, zh + HOOK_H if HOOKS else zh - 1.0))   # off the base
        if HOOKS:
            part = part.union(hook(face, toward, y0 + SLIT, y1, zh))
        for r in RIB_FROM_LED_END:
            part = part.union(rib(face, -toward, y0 + r, z0, zh if HOOKS else zh - 1.0))
    top = zh + LIP_T if END_LIP else zh - 1.0
    part = part.union(box(-sx - WALL, sx + WALL, y0 - WALL, y0, z0, top))           # the LED end's wall: a stop
    if END_LIP:
        part = part.union(box(-sx, sx, y0 - WALL, y0 + LIP, zh, zh + LIP_T))       # ...and its lip
    part = part.cut(z_cyl(0, 0, -PLATE_T - 3, BASE_T + 1, WINDOW_D))
    # The M2: nut pocket from the base's top, under the body's hole; the hole below it stops short of the underside.
    part = part.cut(cq.Workplane("XY").workplane(offset=BASE_T - S_NUT_T).center(0, LED_TO_SCREW)
                    .polygon(6, S_NUT_AF / 0.866).extrude(S_NUT_T + 1))   # flats toward the fingers
    part = part.cut(z_cyl(0, LED_TO_SCREW, S_HOLE_FLOOR, BASE_T, S_HOLE_D))
    part = part.cut(z_cyl(0, 0, BASE_T - RING_POCKET_T, BASE_T + 1, RING_POCKET_D))
    return part


def main():
    part = receiver_drop_in()
    solid = part.val()
    assert solid.isValid()
    cq.exporters.export(part, os.path.join(HERE, "receiver_drop_in.step"))
    for ext in ("stl", "3mf"):
        cq.exporters.export(part, os.path.join(HERE, f"receiver_drop_in.{ext}"), tolerance=0.01, angularTolerance=0.1)
    bb = solid.BoundingBox()
    print(f"receiver_drop_in.step/.stl/.3mf  {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm  {solid.Volume() / 1000:.1f} cm3")


if __name__ == "__main__":
    main()
