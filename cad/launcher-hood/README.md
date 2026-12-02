# Turret hood: a flat deflector for centred POLLEN and NECTAR

**Build hood A** (`hood_A.stl`): a flat face 11.5° off vertical, 107 mm long and 100 mm wide.
- Both pieces leave it at about **73°** (70–75° over the bounce's unknowns).
- Both score from **30 to 80 in** in the model, and the shot is falling at the CELL across that range.
- It mounts on the turret, on the channel Hood V59 used: V59's two bottom screws, and a cap hooking over the channel's top.
- Its top is 450 mm (17.7 in) above the floor.

![Hood A, the shot to the CELL, the three candidates](hood_design.png)

## Where we launch from, and how hood A does there

Ranges are from the turret axis to the CELL's aim point, as the speed table measures them.

| Spot | Range | POLLEN speed window | NECTAR speed window | Falling at the CELL |
|---|---|---|---|---|
| `RIGHT_AUTO_FIX_TIP`, the CLOSE Square spots | 34–35 in | 10.7 % | 9.9 % | 31–35° |
| `…_AUTO_HIVE` (every Auto's first volley) | 39 in | ≈10 % | ≈9 % | ≈45° |
| `LEFT_AUTO_OFFSET`, `NECTAR_LEFT_CATCH` | 43.5 in | ≈9 % | ≈8.5 % | ≈51° |
| `NECTAR_RIGHT_CATCH`, `RIGHT_AUTO_OFFSET` | 48–51 in | 8.3 % | 7.6 % | 56° |
| `…_START`, the WALL Square spots | 52–54 in | ≈8 % | ≈7.3 % | ≈58° |
| The far end of the table | 74 in | 5.9 % | 5.5 % | 66° |

- The speed window is the spread of exit speeds that go in, as a share of the middle one. The shot-to-shot spread the
  simulator assumes is ±1.5 %.
- **Why not the first hood A (15°, 67°):** from 34–39 in it reached the CELL at or before the top of its arc, still
  rising at 34.5 in, so it went in flat at the back wall. The steeper face fixes the close spots. The price is a
  narrower speed window past 60 in, where no team spot is.
- **The speed table needs retuning:** a steeper shot needs more speed as range grows. Expect the long rows to rise
  about 8 % relative to the short ones.

## Why the old hood stopped working

![Why centred POLLEN leaves the hood](hood_why_pollen_misses.png)

- At turret home, "across the lane" (along the wheel axles) **is** the shot direction. The new transfer centres the
  pieces along that line, which moves a POLLEN up to 20 mm away from the hood face.
- A ball touches the hood only where the face comes within its radius of the column axis: POLLEN 35.6 mm,
  NECTAR 45.7 mm. A face set back into that 10 mm band catches NECTAR and lets POLLEN go straight up.
- Hood A's flat face reaches 29 mm from the axis at its lip. Every centred piece meets the **same flat face**, so they
  all leave at one angle, wherever they touch it.

## The limit: steep, tolerant, or short — pick two

A steep shot needs a face close to vertical. A face close to vertical needs to be long before a centred POLLEN, 10 mm
smaller in radius than NECTAR, reaches it. The 18 in start size caps the length. The turret's bore (about 46–49 mm in
radius at the bearing) leaves no room to start the face lower.

| | Face (off vertical) | Top | Exit: nominal (band) | Speed kept by the bounce | POLLEN may be off centre, away from the hood | NECTAR still scores at POLLEN's wheel speed if |
|---|---|---|---|---|---|---|
| **A (build)** | **11.5°** | **450 mm (17.7 in)** | **73° (70–75)** | **83–93 %** | **4.5 mm** | e 0.38–0.62, μ 0.25–0.42 |
| B | 15° | 444 mm (17.5 in) | 67° (63–70) | 77–90 % | 8 mm | e 0.30–0.55, μ 0.28–0.40 |
| C | 10.5° | 448 mm (17.6 in) | 74° (72–76) | 84–94 % | 2.5 mm | e 0.38–0.60, μ 0.23–0.42 |

- **A** is steep enough that the ball is falling at 34.5 in even at the flattest end of the bounce band.
- **B** tolerates a POLLEN off centre, but its shots from 34–39 in reach the CELL rising: don't use it.
- **C** needs POLLEN within 2.5 mm of centre, which is too tight to promise.
- **POLLEN must reach the hood within 4.5 mm of centre** for A, measured along the shot. A POLLEN off centre *toward*
  the hood is fine: it touches lower on the same face. That is the one number to check on video before trusting A.
- Keep the face **bare, smooth PETG**: no foam, tape or grip. Friction (μ) decides how much speed the bounce keeps,
  and a grippy face would grip one piece more than the other.

## Numbers to build (hood frame: mm, origin on the turret axis at floor level, +X along the shot, +Z up)

| | Hood A |
|---|---|
| Face | Flat, 11.5° from vertical, leaning over the column toward the shot |
| Face bottom edge | X −50.0 (50 mm behind the axis), Z 345.0, with a 2 mm chamfer below it to Z 342.8 |
| Face top (lip) | X −28.7, Z 449.9, which is also the hood's flat top (17.7 in) |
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
| `hood_B.*`, `hood_C.*` | The other two candidates, same mount |
| `parts.py` | Makes them (`pip install cadquery`). `CANDIDATES` in `shot_model.py` sets each face's angle and POLLEN tolerance |
| `shot_model.py` | The bounce and the flight to the CELL. `python3 shot_model.py` prints the bounce table |
| `range_check.py` | Hood A range by range, both pieces: the speed window, how the ball arrives, the angle tolerance |
| `figure.py`, `why_pollen_misses.py`, `cad_model.py` | The figures. They read Hood V59 and the flywheels from `cad/advantagescope` |

**Print:** PETG, 0.2 mm layers, 4 walls, 25 % gyroid, **on its side** (the STL's orientation), no supports. The face
is then made of perimeters, smooth along the ball's travel. About 180 cm³ solid, roughly 80 g as printed.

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
  radius inside both lips, moving in, and reaches the floor or the back before the roof. A ball that bounces out of
  the back is not modelled; arriving well down (as A does) is what keeps that rare.
- **Range:** horizontal, from the turret axis to the CELL's aim point, as the speed table uses it. The spots'
  ranges above are from `TeamCode/autos/spots.json` and `LaunchSpots`, with the turret 3.33 in behind and 2.68 in
  right of the robot's centre.
- **Wheel speed:** NECTAR is taken to leave the wheels as fast as POLLEN at the same setpoint. It is squeezed 24 mm
  to POLLEN's 4, so this is the first thing the bench will show.
- **Geometry** is the 31 Oct CAD (the AdvantageScope model). Onshape's API was out of calls on 2 Dec, so nothing
  newer was read. Confirm the fit before the first print is trusted.

## Confirm on the robot

These checks are listed in `doc/robot-todo.md` ("Turret hood A").
