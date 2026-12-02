# Nectar launch guide v3: centring the NECTAR from the feeder to the flywheels

The v2 Nectar launch guide (the light-blue arc under the turret plate), extended down to the feeder wheels: a curved
funnel that reaches a **94 mm bore just below the flywheels' midline**, then a curved flare. A NECTAR (91.4 mm) is held within ±1.3 mm across the
lane; a POLLEN (71.1 mm) passes through without touching it, as it does today. One rigid print, no moving parts.

It is v2 with material added: v2's top 60 mm, its outer face and all of its mounting are unchanged, so it goes on
where v2 went. **Both sides are the same print** (v2's two guides are one part turned half a turn about the column).

Measured from the mentor's export `new fixed wheel launcher Copy 1 Copy 1.step` (30 Nov 2026). **Fitted on the robot
by 2 Dec 2026, and working.** The team's Onshape still shows v2 until someone inserts `nectar_launch_guide_v3.step`
in its place: do that before modelling anything near the column.

![Section through the column](section.png)

## What was wrong (from the CAD)

Column frame: **z** up the column (the turret's axis), **D** across the lane along the wheel axles, **U** from one
flywheel toward the other. Feeder axles at z 6, flywheel axles at z 150.

| Where | What holds a NECTAR across the lane (D) |
|---|---|
| Cradle under the feeders (`feeder guide - foam V2`) | Two foam lips about 20 mm either side of centre: centred only as well as the foam compresses evenly |
| Feeder wheels | Nothing across the lane. The two feeder stacks are also **6.25 mm apart across the lane**: the left stack's centre is 4.6 mm to one side of the flywheels' centre, the right one 1.65 mm to the other. Check that first: it twists the ball as it leaves |
| **z 58 to 144** | **Nothing.** The Simba wheels let go at about z 60; the flywheels first grip a NECTAR at about z 103 |
| v2 guide, z 144 to 204 | A 111 mm bore: ±10 mm. It starts after the flywheels already have the ball |

## What v3 does

- **A curved funnel**, 116 mm at its mouth (z 31.5), reaching **94 mm at z 140**, 10 mm below the midline. It is a
  trumpet, not a cone: it narrows fastest at the mouth (11°), where the ball has room, and eases into the 94 mm
  bore with no corner, so the last of the centring is the gentlest. Around the ball it is round, like the bore.
- Straight at 94 mm through the midline to z 158, then a curved flare back out to v2's own bore by z 172, so a
  NECTAR the wheels are squeezing (it bulges across the lane) isn't dragged once it is gripped.

| Centre of a NECTAR at | z 60 | z 103 (flywheels first grip it) | z 120 | z 140 to 158 | z 172 |
|---|---|---|---|---|---|
| Bore | 105.6 mm | 96.5 mm | 94.7 mm | 94.0 mm | 107 mm |
| Room each side | 6.6 mm | 2.4 mm | 1.6 mm | 1.3 mm | 6 mm |

- `BORE_D_AT_MIDLINE` in `parts.py` is the one number to change to try 93 or 95; `Z_FUNNEL_END` moves where the funnel reaches it.
- **Clearance:** everything new is 33.7 mm or more from the column across the lane, as v2 already is; the wheel
  stacks reach 28.6. Checked on both sides against every part in the export: nothing new runs into anything. The
  outer face lies flat on the 3-hole channels that v2 already sits against, and the guide's bottom is 1.5 mm above
  the two channels below it.

## For the hood: what reaches it now

Measured in the same export and frame (column axis at D 0, U 0). Anyone modelling the hood, or anything else above
the flywheels, should start from these.

| | |
|---|---|
| Across the lane (D), at the flywheels' nip | **A NECTAR is centred within ±1.3 mm** (it was ±10). A POLLEN is unchanged: anywhere within about ±11 mm, as before |
| Along U | Unchanged: the two flywheels set it, as before |
| Top of the guide | z 204.4; its bore there is v2's, about 105 mm |
| Turret bearing, inner race | z 207 to 220, 104.6 mm across, centred on the column: a NECTAR clears it by 6.6 mm a side |
| Hood side plates (`Hood side right v2`, `Part 19`) | Their nearest points are about 54 mm from the column axis, so a NECTAR on the centre line clears them by about 8 mm. In this export the hood is turned about 39° from the column's U and D, so read hood positions as distances from the axis, not as U or D (the hood review session's measurement, 2 Dec 2026) |
| POLLEN, for the hood | At turret home the shot runs along D, so POLLEN's ±11 mm across the lane is toward or away from the hood. Off toward the hood is harmless for a flat face; off away from it, past a few millimetres, misses the face. How far it really floats is not measured yet |

So: model the NECTAR as arriving on the column's centre line, and POLLEN as anywhere within ±11 mm along the shot
at turret home until a slow-motion film measures it. A guide that also centres POLLEN, sprung leaves inside this
funnel, was designed and set aside while only feeding mattered: it is in git history (commit `aacaee4`), if the hood
needs POLLEN held closer.

## Files

| File | What it is | Print |
|---|---|---|
| `nectar_launch_guide_v3.stl` / `.3mf` | The guide, outer flat face down on the bed | 2 per robot (one each side) |
| `nectar_launch_guide_v3.step` | The guide in the launcher assembly's coordinates: insert at the origin and it lands on v2 | |
| `nectar_launch_guide_v2_source.step` | v2, cut out of the export, that v3 is built on | |
| `parts.py` | Makes them. Every size is a constant at the top | `pip install cadquery` |

**Print:** PETG, 0.2 mm layers, 4 walls, 40% gyroid, outer face on the bed, no supports. 26 mm tall as it prints.

## Fitting

1. Fit the guide where v2 was, the same way.
2. In the export, the 3-hole lowside channel under the turret plate lies flat on the guide's new lower outer face
   (z 30 to 78). Its two **M4 × 10** screws would reach 7.5 mm in, through the funnel's wall: **swap them for M4 × 6**
   and run them into the two 3.3 mm pilot holes there (they self-tap into the PETG; the holes stop 1.2 mm short of
   the funnel). They only steady the bottom end; v2's own mounting holds the guide.

## Checks still on the robot

In `doc/robot-todo.md` ("The NECTAR launch guide v3"): the feeder stacks' offset across the lane, and a slow-motion
film of NECTAR and POLLEN through the column. If a NECTAR rubs or slows at the midline (it bulges when the wheels
squeeze it 24 mm), open the bore to 95 mm; if one still wanders, 93 mm.
