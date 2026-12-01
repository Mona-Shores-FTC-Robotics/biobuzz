# Rail beam clip: an Adafruit 2168 at the end of a goRAIL, beam across the lane

**Draft under discussion, print nothing yet (1 Dec 2026): `rail_saddle`.** The two goRAILs at the intake mouth stand
upright and fixed (each is a star wheel's bearing housing: cross channel above, shaft out of the bottom), so nothing
slides over an end, and balls press against them and round their corners. `rail_saddle` is a C-clip that pushes on
from the outboard side and clicks into the front and rear T-slots; the same part goes on both rails. Its two sensors
sit outboard of the rail (the mentor's sketch), looking past the rail's front and rear faces: two beams across the
lane, 39 mm apart, the LEDs 1.8 mm above the rail's end (`DROP` 5: the housings hang no lower than the foot's screw heads, 7.3 mm over the star wheel).

- **Sensors:** push each in from the open back until the hook clicks, then an **M2 x 16** from the back through its mounting hole,
  cutting its own thread in a pilot hole in the print (no nut). On the bench, before the clip goes on.
- **Clip, bolted (`FOOT`, the default; the mentor's idea, 1 Dec 2026):** a plate under the whole of the rail's end
  takes up to four **M4 x 8** button heads into the end's four tapped holes; the shaft passes through a hole in it.
  Star wheel and spacer off the shaft, slide the clip up over it, screws in, spacer and wheel back. Fixed height
  (`DROP`). `FOOT = False` is the snap-on clip with a lock screw, which slides.
- **Built not to break:** the back is one solid block joining the two housings; a ramp runs from each housing's outer
  corner toward its arm (a slit keeps it off the arm, a tunnel lets the beam through), so a ball coming round the rail
  is turned aside.
- **Open:** how far a NECTAR's centre gets toward the left rail as it passes behind it (`render_saddle.py` prints the
  clearance: it clears the rear housing while its centre stays 10 mm or more inside the rail's lane face), the room
  outboard of each rail (14 mm behind its back face), and over the star wheel (the housings hang 8 mm below the rail).

![The saddle, draft](rail_saddle.png)

**The sleeve below does not fit these rails** (it was drawn for a rail lying along the lane, and slides over an end):
on an upright rail its LED ends up above a NECTAR. Do not print it. The clip below it reaches 14.3 mm into the lane.

## The sleeve (does not fit: superseded)

**Print the sleeve, not the clip** (1 Dec 2026). The clip below bolts flat onto the rail's lane face and lays the
sensor on it, so it reaches 14.3 mm into the lane, where a NECTAR riding the rail tears it off. `rail_sleeve`
wraps the rail's end instead (top, back and bottom, never the lane face) and holds the sensor under the rail with its
LED looking out through a window flush with the lane face. A ball that clears the rail clears it.

![The sleeve](rail_sleeve.png)

| File | What it is | Print |
|---|---|---|
| `rail_sleeve_right.stl` / `.3mf` | 34.0 x 26.2 x 39.6 mm. Back wall down, as exported | 1 per robot |
| `rail_sleeve_left.stl` / `.3mf` | Its mirror image (same hand rule as the clip, below) | 1 per robot |
| `rail_sleeve_*.step` | In the rail's frame (end at X 0, lane face at Y 0, bottom face at Z 0), for placing in Onshape | |
| `rail_sleeve.py`, `render_sleeve.py`, `render_sleeve_steps.py` | Make them and `rail_sleeve.png`. Every size is a constant at the top | as below |

- **The rail does not turn** (mentor, 1 Dec 2026). (In the 31 Oct CAD the two 48 mm goRAILs are the star wheels'
  hubs; the lane's rails are not those.)
- **Fitting, a press fit:** line its two tongues up with the rail's top and bottom slots and press it onto the
  rail's end until it is flush (hand pressure, or tap it on against a block). Crush ribs along the inside of the top,
  bottom and back walls (`RAIL_CRUSH`, 0.3 mm) hold it; nothing else. Then slide the sensor into the pocket under the
  rail from the rail's end, LED end first and LED face toward the lane, until it stops. Crush ribs above and below
  hold it; the wires leave at the rail's end.
- **Tuning the press fit:** too stiff to push on, `RAIL_CRUSH` 0.3 to 0.2; slides along the rail, 0.3 to 0.4. The
  hole in the back wall is a backup only, for an **M3 x 6** button head into a slide-in M3 T-nut in the back slot.
- **Where the beam crosses:** 6.7 mm under the rail's bottom face, 26.9 mm in from its end. `SENSOR_DROP` lowers it
  (the pocket moves down, still behind the lane face).
- **Needs** 2.3 mm of room over the rail's top and behind its back face, and the 15 mm under it, for the 34 mm from
  its end. Check that before printing.

## The clip (superseded)

One printed clip holds one half of the Adafruit 2168 IR break beam (emitter or receiver) at the end of a goBILDA
goRAIL (1109 series), snapped in between two side walls with hooks: the sensor along the rail's end (behind a
1.6 mm wall flush with it), hanging past the rail's bottom corner, its LED looking
straight out of the rail's face across the lane. A pair, on the two rails either side of the lane, puts a beam
across the lane through the ball, just under the rails. The layout is the mentor's photo of 1 Dec 2026: the
sensor held at the end of rail B, an M3 T-nut in the rail's slot.

![The clip](rail_clip.png)

| File | What it is | Print |
|---|---|---|
| `rail_clip_right.stl` / `.3mf` | 38.5 x 26.0 x 14.7 mm. Plate down, as exported | 1 per robot |
| `rail_clip_left.stl` / `.3mf` | Its mirror image | 1 per robot |
| `*.step` | The same parts as solids: import these into Onshape, not the STLs | |
| `rail_clip.py` | Makes them. Every size is a constant at the top | `pip install cadquery` |
| `render.py` | Draws `rail_clip.png` | `+ trimesh manifold3d matplotlib` |

**Which hand:** stand in the lane and look at a rail's face. If the rail's end is on your right, it takes
`right`. The rail across the lane, seen the same way, has its end on your left: `left`. Either hand holds the
emitter or the receiver.

**Print:** PETG, 0.2 mm layers, 4 walls, 40 % gyroid, no supports (as `cad/beam-mount`).

## What it fits

- **goRAIL**, from goBILDA's STEP (1109-0024-0048) and drawing: 24 mm square, one T-slot down the middle of each
  face, 8 mm wide at the face under a 2 mm lip, over a cavity 11 mm wide and 2 mm deep. A screw can reach at most
  4 mm past the face, so the ears are 2.5 mm thick and take **M3 x 6** button heads (3.5 mm past the face). Not an
  x 8: it bottoms in the slot before it clamps. `RAIL_SCREW = "M4"` in the script makes the holes for goRAIL nuts
  and M4 x 6 instead.
- **The grip:** two crush ribs on each side wall bite `RIB_CRUSH` (0.35 mm) into the body's sides: the 3-notch pocket
  of `beam_fit_test` (PR #768), the one the mentor found fit best (1 Dec 2026). The ribs stay clear of the body's side grooves.
- **The snap:** the hooks and the lip sit at `BODY_T` + 0.1 over the plate. Too stiff to snap in: `SIDE_WALL` 1.6
  to 1.2. Pops out: `HOOK_OVER` 0.7 to 0.9 (it stays short of the LED ring up to 1.0).
- **The sensor**, from the mentor's model in PR #768: a 20 x 10 mm body, LED 5 mm from one end with a d8 ring round
  it, the mounting hole 10 mm from the LED. The pocket is built to the datasheet's 9 mm thickness, as #768 is: the
  model's 8.1 mm body has 0.9 mm under the lip, and 1 mm foam tape on its back takes that up.
- **Where the LED sits:** 3 mm below the rail's bottom face (`DROP` 8, the body's end 8 mm below it), 6.8 mm in from
  the rail's end, 12.1 mm off the face. `DROP` is from the photo, by eye: change it if the beam should cross the
  ball higher or lower, and both hands move together.

## Fitting

1. Slide two **M3 slide-in T-nuts**, key toward the opening, into the slot of the face that looks across the lane,
   from the rail's end. The screws go 18.5 and 34.5 mm from the end.
2. **Snap the sensor in:** LED face out, LED end first under the lip of the bottom wall, then press the wire end
   flat. The two side walls flex out on their hooks' ramps and click back over the body's long edges (0.7 mm over
   each, short of the LED's d8 ring). The walls are slit from the bottom wall so they flex; to take it out, spread
   them with a small screwdriver at the wire end. An **M2 x 12** through the body's hole into an **M2 nut** in the
   hex pocket underneath is a backup, only if it ever rattles loose.
3. Clip on with the two **M3 x 6** button heads, the clip's end flush with the rail's end. Both screws: one alone
   lets it turn.
4. The other hand the same on the other rail. Check: Hardware reads clear with nothing there and broken with a
   ball in the beam. Wires leave from the top, up the rail's face, zip-tied.

## Before printing, check on the robot

- **The rails do not turn** (goRAIL is also sold as a roller).
- **The two faces look straight at each other**, and the clip (14.3 mm off the face, 14 mm below the rail's bottom
  face) catches no ball and nothing past the rail's end (it stops flush with it).
- **A wiffle ball has holes:** a beam that lines up with holes on both sides of a ball reads clear. If Check:
  Hardware flickers with a ball held still, change `DROP` a few mm, where the ball has more wall.
