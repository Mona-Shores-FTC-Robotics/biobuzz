# Receiver drop-in: the gate beam's receiver snaps into the top plate, no screws, no tape

The mentor spent two hours on 1 Dec 2026 trying to fit the screwed `cad/beam-mount/beam_mount` (an M4 nut under the
plate, the plate's holes not quite over the floor channel's). This replaces it for the top half; the floor sled in
`cad/beam-mount/` stays for the emitter.

![The part](receiver_drop_in.png)

| File | What it is | Print |
|---|---|---|
| `receiver_drop_in.stl` / `.3mf` | 19.5 x 27.9 x 18.0 mm, as exported (fingers down) | 1 per robot |
| `receiver_drop_in.step` | The solid, for Onshape | |
| `receiver_drop_in_no_hooks.stl` / `.3mf` / `.step` | The same without the hooks over the sensor's back: the crush ribs alone hold it (`HOOKS = False`) | if the hooks get in the way |
| `receiver_drop_in.py` | Makes it; every size is a constant at the top | `pip install cadquery` |
| `render.py` | Draws the picture | `+ trimesh manifold3d matplotlib` |

PETG, 0.2 mm, 4 walls, 40 % gyroid, no supports.

## Fitting (no tools, from above only)

1. **Snap the receiver in**, LED face down: LED end first under the lip, then press the wire end down; the two side
   walls click over the body's back edges. Crush ribs at 0.35 mm grip its sides (`beam_fit_test`'s 3-notch pocket).
2. **Push the four fingers down into the plate's 14 mm hole** over the emitter until they click under the plate. Only
   the top of the plate is touched: nothing to reach under it, nothing to hold behind the Control Hub's wires. Turn it
   in the hole to point the wires where they run; the LED is on the hole's centre whichever way it faces.
3. Check: Hardware reads clear with the lane empty and broken with a ball on the spot.

To take it out: a firm pull straight up (the hooks' tops slope 30 degrees, so they let go), or squeeze the fingers
from below if a hand reaches. `HOLD = "tape"` in the script makes the plain-boss version held by VHB instead.

## Sizes it assumes

- The plate is 2.5 mm thick (goBILDA 1123 grid plate, measured in Onshape), its hole 14 mm: the fingers are 13.6 mm
  across, 1 mm walls bending from 1 mm under the base's top (6 mm of finger), and their hooks reach 0.5 mm past the
  hole's edge and 1.6 mm below the plate.
- The receiver is built to the datasheet's 9 mm body, as #768; an 8.1 mm body has 0.9 mm under the hooks: a strip of
  1 mm foam tape on its back takes it up.
- It stands 14.4 mm above the plate: anything over that hole (the Control Hub?) needs that much room.
