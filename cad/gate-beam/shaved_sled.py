"""The gate beam's emitter sled with its bottom shaved off flush with the floor channel's edges (mentor, 8 Dec 2026:
emitter_sled hung 3.2 mm below the channel and dragged on the ground). The same Adafruit 2168 emitter, the same pins,
arms, backup screw and locating ring as emitter_sled; only the bottom changes.

    pip install cadquery
    python3 cad/gate-beam/shaved_sled.py     # writes shaved_sled.step, .stl and .3mf next to this file

The sled is POCKET_H - DROP (9.3 mm) tall: its bottom 0.2 mm above the channel's edges. The 2168 cannot fit inside
(an 8.1 mm body and a 4.8 mm dome against 12.0 mm from the channel's edges to the lane floor's top face), so the
sensor pocket is open at the bottom and **the sensor's body alone sticks out HANG below the channel's edges, 1.6 mm**
(emitter_sled: 3.2 mm, sled and body). To get there:

- no sled floor under the body: the pocket goes right through;
- the dome rises to DOME_CLEAR (0.7 mm) under the lane floor's top face, from emitter_sled's 1.3: a POLLEN rolling
  straight across the hole's centre dips 0.70 mm into it, so this is as high as the dome goes without a ball touching
  it. DOME_CLEAR 0.3 (PR #768's) gives 1.2 mm of hang, but a ball crossing the hole's centre then rubs the dome by 0.4.

The body goes in **from below**, LED face up, and pushes up until its face meets the ledge round the LED's ring: that
ledge sets the dome's height. Crush ribs (0.35 mm, as emitter_sled) grip its sides; a dab of hot glue at the bottom
corners if it ever slips down. The LED's ring and dome stand up through a 9.4 mm hole in the flat top face; there is no
locating ring (RING brings it back): the pins in the side walls' holes place the LED on the 14 mm hole's centre. The wires leave the body's far end along the slot, inside the channel.

Frame, orientation and mirroring are emitter_sled's (see its docstring).
"""
import os

import cadquery as cq

import emitter_sled as es
from emitter_sled import box

HERE = os.path.dirname(os.path.abspath(__file__))

DOME_CLEAR = 0.7             # the dome's top under the lane floor's top face (a ball crossing the hole's centre: 0.70)
RING_CLEAR = 0.7             # the locating ring's top under it: clears a POLLEN rolling over the hole's centre
LED_HOLE_D = 9.4             # through the ledge for the LED's 8 mm ring and its dome
PEG = True                   # a ribbed peg down from the ledge into the body's 3 mm screw hole (10 mm from the LED,
                             # straight through, on the centre line): the body presses up onto it, so friction on the
                             # peg as well as the crush ribs holds it against a ball pushing the dome down
PEG_FROM_LED = 10.0
PEG_D = 2.8                  # the peg's core, in the 3.0 mm hole...
PEG_RIB_D = 3.2              # ...its three ribs' tips: 0.1 mm of crush a side
PEG_L = 5.0                  # into the hole from the body's face (the hole runs the body's full 8.1)
# The pin arms, stronger than emitter_sled's (mentor, 9 Dec 2026: its 1.4 mm arms proved weak). Stiffness goes as the
# cube of thickness: 2.0 mm is 2.9 times as stiff, so the pins hold harder. Bending the pin's 0.8 mm into the wall,
# the root's strain is 3 t d / 2 L^2: 1.4 % at 2.0 mm over 13 mm (emitter_sled's: 1.2 % over 12), well inside PETG's.
# The slot behind each arm ends in a full round, not a square corner, where a printed arm cracks.
ARM_T = 2.0
ARM_LEN = 13.0               # pin to root; the backup screw's pilot still clears both roots by 0.5
ARM_GAP = 1.4                # behind each arm: room for its 0.8 mm bend and some
SIDE_PILOT_DEPTH = 6.0       # the side screws' pilots (flush_sled_long): blind, from the sled's side
SIDE_SCREW_L = 8.0           # an M4 x 8 button head (mentor, 9 Dec 2026: M4, through the 4 mm side-wall holes)
SIDE_PILOT_D = 3.5           # ...self-tapping into a 3.5 mm pilot (mentor)
RING = False                 # the locating ring up into the floor's 14 mm hole: off (mentor, 8 Dec 2026), the pins in
                             # the side walls' holes already place the LED on the hole's centre; the top face is flat

H = es.POCKET_H - es.DROP                            # the sled: flush (0.2 above) with the channel's bottom edges
FACE_Z = es.FLOOR_T - DOME_CLEAR - es.DOME_H         # the body's LED face, from the floor's underside: the ledge
BODY_BOTTOM = FACE_Z - es.BODY_T
HANG = -BODY_BOTTOM - es.POCKET_H                    # the body below the channel's edges
W = es.W


def shaved_sled(FACE_Z=FACE_Z, H=H, min_ledge=1.5, screwed=False, snaps=es.PIN_YS, side_screws=()):
    """The sled H tall, the body's LED face (the ledge) at FACE_Z; flush_sled.py passes its own. screwed: no pin arms;
    emitter_sled's option B outline instead, 75 mm long, held by M3 x 8 screws down through the floor's 4 mm holes.
    snaps: the pairs of pins, along the channel from the beam's hole (side-wall holes are every 8 mm). side_screws:
    places for an M3 x 8 through a side-wall hole into the sled, both sides, in place of the one backup screw."""
    by0 = -es.LED_FROM_END - es.FIT                   # the body's pocket, LED end
    by1 = es.BODY_L - es.LED_FROM_END + es.FIT        # ...wire end
    y0 = min(by0 - es.END_MARGIN, snaps[0] - es.ARM_TIP)
    y1 = snaps[1] + es.ARM_TIP
    if screwed:
        y1 = es.SCREW_Y + es.PILOT_D / 2 + es.END_TAIL
        y0 = -y1
    bx = es.BODY_W / 2 + es.FIT
    part = box(-W / 2, W / 2, y0, y1, -H, 0)
    # the locating ring up into the floor's 14 mm hole, whole (off: the pins place the sled)
    if RING:
        part = part.union(cq.Workplane("XY").circle(es.BOSS_D / 2).circle(es.BOSS_ID / 2)
                          .extrude(es.FLOOR_T - RING_CLEAR))
    # the body's pocket, open at the bottom, up to the ledge; the LED's hole on up through the top
    part = part.cut(box(-bx, bx, by0, by1, -H - 0.1, FACE_Z))
    part = part.cut(cq.Workplane("XY").workplane(offset=FACE_Z - 0.1).circle(LED_HOLE_D / 2).extrude(-FACE_Z + 0.2))
    if PEG:
        peg = cq.Workplane("XY").workplane(offset=FACE_Z).circle(PEG_D / 2).extrude(-PEG_L)
        for i in range(3):
            rib = (cq.Workplane("XY").workplane(offset=FACE_Z)
                   .polyline([(0, -0.35), (PEG_RIB_D / 2, 0), (0, 0.35)]).close().extrude(-(PEG_L - 1.0)))
            peg = peg.union(rib.rotate((0, 0, 0), (0, 0, 1), 90 + i * 120))
        part = part.union(peg.translate((0, PEG_FROM_LED, 0)))   # its last 1 mm plain: the lead-in
    # the wire slot out of the body's far end, open at the bottom too
    part = part.cut(box(-es.WIRE_W / 2, es.WIRE_W / 2, by1 - 0.1, y1 + 0.1, -H - 0.1, FACE_Z))
    # crush ribs on the pocket's long sides, full height
    for side in (1, -1):
        for ry in es.RIB_YS:
            tip = side * (es.BODY_W / 2 - es.RIB_CRUSH)
            pts = [(side * (bx + 0.1), ry - es.RIB_BASE / 2), (tip, ry), (side * (bx + 0.1), ry + es.RIB_BASE / 2)]
            part = part.union(cq.Workplane("XY").workplane(offset=-H).polyline(pts).close().extrude(FACE_Z + H))
    if screwed:
        for sx in (-es.SCREW_X, es.SCREW_X):
            for sy in (-es.SCREW_Y, es.SCREW_Y):
                part = part.cut(cq.Workplane("XY").workplane(offset=-es.PILOT_DEPTH).center(sx, sy)
                                .circle(es.PILOT_D / 2).extrude(es.PILOT_DEPTH + 0.1))
        assert H - es.PILOT_DEPTH >= 1.5, "a pilot hole comes too near the sled's bottom"
        assert es.SCREW_X - es.PILOT_D / 2 - es.WIRE_W / 2 >= es.BOSS_WALL, "a pilot hole is near the wire slot"
        assert es.SCREW_Y - es.PILOT_D / 2 - by1 >= es.BOSS_WALL, "a pilot hole is near the sensor pocket"
        if es.WIRES_TOWARD_GATE:
            part = part.mirror("XZ")
        return part
    # the arms and pins: emitter_sled's pins, on thicker, longer arms whose slots end round
    arms = ((snaps[0], y0 - ARM_GAP, snaps[0] + ARM_LEN), (snaps[1], snaps[1] - ARM_LEN, y1 + ARM_GAP))
    for pin_y, a0, a1 in arms:
        for side in (1, -1):
            inner = side * (W / 2 - ARM_T)
            back = inner - side * ARM_GAP
            slot = (cq.Workplane("XY").workplane(offset=-H - 0.1).center((inner + back) / 2, (a0 + a1) / 2)
                    .slot2D(a1 - a0, ARM_GAP, angle=90).extrude(H + 0.2))
            part = part.cut(slot)
            p = es.pin(-1, square_under=side < 0)
            if side > 0:
                p = p.mirror("YZ")
            part = part.union(p.translate((0, pin_y, 0)))
    root0, root1 = arms[0][2] - ARM_GAP / 2, arms[1][1] + ARM_GAP / 2      # the round ends' tips
    if side_screws:
        # an M4 x 8 button head through a side-wall hole, self-tapping into a blind pilot, on either side: 8 less the
        # 2.5 wall and 0.2 gap bites 5.3; the pilot is 6.0 deep and stops 2 mm short of the sensor's pocket
        bx_pocket = es.BODY_W / 2 + es.FIT
        for sy in side_screws:
            for side in (1, -1):
                start = side * (W / 2 + 0.1)
                part = part.cut(cq.Workplane("YZ").workplane(offset=start - (SIDE_PILOT_DEPTH + 0.1 if side > 0 else 0))
                                .center(sy, es.SIDE_HOLE_Z).circle(SIDE_PILOT_D / 2)
                                .extrude(SIDE_PILOT_DEPTH + 0.1))
            assert root0 + ARM_GAP / 2 < sy - SIDE_PILOT_D / 2 - 1.0 \
                or sy + SIDE_PILOT_D / 2 + 1.0 < root1 - ARM_GAP / 2, "a side screw's pilot meets an arm's slot"
            assert all(not (a0 - 1.0 < sy < a1 + 1.0) for _, a0, a1 in arms), "a side screw lands on an arm"
        assert W / 2 - SIDE_PILOT_DEPTH - bx_pocket >= 1.5, "a side screw's pilot comes near the sensor's pocket"
        assert SIDE_SCREW_L - es.WALL_T - es.SIDE_FIT + 0.5 <= SIDE_PILOT_DEPTH, "a side screw bottoms in its pilot"
    else:
        # the backup screw's pilot on the open side
        part = part.cut(cq.Workplane("YZ").workplane(offset=-W / 2 - 0.1).center(es.BACKUP_Y, es.SIDE_HOLE_Z)
                        .circle(es.BACKUP_PILOT_D / 2).extrude(es.BACKUP_PILOT_DEPTH + 0.1))
        assert root0 + ARM_GAP / 2 < es.BACKUP_Y - es.BACKUP_PILOT_D / 2 - 0.5 \
            and es.BACKUP_Y + es.BACKUP_PILOT_D / 2 + 0.5 < root1 - ARM_GAP / 2, "the backup pilot meets an arm's slot"
        assert W / 2 - es.BACKUP_PILOT_DEPTH - es.WIRE_W / 2 >= 1.5, "the backup screw's pilot comes near the wire slot"

    assert H <= es.POCKET_H, "the sled hangs below the channel's edges"
    assert -FACE_Z >= min_ledge, "the ledge over the body is too thin"
    assert LED_HOLE_D / 2 < es.BOSS_ID / 2 + 0.01, "the LED's hole cuts into the locating ring"
    assert all(not (8.4 < ry < 11.6) for ry in es.RIB_YS), "a crush rib lands in the body's side groove"
    assert bx < W / 2 - ARM_T - ARM_GAP, "the arm slots run into the sensor pocket"
    if es.WIRES_TOWARD_GATE:
        part = part.mirror("XZ")
    if es.OPEN_SIDE_MIRRORED:
        part = part.mirror("YZ")
    return part


assert DOME_CLEAR >= 0.7, "a ball rolling over the hole's centre would touch the dome"


def main():
    es.HERE = HERE
    es.export(shaved_sled(), "shaved_sled")
    print(f"sled {H:.1f} mm tall (channel {es.POCKET_H}); the sensor's body {HANG:.1f} mm below the channel's edges; "
          f"dome {DOME_CLEAR} mm under the lane floor; ledge {-FACE_Z:.1f} mm thick")


if __name__ == "__main__":
    main()
