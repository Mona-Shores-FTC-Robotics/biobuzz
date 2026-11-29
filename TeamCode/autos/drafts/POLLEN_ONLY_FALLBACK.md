# POLLEN-only fallback (branch `auto/pollen-only-fallback`, 29 Nov 2026)

The six NECTAR Autos with the NECTAR steps taken out (CallNectar, CatchNectar holds, NectarIn checks,
LaunchOneAimed). Everything else stays as on master's version. Drafts only: no OpMode, master untouched.

**Sim setup.** Java simulator, Fruitport calibration. The drafts run on `real robot, POLLEN only`.
Master's NECTAR versions run on `real robot` with their own NECTAR rolls. Seeds 1-60 for the realistic
case, 1-10 for best case. Partner lists are each Auto's curated ones, minus the NECTAR-only cases.
"TIPs" means TIPs by 38 s. "Last ball" is the median time the last piece left. Requests:
`TeamCode/sim-requests/*-pollen-only.json`.

## Per Auto

- **R-Solo** (`r-solo-pollen-only.pp`). This is master's R-Solo before #799/#803: after the SCORING
  FLOWER, back to `LEFT_AUTO_HIVE`, LaunchAll locked, park. No other change since then.
  - Realistic: 2 TIPs in 42 of 60 (master 57).
  - Best case: 2 TIPs in 10 of 10 (same as master).
  - Parks in all runs. Last ball 22.9 s (master 23.4), parked 25.3 s (26.0).
  - Risk: the NECTAR was TIP 2's 9th piece, and without it a miss leaves LEFT short. The freed 0.7 s
    is too little for another pickup.
- **L-NoCross** (`l-no-cross-pollen-only.pp`). Keeps master's `L_NOCROSS_OBSERVE` cycle. The
  NECTAR_LEFT_CATCH turn and hold are gone, so the preloads fire turret-aimed from
  `L_NOCROSS_OBSERVE` (where the SCORING FLOWER load already fires from). Both route choices and the
  9 s wait are unchanged.
  - Results equal to or slightly better than master, e.g. partner hits at 2 s: 2 TIPs in 42 of 60
    (master 40); at 5 s: 33 (31).
  - Last ball about 3.5 s earlier (15.2 vs 18.9 s). Parks and contacts are the same as master's.
  - Risk: the first volley is now aimed, not locked. An aimed shot won't fire without a referenced
    pose.
- **R-LeftUnderHive** (`r-left-under-hive-pollen-only.pp`, beside master's L-LeftUnderHive). This is
  pre-#807 R: LaunchAll locked at `LEFT_AUTO_OFFSET`. Keeps master's 16 s "LEFT volley done" check.
  - Pair: 3 TIPs in 28 of 60 (master 39). 2+ TIPs in 58 (58).
  - L's preloads miss: 2 TIPs in 34 (55).
  - Best case: 3 TIPs in 10 of 10, same as master.
  - Last ball 24.1 s (25.1). Everyone parked. One contact in 60 with L 20% slow (21.0 s).
- **L-RightUnderHive** (`l-right-under-hive-pollen-only.pp`, beside master's R-RightUnderHive).
  Preloads LaunchAll locked at `LEFT_AUTO_OFFSET` (as pre-#792), then down the lane. The WALL FLOWER
  volley is LaunchAll locked at `RIGHT_AUTO_OFFSET`, with no turn to NECTAR_RIGHT_CATCH.
  - Kept from master: #793 (no FLOWER row) and the late-TIP-1 "RIGHT up by 22.4 s" branch.
  - When TIP 2 came, L still parks at `L_WALL_PARK`, because master's R then parks at `LEFT_PARK`.
  - Pair: 3 TIPs in 27 of 60 (master 45). 2+ TIPs in 59 (59).
  - Single-volley misses: 2+ TIPs in about 36-38 (master 53-55).
  - Best case: 3 TIPs in 10 of 10.
  - Last ball 22.2 s (24.1). L parks in all runs. Contacts are the same as master's (1 at 24.9 s).
  - With R 20% slow, R parks in 22 of 60 (master 7).
- **R-Clockwise + L-Clockwise** (`r-/l-clockwise-pollen-only.pp`, a pair). Master's pair minus
  CallNectar and the two NECTAR holds.
  - Both still turn onto NECTAR_LEFT/RIGHT_CATCH and fire LaunchAllAimed there.
  - I tried the pre-NECTAR version first (R firing from `LEFT_AUTO_HIVE`). R touched L at about
    12.5 s, in 10 of 10 best-case GARDEN runs with L slow, so I dropped it.
  - Best case: 3 TIPs in 10 of 10 (master 9). With R slow: 9 (master 2 on WALL FLOWER).
  - Realistic, WALL FLOWER: 3 TIPs in 13 of 60 (master 27). 2+ TIPs in 57 (57).
  - Realistic, GARDEN: 3 TIPs in 13 (master 19).
  - L's preloads miss: 2 TIPs in 33 (54).
  - Everyone parked except 1 of 60 (GARDEN, L slow).
  - Risk: a new contact in about 1 of 60 at 22.0 s in most cases, where master has 0-1 at 23.3 s.
    Check it on the Auto Match Planning page before running.

**Summary.** Without NECTAR, every Auto keeps its best case. In the realistic case, the
volley-miss cases lose 15-20 runs in 60 on the TIP that NECTAR used to top up. L-NoCross is the
exception: it is as good as master.

## Swapping one in

1. Open the draft in the Visualizer.
2. Rename the export to the master name (e.g. `R-Solo`).
3. Save it as `TeamCode/autos/<name>.pp`. This regenerates `<Name>Auto.java`.
4. Delete the draft's `.pp`, its `*PollenOnlyAuto.java` and its sim request.
5. Drop `humanAimRolls` from the master sim request.

A pair swaps both halves together. The drafts were saved with the Visualizer's `scripts/save-auto.mjs`.
`testDebugUnitTest` passes (1472 tests).
