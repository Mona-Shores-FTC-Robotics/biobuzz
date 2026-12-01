"""A C-clip that snaps onto an upright goBILDA goRAIL (1109 series) from its outboard side and holds two Adafruit
2168 beam-break halves outboard of the rail, one looking across the lane past the rail's front face and one past its
rear face. One part fits both rails (it is symmetric front to back); a pair makes two beams across the lane,
about 50 mm apart.

    pip install cadquery
    python3 cad/rail-beam-clip/rail_saddle.py     # writes rail_saddle.step, .stl and .3mf next to this file

Where it goes (mentor, 1 Dec 2026): the two 48 mm goRAILs at the intake mouth stand upright, fixed, each the bearing
housing of a star wheel's shaft: bolted to the cross channel above, the shaft out of the bottom. Nothing slides over
an end, so the clip pushes on from the side away from the lane. Balls press against these rails, so nothing may reach
past the rail's lane face: the old rail clip did, by 14.3 mm, and a NECTAR would tear it off.

How it holds, bolted (FOOT, the default): a plate under the whole of the rail's end takes up to four M4 x 8 button
heads into the end's four tapped holes; the shaft and its spacer pass through a hole in it, turning 1 mm clear. To
fit it, take the star wheel and spacer off the shaft, slide the clip up over the shaft until the plate meets the
rail's end (the arms either side of the rail), screw it up, and put the spacer and wheel back. Nothing springs,
nothing can rattle loose, and the sensors sit at one fixed height (DROP sets it).

How it holds, snapped (FOOT off): it snaps on sideways; it does not slide along the rail to go on. The two arms pass either side of
the rail and spring outward as their tongues ride over the rail's back corners, then click into the T-slots of the
rail's front and rear faces. The back is one solid block joining the two sensor housings (so neither can be knocked
off); the arms are the springs. The arms sit ARM_SQUEEZE closer than the rail is wide, so
the clip grips and stays where it is slid to: the beam's height is set by hand, on the robot. Then the lock: an M3 nut is pressed into a
pocket in the back wall's inner face (pulled in with the screw before the clip goes on; the rail then backs it), and an
M3 x 10 from outside runs through it onto the floor of the rail's back slot. Tightened, it pushes the rail against the
two tongues: the clip can no longer slide or come off. Nothing goes into the rail (no T-nut).

The sensors: each pushes into its pocket from the outboard side (the pocket has no back), LED end down, LED face
toward the lane, until its face meets the front plate and the outer wall's hook clicks over its back edge; the LED's
dome sits in the window's tunnel, which also shades it. Two crush ribs on the arm's side take up the play (RIB_CRUSH,
the 0.35 mm of beam_fit_test's 3-notch pocket, the mentor's pick). Fit them on the bench, before the clip goes on the
rail; they also go in and out with the clip on, from the outboard side. Then the sensor's own screw: an M2 x 16 from
the open back through the body's plain mounting hole, cutting its own thread in a 1.7 mm pilot hole in the front
plate and the ramp behind it (7 mm of thread, no nut). The
hook holds it while the screw goes in; the screw is what keeps it. To take one out, undo the screw and bend the
outer wall away with a fingernail. The wires leave upward, toward the cross channel. An emitter and
a receiver on each rail (emitter in front on one, behind on the other), so the two beams run opposite ways and
neither receiver looks at the other beam's emitter.

Millimetres. Frame: the rail's axis is Z, up; Z 0 is the rail's end when the clip is pushed on flush (the housings, the back
and the foot hang below it; the arms stop at it, so print it with supports under the plate). The rail is X -12..12 (X is the robot's
front-to-back) and Y 0..24, its lane face at Y 0 and the lane at -Y. Prints as it sits on the robot, bottom down: the layers then run round the C, which is the strong way for the snap.
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

# ---- goRAIL (goBILDA's STEP and drawing for 1109) ----
RAIL_W = 24.0
SLOT_W = 8.0                 # each face's T-slot opening, centred on the face
SLOT_LIP = 2.0               # the lip over the cavity: a tongue may reach this deep
# ---- the sensor (Adafruit 2168; the mentor's model in PR #768, the datasheet's 9 mm thickness) ----
BODY_L = 20.0
BODY_W = 10.0
BODY_T = 9.0
LED_FROM_END = 5.0
LED_TO_SCREW = 10.0          # LED centre to the body's 2.4 mm mounting hole
S_PILOT = 1.7                # the pilot hole an M2 screw cuts its own thread in
S_THREAD = 7.0               # how deep: an M2 x 16 through the 9 mm body leaves 7 mm in the print
LED_PROUD = 2.3              # the LED's dome past the body's face
FIT = 0.15
RIB_CRUSH = 0.35
RIB_BASE = 1.2
# ---- the foot: bolted up into the rail's end (mentor, 1 Dec 2026) ----
FOOT = True                  # True: a plate under the rail's end, M4 screws up into the end's four tapped holes
                             # (a 16 mm square round the bearing; two are enough, four are there). No snap, no
                             # lock screw: the arms are plain guides. False: the snap-on clip with its lock screw
FOOT_T = 3.0                 # the plate
END_HOLES = 16.0             # the end's M4 holes: a 16 mm square about the rail's axis
M4_CLEAR = 4.4
SHAFT_HOLE_R = 6.0           # the hole round the turning shaft and its 10 mm spacer: 1 mm clear all round
BEARING_R = 7.6              # a relief for the bearing, which stands 1 mm proud of the rail's end (8x14x5: r 7);
                             # 1.5 mm of plate is left between it and each screw hole
BEARING_PROUD = 1.4
ARM_CLEAR = 0.15             # arm to rail, each side, when it is bolted on
# ---- the snap ----
ARM_SQUEEZE = 0.15           # each arm's inner face this far inside the rail's face: the grip. Slides down on its
                             # own: 0.25. Too stiff to push on: 0.05
TONGUE_D = 0.8               # how far each tongue reaches into its slot. Pops off: 1.0. Will not go on: 0.6
TONGUE_Y = (8.2, 15.7)       # the tongue along the arm: inside the slot's 8..16
TONGUE_RAMP = 1.6            # its lead-in on the lane side (the side that meets the rail's corner first)
TONGUE_BACK = 0.4            # its steep side, toward the back wall: what holds it on
BACK_GAP = 0.2               # back wall to the rail's back face
BACK_T = 2.0                 # the back wall: the part that bends as it snaps on
ARM_T = 2.0                  # the arms are the springs of the snap: 1.7 % strain as the tongues pass the corners
RAMP_GAP = 1.3               # the slit between each arm and the ramp in front of its housing: room for the arm to
                             # spring outward as it snaps on
# ---- the sensor housings ----
SETBACK = RAIL_W + 0.2       # the housings' fronts this far behind the rail's lane face. The rail's depth plus the
                             # back gap (the mentor's sketch, 1 Dec 2026): both sensors sit outboard of the rail,
                             # in line with the back wall, and look past the rail's front and rear faces. A ball
                             # hugging the rail bulges round its corners into the space beside it (a NECTAR passes
                             # right behind the left rail), so nothing is beside the rail but the two thin arms.
                             # 0 puts the housings beside the rail, flush with its lane face
DROP = 5.0                   # the housings hang this far below the rail's end: level with the foot's screw heads
                             # (3 mm of plate and a 2.2 mm button head), so they take no more of the 12.5 mm over the
                             # star wheel (measured, 1 Dec 2026) than the bolts already do: 7.3 mm stays clear. The LEDs
                             # are then 1.8 mm above the rail's end. 0: nothing but the foot below the rail, LEDs 6.8 up
ARM_FROM = 0.0               # the arms reach forward to here: 0, flush with the rail's lane face (mentor, 1 Dec 2026).
                             # They end at the rail's end below: nothing hangs under it but the housings and the foot
LED_SETBACK = 0.3            # the LED's dome tip this far behind the lane face's plane
FLOOR = 1.6                  # under each sensor
OUT_WALL = 1.6               # outside each sensor: the spring wall with the hook
HOOK_OVER = 0.8              # the hook reaches this far over the body's back edge. Pops out: 1.0
HOOK_GAP = 0.15              # the hook's flat face this far behind the body's back
HOOK_LAND = 0.4
HOOK_L = 1.8                 # hook and lead-in ramp, past the body's back
SLIT = 0.6                   # the slit that frees the spring wall from the floor...
SLIT_FROM = 4.0              # ...from this far behind the housing's front
WINDOW = 6.0
M3_CLEAR = 3.4
M3_NUT_AF = 5.5              # an M3 nut is 5.5 across flats: the pocket is the same size, so the nut presses in
                             # and stays (pull it in with the lock screw from outside). Loose: 5.4. Will not go in: 5.6
M3_NUT_T = 2.6
LOCK_BOSS = 2.6              # plastic behind the nut, with the back wall: 2 mm
M3_HEAD_D = 6.6              # the counterbore for the lock screw's button head and its hex key

HEIGHT = FLOOR + BODY_L + 0.4
assert 0 <= DROP < HEIGHT - 8
assert TONGUE_D < SLOT_LIP and SLOT_W < TONGUE_Y[0] + 0.3 and TONGUE_Y[1] < RAIL_W - SLOT_W + 0.01


def box(x0, x1, y0, y1, z0, z1):
    return cq.Workplane("XY").box(x1 - x0, y1 - y0, z1 - z0, centered=False).translate((x0, y0, z0))


def layout():
    """The +X (front) side's sizes; the rear is its mirror."""
    xa = RAIL_W / 2 + ARM_CLEAR if FOOT else RAIL_W / 2 - ARM_SQUEEZE   # the arm's inner face
    xp0 = xa + ARM_T                                # the pocket, across the body's 10 mm width
    xp1 = xp0 + BODY_W + 2 * FIT
    fy = LED_PROUD + LED_SETBACK                    # the body's LED face
    yp1 = fy + BODY_T + FIT                         # the pocket's back
    led = ((xp0 + xp1) / 2, FLOOR + FIT + LED_FROM_END)   # (x, z) of the LED's centre
    back = RAIL_W + BACK_GAP
    return dict(xa=xa, xp0=xp0, xp1=xp1, fy=fy, yp1=yp1, led=led, back=back, x_out=xp1 + OUT_WALL)


def side(L, setback):
    """The front (+X) arm, tongue and sensor housing, the housing set back from the lane face by setback. The
    pocket is open on the outboard side (+Y): the sensor pushes in toward the lane until its LED face meets the
    front plate, and the outer wall's hook clicks over its back."""
    xa, xp0, xp1, back = L["xa"], L["xp0"], L["xp1"], L["back"]
    fy, yp1 = L["fy"] + setback, L["yp1"] + setback
    assert 0 <= setback <= back + 1e-6, "the housing's front no further back than the back wall"
    y0 = min(setback, ARM_FROM)
    arm = box(xa, xp0, y0, back + BACK_T, 0, HEIGHT)                             # the arm, to the back wall
    t0, t1 = TONGUE_Y
    if not FOOT:
        arm = arm.union(cq.Workplane("XY").polyline([(xa + 0.1, t0), (xa - TONGUE_D, t0 + TONGUE_RAMP),
                                                     (xa - TONGUE_D, t1 - TONGUE_BACK), (xa + 0.1, t1)]).close()
                        .extrude(HEIGHT))                                        # its tongue, on the rail only
    # a lead-in on the arm's inner corner at the lane side, so the squeeze starts gently
    arm = arm.cut(cq.Workplane("XY").workplane(offset=-0.1)
                  .polyline([(xa - 0.1, y0 - 0.1), (xa + 1.0, y0 - 0.1), (xa - 0.1, y0 + 2.5)])
                  .close().extrude(HEIGHT + 0.2))
    part = box(xa, L["x_out"], setback, yp1, 0, HEIGHT)                          # the housing: floor, front plate
    part = part.union(box(xp1, L["x_out"], setback, yp1 + HOOK_L, 0, HEIGHT))    # ...and the outer wall, past the body
    part = part.cut(box(xp0, xp1, fy - FIT, yp1 + 0.1, FLOOR, HEIGHT + 0.1))     # the pocket: open behind and on top
    lx, lz = L["led"]
    part = part.cut(cq.Workplane("XZ", origin=(0, fy, 0)).center(lx, lz).circle(WINDOW / 2)
                    .extrude(L["fy"] + 0.2))                                     # the window: a tunnel round the dome
    # a ramp in front of the housing, so a ball that comes round the rail is turned aside and never meets the
    # housing's square front; a tunnel lets the beam through. Bolted on (FOOT), it is one straight slant from the
    # housing's outer corner to the arm's tip at the rail's lane face, solid with the arm: no pocket to catch a
    # ball (mentor, 1 Dec 2026). Snapped on, it is shorter and a slit keeps it off the arm, which must spring
    if FOOT:
        xr, y_tip = xp0 - 0.01, y0
    else:
        xr = xp0 + RAMP_GAP
        y_tip = setback - (L["x_out"] - xr)
    ramp_at = lambda x: 0.0                                                      # noqa: E731  its depth ahead of x
    if y_tip >= y0 and setback - y_tip > 2.0:
        ramp = (cq.Workplane("XY").polyline([(xr, setback + 0.01), (L["x_out"], setback + 0.01), (xr, y_tip)])
                .close().extrude(HEIGHT))
        ramp = ramp.cut(box(lx - WINDOW / 2 - 0.2, lx + WINDOW / 2 + 0.2, y_tip - 0.1, setback + 0.1,
                            lz - WINDOW / 2 - 0.2, lz + WINDOW / 2 + 0.2))
        part = part.union(ramp)
        ramp_at = lambda x: (setback - y_tip) * (L["x_out"] - x) / (L["x_out"] - xr)   # noqa: E731
    # the sensor's own screw: an M2 x 16 from the open back through the body's (plain) mounting hole, cutting its
    # own thread in a blind pilot hole in the front plate and on into the ramp. No nut: the ramp covers the front
    sz = lz + LED_TO_SCREW
    depth = min(S_THREAD, L["fy"] + ramp_at(lx) - 1.2)
    part = part.cut(cq.Workplane("XZ", origin=(0, fy + 0.1, 0)).center(lx, sz).circle(S_PILOT / 2).extrude(depth + 0.1))
    # the outer wall is a spring: free of the floor behind SLIT_FROM, its hook over the body's back edge
    part = part.cut(box(xp1 - 0.01, L["x_out"] + 0.1, setback + SLIT_FROM, yp1 + HOOK_L + 0.1, -0.1, FLOOR + SLIT))
    part = part.cut(box(xp1 - SLIT, xp1 + 0.01, setback + SLIT_FROM, yp1 + 0.1, -0.1, FLOOR + SLIT))
    hook = (cq.Workplane("XY").workplane(offset=FLOOR + SLIT)
            .polyline([(xp1 + 0.1, yp1 + HOOK_GAP), (xp1 - HOOK_OVER, yp1 + HOOK_GAP),
                       (xp1 - HOOK_OVER, yp1 + HOOK_GAP + HOOK_LAND), (xp1 + 0.1, yp1 + HOOK_L)])
            .close().extrude(HEIGHT - FLOOR - SLIT))
    part = part.union(hook)
    for z in (FLOOR + 5.0, FLOOR + 15.0):                                        # crush ribs on the arm's side
        rib = (cq.Workplane("XZ", origin=(0, yp1, 0))
               .polyline([(xp0 - 0.1, z - RIB_BASE / 2), (xp0 + FIT + RIB_CRUSH, z), (xp0 - 0.1, z + RIB_BASE / 2)])
               .close().extrude(BODY_T - 1.5))
        part = part.union(rib)
    part = part.translate((0, 0, -DROP)).union(arm)                              # the housing hangs DROP lower
    return part


def rail_saddle(setback=None, rear_setback=None):
    """setback: how far the front (+X) housing's front sits behind the rail's lane face (SETBACK if None);
    rear_setback: the same for the rear (-X) housing (the front's if None)."""
    L = layout()
    setback = SETBACK if setback is None else setback
    rear_setback = setback if rear_setback is None else rear_setback
    part = side(L, setback).union(side(L, rear_setback).mirror("YZ"))
    part = part.union(box(-L["xp0"], L["xp0"], L["back"], L["back"] + BACK_T, -DROP, HEIGHT))   # the back wall
    # the bridge: one solid block behind the back wall, joining the two housings so neither can be knocked off.
    # The back is now stiff; the arms are the springs
    y_in = L["back"]
    y_out = max(setback + L["yp1"], rear_setback + L["yp1"], y_in + BACK_T + LOCK_BOSS)
    part = part.union(box(-L["xa"], L["xa"], y_in + BACK_T - 0.01, y_out, -DROP, HEIGHT - DROP))
    if FOOT:
        # the foot: a plate under the whole of the rail's end and the arms, a hole for the shaft and its spacer, a
        # relief for the proud bearing, and four M4 clearance holes under the end's four tapped holes
        c = RAIL_W / 2
        foot = box(-L["xp0"], L["xp0"], 0, y_in + BACK_T, -FOOT_T, 0)
        foot = foot.cut(cq.Workplane("XY").workplane(offset=-FOOT_T - 0.1).center(0, c).circle(SHAFT_HOLE_R)
                        .extrude(FOOT_T + 0.2))
        foot = foot.cut(cq.Workplane("XY").workplane(offset=-BEARING_PROUD).center(0, c).circle(BEARING_R)
                        .extrude(BEARING_PROUD + 0.1))
        for x in (-END_HOLES / 2, END_HOLES / 2):
            for y in (c - END_HOLES / 2, c + END_HOLES / 2):
                foot = foot.cut(cq.Workplane("XY").workplane(offset=-FOOT_T - 0.1).center(x, y)
                                .circle(M4_CLEAR / 2).extrude(FOOT_T + 0.2))
        part = part.union(foot)
    else:
        # the lock: an M3 nut trapped in the back wall's inner face, an M3 x 10 button head from outside, its head down a
        # counterbore in the bridge, onto the floor of the rail's back slot. Tightened, it pushes the rail against the
        # two tongues
        zl = (HEIGHT - DROP) / 2
        y_seat = y_in + M3_NUT_T + LOCK_BOSS - 0.6                       # where the screw's head sits
        part = part.cut(cq.Workplane("XZ", origin=(0, y_out + 0.1, 0)).center(0, zl).circle(M3_CLEAR / 2)
                        .extrude(y_out - y_in + 0.2))
        part = part.cut(cq.Workplane("XZ", origin=(0, y_out + 0.1, 0)).center(0, zl).circle(M3_HEAD_D / 2)
                        .extrude(y_out - y_seat + 0.1))
        part = part.cut(cq.Workplane("XZ", origin=(0, y_in + M3_NUT_T, 0)).center(0, zl).polygon(6, M3_NUT_AF / 0.866)
                        .extrude(M3_NUT_T + 0.1))
    return part


def main():
    L = layout()
    global FOOT
    for name, FOOT in (("rail_saddle", True), ("rail_saddle_snap", False)):
        setback = SETBACK
        L = layout()
        part = rail_saddle(setback)
        solid = part.val()
        assert solid.isValid()
        bb = solid.BoundingBox()
        assert bb.ymin > -1e-6, "nothing may reach past the rail's lane face"
        cq.exporters.export(part, os.path.join(HERE, f"{name}.step"))
        for ext in ("stl", "3mf"):
            cq.exporters.export(part, os.path.join(HERE, f"{name}.{ext}"), tolerance=0.01, angularTolerance=0.1)
        print(f"{name}.step/.stl/.3mf  {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm  {solid.Volume() / 1000:.1f} cm3"
              f"  {'bolted' if FOOT else 'snap-on'}")
    FOOT = True
    print(f"LEDs {L['led'][1] - DROP:+.1f} mm from the clip's bottom (the rail's end, flush; negative is below), the "
          f"housings' undersides {DROP:.1f} mm below it, {2 * L['led'][0]:.1f} mm apart front to back; each "
          f"housing reaches {L['x_out'] - RAIL_W / 2:.1f} mm past the rail's front or rear face; nothing past the "
          f"lane face")


if __name__ == "__main__":
    main()
