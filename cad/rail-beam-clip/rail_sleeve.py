"""A sleeve that wraps the end of a goBILDA goRAIL (1109 series) and holds one Adafruit 2168 beam-break half under
the rail with its LED face flush with the rail's lane face: nothing reaches into the lane past the rail itself.

    pip install cadquery
    python3 cad/rail-beam-clip/rail_sleeve.py    # writes rail_sleeve_{right,left}.step, .stl and .3mf next to this file

Why not rail_clip.py: that clip bolts flat onto the rail's lane face and lays the sensor on it, so its LED sits 12 mm
and the clip 14.3 mm out into the lane, where a NECTAR riding the rail tears it off (mentor, 1 Dec 2026). This
sleeve wraps the rail's top, back and bottom and leaves the lane face bare. The sensor lies under the rail, LED face
toward the lane, set back so the LED's dome ends at the lane face's plane. A ball that clears the rail clears it.

How it holds: it is pressed onto the rail's end (the rail does not turn: mentor, 1 Dec 2026). Crush ribs along the
inside of the top wall, the shelf under the rail and the back wall bite RAIL_CRUSH into the rail's faces, either side
of each face's slot, and two tongues ride in the top and bottom slots so it cannot twist. The hole through the back
wall is a backup only: if it ever slides, an M3 x 6 button head into a slide-in M3 T-nut in the back face's slot.

The sensor slides into a pocket under the rail from the rail's end, LED end first, its LED face toward the lane,
until it meets the stop. Crush ribs above and below grip it (RIB_CRUSH, the 0.35 mm of beam_fit_test's 3-notch
pocket, the mentor's pick, 1 Dec 2026). Its LED looks out through a window in the front plate. The wires leave at the
rail's end.

Millimetres. Frame (the right hand): the rail's end at X 0, the rail along -X; its lane face at Y 0, +Y away from the
lane (into the rail, which is Y 0..24); its bottom face at Z 0, +Z up (the rail is Z 0..24). The left hand is the
mirror across X 0, for the rail on the other side of the lane whose end points the other way. Prints back wall down
(the STL and 3MF are exported that way; the STEP is in
the rail's frame, for placing in Onshape): the front plate bridges the pocket, no supports.
"""
import os

import cadquery as cq

HERE = os.path.dirname(os.path.abspath(__file__))

# ---- goRAIL (goBILDA's STEP and drawing for 1109) ----
RAIL_W = 24.0
SLOT_W = 8.0                 # each face's T-slot opening
SLOT_LIP = 2.0               # the lip over the cavity: a tongue reaches this far into the slot
RAIL_FIT = 0.25              # clearance, sleeve to rail, each side
RAIL_CRUSH = 0.30            # each rail rib's tip reaches this far into the rail's face: the press fit. Too stiff to
                             # push on: 0.2. Slides off: 0.4
RAIL_RIB_BASE = 1.6          # a rail rib's width at the wall (a triangle in section, along the sleeve's length)
RAIL_RIB_AT = (4.5, 19.5)    # across each face: clear of the 8 mm slot opening at 8..16
RAIL_RIB_LEAD = 3.0          # each rib ramps up over this much from the sleeve's leading edge, so it starts on
# ---- the sensor (Adafruit 2168; the mentor's model in PR #768, the datasheet's 9 mm thickness) ----
BODY_L = 20.0
BODY_W = 10.0
BODY_T = 9.0
LED_FROM_END = 5.0
LED_PROUD = 2.3              # the LED's dome past the body's face (rail_clip's render, from #768's model)
FIT = 0.15
RIB_CRUSH = 0.35
RIB_BASE = 1.2
# ---- where it sits ----
SLEEVE_L = 34.0              # along the rail from its end
SENSOR_DROP = 0.0            # extra drop of the sensor below the rail: 0 puts the LED 7.1 mm under the rail's bottom
                             # face. Raise it (in mm) if the beam should cross the ball lower
LED_SETBACK = 0.3            # the LED's dome tip this far behind the lane face's plane
# ---- the print ----
WALL = 2.0                   # top and back walls
FLOOR = 1.6                  # under the sensor
FRONT = 1.6                  # the front plate between the sensor and the lane
SHELF = 1.5                  # between the rail's bottom face and the sensor pocket's top
WINDOW = 6.0                 # the LED's window through the front plate
STOP = 2.0                   # the wall at the pocket's inner end (the LED end stops here)
TONGUE_W = SLOT_W - 0.6      # in the top and bottom slots
TONGUE_D = SLOT_LIP - 0.3
M3_CLEAR = 3.4
M3_HEAD_R = 3.0
SCREW_X = -SLEEVE_L / 2      # the back-wall screw, halfway along

assert LED_PROUD + LED_SETBACK > FRONT, "the front plate must fit between the lane face and the body"


def box(x0, x1, y0, y1, z0, z1):
    return cq.Workplane("XY").box(x1 - x0, y1 - y0, z1 - z0, centered=False).translate((x0, y0, z0))


def layout():
    """Where the sensor body sits (right hand)."""
    face_y = LED_PROUD + LED_SETBACK                       # the body's LED face
    z1 = -SHELF - SENSOR_DROP                              # the body's top...
    z0 = z1 - BODY_W - 2 * FIT                             # ...and bottom (its 10 mm width runs up and down)
    x_led_end = -SLEEVE_L + STOP                           # the LED end against the stop
    led = (x_led_end + FIT + LED_FROM_END, (z0 + z1) / 2)  # (x, z) of the LED's centre
    return dict(face_y=face_y, z0=z0, z1=z1, x_led_end=x_led_end, led=led)


def rib_y(x, y_face, z_face, side):
    """A crush rib along Y on the pocket's top (side -1) or bottom (side +1) face, at x."""
    tip = z_face + side * (FIT + RIB_CRUSH)
    pts = [(x - RIB_BASE / 2, z_face - side * 0.1), (x, tip), (x + RIB_BASE / 2, z_face - side * 0.1)]
    return cq.Workplane("XZ", origin=(0, y_face + BODY_T, 0)).polyline(pts).close().extrude(BODY_T - 1.0)


def rail_rib(face, at):
    """A crush rib along the sleeve's length on the inside of one wall: face 'top' (under the top wall), 'bottom'
    (on the shelf) or 'back' (inside the back wall), at 'at' mm across that face. Its tip is RAIL_CRUSH past the
    rail's face; it ramps up from the sleeve's leading edge (X -SLEEVE_L) over RAIL_RIB_LEAD."""
    h = RAIL_FIT + RAIL_CRUSH
    b = RAIL_RIB_BASE / 2
    # the rib's section in (u across the face, v out of the wall toward the rail), then placed per face
    def section(scale):
        return [(-b * scale, 0.0), (b * scale, 0.0), (0.0, h * scale)]
    pieces = []
    for x0, x1, s0, s1 in ((-SLEEVE_L, -SLEEVE_L + RAIL_RIB_LEAD, 0.05, 1.0), (-SLEEVE_L + RAIL_RIB_LEAD, 0.0, 1.0, 1.0)):
        a = [(x0, u, v) for u, v in section(s0)]
        c = [(x1, u, v) for u, v in section(s1)]
        faces = [cq.Face.makeFromWires(cq.Wire.makePolygon([cq.Vector(*p) for p in a], close=True)),
                 cq.Face.makeFromWires(cq.Wire.makePolygon([cq.Vector(*p) for p in c], close=True))]
        for i in range(3):
            j = (i + 1) % 3
            faces.append(cq.Face.makeFromWires(cq.Wire.makePolygon(
                [cq.Vector(*a[i]), cq.Vector(*a[j]), cq.Vector(*c[j]), cq.Vector(*c[i])], close=True)))
        pieces.append(cq.Solid.makeSolid(cq.Shell.makeShell(faces)).fix())
    rib = cq.Workplane("XY").add(pieces[0].fuse(pieces[1]))   # in (x, u, v)
    r0, r1 = -RAIL_FIT, RAIL_W + RAIL_FIT
    if face == "top":        # wall face at Z r1, v toward -Z; u along Y
        return rib.mirror("XY").translate((0, at, r1))
    if face == "bottom":     # wall face at Z r0, v toward +Z
        return rib.translate((0, at, r0))
    # back: wall face at Y r1, v toward -Y; u along Z. (x,u,v) -> (x, r1 - v, u)
    return rib.rotate((0, 0, 0), (1, 0, 0), 90).translate((0, r1, at))


def rail_sleeve(hand="right"):
    L = layout()
    r0, r1 = -RAIL_FIT, RAIL_W + RAIL_FIT                  # the rail's envelope, with clearance
    back = r1 + WALL
    zb = L["z0"] - FLOOR                                   # the sleeve's bottom
    part = box(-SLEEVE_L, 0, 0, back, zb, r0)              # under the rail: shelf and sensor housing
    part = part.union(box(-SLEEVE_L, 0, r1, back, r0, r1 + WALL))       # the back wall
    part = part.union(box(-SLEEVE_L, 0, 0, back, r1, r1 + WALL))        # the top wall, back to the lane face
    # tongues into the top and bottom faces' slots (slot centre at Y 12)
    for z0, z1 in ((r1 - TONGUE_D, r1), (r0, r0 + TONGUE_D)):
        part = part.union(box(-SLEEVE_L, 0, RAIL_W / 2 - TONGUE_W / 2, RAIL_W / 2 + TONGUE_W / 2, z0, z1))
    # the sensor pocket, open at the rail's end (X 0) for the wires
    fy = L["face_y"]
    pocket = box(L["x_led_end"], 0.1, fy - FIT, fy + BODY_T + FIT, L["z0"], L["z1"])
    part = part.cut(pocket)
    # the gap between the front plate and the body's face holds the LED's dome: cut a channel for it the full
    # pocket length, so the body slides in with the dome leading
    channel = box(L["x_led_end"], 0.1, FRONT, fy, L["led"][1] - 3.0, L["led"][1] + 3.0)
    part = part.cut(channel)
    window = (cq.Workplane("XZ", origin=(0, FRONT + 0.1, 0)).center(L["led"][0], L["led"][1])
              .circle(WINDOW / 2).extrude(FRONT + 0.2))      # XZ extrudes toward -Y: through the front plate
    part = part.cut(window)
    for x in (L["x_led_end"] + 4.0, -4.0):
        part = part.union(rib_y(x, fy, L["z1"], -1)).union(rib_y(x, fy, L["z0"], 1))
    for face in ("top", "bottom", "back"):
        for at in RAIL_RIB_AT:
            part = part.union(rail_rib(face, at))
    # the backup screw's hole, into a T-nut in the back face's slot (slot centre at Z 12)
    screw = cq.Workplane("XZ", origin=(0, back + 0.1, 0)).center(SCREW_X, RAIL_W / 2).circle(M3_CLEAR / 2).extrude(
        -(WALL + 0.2 + RAIL_FIT))
    part = part.cut(screw)
    if hand == "left":
        part = part.mirror("YZ")
    return part


def main():
    L = layout()
    for hand in ("right", "left"):
        part = rail_sleeve(hand)
        solid = part.val()
        assert solid.isValid()
        name = f"rail_sleeve_{hand}"
        bb = solid.BoundingBox()
        cq.exporters.export(part, os.path.join(HERE, f"{name}.step"))      # the rail's frame, to place in Onshape
        flat = part.rotate((0, 0, 0), (1, 0, 0), -90)                       # back wall down, to print
        fb = flat.val().BoundingBox()
        flat = flat.translate((0, 0, -fb.zmin))
        for ext in ("stl", "3mf"):
            cq.exporters.export(flat, os.path.join(HERE, f"{name}.{ext}"), tolerance=0.01, angularTolerance=0.1)
        print(f"{name}.step/.stl/.3mf  {bb.xlen:.1f} x {bb.ylen:.1f} x {bb.zlen:.1f} mm  {solid.Volume() / 1000:.1f} cm3"
              f"  Y {bb.ymin:.2f}..{bb.ymax:.2f}")
    print(f"LED {-L['led'][1]:.1f} mm below the rail's bottom face, {-L['led'][0]:.1f} mm in from its end, its dome "
          f"{LED_SETBACK} mm behind the lane face; nothing past the lane face (Y < 0)")


if __name__ == "__main__":
    main()
