# Drive coach checklist

One page for the drive coach, per match. Each line is here because it cost points at the Belding
Qualifier (7 Nov 2026); the evidence is in the Belding Fix List (`tools/match-review/videos.json`,
`fixlist`) and `doc/belding-auto-review.md`. Controls are not listed here: the Driver Station's
Controls page and the printed cheat sheet are the only place for those.

## In the queue, with the partner

- [ ] **At States: R-Solo, unless the partner is a verified right-side tipper** (mentor, 26 Nov 2026). Ask the
      partner: "Start LEFT. Be off your start by 8 seconds. Don't stop along the scoring-table wall. Park at the
      scoring-table end of the LOADING ZONE, in the corner." (In the simulator a partner leaving at 9 s is hit at
      10.5 s, and one stopping a tile along that wall at 10.9 s.) They need not park late: parked at the top of
      the LOADING ZONE by 3 s, or still in the corner, R-Solo tips twice in 120 of 120 (simulator, Fruitport
      calibration, NECTAR ON, 1 Dec 2026). They must not park at the zone's HIVE end: R-Solo parks there
      (`RIGHT_PARK_WALL`, #763) and our human player rolls the NECTAR from there (hit at about 25.6 s, no NECTAR).
      If they must, note it and tell the mentor. Only a partner seen on
      video starting RIGHT and tipping (our videos, or marked at Midland on the States Partner Lookup page,
      `tools/states-scout/README.md`) gets L-NoCross; FTCScout scores and the partner's own word never count.
      Look the partner up: the page gives our Auto, its INIT settings and the questions to ask.
- [ ] **A right-side tipper: ask first whether they will start LEFT instead** (mentor, 1 Dec 2026). "Would you
      start LEFT instead, skip your preloads, be off your start by 8 s and park at the scoring-table end of the
      LOADING ZONE? Then we run R-Solo, which tips both CELLs on its own." Yes: R-Solo, with the ask above.
      Only if they insist on starting RIGHT and tipping: L-NoCross, with the 12 s ask below. R-Solo tips twice in
      120 of 120; L-NoCross beside a tipper that keeps our release mark clear, 99 (their last shot at 2 s) or 76
      (at 5 s), and 78 or 66 if it parks on the mark.
- [ ] **Ask the partner when their last preload leaves**, in seconds after the start. Take their
      slowest honest answer. It is the one number we ask a partner.
- [ ] **Agree who parks where**: R- Autos end on `RIGHT_PARK`, L-NoCross on `LEFT_PARK`. If the
      partner's Auto parks on ours, ask them to take the other.
- [ ] **L-NoCross: keep the partner off our human player's release mark until 12 s.**
      Ask: "Our human player rolls a NECTAR from the LOADING ZONE's HIVE end until 12 s. After your shot, wait
      along the wall beside the HIVE, a tile short of the LOADING ZONE, and park in the zone only after 12 s."
      (In the simulator a partner parked on the mark by 5 s means no roll: 2+ TIPs in 78 of 120 instead of 99
      when its last shot leaves at 2 s. Entering at 10 s or later costs nothing.) If they won't, L-NoCross still
      runs; no NECTAR comes, and it fires the SCORING FLOWER's four without it.
- [ ] **Plan on 8 POLLEN weights to TIP a CELL, not 7.** Belding's Field 1 tipped at about 7 and
      Field 2 at about 8.

## On the field, before the match

- [ ] Robot on the marks (wall and seam), never placed by the camera.
- [ ] Both gamepads assigned: no `Gamepad 2 (operator) not assigned` on the Driver Station.
- [ ] **A left-side Auto (L-NoCross): ask the partner "do you shoot your preloads right at the start?"**
      Yes: touch nothing; the Driver Station reads "waiting for TIP 1 until 9 s". Later: gamepad 1
      D-pad right, a second a press, to 6 s after the second they say they shoot. They don't shoot: D-pad left
      to 0, so the robot does not wait. Left on the default at Belding, the wait timed out 3 times.
- [ ] **L-NoCross: ask the partner "if your preloads miss, do you shoot at that CELL again?"**
      No, or not sure: touch nothing; the row reads `if no TIP 1: CROSS AND FIX IT` (L crosses under the
      HIVE and fixes TIP 1). Yes, or the partner is our R-NoCross: D-pad down to the `if no TIP 1` row,
      right once, `if no TIP 1: WAIT FOR PARTNER FIX` (L stays home and waits for the LEFT CELL until 23 s).
- [ ] **R-NoCross: play it safe, or fix it and risk contact?** It reads `if no TIP 2: WAIT FOR
      PARTNER` (safe: R stays home, waits for the partner's TIP 2 until 23 s, parks). To fix a
      TIP 2 the partner leaves one piece short: D-pad down, right once, `if no TIP 2: CROSS AND
      FIX IT`. At 20 s R then drives the wall side to the left end, puts its four in the LEFT CELL
      if it is still up, and parks on `RIGHT_PARK`, beside a partner on `LEFT_PARK`. Ask the
      partner where it parks and when; one in that lane, or still there after 20 s, means stay safe.
      **Beside our own L-NoCross: always WAIT FOR PARTNER** (mentor, 4 Dec 2026). L fixes a missed TIP 2 itself with
      NECTAR and stands on `NECTAR_LEFT_CATCH`, where R's fix would drive (`LEFT_AUTO_OFFSET`), until about 28 s; in the
      simulator R on CROSS AND FIX IT hit it in 4 to 5 runs of 5. CROSS AND FIX IT is for a partner that cannot fix its own TIP 2.
- [ ] **NECTAR: OFF or ON?** R-Solo, L-NoCross, R-LeftUnderHive, L-RightUnderHive and both Clockwise halves have
      a `NECTAR` row on the INIT menu, `OFF` by default (mentor, 29 Nov 2026): the Auto runs POLLEN only, with no
      light for the human player and no wait for a roll, and the intake spits out **both** NECTAR colours for the
      whole match (the TeleOp after the Auto takes the same choice; holding Triangle to start fresh, or a TeleOp with
      no Auto before it, goes back to POLLEN only). Turn it `ON` (D-pad down to the row, right once) only once
      the NECTAR transfer has worked on this robot, and tell the human player to roll. On a pair, set each half for
      its own robot.
- [ ] **L-NoCross, R-NoCross: Endgame, TIPS FIRST or PARK FIRST?** The paired three-TIP Autos
      (R-/L-RightUnderHive, R-/L-LeftUnderHiveGarden, R-/L-Clockwise, mentor, 28 Nov 2026) and R-Solo (mentor, 7 Dec
      2026: parked by 23.6 s in every simulated case, so both picks ran the same) have no Endgame row and always
      run TIPS FIRST: nothing to set there. On the NoCross pair the last row of the INIT menu reads
      `Endgame: TIPS FIRST`, the default (mentor, 27 Nov 2026). That fires a late volley whose last ball is
      out by 30 s even if the park is lost: a TIP is 20 points. PARK FIRST (D-pad down to the row, right
      once) keeps AUTO PARK (5 points, and it decides the SWARM RP whenever a partner misses its LEAVE or
      its end-of-match PARK) and fires a late volley only if the park still fits after it. Choose:
      - **Quals: PARK FIRST** when the partner has no Auto, or its Auto does not both LEAVE and PARK every
        time: then our park may decide SWARM. Otherwise leave TIPS FIRST.
      - **Playoffs (no ranking points): TIPS FIRST**; the park is only 5 points.
      - A fast left partner (its second volley in by about 14 s, as 10255's was at Fruitport) is where TIPS
        FIRST pays: R-NoCross then goes back to the GARDEN for a third TIP (simulator, 27 Nov 2026).
      What is at stake in a qualification match (manual TU10 Tables 10-2, 10-3; Team Update 10, 19 Nov 2026:
      the State Championship's thresholds are the qualifiers'): win 3 RP, tie 1; SWARM 1 RP at 16 LEAVE + PARK
      points for the alliance (both LEAVEs and both end PARKs make exactly 16); POLLINATOR 1 and 2, 1 RP each,
      at 4 and 7 TIPs in the match. Playoffs award no RPs (§13.7).
      In the simulator at Belding's shot rates (27 Nov 2026, 10 runs a case) the two picks scored the same
      for R-Solo and the NoCross pair; beside R-ShootPreloadsPark TIPS FIRST was 1 point ahead and lost the
      park in 2 of 10. Beside a fast L (TIP 2 by about 18 s) it scored 68–71 against 56.
- [ ] No amber or red line on the Match page; the light shows our alliance, steady. **White flashing means
      don't press PLAY yet:** the turret is still sweeping for its mark (up to about 10 s after INIT; the
      Turret line says "wait before PLAY"), or the Driver Station has a warning to read. If the match starts
      anyway, press PLAY: the turret zeroes where it stands and re-zeroes as it crosses its magnet.

## At the start

- [ ] **The driver presses PLAY on the field's start signal; the coach calls it.** At Belding our
      Autos started 1–4 s late in the playoffs, so our 30 s ran past the field's: it cost the
      AUTO PARK in M-7.

## During TeleOp

- [ ] **"Pinpoint lost" on the Match page:** call "drive by hand". The FLOWER pick stays refused
      for the rest of the match (only a restart clears it), so one refused press is the last one.
      Square still faces the HIVE by the camera and shoots on its range (with the Fruitport controls switched on in Panels,
      Square shoots 360° instead). Restart the robot after the match.
- [ ] **At most one of the two robots on FLOWERS, and only in the last 30 s.** Not from Belding:
      it is the NCSSM simulator's lesson 4 (`doc/other-biobuzz-repos.md` § 10). Two robots on
      FLOWERS for the last minute was its worst plan tested (−68 points). The one exception is a
      partner that can't score reliably: ask them to defend, or at least to stay off our launch
      spot and our pieces (its defense section).

## Right after the match

- [ ] **Check our AUTO PARK and LEAVE marks on the scoreboard** before leaving the field. If a
      park we made is not marked, go to the question box at once, while it can still be fixed.
      Both Belding misscores were AUTO PARK calls (Q-4, M-7).
- [ ] **A HIVE that tipped early or held too long:** note the match and report it at the question
      box.
- [ ] Restart the robot if the Pinpoint was lost. Swap the battery.
