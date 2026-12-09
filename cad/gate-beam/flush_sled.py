"""The gate beam's emitter sled fully flush (mentor, 9 Dec 2026: "dragging is worse, just get it flush"): shaved_sled
with the Adafruit 2168 emitter's body bottom level with the floor channel's bottom edges, and the sled's too.
**Nothing is below the channel. The LED's dome stands DOME_PROUD (0.9 mm) above the lane floor's top face** instead,
up through the floor's 14 mm hole, where the balls roll: the waiting ball rests on it (about 0.5 mm high), and a ball
rolling over the hole's centre rides over a 1.6 mm bump. There is no way round it with this sensor: its body and dome
are 12.9 mm, and the channel's edges to the lane floor's top face 12.0. A 9 mm body (the datasheet's; the mentor's
model is 8.1) would stand the dome 0.9 mm higher still.

    pip install cadquery
    python3 cad/gate-beam/flush_sled.py     # writes flush_sled.step, .stl and .3mf next to this file

**`flush_sled_long`** (mentor, 9 Dec 2026): flush_sled made longer, 20 mm toward the gate and 52 mm away from the
beam's hole (flush_sled: 7 and 36), its snaps moved out to the side-wall holes 16 mm toward the gate and 48 mm away
(each arm needs 13 mm to its root), and where flush_sled's snaps were, level with the beam's hole and 32 mm along,
four places for an M4 x 8 button head through a side-wall hole into a 3.5 mm pilot in the sled, two on each side. Use the ones a
screwdriver reaches (the open side's two at least).

**`flush_sled_screwed`** (the pin arms proved weak, 9 Dec 2026): no arms or pins; emitter_sled's option B outline,
75 mm long, held by M3 x 8 button heads down from the lane through the floor's 4 mm holes (9.4 mm either side of the
centre line, 33.4 mm each way from the beam's hole), self-tapping into 2.5 mm pilots. Any two, one each end, or all four.

Everything else, fitting included, is shaved_sled's: the body pushed up from below until its face stops on the
ledge (1.4 mm thick here), crush ribs, the pins, arms and backup screw, no locating ring.
"""
import os

import emitter_sled as es
import shaved_sled as ss

HERE = os.path.dirname(os.path.abspath(__file__))

H = es.POCKET_H                       # the sled's bottom on the channel's edges
FACE_Z = -es.POCKET_H + es.BODY_T     # the body's bottom there too
LONG_SNAPS = (-16.0, 48.0)            # flush_sled_long: the snaps out at the next side-wall holes their arms fit
LONG_SIDE_SCREWS = (0.0, 32.0)        # ...and side screws where flush_sled's snaps are
DOME_PROUD = FACE_Z + es.DOME_H - es.FLOOR_T


def main():
    es.HERE = HERE
    es.export(ss.shaved_sled(FACE_Z=FACE_Z, H=H, min_ledge=1.2), "flush_sled")
    es.export(ss.shaved_sled(FACE_Z=FACE_Z, H=H, min_ledge=1.2, screwed=True), "flush_sled_screwed")
    es.export(ss.shaved_sled(FACE_Z=FACE_Z, H=H, min_ledge=1.2, snaps=LONG_SNAPS, side_screws=LONG_SIDE_SCREWS),
              "flush_sled_long")
    print(f"sled and body {H:.1f} mm, level with the channel's edges; dome {DOME_PROUD:.1f} mm ABOVE the lane floor; "
          f"ledge {-FACE_Z:.1f} mm thick")


if __name__ == "__main__":
    main()
