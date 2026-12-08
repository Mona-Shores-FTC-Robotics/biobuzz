"""The gate beam's emitter sled for a bare 5 mm IR LED, flush with the floor channel's bottom edges: nothing below the
channel, nothing above the lane floor (mentor, 8 Dec 2026: the Adafruit emitter's sled dragged on the ground).

    pip install cadquery
    python3 cad/gate-beam/led_sled.py     # writes led_sled.step, .stl and .3mf next to this file

Why a bare LED: from the channel's bottom edges to the lane floor's top face is 9.5 + 2.5 = 12.0 mm, and the Adafruit
2168 emitter pointing up is 8.1 mm of body plus a 4.8 mm dome = 12.9 mm. It cannot fit, however the sled is drawn.
The emitter half is only an IR LED and a resistor in that housing; the receiver half (unchanged, on the top plate) sees
any 940 nm LED. A bare 5 mm LED is 8.6 mm from its flange's underside to its dome's top, so it stands up the channel's
middle with 1.9 mm under its flange for the leads, and the sled is 9.3 mm tall, DROP (0.2) above the channel's edges.

How it sits: the LED goes up from below into a bore on the 14 mm hole's axis until its flange meets the bore's
shoulder; that shoulder sets the dome's top DOME_CLEAR under the lane floor's top face, whatever the sled does.
Crush ribs in the bore hold it. The leads bend 90 degrees right under the flange, toward the wire end, and the wires
(joined under heat shrink) push up into the open slot along the sled's underside. The sled holds in the channel as
emitter_sled does: the same four pins on springy arms in the side walls' holes, the same backup screw, the same
locating ring up into the floor's 14 mm hole. Frame and orientation are emitter_sled's (see its docstring).

The dome's clearance: a POLLEN (1.40 in radius) rolling straight across the hole's centre dips 0.69 mm into it, so the
dome 1.3 under the top face clears it by 0.6, and the locating ring's top, 0.7 under, by 0.3 at its inner edge.
"""
import os

import cadquery as cq

import emitter_sled as es
from emitter_sled import box

HERE = os.path.dirname(os.path.abspath(__file__))

# ---- the LED (a standard T-1 3/4 5 mm IR LED, 940 nm; Adafruit 387 or any like it) ----
LENS_D = 5.0                 # the lens's cylinder
FLANGE_D = 5.8               # the flange at its base
FLANGE_T = 1.0
LED_H = 8.6                  # flange underside to dome top (8.6 to 8.7 on the usual drawings; 8.7 stands 0.1 higher)
LEAD_PITCH = 2.54
DOME_CLEAR = 1.3             # dome top under the lane floor's top face, as emitter_sled
RING_CLEAR = 0.7             # the locating ring's top under it: a POLLEN rolling over the hole's centre clears its
                             # inner edge by 0.3 (emitter_sled's 0.3 touches it by 0.04)
# ---- the print ----
BORE_D = 5.3                 # the lens's bore; crush ribs bring it to the lens
BORE_RIB_CRUSH = 0.2         # each rib's tip this far inside the lens's surface
BORE_RIBS = 3
FLANGE_FIT = 0.3             # on the flange's diameter
WIRE_W = 6.0                 # the wire slot along the underside: two wires side by side, joints under heat shrink
WIRE_SLOT_TOP = -3.5         # its top, away from the LED: 5.8 mm of room for the heat-shrunk joints
WIRE_SLOT_FROM = 5.0         # ...from this far along the channel (nearer, only the flange's depth, to keep the bore)

H = es.POCKET_H - es.DROP                     # the sled's height: its bottom DROP above the channel's edges
DOME_Z = es.FLOOR_T - DOME_CLEAR              # the dome's top, from the floor's underside (the sled's top)
FLANGE_Z0 = DOME_Z - LED_H                    # the flange's underside
FLANGE_Z1 = FLANGE_Z0 + FLANGE_T              # the bore's shoulder
W = es.W


def led_sled():
    y0 = -es.LED_FROM_END - es.FIT - es.END_MARGIN     # the same outline as emitter_sled, so the arms and ring match
    y1 = es.PIN_YS[1] + es.ARM_TIP
    part = box(-W / 2, W / 2, y0, y1, -H, 0)
    # the locating ring up into the floor's 14 mm hole, whole: nothing is pressed in from above
    part = part.union(cq.Workplane("XY").circle(es.BOSS_D / 2).circle(es.BOSS_ID / 2)
                      .extrude(es.FLOOR_T - RING_CLEAR))
    # the bore, the flange's pocket and the room under it for the leads' bend, all open from below
    part = part.cut(cq.Workplane("XY").workplane(offset=FLANGE_Z1).circle(BORE_D / 2).extrude(-FLANGE_Z1 + 0.1))
    part = part.cut(cq.Workplane("XY").workplane(offset=-H - 0.1).circle((FLANGE_D + FLANGE_FIT) / 2)
                    .extrude(FLANGE_Z1 + H + 0.1))
    tip = LENS_D / 2 - BORE_RIB_CRUSH
    for i in range(BORE_RIBS):
        rib = (cq.Workplane("XY").workplane(offset=FLANGE_Z1)
               .polyline([(BORE_D / 2 + 0.1, -0.6), (tip, 0), (BORE_D / 2 + 0.1, 0.6)]).close().extrude(-FLANGE_Z1))
        part = part.union(rib.rotate((0, 0, 0), (0, 0, 1), 90 + i * 360 / BORE_RIBS))
    # the wire slot: flange-deep by the LED, then deep enough for the joints, out to the wire end
    part = part.cut(box(-WIRE_W / 2, WIRE_W / 2, 0, y1 + 0.1, -H - 0.1, FLANGE_Z1))
    part = part.cut(box(-WIRE_W / 2, WIRE_W / 2, WIRE_SLOT_FROM, y1 + 0.1, -H - 0.1, WIRE_SLOT_TOP))
    # the arms and pins, exactly emitter_sled's
    arms = ((es.PIN_YS[0], y0 - 0.1, es.PIN_YS[0] + es.ARM_LEN), (es.PIN_YS[1], es.PIN_YS[1] - es.ARM_LEN, y1 + 0.1))
    for pin_y, a0, a1 in arms:
        for side in (1, -1):
            inner = side * (W / 2 - es.ARM_T)
            back = inner - side * es.ARM_GAP
            part = part.cut(box(min(inner, back), max(inner, back), a0, a1, -H - 0.1, 0.1))
            p = es.pin(-1, square_under=side < 0)
            if side > 0:
                p = p.mirror("YZ")
            part = part.union(p.translate((0, pin_y, 0)))
    # the backup screw's pilot on the open side
    part = part.cut(cq.Workplane("YZ").workplane(offset=-W / 2 - 0.1).center(es.BACKUP_Y, es.SIDE_HOLE_Z)
                    .circle(es.BACKUP_PILOT_D / 2).extrude(es.BACKUP_PILOT_DEPTH + 0.1))

    assert H <= es.POCKET_H, "the sled hangs below the channel's edges"
    assert DOME_Z <= es.FLOOR_T - 0.7, "the dome is within a rolling ball's dip into the hole"
    assert FLANGE_Z0 - (-H) >= 1.5, "too little room under the flange to bend the leads"
    assert -FLANGE_Z1 >= 4.0, "too little bore to grip the lens"
    assert (FLANGE_D + FLANGE_FIT) / 2 < es.BOSS_ID / 2, "the flange's pocket meets the ring"
    assert W / 2 - es.BACKUP_PILOT_DEPTH - WIRE_W / 2 >= 1.5, "the backup screw's pilot comes near the wire slot"
    if es.WIRES_TOWARD_GATE:
        part = part.mirror("XZ")
    if es.OPEN_SIDE_MIRRORED:
        part = part.mirror("YZ")
    return part


def main():
    es.HERE = HERE
    es.export(led_sled(), "led_sled")
    print(f"height {H:.1f} mm (channel {es.POCKET_H}), dome top {es.FLOOR_T - DOME_Z:.1f} mm under the lane floor, "
          f"{FLANGE_Z0 + H:.1f} mm under the flange for the leads")


if __name__ == "__main__":
    main()
