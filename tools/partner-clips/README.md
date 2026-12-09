# Partner clips

AUTO clips of every team in both our States divisions (`USMINWCMPMC` Marie Curie, 20245's; `USMINWCMPWF` Woodie Flowers, 19429's), cut from the FiM stream videos, with timings
read off them and confirmed by a student: start side, first and last ball, TIP seen (CELL settled), leaves,
park. For showing partners real evidence and agreeing times. Runs on the mentor's laptop with Claude Code; the
procedure, including how timings are read, is the `partner-clips` skill (`.claude/skills/partner-clips/SKILL.md`).

```
py -3 tools/partner-clips/clips.py index     # teams, latest events, matches, streams  -> index.json
py -3 tools/partner-clips/clips.py cut       # AUTO only, -3 to +40 s                   -> clips\<EVENT>\*.mp4, clips.json
py -3 tools/partner-clips/clips.py sheets    # frame sheets to read                     -> sheets\
py -3 tools/partner-clips/clips.py frames EVENT MATCH --from S --to S [--step S] [--crop x,y,w,h]
py -3 tools/partner-clips/clips.py todo      # what is still to read
py -3 tools/partner-clips/clips.py check     # validates proposed.json (Claude's readings)
py -3 tools/partner-clips/clips.py review    # review.html: a student confirms against the video
py -3 tools/partner-clips/clips.py publish   # confirmed rows -> TeamCode/autos/partner-timings.json (+ states-partners.json "timings")
py -3 tools/partner-clips/clips.py brief     # briefs\<team>.html, one page per partner
py -3 tools/partner-clips/clips.py status
```

Work folder: `%USERPROFILE%\BIOBUZZ-Clips` (`--work` or `BIOBUZZ_CLIPS` to move it). Standard-library Python
3.8+; ffmpeg, yt-dlp and Deno from the BIOBUZZ Replay setup (`tools/advantagescope/replay`), else from PATH.

| File in the work folder | Written by | What |
|---|---|---|
| `index.json` | index | Division teams, our schedule and partners (once on FTCScout), each team's latest event, its matches, the event's streams, the cut order |
| `streams-override.json` | a person | `{"EVENT": ["youtube url", ...]}` for an event with no stream on FiM AV or FTCScout |
| `fix.json` | a person | `{"EVENT MATCH": "h:mm:ss.s"}`, a match's AUTO start in its stream, when the hand search fails |
| `clips.json` | cut | Every clip: file, stream, where AUTO was found and how; also by team |
| `proposed.json` | Claude | Timings read off the clips (format: `timings.py`) |
| `review.html` | review | Offline review page; its Save file writes `partner-timings-reviewed-*.json` |
| `briefs/` | brief | One page per partner, and an index |

**Where AUTO is in the stream.** FTCScout's match start time minus the stream's start (yt-dlp) says roughly
where; the scoreboard's transition hand, which appears as AUTO ends, says exactly: AUTO start = hand - 30.45 s
(measured at Belding; `tools/match-review`). The hand is matched at 14x12 pixels, so the 480p stream used for
searching works as well as 720p (Fruitport Q-2: the same frame at 720p, 360p and 240p). Keyframes are scanned
first, then 18 s around each hit at 15 frames a second. A hand counts only when hands of neighbouring matches
line up at the same offset: matches run on a near-regular cycle, and a stream that stalls drops the stall from
its video, so the hand nearest the clock's guess can be another match's. Tested on Fruitport's real match
times with the VOD losing 50 minutes over lunch and 2 more later: every match found, none wrong, in 25 runs.

**Times** are field AUTO seconds from the buzzer (scoreboard 2:30), never a robot's PLAY clock. A clip's second
t is match second t - 3.

**Measured here (7 Dec 2026):** the index, hand finder, cut, sheets, review page, publish and brief on Fruitport
footage from the team Drive. Not yet run: anything through YouTube itself (a cloud session is refused by
YouTube), so the first `cut` on the laptop is the test of yt-dlp's URLs and seeking.
