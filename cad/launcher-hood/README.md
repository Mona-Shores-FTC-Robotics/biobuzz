# Launcher hood: the Fruitport hood with a flat face carried up to 450 mm, in three leans

The competition hood for the launcher as it is since the NECTAR launch guide v3 (`cad/feed-centering/`). It is the
hood both robots ran at Fruitport (`Hood 13 deg`) with two changes: the face is one flat plane (it was flat only in
the middle, with curved flanks), and it reaches **449.9 mm** above the floor (it was 432.5). Everything that touches
the robot is the Fruitport hood's own, so it goes on where that one comes off. Designed 2 Dec 2026 from the CAD and
the bounce arithmetic below, with no robot time; nothing here has been on a robot yet.

**Three leans, because the one number nobody has measured is how the pieces bounce off printed PETG.** They are the
same part with one constant changed (`LEANS_DEG` in `parts.py`). **Fit the 14° first.**

| Hood | Lip (behind the axis, at 449.9 mm) | A POLLEN stays on the face up to | Exit angle the model gives (restitution 0.30 / 0.45 / 0.60) | It is the one to fit if |
|---|---|---|---|---|
| `launcher_hood_12p5deg` | 25.7 mm | 9.0 mm forward of the axis | 73° / 71° / 69° | shots from the close spots (34 in) arrive too flat on the 14°, or the pieces bounce livelier than assumed |
| **`launcher_hood_14deg`** | **22.9 mm** | **11.6 mm forward** | **71° / 69° / 66°** | the first one on the robot |
| `launcher_hood_15p5deg` | 20.9 mm | 13.3 mm forward (the whole ±11 mm a POLLEN can float) | 69° / 66° / 63° | a POLLEN still clears or clips the 14°'s lip, or the pieces bounce deader than assumed |

The Fruitport hood on the same scale: 13.06°, lip 30.3 mm behind the axis at 432.5 mm, a POLLEN on the face up to
4.3 mm forward, exit 72° / 70° / 68°.

**The face's surface is the other thing worth varying, and it needs no fourth print:** UHMW tape on the face of any of
them cuts the friction, which is what takes speed off in the bounce (the model keeps 85% of the speed at friction
0.35 and 91% at 0.20) and is what changes as a bare printed face wears.

![Section on the centre line, and the part](section.png)

![The 14° hood from the front and the back, and as it prints](views.png)

## Files

| File | What it is | Print |
|---|---|---|
| `launcher_hood_14deg.stl`, `launcher_hood_12p5deg.stl`, `launcher_hood_15p5deg.stl` | The hoods, lying on their side as they print | 1 per robot of the one fitted |
| `launcher_hood_*.step` | Each hood in the Robot assembly's coordinates: insert at the origin and it lands on `Hood 13 deg` | |
| `fruitport_hood_source.step` | `Hood 13 deg` and its two side plates, the mentor's export of 2 Dec 2026, that the hoods are built from | |
| `parts.py` | Makes them. Every size is a constant at the top | `pip install cadquery-ocp numpy` |
| `side_plate_spare_a.stl`, `side_plate_spare_b.stl` | The Fruitport hood's two side plates, unchanged, each lying on its inner face | only if a plate on the robot is damaged |
| `section.png`, `views.png`, `mounting.png` | The drawings on this page | |

**Print:** PETG, on its side as the STL lies (107 × 38 to 44 mm on the bed, 108 mm tall), 0.2 mm layers, 5 walls,
35% gyroid. On its side the layers run along the ball's path and the face is a wall, not a staircase; leave the face
bare. The rounded back corner starts at about 50° from vertical for its first 9 mm: support that corner only if the
printer needs it. 238, 247 and 249 cm³ solid.

## How it goes on the turret

Read from `fruitport_hood_source.step`, which holds the Fruitport hood and its two side plates as they sit in the
Robot assembly. The new hoods keep every one of these features where it was.

| What | Where (s behind the axis, l across, h above the floor) | Holds |
|---|---|---|
| **Each side plate's foot**: 6 mm thick, h 342.8 to 348.8, three vertical 4.1 mm holes 8 mm apart | l ±64, s −8.4, −0.4 and +7.6 (64 mm either side of the turret axis, on the turret's 8 mm hole grid) | The whole hood to the turret: six M4 down into the turret's top |
| **Each side plate to the hood**: two 4.2 mm holes across, counterbored 6 mm, into 3.8 mm holes 14 mm deep in the hood | s −39.9, h 393.8 and 423.8 | The hood between the plates: four M4 |
| **The hood's back**: flat, four 3.8 mm holes | s −64.4; l ±16, h 358.8 (through) and 406.8 (9 mm deep) | Screws from behind, through whatever stands behind the hood |
| **Two 8 mm bores through the hood** | l ±16, h 350.8 | Room for two M4 screw heads |

![The back of the hood and the turret from above, with every mounting hole](mounting.png)

1. Take the Fruitport hood off with its side plates; keep the plates and every screw.
2. Bolt the plates to the new hood (two M4 each side), then the plates' feet to the turret (three M4 each), as before.
3. Whatever was screwed into the old hood's back goes into the same holes.
4. If the homing magnet is stuck to the old hood, move it to the same spot: the back, the bottom and the sides below
   428 mm are unchanged. The CAD shows no magnet pocket in the hood, so it is probably on the turret itself.
5. The lip is 17.4 mm higher than the Fruitport hood's top, 7.3 mm under the 18 in limit.

**Checked against the 30 Nov launcher assembly and goBILDA's own turret.** The turret is goBILDA's Gear-Driven Turret
(3208-0004-0001: 105 mm bore, and "the top follows the goBILDA 8mm grid"). In the mentor's 30 Nov export
(`new fixed wheel launcher Copy 1 Copy 1.step`) the turning gear (2325-0105-0176) has its top at 342.8 mm and a
52.5 mm bore, with 4 mm holes in four clusters on that grid: rows 64 and 56 mm either side of the axis. **The side
plates' six holes sit on the gear's own holes** in the 64 mm rows, at −8, 0 and +8 mm along the shot, within 0.4 mm.
Above the gear, within 110 mm of the axis, that assembly holds the hood and its two side plates and nothing else:
no channel and no Dual Block behind the hood. So the plates' feet are the whole mount, and the holes and bores in
the hood's back are unused there. They are kept anyway.

**The 56 mm and the 64 mm.** The back holes and bores match a 3-hole lowside channel's own hole grid and the heads of
its two M4 × 10 screws (h 350.8, l ±16), with the channel's web against the hood's back, 64.4 mm behind the axis.
The repo's older CAD export (`cad/advantagescope/`, 31 Oct, with `Hood V59`, a hood that was never built) has that
channel with its web 56.4 mm behind the axis, on a Dual Block on the gear's rear holes: one 8 mm hole pitch further
forward. They are two states of the CAD, not two measurements of one thing. A hood drawn for a web at 56 mm does
not fit where the Fruitport hood sits, and these hoods do not fit a channel at 56 mm.

## The 14° hood's shape, in the hood's own frame

Turret at home; **s** along the shot from the turret axis (negative is behind the column), **h** above the floor.

| | Fruitport hood | The 14° hood |
|---|---|---|
| Face | Flat for 17 mm either side of centre, then curved flanks up to side lands 3.2 mm proud | Flat for 38 mm either side of centre below 432.6 mm (the same side lands beyond that, 1.0 to 2.7 mm proud), the full 108 mm width above |
| Lean from vertical | 13.06° | 14.0° |
| Face passes through | s −50.6 at h 345 | s −49.0 at h 345 (the 15.5° hood: s −50.0) |
| Lip | s −30.3 at h 432.5 | **s −22.85 at h 449.9**, its front edge rounded 0.6 mm |
| Under the face | A square bottom edge, 1.4 mm inside the turret's 52.5 mm bore | A 6 mm lead-in ramp that starts flush with the bore, so nothing overhangs the column and a NECTAR still ringing from the wheels meets a slope |
| Top | Nearly level | A 1.5 mm flat at the lip, then 20° down to the back: a ball that lands on it rolls off behind the turret |
| A POLLEN on the axis first touches | 18.6 mm below the lip | **46.7 mm below the lip** |
| A POLLEN stays on the face up to | 4.3 mm forward of the axis | **11.6 mm forward** |
| A NECTAR on the axis first touches | h 371 | h 364, 15 mm above the lead-in |

## Why this shape

- **Flat, and one plane for both pieces.** A POLLEN floats ±11 mm across the lane, which at turret home is toward or
  away from the hood (`cad/feed-centering/README.md`). On a flat face every ball leaves at the same angle wherever it
  touches; on a curve or a two-angle face the angle would change with where the POLLEN happened to be.
- **Taller, because height buys the most.** The 17.4 mm of extra face is worth 4 mm of forward POLLEN at no cost in
  exit angle. It also gives the bounce room to finish: the ball slides roughly 10 to 20 mm up the face while it is in
  contact (2 to 3 ms at about 6 m/s), and a ball that runs off the lip mid-bounce is turned less and falls short. On
  the Fruitport hood a POLLEN exactly on the axis had 18.6 mm of face above its first touch; here it has 46.7 mm, and
  a POLLEN 7 mm forward of the axis has the 18.6 mm.
- **14°, not more.** Each degree of lean is worth 1.8 mm more forward POLLEN and costs 1.6° of exit angle. The bounce
  model (a sliding impact, restitution 0.45, friction 0.35) puts the exit at **68.7°** for 14°, 66 to 71° across
  restitution 0.3 to 0.6; the same model gives 70.2° for the Fruitport face, and the speed table measured on that
  hood fits 68 to 74°. At 68.7° a shot from 34.5 in reaches the CELL level; at 66° it is still rising 18°.
- **14°, not less.** Hood A of the review (11.5°, lip s −28.7) left an on-axis POLLEN 30 mm of face and kept one on
  the face only to 6.1 mm forward.
- **12.5° and 15.5° either side of it**, because the exit angle moves 1.3° for every 0.1 of restitution, which is
  not measured: whichever way the real bounce differs from the model, one of the three puts the exit near 69 to 71°.
  A two-angle face (one lean for NECTAR's band, another for POLLEN's) was considered and left out: a POLLEN floating
  toward the hood would land on NECTAR's band and leave at NECTAR's angle.
- **The face starts 49 mm behind the axis** (50 mm on the 15.5° hood). A NECTAR (45.7 mm radius, centred within
  1.3 mm) touches the face 15 mm above the lead-in, and would have to be 3.9 mm bigger in radius to touch the
  lead-in instead. Each millimetre closer is a millimetre more forward POLLEN and a millimetre less of that margin.

At 68.7° the model's speed window for a POLLEN is 9.1% of the speed at 34.5 in, 10.2% at 39.2 in and 8.5% at
54.5 in, the ball arriving level at 34.5 in and falling 16° and 45° at the other two.

## Checked against the whole swept path (a sphere against the solid model, all three hoods)

Each piece swept up the column as a sphere against the hood and both side plates, for the turret at 0, 45, 90, 135
and 180°, the piece anywhere in its float across the lane, and leaving the wheels tilted 0, 3 or 5° either way.

- **A NECTAR** (within 1.3 mm of centre) touches the flat face first in all 150 cases on each hood, between 348 and
  428 mm up. It never touches a side plate, a side land or the lead-in. On the axis it passes 8.1 mm from each plate
  (a POLLEN 18.2 mm). The 33 mm in `cad/feed-centering/README.md` is the plate's coordinate along one axis of a hood
  drawn turned 39°, not its distance from the column: the plates' inner faces are 53.8 and 54.2 mm from the axis.
- **A POLLEN going straight up** touches the flat face first wherever it is in its ±11.45 mm float, at every turret
  angle, except the last of the float away from the hood: on the 12.5° beyond 9.0 mm, on the 14° beyond 11.6 mm, on
  the 15.5° nowhere.
- **A POLLEN tilted away from the hood** is what no hood here saves. Tilted 3°, a POLLEN on the axis touches the 14°
  12 mm below the lip and one 6 mm forward clears it untouched; tilted 5°, one on the axis clears the 12.5° and the
  14° and clips the 15.5°'s lip. Three degrees of tilt is worth 8 mm of offset by the time the ball is at the lip.
- **Nothing overhangs the column**: the lead-in starts at the bore's radius and the side lands and plates stand
  outside it. The exposed ring of turret gear either side of the face is as it was at Fruitport.
- **Where a missed ball goes** is not something the solid model answers. A ball that clears the hood untouched
  leaves nearly vertically: tilted 3° it lands about 0.4 m forward of the turret; with no tilt it comes back down on
  the turret. Reach is therefore also what keeps a miss out of the launcher, which is the 15.5°'s case.

## What the first prototype shows (`Launcher Test Assembly.step`, the fixed launcher that shot both pieces)

Read from the mentor's export of 2 Dec 2026. It explains why that launcher threw both pieces alike, and why its hood
does not carry over to this one.

| | First prototype | The robot now |
|---|---|---|
| Wheels | 96 mm Gecko 15A, two on each side, axles 160 mm apart (a 64 mm gap) | The same wheels, axles 163 mm apart (a 67 mm gap) |
| Across the lane | Two flat plates 92.9 mm apart: a NECTAR within 0.75 mm, a POLLEN within 10.9 mm | The 94 mm bore of the launch guide: 1.3 mm and 11 mm |
| Hood | `Hood 1`: a curve of 137.2 mm radius that starts in line with one plate, 48.6 mm from the column's centre, and bends over the column | A flat face |
| Where the hood starts and ends, above the wheel axles | 76 mm to 160 mm | 76 mm to 183 mm |
| Lean where a centred NECTAR first touches | 14° | 14° (the 14° hood) |
| Lean where a centred POLLEN first touches | 29° | 14° |
| Lean at the lip | **43°**, 12 mm from the column's centre | 14°, 24 mm from it |

The prototype's hood turns the ball through 43°. Over that much turn the curve reaches in far enough to catch the
smaller POLLEN part-way up and still has 26 mm of curve above it, so both pieces finish close to the lip's own
direction whatever their first bounce was like: that is how one wheel speed served both. But a ball leaving at the
lip's 43° from vertical goes out at about 47° above the floor, a long flat throw. From the launch spots used now
(34 to 55 in from the CELL, which is about 40 in higher than the hood) the throw has to leave at 65° or steeper, a turn
of 25° or less, and a curve that gentle comes in too slowly: one from the same starting point, over the whole
105 mm of height and ending at 20°, first touches a centred POLLEN 16 mm below its lip, too late to steer it. So
the curve cannot be copied; the flat face, where every ball meets the same lean, is what is left.

## The second review (2 Dec 2026): what was taken from it, and what was not

A second reviewer took this package, kept the mounting and the flat 14° and 15.5° faces, and proposed three hoods
of its own (A: 14° from 49 mm, 454 mm tall; B: 12° below 375 mm blending to 14.5° above 385 mm, from 48.5 mm, 454 mm
tall; C: 15.5°, identical to the one here). Its solids were checked here: all three are valid, watertight, keep every
mounting hole and clear the side plates.

**Taken:** the face 49 mm behind the axis instead of 50 (1 mm more forward POLLEN; a NECTAR still touches the face
first in every swept case, down to the top of the lead-in at 5° of tilt); the 0.6 mm round on the lip; 5 walls and
35% infill; spare side-plate files.

**Not taken: 454 mm.** It buys 1.0 mm of forward POLLEN and leaves 3.2 mm under the 18 in limit, on a floor height
that is the CAD's (the wheels are not in the CAD; `from_onshape.py` assumes 96 mm). A robot standing 3.3 mm taller
than the CAD fails sizing. At 449.9 mm the margin is 7.3 mm. `TOP_H` in `parts.py` is the one number to change if
the hood top on a robot is measured and shows the room.

**Not taken: the two-angle face (B).** Its case was a wider shared window near 34.5 in. That came from a flight
model with the CELL's opening drawn 2.5 in too deep (the aim point is 2.5 in inside the opening, not in its plane)
and no loss of speed between the wheels and the hood, though a NECTAR meets the face 40 mm lower than a centred
POLLEN and so about 2% faster. With both put right, the widths of the wheel-speed window that scores both pieces
(POLLEN anywhere from 11.45 mm toward the hood to 6 mm away, NECTAR within 1.3 mm; restitution 0.45, friction 0.35)
are:

| Both pieces leave the wheels at one speed | 30 in | 34.5 in | 39.2 in | 47.7 in | 52.5 in | 55 in |
|---|---|---|---|---|---|---|
| Flat 12.5° | 7.0% | 8.5% | 8.3% | 7.3% | 6.6% | 6.5% |
| **Flat 14°** | 2.1% | 6.6% | 8.0% | 7.8% | 7.1% | 6.8% |
| Flat 15.5° | none | 3.4% | 6.4% | 7.8% | 7.6% | 7.4% |
| Two-angle, 12° to 14.5° | 0.1% | 4.7% | 6.3% | 7.2% | 6.5% | 6.2% |

| A NECTAR leaves the wheels 3% slower | 30 in | 34.5 in | 39.2 in | 47.7 in | 52.5 in | 55 in |
|---|---|---|---|---|---|---|
| Flat 12.5° | 4.8% | 6.8% | 6.7% | 5.6% | 5.3% | 5.0% |
| **Flat 14°** | none | 4.5% | 6.2% | 6.0% | 5.5% | 5.2% |
| Flat 15.5° | none | 0.6% | 4.0% | 5.8% | 5.6% | 5.3% |
| Two-angle, 12° to 14.5° | 1.3% | 5.9% | 7.2% | 5.9% | 5.1% | 4.3% |

The two-angle face is narrower than the flat 14° at every range when the pieces leave alike, and is ahead of it only
near 34 to 39 in and only if a NECTAR leaves slower; the flat 12.5° matches or beats it in 20 of these 24 cells and in
every cell where a NECTAR bounces differently from a POLLEN. It also puts its blend where a NECTAR is still sliding
up the face (first touch at 363 mm, blend from 375 mm), and sends a POLLEN that floats toward the hood out 4° steeper
than one that floats away. So the third hood stays the flat 12.5°: it is what the two-angle face was reaching for,
without a blend. What it gives up is reach: 9.0 mm of forward POLLEN against the two-angle face's 12.5 mm.

These widths are from a model whose "in" is generous (see below); they rank the faces, they do not promise a score.

## What is assumed, not known

- The turret axis is the axis of the Fruitport hood's own 68.9 mm curved back (the hood is symmetric about it to
  0.2 mm), and the hood's bottom is at 342.8 mm (`cad/feed-centering/README.md` has it at column z 226).
- Restitution and friction of either piece on printed PETG are not measured. They move the exit angle (1.3° per 0.1
  of restitution) and the speed kept (3% per 0.1 of friction), for both pieces alike only if the pieces are alike.
- A NECTAR is modelled leaving the wheels at a POLLEN's speed. The face cannot correct a difference between them.
- The launch speed table (`LaunchSpeedTable`) was measured on the Fruitport hood with POLLEN arriving at an angle.
  Its rows are re-measured on the hood that is fitted (`doc/robot-todo.md`, "The launcher hood").
