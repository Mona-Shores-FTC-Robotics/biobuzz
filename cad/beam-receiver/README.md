# Receiver drop-in: the gate beam's receiver on the top plate, no screws

The mentor spent two hours on 1 Dec 2026 trying to fit the screwed `cad/beam-mount/beam_mount` (an M4 nut under the
plate, the plate's holes not quite over the floor channel's). This replaces it for the top half; the floor sled in
`cad/beam-mount/` stays for the emitter.

![The part](receiver_drop_in.png)

| File | What it is | Print |
|---|---|---|
| `receiver_drop_in.stl` / `.3mf` | 19.5 x 27.9 x 14.9 mm, as exported (boss down) | 1 per robot |
| `receiver_drop_in.step` | The solid, for Onshape | |
| `receiver_drop_in.py` | Makes it; every size is a constant at the top | `pip install cadquery` |
| `render.py` | Draws the picture | `+ trimesh manifold3d matplotlib` |

PETG, 0.2 mm, 4 walls, 40 % gyroid, no supports.

## Fitting (no tools)

1. **Snap the receiver in**, LED face down: LED end first under the lip, then press the wire end down; the two side
   walls click over the body's back edges. Crush ribs at 0.35 mm grip its sides (`beam_fit_test`'s 3-notch pocket).
2. **A square of VHB tape** (3M 4910 or 5952, 1 mm) on the base's underside round the boss. Clean the plate with
   alcohol first.
3. **Drop the 2 mm boss into the plate's 14 mm hole** over the emitter, wires toward where they will run, and press
   for 10 s. The hole places the LED on its centre: nothing to measure or slide.
4. Check: Hardware reads clear with the lane empty and broken with a ball on the spot.

To take it off: twist it, and the tape lets go; the boss keeps it from sliding meanwhile.

## Sizes it assumes

- The plate is 2.5 mm thick (goBILDA 1123 grid plate, measured in Onshape), its hole 14 mm: the boss is 13.6 mm and
  2.0 mm tall, so nothing reaches below the plate into the lane.
- The receiver is built to the datasheet's 9 mm body, as #768; an 8.1 mm body has 0.9 mm under the hooks: a strip of
  1 mm foam tape on its back takes it up.
- It stands 14.9 mm above the plate: anything over that hole (the Control Hub?) needs that much room.
