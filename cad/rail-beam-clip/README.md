# Rail beam clip: an Adafruit 2168 on a goRAIL, beam across the lane

One printed clip holds one half of the Adafruit 2168 IR break beam (emitter or receiver: the same print) on the face
of a goBILDA goRAIL (1109 series), its LED looking straight out of the face. Two clips, on two goRAILs facing each
other across the lane, put a beam across the lane between them, where the ball breaks it. Asked for by the mentor
on 1 Dec 2026 from a photo of the lane: the two goRAILs either side of the lane, the beam between them through the
NECTAR.

![The clip](rail_clip.png)

| File | What it is | Print |
|---|---|---|
| `rail_clip.stl` / `.3mf` | 32.0 x 24.3 x 13.3 mm. Plate down, as exported | 2 per robot (emitter and receiver) |
| `rail_clip.step` | The same part as a solid: import this into Onshape, not the STL | |
| `rail_clip.py` | Makes it. Every size is a constant at the top | `pip install cadquery` |
| `render.py` | Draws `rail_clip.png` | `+ trimesh manifold3d matplotlib` |

**Print:** PETG, 0.2 mm layers, 4 walls, 40 % gyroid, no supports (as `cad/beam-mount`).

## What it fits

- **goRAIL**, from goBILDA's own STEP (1109-0024-0048): 24 mm square, one T-slot down the middle of each face, 8 mm
  wide at the face under a 2 mm lip, over a cavity 11 mm wide and 2 mm deep. A screw can reach at most 4 mm past the
  face, so the ears are 2.5 mm thick and take an **M3 x 6** button head (3.5 mm past the face). Not an x 8: it
  bottoms in the slot before it clamps. The nut's body must fit the cavity: 2 mm thick or less, under 11 mm wide,
  wider than the 8 mm opening, and any raised key on it narrower than 8 mm and no taller than the 2 mm lip.
  `RAIL_SCREW = "M4"` in the script makes the holes for goRAIL nuts and M4 x 6 instead.
- **The sensor**, from the mentor's model in PR #768: a 20 x 10 mm body, LED 5 mm from one end with a d8 ring round
  it, the mounting hole 10 mm from the LED. The clip is built to the datasheet's 9 mm thickness, as #768 is: the
  model's 8.1 mm body has 0.9 mm under the lip, and 1 mm foam tape on its back takes that up.

## Fitting

1. Slide two **M3 slide-in T-nuts**, key up toward the opening, into the T-slot of the face that looks across the lane at the
   other rail. A nut goes in from the rail's open end, so do it before anything blocks that end.
2. Sensor in: LED face up, LED end under the lip, then an **M2 x 12** through the body's hole into an **M2 nut** in
   the hex pocket underneath. The M2 sits over the slot, so if its tip pokes out under the plate it goes into the
   slot, not against the aluminium.
3. Clip onto the face with the two **M3 x 6** button heads into the nuts, loose.
4. The second clip the same on the other rail, facing the first. **Both clips' lip ends point the same way** (both
   toward the lane floor, say): the LED sits 10 mm off the rail's centre line toward the lip end, so two clips the
   same way round put their LEDs on one line. Turned the other way, they miss each other by 20 mm.
5. Slide each clip along its rail until the LEDs face each other, the beam where it should cross the ball, and
   Check: Hardware reads clear with nothing there and broken with a ball there. Tighten.
6. Wires leave from the clip's open end (away from the lip), along the rail, zip-tied.

## Before printing, check on the robot

- **The rails do not turn.** goRAIL also serves as a roller in 32 mm bearings; this clip is only for a rail fixed
  to the frame.
- **The face the clip goes on looks straight across at the other rail**, and the lane has room for 13.3 mm of clip
  and sensor standing off each face, plus the clip's 5 mm past the rail's edge on the lip side, without a ball
  catching it.
- **The beam's line through the ball:** the LED is 10 mm off the rail's centre line, toward the lip end. If that
  line misses the ball's middle, say by how much: the clip turns the other way round (LED 10 mm the other way), or
  the script's offset changes.
- **A wiffle ball has holes:** a beam that lines up with holes on both sides of a ball reads clear. If Check:
  Hardware flickers with a ball held still, move the beam a few mm, where the ball has more wall.
