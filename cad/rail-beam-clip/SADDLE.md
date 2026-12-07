# Rail saddle: two beam breaks on the intake's goRAILs

> **Print the bolted saddle, `rail_saddle.*`.** The snap-on `rail_saddle_snap*` is retired in its favour (mentor, 7 Dec 2026); its files stay here for reference.

One printed clip per goRAIL holds two halves of the Adafruit 2168 IR break beam, outboard of the rail, one looking
across the lane past the rail's front face and one past its rear face. The same part goes on both rails; a pair
makes two beams across the intake mouth, 39 mm apart. First print not yet made (1 Dec 2026): the fit checks are in
`doc/robot-todo.md`.

![The saddle](rail_saddle.png)

| File | What it is | Print |
|---|---|---|
| `rail_saddle.stl` / `.3mf` | 52.1 x 37.8 x 27.0 mm, 18.5 cm3. As it sits on the robot, bottom down | 2 per robot |
| `rail_saddle_snap.stl` / `.3mf` / `.step` | The same clip with no plate under the rail: it snaps on and a lock screw holds it (below). 13.5 cm3 | 2 per robot, instead |
| `rail_saddle.step` | The same part as a solid, in the rail's frame: import this into Onshape, not the STL | |
| `rail_saddle.py` | Makes them. Every size is a constant at the top | `pip install cadquery` |
| `render_saddle.py`, `render_lock.py` | Draw `rail_saddle.png` and `rail_saddle_snap_lock.png` | `+ trimesh manifold3d matplotlib` |

**Print:** PETG, 0.2 mm layers, 4 walls, 40 % gyroid (as `cad/beam-mount`). **Supports on, build plate only:** the
plate under the rail and the two arms start 5 mm above the bed. Nothing else needs them.

**In Onshape:** the STEP's frame is the rail's. The rail's axis is Z, its bottom end at Z 0; the rail is X -12..12
(front to back) and Y 0..24, its lane face at Y 0 and the lane at -Y. Mate the plate's top face to the rail's end and
the plate's shaft hole to the rail's bore. On the right rail it is turned half a turn about Z.

## Where it goes, and why this shape

- **The rails.** The two 48 mm goRAILs at the intake mouth stand upright and do not turn: each is the bearing
  housing of a star wheel's shaft, bolted to the cross channel above, the shaft out of the bottom. Their lane faces
  are 120 mm apart.
- **Nothing in the ball's way.** Balls press against these rails and round their corners. The first clip drawn for
  them bolted onto a rail's lane face and reached 14 mm into the lane, where a NECTAR would tear it off. Here the
  sensors sit behind the rail, on its outboard side, and only two 2 mm arms lie against the rail's front and rear
  faces. A straight ramp runs from each housing's outer corner to the arm's tip at the rail's lane face, so a ball
  coming round the rail is turned aside and finds no pocket.
- **Bolted, not clipped.** A plate under the rail's end takes up to four M4 screws into the end's four tapped holes
  (a 16 mm square round the bearing). The shaft and its 10 mm spacer pass through a 12 mm hole in the plate, and a
  shallow relief clears the bearing, which stands 1 mm proud. Nothing springs and nothing can rattle loose.
- **One solid back.** The two housings are joined by a block across the back of the rail, so neither can be knocked
  off alone.
- **Height.** The LEDs are 1.8 mm above the rail's end. The housings hang 5 mm below it (`DROP`), level with the
  screw heads under the plate, which leaves 7.3 mm of the 12.5 mm between the rail's end and the star wheel
  (measured, 1 Dec 2026). A POLLEN's top is about 20 mm above the rail's end (from a photo, give or take 8), so the
  beam crosses it about 18 mm below its top; a NECTAR close to its middle. The height is fixed: change `DROP` and
  print again.
- **Two beams.** With an emitter and a receiver on each rail (emitter in front on one, behind on the other), the two
  beams run opposite ways and neither receiver looks at the other beam's emitter. Each LED sits at the back of a
  tunnel through the ramp, which shades it.

## Hardware, per robot

| | |
|---|---|
| 2 | `rail_saddle` prints |
| 4 | Adafruit 2168 halves: 2 emitters, 2 receivers (one beam needs only a pair, both in the front pockets or both in the rear) |
| 4 | M2 x 16 pan or socket head, one per sensor |
| 4 to 8 | M4 x 8 button head, two to four per clip |

## Fitting

1. **Sensors first, on the bench.** Push each into its pocket from the open back (the outboard side), LED end down
   and LED face toward the lane, until its face meets the front wall and the hook on the pocket's outer wall clicks
   over its back edge. Two crush ribs take up the play. Then an **M2 x 16** from the back through the sensor's
   mounting hole: it cuts its own thread in a 1.7 mm pilot hole in the print, 7 mm deep. Snug, not hard. The wires
   leave upward.
2. **Take the star wheel and its spacer off the shaft.**
3. **Slide the clip up over the shaft** until the plate meets the rail's end, an arm either side of the rail, the
   sensors on the outboard side.
4. **M4 x 8 button heads** up through the plate into the rail's end: two diagonal ones hold it, four are there.
5. **Spacer and star wheel back on.** Turn the shaft by hand: it must not rub the plate.
6. **Wires** up the back of the rail to the cross channel, zip-tied, clear of the star wheel.

To take a sensor out: undo its screw, bend the pocket's outer wall away with a fingernail and pull it back.

## If the first print does not fit

Change the number in `rail_saddle.py`, run it, print again.

| What happens | Change |
|---|---|
| A sensor will not push in, or is loose before its screw | `RIB_CRUSH` 0.35 down or up 0.1 |
| The hook does not hold the sensor | `HOOK_OVER` 0.8 to 1.0 |
| The M2 does not bite, or splits the print | `S_PILOT` 1.7 to 1.6, or to 1.8 |
| The clip will not go round the rail, or rocks on it | `ARM_CLEAR` 0.15 up or down 0.1 |
| The shaft or spacer rubs the plate | `SHAFT_HOLE_R` 6.0 to 6.5 |
| The plate rocks on the bearing | `BEARING_PROUD` 1.4 to 2.0, or `BEARING_R` 7.6 to 8.2 (a flanged bearing) |
| The beam misses a POLLEN (too high) | `DROP` 5 to 8: 3 mm lower, and 4.3 mm left over the star wheel |

## The snap-on version (`rail_saddle_snap`)

![The snap-on version](rail_saddle_snap.png)

The same housings, back and sensors, with nothing under the rail's end: the star wheel stays on. Push it onto the
rail from the outboard side; the two arms spring over the rail's back corners and a tongue on each clicks into the
T-slot of the rail's front and rear face. Slide it to height. That is all it needs.

**The lock screw is optional**, for a clip that creeps: an **M3 x 16** into the hole in the back. It cuts its own
thread in the clip's solid back (no nut), and its tip pushes on the floor of the rail's back slot, which pulls the
two tongues hard against the rail's slots. Snug, not hard.

![How the optional lock screw holds](rail_saddle_snap_lock.png)

Against the bolted one: it goes on in a minute and its height is set by hand, but it hangs on two 2 mm plastic arms
(and one screw's push, if fitted), and its ramps are shorter (a slit keeps each off its arm, which must spring), so there is a
small pocket between ramp and arm. Try it first; if it creeps or a ball shifts it, the bolted one is the answer. Too
stiff to snap on or it pops off: `TONGUE_D` 0.8 down or up 0.2.

## The sensor: Adafruit 2168

A 20 x 10 mm body, 8 to 9 mm thick; the LED on a big face, 5 mm from one end; a plain 2.4 mm mounting hole 10 mm from
the LED. `cad/beam-mount/README.md` has the drawing and the wiring.
