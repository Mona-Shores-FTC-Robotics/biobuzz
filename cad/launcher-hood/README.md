# Launcher hoods A, B and C, and the two-zone hoods D, E and F (and H and J)

The competition hoods for the launcher as it is since the NECTAR launch guide v3 (`cad/feed-centering/`). Each is the
hood both robots ran at Fruitport (`Hood 13 deg`) with a **flat face carried up to 445.9 mm**, in one of three
leans. Everything that touches the robot is the Fruitport hood's own, so each goes on where that one comes off,
between the same two side plates. Designed from the CAD and the arithmetic below, and agreed by two independent
engineering reviews, with no robot time. Since then C has run on 20245 (3 Dec 2026) and is the one fitted there;
D, E and F below came out of that, and so did two changes to every hood on 4 Dec 2026: the lip is 4 mm lower
(the robot measured 18.0 to 18.1 in with C fitted), the back has two holes for the turret's home switch, and
each hood is lettered: MONA SHORES FTC on the top as the Fruitport hood has it, and small on the back which hood
it is, its lean and its revision.

**Print one of each. Fit A first.**

| Hood | Face | Lip, behind the turret axis at 445.9 mm | A POLLEN stays on the face up to | Exit angle the model gives (restitution 0.30 / 0.45 / 0.60) | Fit it |
|---|---|---|---|---|---|
| **A Balanced** | **14°** | **23.8 mm** | **10.7 mm forward of the axis** | **71° / 69° / 66°** | **first** |
| B Close Range | 12.5° | 26.6 mm | 8.1 mm forward | 73° / 71° / 69° | if shots from the close spots (about 34 in) arrive too flat on A |
| C Capture | 15.5° | 22.0 mm | 12.2 mm forward (more than the 11.45 mm a POLLEN can float) | 69° / 66° / 63° | if a POLLEN still clears or clips A's lip |

The Fruitport hood on the same scale: 13°, lip 30.3 mm behind the axis at 432.5 mm, a POLLEN on the face up to
4.3 mm forward, exit 72° / 70° / 68°.

![Hood A on its centre line with both pieces, and between the side plates](section.png)

![The three hoods, and how each lies on the printer](views.png)

## Hoods D, E and F: one lean under NECTAR, another under POLLEN (4 Dec 2026)

**Print E and F. Fit F first.** None has been on a robot, and all three are placed from a description of wear marks,
not a measurement.

On hood C, 20245 could not find one wheel speed that scores both pieces: its logs show a NECTAR pulls the wheels
down 215 ticks/s and a POLLEN 89, so at one setting the NECTAR leaves slower and flies a lower arc. The team also
found two separate wear marks on C's face, one at its centre and one near the lip. The larger piece meets a leaning
face lower down, so the centre mark is NECTAR's and the upper one POLLEN's. D, E and F give each mark its own lean,
with a crease between them 30 mm below the lip (h 416):

| Hood | Under NECTAR (below the crease) | Under POLLEN (above it) | What it is for |
|---|---|---|---|
| D Two-zone | 13.5° | 15.5°, hood C's face exactly | POLLEN flies as it does on C; NECTAR leaves about 3.5° steeper |
| **E Two-zone** | 13.5° | 17°, placed to touch a POLLEN at the height C does | The same for NECTAR, and POLLEN leaves about 2.5° flatter: the two meet in the middle |
| **F Two-zone** | 15.5°, hood C's face exactly | 18.5°, from the point of C's face at the crease | NECTAR flies as it does on C; POLLEN leaves about 5° flatter, so it needs more wheel speed and comes up to NECTAR's |

![Hoods C, D, E and F in section, with both pieces where the wear marks put them](section_D_E.png)

- **Where the crease is.** The hood is fitted where the drawing puts it (mentor, 4 Dec 2026), and the turret was
  within 8° of straight ahead for all 701 shots in 20245's 3 Dec logs. Both marks sit about 30 mm higher on C than a
  piece rising up the column's centre line would leave them, so both pieces reach the face about 8 mm forward of
  that line (`WEAR_OFFSET` in `parts.py`: the piece's offset along the shot, never a move of the hood). There a
  NECTAR first touches 50 to 55 mm below the lip and a POLLEN about 15 mm below it, and the crease is between them.
  `verify.py` sweeps both pieces at that offset and 3 mm either side: each stays in its own zone, and a NECTAR
  leaving the lower zone clears the upper one.
- **Why F, and why not D.** A POLLEN has 11.45 mm of float, so it can simply be riding forward. A NECTAR is held
  within 1.3 mm, so it is 8 mm forward at the hood only if it rises at a lean (about 4° to 7° from the wheels) or
  the lane sits forward of where the CAD has it: not known which. A lean changes the angle a piece meets the face at
  and makes every exit steeper than `flight.py` has it. D and E make NECTAR's zone more upright so that it needs
  less speed, which holds only while a piece leaves below the angle that needs the least speed to reach the CELL
  (about 70°); with a lean hood C is there already, and a more upright zone then costs speed. F does not touch
  NECTAR's face, so its case does not rest on that.
- **What the model expects**: the band of wheel settings that scores both pieces at once, in ticks/s, at
  40 / 45 / 51 / 55 in, both pieces 8 mm forward, the ticks-to-speed fit redone for each lean. About 95 covers both
  pieces' shot-to-shot spread.

  | Hood | Rising straight | Leaning 3° | Leaning 6° |
  |---|---|---|---|
  | C | 30 / 45 / 45 / 40 | 50 / 55 / 40 / 35 | 55 / 55 / 40 / 35 |
  | D | 80 / 75 / 65 / 50 | 75 / 65 / 40 / 25 | 65 / 45 / 20 / 5 |
  | E | 95 / 95 / 80 / 65 | 90 / 80 / 55 / 35 | 80 / 55 / 25 / 10 |
  | F | 65 / 100 / 105 / 100 | 95 / 105 / 90 / 80 | 95 / 95 / 70 / 60 |

  F is ahead of C from 40 in out in all three cases; E is the best of the four if the pieces rise straight and
  falls behind C beyond 45 in at 6°. The speed table's slope and the 3 Dec results at 51 in fit 0° to 3° better
  than 6°. The model's ranking between leans has been wrong before, so read these as a direction, not a promise.
- **The lower lip costs POLLEN its margin at the top.** A POLLEN 8 mm forward now touches about 15 mm below the lip
  and needs about 15 mm of face to finish its bounce (an estimate, 10 to 20). One 9 mm or more forward runs off the
  lip mid-bounce and leaves steeper. If the top of POLLEN's mark on the old hood C reaches within 4 mm of its lip,
  the lower lip is taking face that POLLEN uses; that is why the lip came down 4 mm and no further, and why a lip
  still too tall after printing is sanded, not redrawn.
- **If a POLLEN meets the hood less than about 4 mm forward** it lands below the crease: on F that is hood C's own
  face, so it flies as it does on C today; on D and E it is a flat 13.5° face, between A and B.
- **On the robot.** With any of them, fire NECTAR **without** the Cross boost first: it should now score at or near
  POLLEN's setting, and the boost (`LauncherSubsystem.nectarBoostTicksPerSecond`, 55) may overshoot. On F, NECTAR's
  speeds stay as they are on C and POLLEN needs more: the model puts the setting that scores both at 45 in about
  20 to 45 ticks/s above where 20245 runs now (the table plus 35), so raise
  `LaunchSpeedTable.robotOffsetTicksPerSecond` on Panels until POLLEN stops falling short. On E, the shared setting
  is expected near where 20245 runs now, and poor closer than about 38 in.
- They fit, print and bolt on exactly as A, B and C do: same side plates, same screws. 247, 245 and 241 cm³ solid.
- **Tilted pieces.** In `verify.py`'s sweep D and E are the least forgiving of a piece that leaves the wheels 5° off
  vertical: a NECTAR tilted toward the hood leaves low enough to reach the fixed screw head's radius (a few shots
  of 160 on each), which it does on no flat hood and not on F.

## Hood Q: J with NECTAR's face 2° more upright, from the model fitted to the 5 Dec sheet (6 Dec 2026)

`print/Q_two_zone_13p5_under_18deg_crease_55mm.stl`, lettered HOOD Q, 13.5°/18°, 6 DEC 2026. J is unchanged. Same
crease as J (55 mm under the lip); NECTAR's face 13.5° (J 15.5°), POLLEN's 18° (J 18.5°). Picked by the Hood Ballistics
model refitted to 20245's LAUNCHING DATA sheet on J at 52 in: NECTAR carrying about 0 to 1% over POLLEN (not 3%),
POLLEN's ranges about 20 ticks/s above the model's, the piece after a NECTAR meeting wheels about 35 ticks/s fast, and
the shot-to-shot spread. Fitted, the model reproduces J at 52 in (about 91-95% POLLEN, 82-88% NECTAR, against the
sheet's 88/86 with side misses) and flat C's missing NECTAR. Predicted POLLEN/NECTAR %: Q 86/95, 97/90, 95/81, 91/81
at 40/45/50/52 in (carry 0); J 67/86, 95/81, 91/82, 91/82. The gain is mostly at 40 and 45 in. K comes out below J
once fitted. `verify.py Q`: one valid solid, no shot touches the hood twice. Letters N, O and P are skipped (NECTAR,
POLLEN and zero in the team's sheets).

## Hood K: the "shoot slightly higher" backup to J (6 Dec 2026)

`print/K_two_zone_14p5_under_17p5deg_crease_55mm.stl`, lettered HOOD K, 14.5°/17.5°, 6 DEC 2026. A new letter; J is
unchanged. J with both faces 1° more upright, same crease (55 mm under the lip), for the mentor team's "Hood F is too
aggressive of an angle, maybe make it shoot slightly higher" (5 Dec, after F on 19429 needed about +115 ticks/s). In
the Hood Ballistics model K leaves about 1.7° steeper (POLLEN 62.9°, NECTAR 67.9°), needs about 20 to 50 ticks/s less
than J at 40 to 55 in, and shares a setting band of about 85 / 105 / 100 / 85 ticks/s at 40 / 45 / 50 / 55 in. A
NECTAR 1.8 mm out bounces to 57 mm under the lip, under the crease; POLLEN keeps the upper face from 3 mm toward the
hood to 8 mm away. `verify.py K`: one valid solid, no shot touches the hood twice. Same check as J before fitting:
NECTAR's mark at least 70 mm under the lip.

## Print hood J, not H or H2 (5 Dec 2026, last)

Hood J (crease 55 mm under the lip, lettered HOOD J) is on branch `claude/zealous-meitner-t9k73o`, from the
game-piece centring session. At H2's 60 mm a NECTAR 1.8 mm off centre (the bore's whole slack) touches 73 mm under
the lip and its bounce reaches 58 mm, across the crease; at 55 mm every NECTAR's bounce stays below it, and POLLEN
keeps the upper face from 3 mm toward the hood to 9.5 mm away. Check before fitting J: NECTAR's wear mark on F
starts at least 70 mm under the lip.

## Hood H2: superseded by J, do not print (5 Dec 2026, later)

`print/H2_two_zone_15p5_under_18p5deg_crease_60.stl`, lettered HOOD H2, 15.5°/18.5°, 5 DEC 2026. H with the crease
10 mm lower, 60 mm under the lip (h 385.9). H's 50 mm protected a NECTAR riding 8 mm forward, which the turret's
180° shots rule out; for centred pieces it left a POLLEN only about 1.5 mm of room toward the hood. On the Hood
Ballistics model H2 keeps POLLEN on the upper face from 4 mm toward the hood to 10 mm away, and NECTAR's first touch
on the lower face up to 5 mm away, with the same shared setting band as H (about 100 ticks/s at 45 to 55 in).
`verify.py H2`: no shot touches the hood twice. Check before fitting: NECTAR's wear mark on F at least 65 mm under
the lip.

## Hood H: superseded by H2, do not print (5 Dec 2026)

`print/H_two_zone_15p5_under_18p5deg_low_crease.stl`, lettered HOOD H, 15.5°/18.5°, 5 DEC 2026. F's two leans,
the crease 20 mm lower (h 395.9). Hood F's video: NECTAR comes off low and the same every shot, POLLEN near the
crease and not the same. A POLLEN bounces about 15 mm up the face from where it first touches, so on F its bounce
crosses the crease; H puts the crease under it.

**Print it only if NECTAR's wear mark on F is at least 60 mm under the lip** (top of the mark, measured down the
face from the lip). H's crease is at 50: NECTAR must touch below it. The model puts a NECTAR on the lane's centre
line at 79 mm, but the wear marks found on hood C put it about 8 mm forward of that line, touching about 48 mm
under the lip: on H's crease, which would move F's problem from POLLEN to NECTAR. If its mark is 50 to 60 mm down,
H is a gamble; above 50, do not print H. Upper leans of 20° or more were tried in the model and are worse.

## Hood J: H with its crease 55 mm under the lip (5 Dec 2026, later)

`print/J_two_zone_15p5_under_18p5deg_crease_55mm.stl`, lettered HOOD J, 15.5°/18.5°, 5 DEC 2026. H's leans, the
crease 5 mm lower again (h 390.9). On H a POLLEN on the lane's centre line first touches about 43.5 mm under the lip
(`verify.py`: h 402), so it is only 1.5 to 2 mm of offset toward the hood from dropping under the crease, while it
has about 9 mm the other way before it runs off the lip: the centre is at the edge of H's POLLEN zone, and a
centred POLLEN with any scatter lands on either face. On J POLLEN stays on the upper face from about 3 mm toward the
hood to 9.5 mm away. In the Hood Ballistics model, with POLLEN anywhere within ±3 mm of the centre line and NECTAR on
it, the shared setting is about 45 / 90 / 110 / 105 ticks/s wide at 40 / 45 / 50 / 55 in; on H the same spread gives
0 / 20 / 50 / 45. This is what the launch guide's POLLEN leaves would hold it to.

**The cost is on NECTAR's side. Print J instead of H only if NECTAR first touches F at least 70 mm under the lip**
(push a NECTAR up the bore by hand until it touches, or the top of its wear mark), so its whole bounce, about 15 mm
up the face, stays under J's crease. The model puts a centred NECTAR at 79 mm and one 1.8 mm out (the edge of the
launch guide v5's bore) at 73. From 60 to 70 mm, H is the better print; under 60, neither (the note in `parts.py`
from the 4 Dec video has NECTAR at 50 to 55 mm, which would rule out both). `verify.py J` passes: one valid solid,
watertight, mounting and side plates as H.

## Hood G: do not print (5 Dec 2026, later)

**G (15.5° under 21°) is withdrawn.** It rested on a bounce fitted to the front-view clips, which had POLLEN leaving
F at about 64.5°. The square side view (IMG_2508, no assumed focal length) has POLLEN leaving F at 61–63°, which is
what `flight.py` and the Hood Ballistics page already give (restitution 0.45, friction 0.35). On that model POLLEN
leaves G at about 57°, too flat to score from 35–45 in at any wheel speed, and of every lean pair tried F gives the
widest one-setting band for both pieces from 40 to 55 in (65 ticks/s or more). The files stay below for the record.

### The withdrawn reasoning (kept for the record)

**Built and checked, not printed.** `print/G_two_zone_15p5_under_21deg.stl`, `cad/G_two_zone_15p5_under_21deg.step`.
It is **F with POLLEN's zone leaned 2.5° further**: NECTAR's zone is F's exactly (15.5°), POLLEN's is 21° instead of
18.5°, from the same crease point (h 416). Everything that touches the robot is F's. The lip is 1.5 mm further
forward than F's.

![F and G in section; both pieces at one wheel speed from 40 and 55 in](hood_G_from_video.png)

- **What was wrong with F.** At one wheel speed POLLEN lands middle to high and NECTAR low (20245, 4 Dec 2026).
  Slow motion of F (`video_shots.py`; the side-on IMG_2508 with no assumed focal length, the front views with
  one) has NECTAR leaving at about 61–62° and POLLEN at 61–65°, and NECTAR anywhere from as fast as POLLEN
  (side view) to 8% slower (front views). F was drawn for a NECTAR leaving steeper than POLLEN; it does not.
- **What G does.** Leaning POLLEN's zone brings POLLEN down to NECTAR's line (about 61°) and takes a little of its
  speed, so at one wheel speed POLLEN comes down onto NECTAR's arc. In the model calibrated to the video, with the
  robot's band taken as half the model's (as it was at Fruitport), one wheel speed scores both pieces at every range
  from 35 to 60 in, with NECTAR from 0 to 4% slower than POLLEN: the narrowest overlap is 3.6% (0%) and 1.3% (4%)
  across 35–60 in, 3.7% and 1.9% across 40–55 in. On F the same numbers are −4.1% and −8.5%: no one speed scores both.
  At 8% slower no hood in the search works; that is the case to rule out on the robot.
- **No NECTAR boost.** G is drawn for one table; the boost stays off.
- **The table moves up.** POLLEN needs about 3% more wheel speed at 60 in and 15% more at 35 in than on F, so the
  rows are measured again, with both pieces, on G.
- **Checked** (`verify.py G`): NECTAR as on F; POLLEN lands on the face more often than on F (tilted 3°: 284 of 288,
  F 278; tilted 5°: 16 clear it, F 24). Its exit is about 3.5° flatter than on F.
- **Feed speed** changes how fast a piece leaves the wheels, not the angle it leaves the hood at: it moves the table,
  not the hood. Measure the table at the feed speed the robot will run (the videos were at 2000).

## Files

| File | What it is |
|---|---|
| `Launcher hoods - print sheet.pdf` | The sheet for whoever prints and fits them (its source is `print_sheet.html`) |
| `print/A_balanced_14deg.stl`, `print/B_close_range_12p5deg.stl`, `print/C_capture_15p5deg.stl` | The hoods, lying on their side as they print |
| `print/D_two_zone_13p5_under_15p5deg.stl`, `print/E_two_zone_13p5_under_17deg.stl`, `print/F_two_zone_15p5_under_18p5deg.stl` | The two-zone hoods, lying the same way |
| `print/side_plate_spare_left.stl`, `print/side_plate_spare_right.stl` | The Fruitport hood's two side plates, unchanged, each lying on its inner face: only if a plate on the robot is damaged |
| `cad/A_balanced_14deg.step`, `cad/B_close_range_12p5deg.step`, `cad/C_capture_15p5deg.step` | Each hood in the Robot assembly's coordinates: insert at the origin and it lands on `Hood 13 deg` |
| `cad/D_two_zone_13p5_under_15p5deg.step`, `cad/E_two_zone_13p5_under_17deg.step`, `cad/F_two_zone_15p5_under_18p5deg.step`, `cad/G_two_zone_15p5_under_21deg.step` | The two-zone hoods, in the same coordinates (`python3 parts.py G` builds G alone) |
| `video_shots.py`, `shot_model.py`, `figure_hood_G.py`, `hood_G_from_video.png` | Hood F's video measured, and G's figure |
| `cad/fruitport_hood_source.step` | `Hood 13 deg` and its two side plates, the mentor's export of 2 Dec 2026, that the hoods are built from |
| `parts.py` | Builds the hoods from that source. Every size is a constant at the top |
| `verify.py`, `analysis/verification.json` | Checks the released files: the solids, the mounting, and both pieces swept through as spheres |
| `flight.py`, `analysis/flight.json` | The bounce and the flight into the CELL: exit angles and the band of wheel speed that scores both pieces |
| `render.py`, `section.png`, `views.png`, `mounting.png` | The drawings, made from the released solids |
| `render_two_zone.py`, `section_D_E.png` | The section of C, D, E and F above |

To rebuild everything: `pip install cadquery-ocp numpy scipy trimesh matplotlib`, then `parts.py`, `verify.py`,
`flight.py`, `render.py`, in that order. The PDF is `print_sheet.html` printed to PDF from a browser.

## Printing

PETG, **lying on its side exactly as the STL loads** (103 mm by 38 to 44 mm on the bed, 108 mm tall), 0.2 mm
layers, 5 walls, 35% gyroid. On its side the layers run along the ball's path and the face prints as a wall, not a
staircase. Leave the face bare: no sanding, no coating. The rounded back corner starts about 50° from vertical for
its first 9 mm: support that corner only if the printer needs it, and nowhere else. 238, 229 and 241 cm³ solid.

## How it goes on the turret

Read from `cad/fruitport_hood_source.step` and checked against the mentor's 30 Nov launcher assembly
(`new fixed wheel launcher Copy 1 Copy 1.step`) and goBILDA's Gear-Driven Turret (3208-0004-0001, 105 mm bore,
"the top follows the goBILDA 8mm grid"). All three hoods keep every one of these where the Fruitport hood has it.

![The back of the hood and the turret from above, with every mounting hole](mounting.png)

| What | Where (s behind the axis, l across, h above the floor) | Holds |
|---|---|---|
| **Each side plate's foot**: 6 mm thick, h 342.8 to 348.8, three vertical 4.1 mm holes 8 mm apart | l ±64, s −8.4, −0.4 and +7.6: on the turret gear's own 4 mm holes (rows 64 mm either side of the axis), within 0.4 mm | The whole hood to the turret: six M4 down into the gear |
| **Each side plate to the hood**: two 4.2 mm holes across, counterbored 6 mm, into 3.8 mm holes 14 mm deep in the hood | s −39.9, h 393.8 and 423.8 | The hood between the plates: four M4 |
| **The hood's back**: flat, four 3.8 mm holes, two 8 mm bores | s −64.4; l ±16; holes at h 358.8 (through) and 406.8 (9 mm deep), bores at h 350.8 | Nothing in the 30 Nov assembly. Kept as they are |

In that assembly the hood and its two side plates are the only things above the turret gear within 110 mm of the
axis: no channel and no Dual Block stands behind the hood, and the plates' feet are the whole mount.

1. Take the Fruitport hood off with its side plates. Keep the plates and every screw.
2. Bolt the plates to the new hood (two M4 each side), then the plates' feet to the turret (three M4 each).
3. If anything on the robot is screwed into the old hood's back, it goes into the same holes.
4. The hood's CAD has no homing magnet in it (the code has it "on the back of the turret"). If it is stuck to the
   old hood, move it to the same spot: the back, the bottom and the sides below 428 mm are unchanged, so the zero
   does not move. The turret's magnetic home switch screws to the hood's back with two M3 screws that cut their own
   thread: two 2.7 mm holes 10 mm deep, 16 mm apart about the centre line, at h 358.8, between the two 3.8 mm
   holes (mentor, 4 Dec 2026: screws, not tape).
5. The lip is 13.4 mm higher than the Fruitport hood's top. By the CAD that is 11.3 mm under the 18 in limit, but
   the CAD is not to be trusted on height: with hood C at the old lip (449.9 mm, 17.7 in by the CAD) the robot
   measured 18.0 to 18.1 in (mentor, 4 Dec 2026). The 7 to 10 mm between the two has not been found; the CAD's
   floor is 48 mm below the drive axles (a 96 mm wheel; the wheels are not in the CAD). With the lip 4 mm lower
   the robot should measure about 17.85 to 17.95 in: measure it, and sand the top flat if it is not clearly under.

## The shape, in the hood's own frame

Turret at home; **s** along the shot from the turret axis (negative is behind the column), **l** across, **h** above
the floor.

| | Fruitport hood | A | B | C |
|---|---|---|---|---|
| Face | Flat for 17 mm either side of centre, curved flanks beyond | One flat plane, 77 mm wide below 432.6 mm, 107 mm wide above | the same | the same |
| Lean from vertical | 13.06° | 14° | 12.5° | 15.5° |
| Face passes through, at h 345 | s −50.6 | s −49.0 | s −49.0 | s −50.0 |
| Lip, at h 445.9 (Fruitport: 432.5) | s −30.3 | s −23.8 | s −26.6 | s −22.0 |
| A POLLEN on the axis first touches | 18.6 mm below the lip | 42.7 mm below | 36.4 mm below | 44.1 mm below |
| A NECTAR on the axis first touches at | h 371 | h 364 | h 365 | h 367 |

**Lettering**, engraved on every hood: on the sloped top, 1 mm deep and centred, MONA SHORES over FTC, read from in
front of the robot as on the Fruitport hood; on the back, 0.6 mm deep and small (capitals 4.5 and 3.2 mm), three
lines between the screw holes with the hood, its lean and its revision (`HOOD F`, `15.5°/18.5°`, `4 DEC 2026`). A
change to any hood's shape changes `REVISION` in `parts.py`, so two prints with the same lines are the same shape.

On all three: the lip's front edge is rounded 0.6 mm; the top is a 1.5 mm flat at the lip and then falls 15° to the
back, so a ball that lands on it rolls off behind the turret, not back into the column; under the face a 6 mm
lead-in ramp starts at the turret gear's 52.5 mm bore, so nothing overhangs the column; the upper 13 mm stands
0.3 mm inside the side plates' inner faces. Below 432.6 mm the Fruitport hood's side lands remain either side of
the flat face, standing up to 3.5 mm proud of it; no ball reaches them.

## Why this shape

- **Flat, and one plane for both pieces.** A POLLEN floats ±11.45 mm across the lane, which at turret home is toward
  or away from the hood (`cad/feed-centering/README.md`). On a flat face every ball meets the same lean wherever it
  touches. A curve or a two-angle face makes the angle depend on where the POLLEN happened to be.
- **Taller, because height buys the most.** The 13.4 mm of extra face is worth 3 mm of forward POLLEN at no cost in
  exit angle, and gives the bounce room to finish: the ball slides roughly 10 to 20 mm up the face while it is in
  contact (2 to 3 ms at about 6 m/s), and one that runs off the lip mid-bounce is turned less and falls short. On
  the Fruitport hood a POLLEN exactly on the axis had 18.6 mm of face above its first touch; on A it has 42.7 mm.
- **Three leans.** Each degree of lean is worth 1.7 mm more forward POLLEN and costs 1.6° of exit angle, and the exit
  angle moves 1.3° for every 0.1 of restitution, which is not measured. Whichever way the real bounce differs from
  the model, one of the three puts the exit near 69 to 71°.
- **The face 49 mm behind the axis** (50 mm on C, whose lean brings it in fastest). A NECTAR (45.7 mm radius, centred
  within 1.3 mm) touches the face 15 mm above the lead-in. Each millimetre closer is a millimetre more forward
  POLLEN and a millimetre less of that margin.
- **Not a curve.** The first prototype's hood (`Launcher Test Assembly.step`, `Hood 1`) is a 137 mm curve that
  turns the ball through 43°, far enough to catch the smaller POLLEN part-way up and steer both pieces to the
  lip's own direction; that is why it threw both alike at one wheel speed. A ball leaving at 43° from vertical is a
  long flat throw. From 30 to 55 in the throw must leave at 65° or steeper, and a curve that gentle first touches
  a centred POLLEN 16 mm below its lip, too late to steer it.

## What was checked (`verify.py`, on the released files)

**The solids.** Each hood is one valid solid and its STL one watertight body of the same volume; the face is on its
plane to 0.011 mm; every hole of the Fruitport hood is still there and the four that open on the face are open; no
hood overlaps a side plate, and the new upper part clears both plates by 0.32 mm or more; the lettering leaves each hood one watertight body; the top is at 445.9 mm; the two
switch holes are where they are drawn and blind, with the face whole in front of them.

**Both pieces, swept through as spheres** against each hood and both side plates: the turret at every 45°, the piece
anywhere in its float, leaving the wheels straight up or tilted 3° or 5° along or across the wheel axles. The bounce
is a sliding impact, restitution 0.45 and friction 0.35. The nearest thing that does not turn with the turret is an
M4 screw head 68 mm from the axis and up to 378 mm high (30 Nov assembly).

| | Straight up | Tilted 3° | Tilted 5° |
|---|---|---|---|
| **NECTAR**: first thing it touches | the face, every shot, all three hoods | the face, every shot | the face, every shot |
| NECTAR: nearest it comes to a side plate, in and out | 6.7 mm | 3.7 mm | 1.4 mm |
| NECTAR: nearest it comes to that screw head (A / B / C) | 8.1 / 10.5 / 6.6 mm | 4.9 / 8.1 / 4.0 mm | 3.1 / 6.6 / 0.9 mm |
| **POLLEN**: shots that land on the face (A / B / C) | 70 / 66 / 72 of 72 | 260 / 242 / 274 of 288 | 220 / 206 / 232 of 288 |
| POLLEN: shots that clear the hood untouched (A / B / C) | 0 / 2 / 0 | 22 / 36 / 14 | 60 / 74 / 52 |
| POLLEN: shots that clip the lip (A / B / C) | 2 / 4 / 0 | 6 / 10 / 0 | 4 / 4 / 0 |
| POLLEN: shots that touch a side plate before the hood | 0 | 0 (1.5 mm clear) | 4 of 288, on every hood |
| POLLEN: nearest it comes to that screw head (A / B / C) | 21 mm | 16 mm | −7.5 / −4.6 / +5.9 mm |

No shot, at any tilt, touches the hood a second time or a side plate on its way out. The sweep bounces each
piece off the hood's mesh, so the screw-head clearances move by up to about 1 mm from one rebuild to the next.

**What that does and does not establish about shooting all the way round.** For pieces leaving the wheels straight
up, both clear everything at every turret angle on all three hoods; with the lip 4 mm lower a POLLEN at the far
end of its float away from the hood clips the lip on A (the last 1 mm of float) and clips or misses it on B (the
last 3.4 mm), and C still covers the whole float. At 3° of tilt a NECTAR still clears everything; a POLLEN tilted away from the hood
starts to clear it untouched, because 3° is worth 8 mm of offset by the time the ball is at the lip. **At 5° of
tilt full-circle shooting is not established:** a POLLEN at the edge of its float and tilted further the same way
across the hood touches a side plate first (4 shots of 288); one at the edge of its float toward the hood and tilted
5° further toward it lands where the lead-in meets the face and leaves at about 47° (2 shots of 288 on A and B),
low enough to reach that screw head's radius if the turret points at it; and a NECTAR passes within 1.4 mm of a
side plate. Whether the pieces ever leave the wheels 5° off vertical is not known.

**Where a missed ball goes** is not something the swept model answers. A ball that clears the hood untouched leaves
nearly vertically: tilted 3° it lands about 0.4 m forward of the turret; with no tilt it comes back down on the
turret. Reach is therefore also what keeps a miss out of the launcher, which is C's case.

## The flight (`flight.py`)

One ball leaves the wheels going straight up, loses speed to gravity up to where it first touches the face (a NECTAR
touches 40 mm lower than a centred POLLEN, so arrives about 2% faster), bounces once, and flies under gravity and
drag into the raised CELL. "In" means its centre crosses the opening at least one radius inside both lips and then
reaches the CELL's floor or back before its roof. The table is the width of the band of **wheel speed that scores
both pieces at once**, with a POLLEN anywhere from 11.45 mm toward the hood to 6 mm away and a NECTAR within 1.3 mm
of centre. Range is to the CELL's aim point, as the robot measures it.

| Both pieces leave the wheels at one speed | 30 in | 34.5 in | 39.2 in | 43.5 in | 47.7 in | 52.5 in | 55 in |
|---|---|---|---|---|---|---|---|
| **A Balanced, 14°** | 2.1% | 6.6% | 8.0% | 8.2% | 7.8% | 7.1% | 6.8% |
| B Close Range, 12.5° | 6.5% | 8.4% | 8.4% | 7.9% | 7.2% | 6.8% | 6.4% |
| C Capture, 15.5° | none | 3.2% | 6.4% | 7.6% | 7.8% | 7.6% | 7.4% |

| A NECTAR leaves the wheels 3% slower | 30 in | 34.5 in | 39.2 in | 43.5 in | 47.7 in | 52.5 in | 55 in |
|---|---|---|---|---|---|---|---|
| **A Balanced, 14°** | none | 4.4% | 6.1% | 6.3% | 5.9% | 5.4% | 5.1% |
| B Close Range, 12.5° | 4.6% | 6.7% | 6.7% | 6.2% | 5.8% | 5.2% | 5.0% |
| C Capture, 15.5° | none | 0.5% | 4.1% | 5.5% | 5.9% | 5.7% | 5.4% |

A NECTAR that bounces a little differently from a POLLEN (restitution 0.50 and friction 0.30, or 0.40 and 0.40)
costs up to 2 points more; `analysis/flight.json` has every case. A centred POLLEN on A is level as it reaches the
opening from 34.5 in (still rising 4°), falling 15° from 39.2 in and 43° from 52.5 in; on B it is falling 17° from
34.5 in; on C it is still rising 20° there.

**What the table says.** B is the widest from 30 to 39 in and gives up under half a point beyond; C is the widest
past 48 in and has almost nothing at 34.5 in; A sits between, with 2.6 mm more forward reach than B. That is why A
is fitted first and why B and C are the two to have ready.

**What it does not say.** "In" here is generous: a real CELL spits out a ball that hits its back or lip too fast, and
the band the robot showed at about 54 in on the Fruitport hood was near 3% wide, where this model gives 7%. The
widths rank the hoods. They do not establish 94% for either piece.

## What is assumed, not known

- The turret axis is the axis of the Fruitport hood's own 68.9 mm curved back (the hood is symmetric about it to
  0.2 mm), and the hood's bottom is at 342.8 mm (`cad/feed-centering/README.md` has it at column z 226; the 30 Nov
  assembly has the turret gear's top there).
- Restitution and friction of either piece on printed PETG are not measured. They move the exit angle (1.3° per 0.1
  of restitution) and the speed kept (3% per 0.1 of friction), for both pieces alike only if the pieces are alike.
- A NECTAR is squeezed 24 mm by the wheels and a POLLEN 4 mm. Whether they leave at the same speed is not known, and
  the face cannot correct a difference between them.
- How far off vertical, and how far forward of the axis, a POLLEN leaves the wheels since the launch guide v3.
- The launch speed table (`LaunchSpeedTable`) was measured on the Fruitport hood with POLLEN arriving at an angle.
  Its rows are measured again on the hood that is fitted (`doc/robot-todo.md`, "The launcher hood").
