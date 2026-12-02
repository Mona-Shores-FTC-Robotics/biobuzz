# Turret hood: a flat deflector for centred POLLEN and NECTAR

**Build hood A** (`hood_A.stl`): a flat face 15° off vertical, 100 mm long and 100 mm wide. It goes on the turret where Hood V59 was, on the same channel:
two screws at the bottom (V59's) and a cap that hooks over the channel's top, so no new holes are needed. Both pieces leave it at about **67°** (63–70° over the bounce's unknowns), close to the ~70° the
current speed table implies. So the table should need only a small retune, not a new one.

![Hood A, the shot to the CELL, the three candidates](hood_design.png)

## Why the old hood stopped working

![Why centred POLLEN leaves the hood](hood_why_pollen_misses.png)

- At turret home, "across the lane" (along the wheel axles) **is** the shot direction. The new transfer centres the
  pieces along that line, which moves a POLLEN up to 20 mm away from the hood face.
- A ball touches the hood only where the face comes within its radius of the column axis: POLLEN 35.6 mm,
  NECTAR 45.7 mm. A face set back into that 10 mm band catches NECTAR and lets POLLEN go straight up.
- Hood A's flat face reaches 24 mm from the axis at its lip. Every piece meets the **same flat face**, so they all
  leave at one angle, wherever they touch it.

## Candidates

| | Face (off vertical) | Top above the floor | Exit angle: nominal (band) | Speed kept by the bounce | POLLEN may be off centre (away from the hood) | NECTAR still scores at POLLEN's wheel speed if |
|---|---|---|---|---|---|---|
| **A (build)** | **15°** | **442 mm (17.4 in)** | **67° (63–70)** | **77–90 %** | **8 mm** | e 0.30–0.55, μ 0.28–0.40 |
| B | 17.5° | 445 mm (17.5 in) | 63° (58–67) | 74–88 % | 12 mm | e 0.35–0.50, μ 0.28–0.40 |
| C | 12.5° | 444 mm (17.5 in) | 71° (68–73) | 81–92 % | 3 mm | e 0.35–0.68, μ 0.25–0.42 |

- **A** is the balance. It's the steepest shot that still catches a POLLEN 8 mm off centre and fits the 18 in start size.
- **B** catches a less well centred POLLEN (12 mm), but at a flatter angle that depends more on the bounce.
- **C** depends least on the bounce, but only catches a POLLEN within 3 mm of centre. Longer than 95 mm, it would pass 18 in.
- **The flatter the deflection, the less the bounce matters.** Friction (μ) matters most: it decides how much speed
  the bounce keeps. So keep the face **bare, smooth PETG**: no foam, tape or grip, which would grip one piece more
  than the other.

## Numbers to build (hood frame: mm, origin on the turret axis at floor level, +X along the shot, +Z up)

| | Hood A |
|---|---|
| Face | Flat, 15.0° from vertical, leaning over the column toward the shot |
| Face bottom edge | X −50.0 (50 mm behind the axis), Z 345.0, with a 2 mm chamfer below it to Z 342.8 |
| Face top (lip) | X −24.1, Z 441.6; the hood's flat top is Z 444.0 (17.5 in) |
| Back face | X −56.0, flat on the 3-hole lowside channel's web (where V59's back was) |
| Width | 100 mm, Y −49.5 to 50.5 (as V59) |
| Bottom | Z 342.8, on the turret (as V59) |
| Bottom screws | 2 × M4 × 10 at Y 16.5 and −15.5, Z 350.8, through the back into the Dual Block behind the web (V59's). Heads sit in Ø7.6 counterbores from the face side, with 3.4 mm of wall under them, below where any ball touches |
| Top | A cap over the channel's top end (Z 438.8, 0.5 mm clear) with a 2.5 mm lip 10 mm down behind its flanges' open ends (X −67.8). It holds the top with no screws. **Take off the Mini Quad Block** that sat on V59's top: the new hood fills that space |
| Why this mount | The channel and its Dual Block are already on the turret's gear. The gear's own holes sit over the fixed bearing race, with 2.6 mm below them: no room for a nut, so nothing new can bolt to the gear. Ball hits push the face back and up, into the channel, which the cap and the two screws hold |
| Sweep | Nothing fixed stands within 90 mm of the turret axis above the gear (31 Oct CAD). The hood's farthest point is 76 mm out, so it turns through its whole arc |

## Files

| File | What |
|---|---|
| `hood_A.stl` / `.step` | The hood to build. STL on its side, ready to slice; STEP in the hood frame |
| `hood_B.*`, `hood_C.*` | The other two candidates, same mounting |
| `parts.py` | Makes them (`pip install cadquery`). Change `CANDIDATES` in `shot_model.py` to try another angle |
| `shot_model.py` | The bounce and the flight to the CELL. `python3 shot_model.py` prints the bounce table |
| `figure.py`, `why_pollen_misses.py`, `cad_model.py` | The figures. They read Hood V59 and the flywheels from `cad/advantagescope` |

**Print:** PETG, 0.2 mm layers, 4 walls, 25 % gyroid, **on its side** (the STL's orientation), no supports. The face
is then made of perimeters, smooth along the ball's travel. About 190 cm³ solid, roughly 85 g as printed.

## The model, and what it assumes

- **Launch:** the piece leaves the pinch straight up the column, centred (the transfer's job). Its exit point is the
  wheels' axle line (Z 267, 31 Oct CAD).
- **Bounce:** one rigid impact of a ball on a flat face (the Brach/Cross model). The normal speed comes back at e. The
  tangential speed loses μ(1+e) of the normal, capped where the ball stops slipping. Both pieces are treated as thin
  shells (holed balls, I = 2/3 m r²).
  - **e and μ are not measured** for either piece on PETG. The bands use e 0.3–0.6 and μ 0.2–0.5.
  - POLLEN is taken as e 0.45, μ 0.35.
- **Flight:** gravity plus drag, C_D 0.45 (the simulator's pickleball value), AndyMark masses: POLLEN 24.9 g, NECTAR 41.3 g.
  Diameters: POLLEN 71.1 mm, NECTAR 91.4 mm (the team's).
- **"In":** the piece's centre crosses the raised CELL's opening (HiveGeometry: lip 53.5 in up, 30° tilt), at least a
  radius inside both lips, moving in. A ball that bounces out of the back is not modelled.
- **Range:** horizontal, from the turret axis to the CELL's aim point, which is what the speed table uses.
  Distances 35–74 in: the table's rows, which cover the Auto launch spots (about 42–54 in) and TeleOp.
- **Wheel speed:** NECTAR is taken to leave the wheels as fast as POLLEN at the same setpoint. It is squeezed 24 mm
  to POLLEN's 4, so this is the first thing the bench will show.
- **Old hood angle:** the table's shape implies about 70°, assuming exit speed is proportional to wheel ticks.
  Its 45 → 74 in rows rise 20 %; a 70° shot needs 20 %, 65° needs 12 %, 75° needs 29 %.
- **Geometry** is the 31 Oct CAD (the AdvantageScope model). Onshape's API was out of calls on 2 Dec, so nothing
  newer was read. Confirm the fit before the first print is trusted.

## Confirm on the robot

These checks are listed in `doc/robot-todo.md` ("Turret hood A").
