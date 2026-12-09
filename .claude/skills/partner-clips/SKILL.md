---
name: partner-clips
description: Cut every division team's AUTO from the FiM stream videos, read partner timings off the clips (start side, first and last ball, TIP seen, leaves, park), have a student confirm them, write them to TeamCode/autos/partner-timings.json, and make one-page partner briefs. Use for "cut the partner clips", "the match list is out", "do our partners", "partner timings", "partner brief", "clip the division", "what does team N do in AUTO", "when does their last ball leave". Runs on the mentor's Windows laptop, not in a cloud session.
---

# Partner clips: AUTO video and timings for every partner

The tool is `tools/partner-clips/clips.py` (its README says what each step writes). Run it from the
biobuzz checkout with `py -3` (or `python`) on the mentor's laptop. Everything big lives in the work folder,
`%USERPROFILE%\BIOBUZZ-Clips`, never in the repo. The mentor should not have to do anything but say go:
run the steps, report progress in a line or two, and only ask when something below says to.

## 0. Before the first run

- `py -3 --version` works (3.8+). If not: `winget install Python.Python.3.12`, no admin needed.
- The BIOBUZZ Replay setup has run (`%LOCALAPPDATA%\BIOBUZZ-Replay\tools` has `ffmpeg.exe`, `yt-dlp.exe`,
  `deno.exe`). If not, give the mentor the one line from `tools/advantagescope/replay/README.md` step 1.
- Free disk: about 5 MB per clip, 1 to 2 GB for the division. The probes stream from YouTube and keep nothing.

## 1. Index (a minute or two)

```
py -3 tools/partner-clips/clips.py index
```

Every team in our two divisions (FTCScout, `USMINWCMPMC` Marie Curie with 20245, `USMINWCMPWF` Woodie Flowers with 19429; `index --event CODE` for one), its latest event and every match there, qualifiers and playoffs;
the event's YouTube streams (FiM AV's page, or FTCScout's link). Once our qual schedule is on FTCScout, the same
command puts our partners first and remembers our matches with them; run it again when the schedule appears.
A match list from a person instead: `--partners 5290,11531,...` in our match order. For partners only,
`--partner-events all` also clips their earlier events.

An event with no stream listed (OCCRA League Tournament, Dec 2026): ask the mentor once for its YouTube link and
put it in `streams-override.json` in the work folder: `{"USMIOCLT": ["https://www.youtube.com/watch?v=..."]}`.

## 2. Cut (long: start it in the background)

```
py -3 tools/partner-clips/clips.py cut
```

Order: our partners' matches first (playoffs first), then the rest. It can be stopped and started again; finished
clips are kept. Each clip is `clips\<EVENT>\<match>_red-<a>-<b>_blue-<c>-<d>.mp4`, from 3 s before the AUTO buzzer
to 40 s after, so **match time = clip time - 3**. `--team N` or `--event CODE` to do one first; `status` to see
where it is.

How AUTO is found: the scoreboard's transition hand (AUTO's end) appears 30.45 s after the field's start, found
by the replay tool's template. FTCScout's start time says where to look; a hand counts only when its
neighbouring matches' hands line up at the same offset, because the stream's clock drifts and a stream that
stalls loses the stall (Fruitport's VOD was an hour early by the afternoon).

When it says "no scoreboard hand lined up" or a clip turns out to be the wrong match:
- YouTube asks to sign in / "not a bot": `cut --cookies edge` (or `chrome`).
- Find the match by hand: run `frames` on a neighbouring clip, or open the stream at the time printed, find
  the moment the scoreboard shows 2:30 and starts counting, and put it in `fix.json` in the work folder:
  `{"USMIFRQ2 Q-12": "1:30:09.4"}` (stream time of the AUTO start). Then `cut --event USMIFRQ2 --again`.

## 3. Read the timings (you, Claude)

```
py -3 tools/partner-clips/clips.py sheets
py -3 tools/partner-clips/clips.py todo --limit 20
```

`sheets` makes three pictures per clip in `sheets\<EVENT>\`: tiles row by row, the first at match second
`from`, one every `every` s (0 to 10 s every 0.5; 10 to 30 s every 1; 30 to 40 s every 1). Read them, then
zoom where a time matters:

```
py -3 tools/partner-clips/clips.py frames USMIFRQ2 M-10 --from 3 --to 6.5 --step 0.25 --crop 0.05,0,0.7,0.78
```

(`--crop x,y,w,h` as fractions of the frame; `0.05,0,0.7,0.78` is the field without the scoreboard. Steps of
0.1 to 0.25 s for a ball or a settle.)

**Partners first.** `todo` lists them first. Read every partner match fully. For the rest of the division, a
first pass is enough: side, shoots, last ball, TIP, park, mostly `estimated`.

For each team in each clip:
1. **Right match?** The overlay's top bar names the event and the match (for example "Playoff Match 10")
   and lists both alliances' team numbers. If it is not this match, write nothing for it and add the match to
   `fix.json` work (step 2).
2. **Which robot is it?** Team numbers are on the robots' sides; the alliance's colour is on its flag or
   bumpers. Station 1 / 2 is not a place on the field. If you cannot tell the two robots of an alliance apart,
   say so in `odd`, set `side` to null and give only the alliance's TIP time.
3. **Words and moments** are `TeamCode/autos/timing-terms.md`'s and `doc/partner-autos-belding-fruitport.md`'s:
   left start is on the scoring-table wall in front of the LEFT CELL; the RIGHT CELL is up at the start.
   - `firstBallS`, `lastBallS`: the ball leaves its launcher (moment 4 for the last). A ball first seen in the
     air at t left about 0.1 to 0.2 s before; landing is 0.6 to 0.75 s after it left.
   - `tipSeenS`: the CELL is **up and still** (moment 7, "settled"). Never the moment it starts to swing: the
     rocker creeps for 1 to 3 s first. Cross-check: the alliance's TIP count on the scoreboard (the small
     number left of its score) goes up and its score jumps 20 at about that moment.
   - `leavesS`: first moves off its start. `parkedS`: stops for good where it parks; `parkSpot` in the words of
     the partner doc (LOADING ZONE, corner, alliance wall, under HIVE, behind LEFT CELL, start).
   - `odd`: broke down, crossed, hit someone, never moved, the camera was off it.
4. **Quality per time:** `seen` only when the moment itself is visible in a frame at 0.25 s or finer;
   otherwise `estimated` (hidden, between coarse tiles, off camera). Leave a time null rather than guess wildly.

Write the rows to `proposed.json` in the work folder (keep the rows already there; one per team per match):

```json
{"rows": [{"event": "USMIFRQ2", "match": "M-10", "team": 10255, "alliance": "red", "station": 1,
  "side": "L", "shoots": "yes", "balls": 4, "firstBallS": 4.3, "lastBallS": 4.7, "tipSeenS": null, "tipCell": null,
  "leavesS": 15.5, "parkSpot": "behind LEFT CELL", "parkedS": 17.2, "odd": null,
  "q": {"firstBallS": "seen", "lastBallS": "seen", "leavesS": "seen", "parkedS": "estimated"},
  "by": "claude", "status": "proposed"}]}
```

Then `py -3 tools/partner-clips/clips.py check` must report 0 problems.

## 4. A student confirms

```
py -3 tools/partner-clips/clips.py review
```

Open `review.html` in the work folder (Edge or Chrome; works offline). A student types initials, checks each
team-match against the video (frame keys `,` `.`, `J` `L` for a second, "= now" sets a time from the video),
ticks "the scoreboard shows this match", and presses Confirm; then **Save file**. The saved
`partner-timings-reviewed-*.json` can stay in Downloads. Several students can split the list and each save a file.

## 5. Into biobuzz

```
py -3 tools/partner-clips/clips.py publish
```

Takes every confirmed row (from the work folder and Downloads) into `TeamCode/autos/partner-timings.json`, and
each team's summary into `states-partners.json` as `timings` (`tools/states-scout/build.py` keeps it on a
rebuild). Commit both on a branch and open a PR as the repo's rules say; the Visualizer reads biobuzz master.

## 6. Briefs

```
py -3 tools/partner-clips/clips.py brief
```

`briefs\index.html`: one page per partner (every division team until our schedule is out), with our matches
with them, its timing summary, our plan and the questions to ask (from `states-partners.json`), every match's
times, and the clips. Unconfirmed rows show "not checked". The work folder copies to a USB stick or the team
Drive whole and opens offline.

## When the match list comes out (Midland)

1. `index` (our partners now come first), 2. `cut` (only what is missing), 3. read the partners' clips,
4. `review` for a student, 5. `publish`, 6. `brief`. Report which partners have no video and why.
