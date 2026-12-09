# The gate beam: receiver drop-in on the top plate, emitter sled in the floor channel

The mentor spent two hours on 1 Dec 2026 trying to fit the screwed `cad/beam-mount/beam_mount` (an M4 nut under the
plate, the plate's holes not quite over the floor channel's). The **receiver drop-in** replaces it for the top half: no screws,
no tape. The **emitter sled** is PR #768's floor sled with the crush ribs at 0.35 and a boss that locates it on the
floor's 14 mm hole. In Onshape the plate's hole and the channel's hole are on one axis (parallel axes 0.000 mm, 94.5 mm
apart, 1 Dec 2026): each part centres its LED on its own hole, so the two face each other.

**Receiver (3 wires) on top, emitter (2 wires) in the floor**: looking down, the receiver sees the dark channel, not
the venue lights through the plate's and the ball's holes.

![The part](receiver_drop_in.png)

| File | What it is | Print |
|---|---|---|
| `receiver_drop_in.stl` / `.3mf` | 19.5 x 27.9 x 15.7 mm, as exported (fingers down) | 1 per robot |
| `receiver_drop_in.step` | The solid, for Onshape | |
| `receiver_drop_in.py` | Makes it; every size is a constant at the top | `pip install cadquery` |
| `emitter_sled.stl` / `.3mf` / `.step` | The snap sled: pins click into the channel's side-wall holes | 1 per robot |
| `emitter_sled.py` | Makes it (from #768's `floor_sled.py`; its screwed option is still in the code, not exported) | |
| `render.py` | Draws the receiver's picture | `+ trimesh manifold3d matplotlib` |

PETG, 0.2 mm, 4 walls, 40 % gyroid, no supports. Print two of each: the receiver's fingers and the sled's pin arms
are thin, and one may crack the first time. The receiver prints as exported, fingers down; the sled upside down, its
top face (the one with the boss) on the bed.

## Fully flush, longer, snaps and side screws: `flush_sled_long` (9 Dec 2026)

`flush_sled` (pocket, peg, stronger arms, nothing below the channel, the dome 0.9 mm above the lane floor), made longer
at both ends: **it reaches 20 mm toward the gate and 52 mm away from the beam's hole** (flush_sled: 7 and 36), 72 mm
in all. Check the channel has that room each side of the beam's hole.

- **The snaps** moved out to the side-wall holes 16 mm toward the gate and 48 mm away. Those are the nearest holes
  where each arm still gets its 13 mm to its root without running into a screw.
- **Four screw places** where flush_sled's snaps were, level with the beam's hole and 32 mm along, two on each side:
  an **M4 x 8 button head** through the side-wall hole, self-tapping into a 3.5 mm pilot 6 mm deep (a 3.4 mm drill
  opens one that prints tight). Not M4 x 10: it would reach the sensor's pocket. The pilot stops 2 mm short of the sensor's pocket. Use the ones a screwdriver
  reaches: the open side's two (facing the purple wheels) plus the snaps should hold it; the far side, with the
  10-hole channel 8 mm away, only if a stubby driver fits.

Fitting: the sensor into the sled first (peg, ribs, hot glue), then push the sled up until the four snaps click, then
the screws. To take it out: the screws, then push the open side's two snaps in through their holes and pull down.

`flush_sled_long.stl` / `.3mf` / `.step`, made by `flush_sled.py`. Print upside down, top face on the bed.

![flush_sled and flush_sled_long cut at the pins](flush_sled_long.png)

## Fully flush and screwed: `flush_sled_screwed` (9 Dec 2026)

The pin arms proved weak, so this one has **no pins and no arms on its sides**. It is `flush_sled`'s pocket, peg and
height (nothing below the channel, the dome 0.9 mm above the lane floor) in the emitter sled's option B outline:
75 mm long, held by **M3 x 8 button heads down from the lane through the floor's 4 mm holes**, 9.4 mm either side of
the centre line and 33.4 mm each way along the channel from the beam's hole, self-tapping into 2.5 mm pilots (open
one with a 2.4 mm drill if it prints tight). Use any two, one each end, or all four; the two at the gate end on the
wheel side sit under the purple wheels. No ball rolls over the heads. The holes place the LED on the beam hole's centre.

1. Press the sensor up into the pocket from below, its screw hole onto the peg, until its face stops; a bead of hot
   glue along the bottom edges, level with the bottom.
2. Hold the sled up in the channel under the beam's hole, wires away from the gate, and drive the screws down from
   the lane into it. Tightening them pulls it flat against the floor.

`flush_sled_screwed.stl` / `.3mf` / `.step`, made by `flush_sled.py`. Print upside down, top face on the bed, no supports.

![The screwed flush sled, cut through](flush_sled_screwed.png)

## Fully flush: `flush_sled` (9 Dec 2026)

`shaved_sled` with the sensor's body bottom level with the channel's bottom edges, and the sled's too: **nothing
below the channel. The LED's dome then stands 0.9 mm above the lane floor**, up through the 14 mm hole: the ball
waiting at the gate rests on it (about 0.5 mm high), and a ball rolling over the hole's centre rides over a 1.6 mm
bump. The mentor's call (dragging is worse). Fitting as `shaved_sled`; the ledge over the body is 1.4 mm.

**Stronger pin arms** (both this and `shaved_sled`; mentor, 9 Dec 2026: the emitter sled's arms proved weak): the
same pins, on arms 2.0 mm thick instead of 1.4 (about 3 times as stiff, so the pins hold harder) and 13 mm long
instead of 12, and the slot behind each arm ends in a round instead of a square corner, where a printed arm cracks.
The bend into the wall strains the arm's root 1.4 %, well inside PETG's. They take a firmer push to click in.

**How it holds** (both this and `shaved_sled`): nothing stops the sensor from below, and a ball riding over the dome
pushes it down. So the ledge has a ribbed **peg** that goes into the sensor's 3 mm screw hole as it is pushed up
(line the hole up with the peg; it is 10 mm from the LED), and the crush ribs grip its sides: two press fits. **Add a
bead of hot glue along the bottom edges, sensor to sled**, flush, not proud: in a match this is the one thing that
lets go, and hot glue comes off with isopropyl when the sensor has to come out. The sled itself holds in the channel
by its four pins; **put the backup M3 x 10 screw in** (the open side's wall hole, halfway between the pins), since a
ball pushing down on the dome now pushes the whole sled down too.
`flush_sled.stl` / `.3mf` / `.step`, made by `flush_sled.py`.

![The flush sled, cut through](flush_sled.png)

## The shaved emitter sled: `shaved_sled` (8 Dec 2026)

The emitter sled with its bottom cut off flush with the channel, for the same Adafruit emitter. The sled stands 0.2 mm
above the channel's bottom edges; **only the sensor's own body sticks out, 1.6 mm** (was 3.2, sled and body). The
pocket is open at the bottom, and the dome rises to 0.7 mm under the lane floor, as high as it goes without a ball
rolling over the hole's centre touching it. The body goes in **from below**, LED up, until its face stops on the
ledge; crush ribs hold it, a dab of hot glue if it slips. Pins, arms, backup screw and fitting are the emitter
sled's. `shaved_sled.stl` / `.3mf` / `.step`, made by `shaved_sled.py`; printed as the emitter sled.

![The shaved sled, cut through](shaved_sled.png)

## The flush emitter: `led_sled`, a bare IR LED (8 Dec 2026)

The emitter sled below hangs 3.2 mm under the channel's edges, and on 20245 it dragged on the ground. **No sled can
make the Adafruit emitter flush:** from the channel's bottom edges to the lane floor's top face is 9.5 + 2.5 = 12.0 mm,
and the emitter pointing up is an 8.1 mm body plus a 4.8 mm dome, 12.9 mm. So `led_sled` holds a **bare 5 mm 940 nm
IR LED** (Adafruit 387, or any T-1 3/4 IR LED) in the 2168 emitter's place. The emitter half is only an LED and a
resistor; the 2168 receiver on the top plate (`receiver_drop_in`, unchanged) sees any 940 nm LED.

![The flush sled, cut through](led_sled.png)

- **9.3 mm tall: 0.2 mm above the channel's bottom edges, nothing below.** The dome stays 1.3 mm under the lane
  floor's top face, as before (a POLLEN rolling over the hole's centre clears it by 0.6), and the locating ring 0.7
  under (0.3 clear).
- Same outline, pins, arms, backup screw and fitting as the emitter sled (below): it pushes up into the channel the
  same way and comes out the same way.
- The LED goes **up from below** into the bore on the hole's axis until its flange stops on the shoulder: the shoulder
  sets the height, crush ribs hold it. A drop of CA under the flange if it ever slips.

| File | What it is | Print |
|---|---|---|
| `led_sled.stl` / `.3mf` / `.step` | 28.6 x 43.3 x 11.1 mm | 1 per robot (print two) |
| `led_sled.py` | Makes it; imports the pins and channel sizes from `emitter_sled.py` | `pip install cadquery` |

Print as the emitter sled: PETG, upside down, top face (the ring) on the bed, no supports.

**Wiring the LED** (keep the old emitter's lead and plug, cut off the housing):

1. **Resistor in the red wire:** 100 ohm if the port gives 3.3 V (a REV hub's digital port does), 180 ohm on 5 V.
   About 20 mA, the same as the 2168 emitter. Solder it in line, close to the plug end, under heat shrink.
2. **LED:** the long lead (anode) to red through the resistor, the short one (flat side of the flange, cathode) to
   black. Grip each lead with needle-nose pliers right under the flange and bend it 90 degrees over the jaw, both
   toward the wire end; trim to about 6 mm and solder the wires on, each joint under its own heat shrink.
3. Push the LED up into the bore from below until the flange stops, the leads along the slot toward the wire end,
   then press the wires up into the slot along the underside. Nothing should stand below the sled's bottom.
4. Check the LED lights with a phone camera (most see IR as purple), then fit the sled and run **Check: Hardware**:
   clear with the lane empty, broken with a ball on the spot.

## Fitting (no tools, from above only)

1. **Press the receiver straight down into the cradle**, LED face down, its LED end against the end wall: the dome
   goes straight into the window, and crush ribs at 0.35 mm (`beam_fit_test`'s 3-notch pocket) grip its sides. No
   hooks and no lip (mentor, 1 Dec 2026: tilting it in under a lip drags the dome over the base); `HOOKS` and
   `END_LIP` in the script bring them back.
   **Its own M2 screw, optional and not needed** (the ribs hold it): drop an **M2 nut** into the hex pocket in the cradle's floor (under the
   body's screw hole, 10 mm from the LED) before the sensor, then an **M2 x 10** from above through the body into it.
   The hole under the nut is blind: no screw reaches the underside, so the part still sits flat on the plate.
   (M2 x 10 suits the 8.1 mm body; a 9 mm body still takes it, with 0.9 mm less thread in the nut.)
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
- The side walls stand 8.1 mm, the model's body thickness: the crush ribs grip a body of 8.1 or 9 mm alike.
- **The LED's ring** (Tim, 1 Dec 2026: the old mount's 6 mm window held the sensor off flush until he drilled it out):
  8 mm across on Adafruit's drawing, its height on no drawing. The receiver has a recess 9 mm across and 1.8 mm deep
  for it, deeper than any ring in the photos, so the body's flat face rests on the cradle; the emitter sled's boss is
  9.4 mm inside, clear of it.
- It stands 12.1 mm above the plate: anything over that hole (the Control Hub?) needs that much room.

## The emitter sled's boss

![The sleds](emitter_sled.png)

A ring 13.6 mm across stands up into the floor's 14 mm hole, its top 0.3 mm under the lane floor's top face where the
ball rolls: nothing rises above the floor. It is cut away over the sensor's pocket, so the emitter still presses
straight in from the top (LED face up, between crush ribs at 0.35); what stays, two arcs either side and a sliver at
the LED end, centres the sled on the hole, beside the pins. Everything else is #768's sled: its pins, and it hangs below the channel's edges
(3.2 mm here). Its backup screw (an M3 x 10 through the open side's wall hole) now self-taps into a
2.5 mm pilot in the sled's side: no nut slot.

## Fitting the emitter sled (from below)

1. **Press the emitter into the sled's pocket**, LED face up, its LED end at the boss end; the wires run along the
   slot to the far end.
2. **Push the sled straight up into the floor channel** under the beam's 14 mm hole, its wire end away from the gate,
   so the boss's arcs go up into the hole. On each side the sled has two **pins**, round bumps 1 mm proud on springy
   arms, 7 mm and 39 mm from the LED end: the channel's edges bend them in, and at the side-wall holes they click out.
3. **To take it out:** push the two pins on the side facing the purple wheels in through their holes (two small
   screwdrivers) and pull the sled down; the other side's pins are ramped and let go.
4. **Backup, only if it ever works loose:** on the side facing the wheels, halfway between the pins (23 mm from the
   LED end), a 2.5 mm **pilot hole** goes into the sled behind a side-wall hole: an M3 x 10 button head through that
   wall hole self-taps into it.

It hangs 3.2 mm below the channel's bottom edges. Check that room under the channel.

## Checked against the sensor's model

`ref/ir_break_beam_5mm_v3.step` (the mentor's, 1 Dec 2026): body 20 x 10 x 8.1 mm with 1 mm rounded corners, a side
groove 0.5 mm deep at the screw hole, the LED's ring 8 mm across and 0.5 mm tall, its dome 5 mm across standing 4.8 mm
proud of the face, the 3 mm screw hole 10 mm from the LED. Placed in both parts, the model touches nothing but the
crush ribs (0.35 mm, as meant): in the receiver its back is flush with the walls' tops and its ring sits in the
recess clear of the bottom; in the sled its dome is 1.3 mm under the lane floor (a 9 mm body, the datasheet's, would
stand it 0.9 mm higher, still 0.4 under).
