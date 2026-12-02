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
| `launcher_hood_12p5deg` | 26.7 mm | 8.0 mm forward of the axis | 73° / 71° / 69° | shots from the close spots (34 in) arrive too flat on the 14°, or the pieces bounce livelier than assumed |
| **`launcher_hood_14deg`** | **23.9 mm** | **10.6 mm forward** | **71° / 69° / 66°** | the first one on the robot |
| `launcher_hood_15p5deg` | 20.9 mm | 13.3 mm forward (the whole ±11 mm a POLLEN can float) | 69° / 66° / 63° | a POLLEN still clears or clips the 14°'s lip, or the pieces bounce deader than assumed |

The Fruitport hood on the same scale: 13.06°, lip 30.3 mm behind the axis at 432.5 mm, a POLLEN on the face up to
4.3 mm forward, exit 72° / 70° / 68°.

**The face's surface is the other thing worth varying, and it needs no fourth print:** UHMW tape on the face of any of
them cuts the friction, which is what takes speed off in the bounce (the model keeps 85% of the speed at friction
0.35 and 91% at 0.20) and is what changes as a bare printed face wears.

![Section on the centre line, and the part](section.png)

## Files

| File | What it is | Print |
|---|---|---|
| `launcher_hood_14deg.stl`, `launcher_hood_12p5deg.stl`, `launcher_hood_15p5deg.stl` | The hoods, lying on their side as they print | 1 per robot of the one fitted |
| `launcher_hood_*.step` | Each hood in the Robot assembly's coordinates: insert at the origin and it lands on `Hood 13 deg` | |
| `fruitport_hood_source.step` | `Hood 13 deg` and its two side plates, the mentor's export of 2 Dec 2026, that the hoods are built from | |
| `parts.py` | Makes them. Every size is a constant at the top | `pip install cadquery-ocp numpy` |

**Print:** PETG, on its side as the STL lies (107 × 38 to 44 mm on the bed, 108 mm tall), 0.2 mm layers, 4 walls,
25% gyroid. On its side the layers run along the ball's path and the face is a wall, not a staircase; leave the face
bare. The rounded back corner starts at about 50° from vertical for its first 9 mm: support that corner only if the
printer needs it. 251, 264 and 278 cm³ solid.

## Fitting

1. Take the Fruitport hood off; keep its screws and its two side plates.
2. Fit the new one the same way: the flat back, the bottom, the two M4 pilot holes at 358.8 mm and the two at
   406.8 mm (32 mm apart), and the two 8 mm bores at 350.8 mm are where they were.
3. Bolt the side plates back on with their own screws: their eight holes and the lands they sit against are unchanged.
4. The top is 17.4 mm higher than the Fruitport hood's, 7.3 mm under the 18 in limit when the hood sits on the turret
   gear as that one does.

## The 14° hood's shape, in the hood's own frame

Turret at home; **s** along the shot from the turret axis (negative is behind the column), **h** above the floor.

| | Fruitport hood | The 14° hood |
|---|---|---|
| Face | Flat for 17 mm either side of centre, then curved flanks up to side lands 3.2 mm proud | Flat for 38 mm either side of centre below 432.6 mm (the same side lands beyond that, 1.0 to 2.7 mm proud), the full 108 mm width above |
| Lean from vertical | 13.06° | 14.0° |
| Face passes through | s −50.6 at h 345 | s −50.0 at h 345 |
| Lip | s −30.3 at h 432.5 | **s −23.85 at h 449.9** |
| Under the face | A square bottom edge | A 6 mm lead-in ramp, so a NECTAR still ringing from the wheels meets a slope |
| A POLLEN on the axis first touches | 18.6 mm below the lip | **42.7 mm below the lip** |
| A POLLEN stays on the face up to | 4.3 mm forward of the axis | **10.6 mm forward** |
| A NECTAR on the axis first touches | h 371 | h 368, 16 mm from the edge of the nearest screw hole |

## Why this shape

- **Flat, and one plane for both pieces.** A POLLEN floats ±11 mm across the lane, which at turret home is toward or
  away from the hood (`cad/feed-centering/README.md`). On a flat face every ball leaves at the same angle wherever it
  touches; on a curve or a two-angle face the angle would change with where the POLLEN happened to be.
- **Taller, because height buys the most.** The 17.4 mm of extra face is worth 4 mm of forward POLLEN at no cost in
  exit angle. It also gives the bounce room to finish: the ball slides roughly 10 to 20 mm up the face while it is in
  contact (2 to 3 ms at about 6 m/s), and a ball that runs off the lip mid-bounce is turned less and falls short. On
  the Fruitport hood a POLLEN exactly on the axis had 18.6 mm of face above its first touch; here it has 42.7 mm, and
  a POLLEN 6 mm forward of the axis has the 18.6 mm.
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
- **The face starts 50 mm behind the axis** so a NECTAR (45.7 mm radius, centred within 1.3 mm) touches the face
  19 mm above the lead-in, and would have to be 4.9 mm bigger in radius to touch the lead-in instead.

At 68.7° the model's speed window for a POLLEN is 9.1% of the speed at 34.5 in, 10.2% at 39.2 in and 8.5% at
54.5 in, the ball arriving level at 34.5 in and falling 16° and 45° at the other two.

## What is assumed, not known

- The turret axis is the axis of the Fruitport hood's own 68.9 mm curved back (the hood is symmetric about it to
  0.2 mm), and the hood's bottom is at 342.8 mm (`cad/feed-centering/README.md` has it at column z 226).
- Restitution and friction of either piece on printed PETG are not measured. They move the exit angle (1.3° per 0.1
  of restitution) and the speed kept (3% per 0.1 of friction), for both pieces alike only if the pieces are alike.
- A NECTAR is modelled leaving the wheels at a POLLEN's speed. The face cannot correct a difference between them.
- The launch speed table (`LaunchSpeedTable`) was measured on the Fruitport hood with POLLEN arriving at an angle.
  Its rows are re-measured on the hood that is fitted (`doc/robot-todo.md`, "The launcher hood").
