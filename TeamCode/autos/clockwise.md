# R-Clockwise / L-Clockwise: a paired Auto with fixed fallbacks

Successors to R-Infraviolet and L-Infraviolet. Mentor session, 11 to 12 Nov 2026. Each robot has run its half alone
(14 Nov 2026); the pair has not yet run together. Clockwise replaced Infraviolet on the Autonomous
menu on 14 Nov 2026, and the Infraviolet pair was retired from master on 16 Nov 2026 (mentor).

Select **Autonomous → R-Clockwise** on the RIGHT_START robot and **L-Clockwise** on the LEFT_START
robot. They are a pair: run one only beside the other, with the two INIT menus set to match (the drive
teams read the Pickup rows to each other).

Open the pair together:
<https://mona-shores-ftc-robotics.github.io/Visualizer/#team=master/r-clockwise.pp,l-clockwise.pp>

**Every volley is from a start or one of the Autos' launch spots** (`localization/AutoLaunchSpots`;
mentor, 16 Nov 2026), as every Auto's is. Until then the pair launched from the drivers' Square
spots; the tables of simulator results further down were made on those and have not been redone.
`ClockwiseAutoTest` fails if a volley of the pair is from anywhere else.

**R2 and L2 wait facing the HIVE, then turn to the LOADING ZONE** (mentor, 29 Nov 2026). R arrives at the left end
at 270° and L at the right end at 85°, the HIVE in the camera's view (seen in 79% and 93% of the match logs' frames
there, against 15% and 52% at the catch headings, 215° and 109°). Each waits for its TIP there; with the CELL seen up
it calls the human player (`CallNectar`), turns to its catch heading and fires, and its NECTAR check after the turn
is `CellLastSeenUp`. A wait that times out makes the same turn first, so the paths after it start where they were
drawn. Until then each turned first and waited facing the LOADING ZONE, where the camera rarely sees the HIVE: R-Solo
lost its third volley that way on 29 Nov 2026 (PR #829). Still facing away: R's late wait at LEFT_CLOCKWISE_HOLD
(205°; 27% seen there), left for the mentor.

**The robot's guard plans a volley at 2.5 s** (`AutoRegistration.LAUNCH_ALL_TYPICAL_S` and
`LAUNCH_ALL_LAST_PIECE_S`, 4.0 until 12 Nov 2026; the mentor's call, for every Auto). The times
below are set for that.

**With a load the robot drives nose-first** (mentor, 12 and 13 Nov 2026: every Auto on the
Autonomous menu does). The version with the backward legs, which is the one that has time to cross
for a third TIP, was kept as a draft: `drafts/r-clockwise-backward.pp` with
`drafts/l-clockwise-backward.pp`, removed on 19 Nov 2026 (in Git history at `f2c9bb7`). On its first drive (20245,
alone) pieces left the intake on both legs it drove backward. After a pick it backs off the few
inches the pick itself does, then turns to face the way it is going. That costs time: the lane
from the WALL FLOWER is 4.4 s (3.2 s backward), and the road under the HIVE 6.2 s (2.7 s).

L's `FLOWER to RIGHT_AUTO_OFFSET` (Pickup WALL_FLOWER) stays nose-first (mentor, 20 Nov 2026). Driven backward it
turned 119° instead of 241°, but in the simulator it gained no TIP in any row, and with R on the GARDEN and L 20% slow
L, earlier at the spot, fired its second load and then missed its park in 2 of 24 runs (9 of 24 in the best case).

## THREE_TIP backs straight across; L fires from its park (mentor, 20 Nov 2026)

Two changes, one per robot:

- **R, Priority THREE_TIP: no look.** After the SCORING FLOWER pick R already faces 90°, RIGHT_AUTO_FIX_TIP's
  heading, so it backs straight under the HIVE to it (`BACKWARD under the HIVE from the scoring FLOWER to
  RIGHT_AUTO_FIX_TIP`, no turns), fires at RIGHT once it reads RIGHT up and parks on RIGHT_PARK. Gate: it
  crosses only before 21.5 s, else it parks from the FLOWER. RIGHT not up by 25.5 s: it parks with its load.
  This gives up R's TIP 2 rescue at LEFT on THREE_TIP: the camera faces away from the HIVE while R backs
  across, and under the HIVE its structure hides the CELLs (checked in AdvantageScope), so R cannot turn back.
  **PARK is the old leg unchanged**: R looks from LEFT_AUTO_HIVE, fires at LEFT if TIP 2 has not come, else
  keeps its load; its late parks from the left end now set off at 26.8 s (was 26.4).
- **L: the park shot, and one park.** With RIGHT not up by T4 (22 s), L parks at once and fires its load at
  LEFT with the turret (`LaunchAllAimed`) if it reads LEFT up before 27.5 s, which finishes TIP 2 in R's place.
  Every L park, drawn or the guard's, ends on L's own spot **LEFT_AIMED_PARK** (13.0, 119.0, 345°): 42 sq in of
  the robot in the LOADING ZONE (LEFT_PARK facing 0°: 40), 3.1 in off the wall, 2.3 in clear of R on
  RIGHT_PARK, and the LEFT CELL's raised row 23° right of the chassis camera's centre (from LEFT_PARK facing 0°
  it was 38°, out of view). The angle and the shift off the wall were set looking through L's camera in
  AdvantageScope.

Java simulator, both robots on these Autos, turret unlocked (`"design": "real robot"`), 20 Nov 2026:

| | THREE_TIP | PARK |
|---|---|---|
| Best case, R on the WALL FLOWER (8 seeds) | 3 TIPs and both parked 8/8, no contact (old: 3 TIPs, R never parked) | 2 TIPs 8/8; touch at 27.7 s in 3/8 (the old PARK has it too) |
| Best case, R on the GARDEN (8 seeds) | 3 TIPs and both parked 8/8, no contact (old: 3 TIPs 2/8) | 2 TIPs 8/8; touch at 27.7 s in 5/8 |
| Best case, TIP 2 missing (L's preloads or R's LEFT volley wide) | 2 TIPs 8/8 by L's park shot, both parked | 2 TIPs 8/8 by R's look |
| Belding's volleys, normal (24 seeds) | 2+ TIPs 19/24 (WALL FLOWER), 17/24 (GARDEN); both parked 24/24 (old: 14/24, R parked 21) | 2+ TIPs 20/24, 19/24 (old: 14/24) |

With either robot 20% slow, Belding's volleys give 2+ TIPs in 15 to 21 of 24 runs and contact in 0 to 2. R 20%
slow on THREE_TIP in the best case crosses late and is not parked (the third volley takes the park's time, as
Priority says). Not yet on a robot: R's backward crossing under the HIVE with a load, and L on LEFT_AIMED_PARK
(clearly in the LOADING ZONE, LEFT read up from there); `doc/robot-todo.md`. The text below predates these
changes where it says otherwise.

**What the Java simulator said before 20 Nov 2026** (24 seeds a row, Belding's volleys; tables below):

- Both robots park and the robots do not touch in every run, with either robot 20% slow and with
  either robot's preloads missed, for both pickup choices.
- **R looks before it crosses.** After the SCORING FLOWER it turns to the HIVE at the left end.
  RIGHT up means TIP 2 has come: it goes under the HIVE and shoots at RIGHT for TIP 3. RIGHT not up
  by 23.2 s: it shoots its load at LEFT to finish TIP 2, and parks, but only if it sees LEFT up
  within 0.75 s ("LEFT CELL still up?", 15 Nov). Not seen: it keeps the load and parks, so no volley
  goes at a CELL not seen up.
- **The third volley may take the park's time** (mentor, 13 Nov 2026). A TIP counts as AUTO when
  the last ball is out by 30 s, so with the INIT row **Priority** on THREE_TIP (drawn) R shoots at
  RIGHT and ends AUTO there, not parked. On PARK it keeps its load and parks. R was not parked in
  8 of 24 normal runs with Belding's volleys, and in none with a working shot counter.
- Two TIPs come in 16 of 24 normal runs when R takes the WALL FLOWER, and none when R takes the
  GARDEN. Three TIPs: 0.
- R touches a spilled piece (G409) in 3 to 4 of 24 runs: it shoots its last load from the close
  row, where a spill lands.
- **The simulator reads low against the robots.** The mentor has run the Infraviolet pair on the
  robots and scored three TIPs; this simulator gives Infraviolet none in 24 runs. So these counts
  are a floor for comparing drawings, not a forecast. The robots' logs decide.

## The plan

| | R-Clockwise | L-Clockwise |
|---|---|---|
| TIP 1 | Move up to RIGHT_AUTO_HIVE as the launcher spins up; shoot the preloads at RIGHT | Slide 2.4 in to LEFT_WALL_HIVE and wait |
| First pickup | The WALL FLOWER, or the GARDEN | |
| TIP 2 | Outside lane to LEFT_CLOSE_HIVE; shoot at LEFT | Shoot the preloads at LEFT once it is up |
| Second pickup | The SCORING FLOWER | Under the HIVE; the GARDEN, or the WALL FLOWER |
| TIP 3 | THREE_TIP: back straight under the HIVE to RIGHT_AUTO_FIX_TIP, shoot at RIGHT. PARK: turn to the HIVE at LEFT_AUTO_HIVE and look; RIGHT up: keep the load; not up: finish TIP 2 from where it stands | RIGHT_AUTO_OFFSET; shoot at RIGHT. Not up by T4: park, then shoot at LEFT from the park |
| Park | Outside lane to RIGHT_PARK | Outside lane to LEFT_AIMED_PARK |

**The loop.** Under the HIVE is one-way, left to right. The outside lane is one-way, right to
left. No path of either Auto, fallbacks and parks included, drives a lane the other way; the
simulator checks every run (`"loop": "clockwise"`).

**The one variation.** R's first pickup is the WALL FLOWER (as drawn) or the GARDEN, and L takes
the other. It is one row of each robot's INIT menu, **Pickup**, and it changes one leg per robot.

**The parks are fixed.** R always ends on RIGHT_PARK and L on LEFT_PARK. Only the path in differs.

**R's loaded legs.** From the WALL FLOWER it turns north in the first eighth of the lane and
drives it nose-first, as R-Solo and Infraviolet do, turning to aim over the second half. From the
GARDEN the same. From the SCORING FLOWER to LEFT_CLOSE_HIVE it turns east, the way it is going,
then on round to the HIVE. The crossing is R-Infraviolet's road: forward out of the FLOWER, south
under the HIVE nose-first, and a half turn to aim at the end. L turns south out of the WALL FLOWER
before it turns to its launch spot.

**R does not wait for TIP 2's spill before it goes under the HIVE** (mentor, 12 Nov 2026: deal
with it if it shows on the field). An earlier drawing waited 2.3 s there. In a what-if with a short
feed, on the route before the Square spots, R drove into pieces still falling (G409) in 35 of 120
runs without the wait and 0 of 120 with it. The tables below show it in 2 to 5 of 24. `doc/robot-todo.md` has the video check. Another way round it, not drawn:
L takes the WALL FLOWER and R goes straight to the SCORING FLOWER, shoots it to make TIP 2, and
goes on under the HIVE to the GARDEN.

## The stops: one question each, "which CELL is up by this time?"

| Stop | Question | Yes | No |
|---|---|---|---|
| **L1:** L at LEFT_WALL_HIVE, preloads | LEFT up by T1? | Shoot at LEFT | Cross under the HIVE, shoot at RIGHT from RIGHT_START to finish TIP 1, then park |
| **R2:** R at LEFT_CLOSE_HIVE, first load | LEFT up by T2? | Shoot at LEFT | Hold for L's rescue: shoot at LEFT once it is up, then park after L has passed (26.4 s) |
| **R3:** R with the SCORING FLOWER load | THREE_TIP, at RIGHT_AUTO_FIX_TIP: RIGHT up by 25.5 s? PARK, at LEFT_AUTO_HIVE: RIGHT up by T3? | THREE_TIP: shoot at RIGHT, park. PARK: keep the load, park after L has passed | THREE_TIP: park with the load. PARK: LEFT seen up within 0.75 s: shoot at LEFT to finish TIP 2. Then park |
| **L2:** L at RIGHT_AUTO_OFFSET, pickup load | RIGHT up by T4? | Shoot at RIGHT, park | Park on LEFT_AIMED_PARK; LEFT up before 27.5 s: shoot at LEFT from there (LaunchAllAimed) |

L finishes TIP 1, and TIP 2 is finished by R (PARK) or by L from its park (THREE_TIP). Neither robot needs to know why a TIP is late.

**A CELL is scored only from its own end of the field** (CLAUDE.md, hard constraints), so L1's
"no" is a crossing, not a shot from the left spot.

**On THREE_TIP R3 is asked at the right end**: before 21.5 s R backs straight across and asks there; later it
parks from the SCORING FLOWER. **On PARK it is asked at the left end**, as below. When the SCORING FLOWER pick
ends, R on PARK asks only the clock:

- **Before T3b: go and look.** R turns to the HIVE at LEFT_CLOSE_HIVE (it must turn round to go
  under the HIVE nose-first anyway) and asks: RIGHT up by T3?
  - **Yes: TIP 2 has come.** R waits for L to pass and parks with its load.
  - **No: TIP 2 has not come.** R shoots its load at LEFT, then parks.
- **After T3b: park straight from the SCORING FLOWER.** The look, a volley and the park after it
  would not fit.

**Always TIPS FIRST** (mentor, 28 Nov 2026). The pair has no Endgame row, and R's Priority route
(THREE_TIP / PARK) is gone: R always drives what was the THREE_TIP leg, and the guard asks of a volley only
that its last ball is out by 30 s. The PARK leg (RIGHT up by 22 s: park at once; else look at LEFT from
`LEFT_CLOCKWISE_HOLD`, wait until 25.0 s, fire at LEFT by the 23.2 s partner wait) and its INIT row went with it
(Git history, PR #810's `r-clockwise.pp`). The PARK-leg paragraphs above and the older tables below describe it.

**One more clock check**, TS, sits after R's first LEFT volley: go for the SCORING FLOWER only
before TS. Later than that R parks from LEFT_CLOSE_HIVE at once, before L comes up the lane.

## The times

All on the robot's match clock (from its own PLAY). Each robot has **one** of them on its INIT menu, its
wait to see a TIP (L: TIP 1, the time T1; R: TIP 2, the time T3); the rest are fixed in the drawing. The values are the
Java simulator's, set to Belding; **every one is a robot check** (`doc/robot-todo.md` §3).

| Row | Value | Where it comes from |
|---|---|---|
| **T1** LEFT up by | 9.5 s | TIP 1 from R's preloads was read up at 6.5 to 8.8 s in the simulator. The Belding films have it settled as late as 9.98 s after our PLAY, so this is likely short |
| **T2** LEFT up by | 15.5 s | R is at LEFT_CLOSE_HIVE at 13.2 s. A volley begun later ends late enough that R's park would cross the lane as L comes up it (on the normal route). Past T2 TIP 1 has not come, L is rescuing it under the HIVE, and R holds instead of parking: it shoots its load at LEFT once L's rescue tips RIGHT (about 20.9 s) and parks at 26.4 s, after L has gone up the lane (mentor, 19 Nov 2026: no parking early while there is still something to do) |
| **TS** scoring FLOWER by | 17.6 s | R's LEFT volley (launch starts to feed ends) is over at 17.0 s. Later than 17.6 s, the pick and the park after it meet L in the lane |
| **T3b** look by | 22.2 s | The drive to LEFT_CLOSE_HIVE (1.7 s), a volley there (2.5 s), the park (about 2.6 s) and the guard's 1 s margin end at 30 s |
| **T3** RIGHT up by, at LEFT_CLOSE_HIVE | 23.2 s | The crossing from there (about 4.3 s) and a volley's last ball (2.5 s) end at 30 s. Not up by then: R shoots at LEFT if it sees LEFT up |
| **TR** park from LEFT_AUTO_HIVE at | 26.8 s | L has turned in to its park. 26.4 s until 20 Nov 2026: in the best case R then swung round into L still coming up the lane in 4 of 8 runs; at 26.8 s, the latest the guard's margin allows, 3 of 8 |
| **T4** RIGHT up by | 22 s | TIP 2 was read up at 19.8 to 21.8 s in the simulator (to 22.6 s with R 20% slow), so at 19.2 s L gave up before it and never shot its second load. L stands at RIGHT_WALL_NEAR until TL anyway, so waiting costs nothing. A volley begun at 22 s ends after TL: L then leaves for its park when the volley ends, about 24.5 s |
| **TL** park at | 22.7 s | L leaves RIGHT_AUTO_OFFSET for its park once R has left the SCORING FLOWER, after a volley at RIGHT. With RIGHT not up by T4 it leaves at once (22.0 s): the park and the shot from it need the time |
| **TLr** park after the crossing at | 22.5 s | L1's "no" only: the TIP its volley makes was read up at 19.6 to 20.2 s, and its park goes through where that spill lands |
| **TF** FLOWER at | 14.0 s | L's WALL FLOWER leg only: R, coming north from the GARDEN, has passed the FLOWER. 15.5 s until 20 Nov 2026 (mentor): L then reached RIGHT_AUTO_OFFSET at about 23 s and the guard parked it with its load; at 14.0 s it arrives about 21.5 s and fires (simulator, turret unlocked, best case: 3 TIPs 8 of 8 against 2 of 8, no contact with either robot 20% slow) |

**These times assume a 2.5 s volley.** A volley whose counter misses a ball feeds its whole 3.5 s
and runs about 4 s. In the simulator with Belding's volleys both robots still parked in every run,
but the margins that keep the robots apart are thinner than the table says.

## What the spots cost and bought

Two TIPs or more, R on the WALL FLOWER, normal, 24 seeds, Belding's volleys:

| Route | Two TIPs or more | Both parked | Robot contact |
|---|---|---|---|
| Hand-made pair spots, backward legs, rescue from LEFT_LAUNCH_CATCH, guard at 4.0 s | 18 of 24 | 24 | 0 |
| Wall row only, backward legs, guard at 4.0 s | 9 of 24 | 24 | 0 |
| Wall and close rows, backward legs, R crossing, guard at 2.5 s | 9 of 24 | 24 | 0 |
| Wall and close rows, nose-first legs, R staying left, guard at 2.5 s (now) | 16 of 24 | 24 | 0 |

- **Looking first keeps the TIP 2 rescue.** When R crossed blind, a short first eight at LEFT was
  not made up. Now R crosses only when it has seen RIGHT up, and otherwise shoots its SCORING
  FLOWER load at LEFT from the close row.
- **R 20% slow is too late to look** (T3b) and parks from the FLOWER: 8 of 24.
- **The wall-row shots are about 50 in** (LEFT_WALL_NEAR 51, LEFT_WALL_HIVE 50, RIGHT_START 50,
  RIGHT_WALL_NEAR 52, robot centre to the row); the close-row ones about 32 in. The calibration
  keeps about 0.91 of balls from the wall row and 0.70 from the close row, the second on thin
  evidence.
- **The close row is inside where the simulator lands a spill** (about 42 in from the row).
- **RIGHT_PARK moved** to (14.5, 98.7) on master (#516). The two parked robots are 2.7 in apart, so
  every way into either park now ends straight: L turns east of the park zone and drives in, and
  R's late park comes in along RIGHT_PARK's own line.

## Where the clock keeps the robots apart

Nothing on the robots tells one where the other is, so the times above keep them apart.

- **R's park crosses L's way to LEFT_PARK.** R parks either well before L comes up the lane (from
  LEFT_CLOSE_HIVE by T2 or TS, from the SCORING FLOWER at about 20.2 s) or after L has turned in
  (TR, from LEFT_CLOSE_HIVE).
- **R on LEFT_CLOSE_HIVE is on L's road south.** L has left its preload spot before R arrives
  (13.2 s) unless TIP 1 is late; see "R's second volley is from in front of the HIVE".
- **R's park from the right side joins the lane L leaves by.** R is not at the right end before
  about 27 s, long after L has left (TL).
- With R on the GARDEN, R's lane north passes the WALL FLOWER where L picks. L waits until TF.

The speed tolerance beyond 20% slow has not been rerun on this route. Before the Square spots the
first contact was with L 30% slow (2 of 8 runs).

## The INIT menu

Gamepad 1's D-pad: **up / down selects a row, left / right changes it.** One row on R, two on L, and no
Endgame row on either (always TIPS FIRST, mentor, 28 Nov 2026).

| Row | R-Clockwise | L-Clockwise |
|---|---|---|
| Waiting for TIP … until | | **TIP 1** until 9.5 s (T1: LEFT up) |
| Pickup | WALL_FLOWER (drawn), GARDEN | GARDEN (drawn), WALL_FLOWER |

The two Pickup rows pair in order: R on WALL_FLOWER needs L on GARDEN, R on GARDEN needs L on
WALL_FLOWER. The page no longer says so; the drive teams read the rows to each other.

Every volley after the preloads waits for the camera to read its CELL up, with the wait's trigger
checked first: a CELL read up a moment after the time still gets its volley if the endgame guard says
it fits. There is no shot on a timer (mentor, 13 Nov 2026): a robot that cannot see the HIVE takes each
wait's Otherwise.

Both files are builder steps only (Visualizer `isSimple`), so they open and edit in the Simple
builder. The export guards each list that ends in a wait or a choice that parks, which the earlier
hand-made form did not. Simulated beside the earlier form (Belding, 24 runs, R on WALL_FLOWER,
Priority THREE_TIP): the same counts with both at speed, with L 20% slow, and with either preload
volley missed. With R 20% slow, R now crosses and shoots at RIGHT in 12 of 24 runs where it parked
before (both parked 12, was 22; G409 0, was 6).

## R's second volley is from in front of the HIVE

R shoots its first load at LEFT from **LEFT_CLOSE_HIVE** (36 in), not from LEFT_WALL_NEAR, the far-wall
corner beside the SCORING FLOWER (about 53 in). On 20245 (14 Nov 2026) the pair ran well but that volley
from the corner was the weak one (mentor). The drive up the lane takes the same time, and R reaches the
spot at 13.2 s as before.

The spot is on L's road: L shoots its preloads from the wall behind it and then drives south under the
HIVE through it. L has left by about 9 to 11 s and R arrives at 13.2 s. In the simulator with Belding's
shot rates the robots touch there in 2 of 24 runs, at about 12.2 s, the runs where TIP 1 came at 8.3 s
or later so L left late; with every shot in, in none. The lane pair (R-LeftUnderHive, L-LeftUnderHiveGarden) opens
the same way and touches in 1 of 24. A robot check (`doc/robot-todo.md`).

## Spots

Team spots: RIGHT_START, LEFT_START, WALL_FLOWER_STAGING, GARDEN_STAGING, SCORING_FLOWER_STAGING,
RIGHT_PARK, LEFT_PARK.

Launch spots, all from `LaunchSpots`, drawn for red:

| Spot | Who shoots there | Pose |
|---|---|---|
| RIGHT_START | R's preloads; L's rescue of TIP 1 | (55.6, 7.7, 90°), back on the audience wall |
| LEFT_AUTO_HIVE | L's preloads (it moves up from LEFT_START), then R's first load (its second volley), its look at the HIVE, and its rescue of TIP 2 | (61.4, 120.45, 268.9°), 40 in from the CELL |
| RIGHT_AUTO_OFFSET | L's pickup load | (32.1, 16.4, 61°), 52 in out, 4 in clear of R arriving on the fix-TIP spot |
| RIGHT_AUTO_FIX_TIP | R's TIP 3 volley, and L's rescue of TIP 1 | (55.3, 25.7, 90°), straight below the under-HIVE lane, 35 in from the CELL |

They are team spots in `spots.json` and in `AutoLaunchSpots`; `AutoLaunchSpotsTest` keeps the two
equal. A spot moved with the Visualizer's Save team spots re-exports these two Autos.

Since 16 Nov 2026 the pair's main drives and both robots' parks are single curves with control
points, not chains of waypoints (mentor). L's parks run up the outside lane between the HIVE's foot
bar and R already parked, about 2.2 in from each, and turn to back in only once past R. R's left volleys are from the HIVE spot, not the OFFSET spot: L's
road up the outside lane to its park runs through `LEFT_AUTO_OFFSET`, and with R waiting there the
two touched at 25.2 s in the simulator.

One more point is L-Clockwise's own, **LANE_END** (60.5, 34, 270°): where L comes out from under the
HIVE and holds for R to pass before the WALL FLOWER. It is a waypoint, not a place a drive team
puts the robot, so it is not a team spot; it has a name so the Visualizer keeps that drive's park.

## The simulator's tables

Java simulator, `"calibration": "belding"`, real robot with the turret locked forward, both
robots' Belding loads, master's endgame guard at 2.5 s, 24 seeds a row, `sim-requests/r-clockwise.json`.
"By 30 s" counts only TIPs settled at 30 s on the robot's clock. HIVE contact, a lane against the
loop and a corner over the centre line were 0 in every row of both settings.

**Belding's volleys** (the request as saved; Priority THREE_TIP):

| R takes the WALL FLOWER, L the GARDEN | Three TIPs | Two TIPs or more (by 30 s) | One or more | R parked | L parked | Robot contact | G409 runs |
|---|---|---|---|---|---|---|---|
| Normal | 0 | 16 (16) | 24 | 16 | 24 | 0 | 3 |
| R 20% slow | 0 | 8 (8) | 24 | 24 | 24 | 0 | 0 |
| L 20% slow | 0 | 16 (16) | 24 | 16 | 24 | 0 | 4 |
| R's preload volley missed | 0 | 0 (0) | 23 | 24 | 24 | 0 | 0 |
| L's preload volley missed | 0 | 3 (0) | 21 | 24 | 24 | 0 | 0 |

With R on the GARDEN every row has both robots parked, no contact and no second TIP: the nose-first
lane puts R's LEFT volley past TS, so it parks without the SCORING FLOWER.

**A shot counter that works** (0.47 s between shots for both robots, `BIOBUZZ_BELDING_WHOLE_FEED=0`),
R on the WALL FLOWER: two TIPs 16, 16 and 16 of 24 (normal, R slow, L slow); R parked 24, 19 and
24; no contact. With Priority on PARK, normal: 16 of 24, both parked 24.

The simulator still shows no third TIP: it has TIP 2 in under half the runs R could cross in, and
L's GARDEN load at two pieces. `sim-requests/l-clockwise.json` was run by CI, not here.

### Against the session's goal

| Done when | WALL FLOWER choice | GARDEN choice |
|---|---|---|
| 1. Three TIPs in at least 50% of runs | **Short: 0 of 24** | **Short: 0 of 24** |
| 2. Two TIPs or more in 100%, forced fallbacks included | **Short:** normal 16 of 24; R's preloads missed 0 of 24, L's 3 of 24 | **Short:** 0 of 24 in every row |
| 3. Both robots parked in 100% | **By choice, no:** R shoots its third volley and is not parked in 16 of 120 (Priority THREE_TIP). L 120 of 120 | Met: 120 of 120 |
| 4. No contact and no lane against the loop in 100%, either robot 20% slow | Met for robots, the HIVE and the loop: 0 in 120. **G409 in 7 of 120** | Met: 0 in 120 |

## What a third TIP needs

R's time in the simulator at Belding's numbers (R on the WALL FLOWER), beside its first drive
(20245 alone, 12 Nov 2026, on the backward legs):

| R's step | Simulator, now | Robot, backward legs |
|---|---|---|
| Preload volley | 3.7 | 3.2 |
| Drive to the WALL FLOWER | 2.0 | 2.0 |
| Pick | 3.2 | 3.2 (three pieces) |
| Outside lane to LEFT_CLOSE_HIVE | 4.4 nose-first | 3.0 backward |
| Volley at LEFT | 3.8 | 3.7 (three loaded, so the whole 3.5 s feed) |
| Drive to the SCORING FLOWER | 1.4 | 1.5 |
| Pick | 2.9 | 2.8 |
| Ready | 21.3 | 19.5 |
| Under the HIVE to RIGHT_CLOSE_HIVE | 6.2 nose-first | 2.4 backward |

Nose-first, R is at LEFT_CLOSE_HIVE at about 23.1 s in the simulator (about 21 s by the robot's
own times with a four-ball LEFT volley), the crossing from there is about 4.3 s, and the volley's
last ball leaves about 2 s after that: 27.5 to 29 s. The park does not fit after it, which is what
the Priority row decides. **Backing under the HIVE with a load** (2.4 s on the robot) would leave
time for both; a mechanical fix is being looked at.

**What a shorter feed bought, on the route before the Square spots** (R on the WALL FLOWER, normal,
120 seeds; a what-if, not the robot): a shot counter that works, 0.47 s between shots (gate to last
ball about 1.4 s, a 2.4 s volley), 0.98 of balls staying in, the guard planning that volley, and
the clock times moved to match.

| Loads | Three TIPs | Two or more | G409 |
|---|---|---|---|
| Belding's | 16 of 120 | 78 of 120 | 0 |
| Every FLOWER load full | 38 of 120 | 108 of 120 | 0 |

This has not been rerun on the present spots.

- **L's load is the next limit.** RIGHT needs seven or eight launched pieces for TIP 3: R's four
  and L's pickup. The simulated GARDEN gather takes two.
- **Crossing blind cost the TIP 2 rescue**; R now looks first.
- **Giving up the parks does not buy a third TIP in the simulator** (120 seeds, before the Square
  spots): with no time kept for R's park, three TIPs 0 and two or more 53 of 120 (from 97); with
  neither robot parking, five three-TIP runs, all settled after 30 s, and the robots touched in 68.

## What was added to run it

- **The kit:** `kit.route(option, index, card)`, `kit.shotWhen` and `kit.shotLimit`, and
  `AutoOption.time`, `shotTrigger` and `partner`.
- **The INIT menu:** `InitOptions`, for every Auto.
- **`Always`:** a trigger that is always true, for the clock checks.
- **The rule that a CELL is scored only from its own end**, in CLAUDE.md's hard constraints and
  `how-to-plan-an-auto.md`, with `AutoRegistrationTest` failing any launch command but `LaunchAll`
  and `LaunchOne`.
- **The simulator** (test code): `"loop"`, `"picks"`, `"partnerPicks"`, `"oursFails"`,
  `"ourSpeed"` and `"ourLaunchS"` in a request, `"fails": "misses preloads"` for a partner, and
  each row's `tipsBy30`, `g409`, HIVE contact, centre-line crossing and against-the-loop time for
  both robots (TeamCode/README.md, "Simulating an Auto").
- **The log reader:** `tools/pull-logs/read_logs.py steps`, the same step table for every Auto's
  log.
- **The Visualizer:** a route choice, clock checks, timed holds,
  and `scripts/save-auto.mjs`, which saved these files.

The `.pp` files were assembled by a script from the route's points and saved with the Visualizer's
own layout and export. They have not been edited in the browser. The four plain drafts in
`drafts/` (one pickup each, no menu) are the same routes.

## Run it again

```bash
python3 tools/simulate-auto/simulate_auto.py r-clockwise --study --seeds 24
```

or, for one request as the workflow runs it:

```bash
mkdir -p /tmp/clockwise && cp TeamCode/sim-requests/r-clockwise.json /tmp/clockwise/request.json
BIOBUZZ_SIM_RUN=/tmp/clockwise ./gradlew :TeamCode:testDebugUnitTest --tests '*SimRunTest*' --rerun
```

`result.json`'s `entries` hold one row per run: `autoTips`, `tipsBy30`, `parked`, `partnerParked`,
`robotsCollidedAt`, `hitHiveAt`, `partnerHitHiveAt`, `crossedAt`, `againstLoopAt`,
`partnerAgainstLoopAt`, `g409`.
