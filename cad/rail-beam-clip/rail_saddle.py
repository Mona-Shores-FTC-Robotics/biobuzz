"""A C-clip that snaps onto an upright goBILDA goRAIL (1109 series) from its outboard side and holds two Adafruit
2168 beam-break halves, one in front of the rail and one behind it, both looking across the lane from behind the
rail's lane face. One part fits both rails (it is symmetric front to back); a pair makes two beams across the lane,
about 50 mm apart.

    pip install cadquery
    python3 cad/rail-beam-clip/rail_saddle.py     # writes rail_saddle.step, .stl and .3mf next to this file

Where it goes (mentor, 1 Dec 2026): the two 48 mm goRAILs at the intake mouth stand upright, fixed, each the bearing
housing of a star wheel's shaft: bolted to the cross channel above, the shaft out of the bottom. Nothing slides over
an end, so the clip pushes on from the side away from the lane. Balls press against these rails, so nothing may reach
past the rail's lane face: the old rail clip did, by 14.3 mm, and a NECTAR would tear it off.

How it holds: the two arms pass either side of the rail and a tongue on each clicks into the T-slot of the rail's
front and rear face. The arms are stiff (the sensor housings are on them); the back wall bends to let the tongues
over the rail's corners (about 0.7 % strain, 20 N a side). The arms sit ARM_SQUEEZE closer than the rail is wide, so
the clip grips and stays where it is slid to: the beam's height is set by hand, on the robot. The hole in the back
wall is a backup (an M3 x 6 into a T-nut in the back slot, or a zip tie round rail and clip).

The sensors: each pushes into its pocket from the outboard side (the pocket has no back), LED end down, LED face
toward the lane, until its face meets the front plate and the outer wall's hook clicks over its back edge; the LED's
dome sits in the window's tunnel, which also shades it. Two crush ribs on the arm's side take up the play (RIB_CRUSH,
the 0.35 mm of beam_fit_test's 3-notch pocket, the mentor's pick). Fit them on the bench, before the clip goes on the
rail; they also go in and out with the clip on, from the outboard side. To take one out, bend the outer wall away
with a fingernail. The wires leave upward, toward the cross channel. An emitter and
a receiver on each rail (emitter in front on one, behind on the other), so the two beams run opposite ways and
neither receiver looks at the other beam's emitter.

Millimetres. Frame: the rail's axis is Z, up; the clip's bottom at Z 0. The rail is X -12..12 (X is the robot's
front-to-back) and Y 0..24, its lane face at Y 0 and the lane at -Y. Prints as it sits on the robot, bottom down, no
supports: the layers then run round the C, which is the strong way for the snap.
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
LED_PROUD = 2.3              # the LED's dome past the body's face
FIT = 0.15
RIB_CRUSH = 0.35
RIB_BASE = 1.2
# ---- the snap ----
ARM_SQUEEZE = 0.15           # each arm's inner face this far inside the rail's face: the grip. Slides down on its
                             # own: 0.25. Too stiff to push on: 0.05
TONGUE_D = 1.0               # how far each tongue reaches into its slot. Pops off: 1.3. Will not go on: 0.8
TONGUE_Y = (8.2, 15.7)       # the tongue along the arm: inside the slot's 8..16
TONGUE_RAMP = 1.6            # its lead-in on the lane side (the side that meets the rail's corner first)
TONGUE_BACK = 0.4            # its steep side, toward the back wall: what holds it on
BACK_GAP = 0.2               # back wall to the rail's back face
BACK_T = 2.0                 # the back wall: the part that bends as it snaps on
ARM_T = 2.4
# ---- the sensor housings ----
SETBACK = 0.0                # the housings' fronts this far behind the rail's lane face. 0: flush. Up to 12.8. A ball
                             # hugging the rail can bulge round its corner into the space beside it: the left rail,
                             # where a NECTAR's path runs close (mentor, 1 Dec 2026), wants some
SETBACK_LEFT = 10.0          # the second export, rail_saddle_left: its REAR housing this far back, the front flush.
                             # A NECTAR passes close behind the left rail (mentor, 1 Dec 2026). As drawn it goes on
                             # the left rail (Y+ is outboard there, X+ the robot's front)
ARM_FROM = 5.0               # the arms start no further back than this, so the rail's face guides them on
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

HEIGHT = FLOOR + BODY_L + 0.4
assert TONGUE_D < SLOT_LIP and SLOT_W < TONGUE_Y[0] + 0.3 and TONGUE_Y[1] < RAIL_W - SLOT_W + 0.01


def box(x0, x1, y0, y1, z0, z1):
    return cq.Workplane("XY").box(x1 - x0, y1 - y0, z1 - z0, centered=False).translate((x0, y0, z0))


def layout():
    """The +X (front) side's sizes; the rear is its mirror."""
    xa = RAIL_W / 2 - ARM_SQUEEZE                   # the arm's inner face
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
    assert 0 <= setback and yp1 + HOOK_L <= back + BACK_T + 1e-6, "the housing must stay within the rail's depth"
    y0 = min(setback, ARM_FROM)
    part = box(xa, xp0, y0, back + BACK_T, 0, HEIGHT)                            # the arm, to the back wall
    part = part.union(box(xa, L["x_out"], setback, yp1, 0, HEIGHT))              # the housing: floor, front plate
    part = part.union(box(xp1, L["x_out"], setback, yp1 + HOOK_L, 0, HEIGHT))    # ...and the outer wall, past the body
    t0, t1 = TONGUE_Y
    tongue = (cq.Workplane("XY").polyline([(xa + 0.1, t0), (xa - TONGUE_D, t0 + TONGUE_RAMP),
                                           (xa - TONGUE_D, t1 - TONGUE_BACK), (xa + 0.1, t1)]).close().extrude(HEIGHT))
    part = part.union(tongue)
    # a lead-in on the arm's inner corner at the lane side, so the squeeze starts gently
    part = part.cut(cq.Workplane("XY").polyline([(xa - 0.1, y0 - 0.1), (xa + 1.0, y0 - 0.1), (xa - 0.1, y0 + 2.5)])
                    .close().extrude(HEIGHT))
    part = part.cut(box(xp0, xp1, fy - FIT, yp1 + 0.1, FLOOR, HEIGHT + 0.1))     # the pocket: open behind and on top
    lx, lz = L["led"]
    part = part.cut(cq.Workplane("XZ", origin=(0, fy, 0)).center(lx, lz).circle(WINDOW / 2)
                    .extrude(L["fy"] + 0.2))                                     # the window: a tunnel round the dome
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
    return part


def rail_saddle(setback=None, rear_setback=None):
    """setback: how far the front (+X) housing's front sits behind the rail's lane face (SETBACK if None);
    rear_setback: the same for the rear (-X) housing (the front's if None)."""
    L = layout()
    setback = SETBACK if setback is None else setback
    rear_setback = setback if rear_setback is None else rear_setback
    part = side(L, setback).union(side(L, rear_setback).mirror("YZ"))
    part = part.union(box(-L["xp0"], L["xp0"], L["back"], L["back"] + BACK_T, 0, HEIGHT))   # the back wall
    part = part.cut(cq.Workplane("XZ", origin=(0, L["back"] + BACK_T + 0.1, 0)).center(0, HEIGHT / 2)
                    .circle(M3_CLEAR / 2).extrude(BACK_T + 0.2))                            # the backup hole
    return part


def main():
    L = layout()
    for name, setback in (("rail_saddle", SETBACK), ("rail_saddle_left", SETBACK_LEFT)):
        part = rail_saddle(SETBACK, setback)     # -X is the rear on the left rail; the right rail's is turned round
        solid = part.val()
        assert solid.isValid()
        bb = solid.BoundingBox()
        assert bb.ymin > -1e-6, "nothing may reach past the rail's lane face"
        cq.exporters.export(part, os.path.join(HERE, f"{name}.step"))
        for ext in ("stl", "3mf"):
            cq.exporters.export(part, os.path.join(HERE, f"{name}.{ext}"), tolerance=0.01, angularTolerance=0.1)
        print(f"{name}.step/.stl/.3mf  {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm  {solid.Volume() / 1000:.1f} cm3"
              f"  rear housing {setback:.0f} mm behind the lane face")
    print(f"LEDs {L['led'][1]:.1f} mm above the clip's bottom, {2 * L['led'][0]:.1f} mm apart front to back; each "
          f"housing reaches {L['x_out'] - RAIL_W / 2:.1f} mm past the rail's front or rear face; nothing past the "
          f"lane face")


if __name__ == "__main__":
    main()
