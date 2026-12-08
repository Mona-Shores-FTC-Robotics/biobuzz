#!/usr/bin/env python3
"""Writes the Java simulator's step times into TeamCode/autos/timing.json.

The Visualizer's preview times a volley, a FLOWER pick and a GARDEN gather from timing.json. Its
shared facts are the team's estimates and measurements; this tool fills three sections so the
preview runs each Auto at the simulator's pace:

- "robots": what differs by robot (the simulator's designs "19429" and "20245", their feed
  rhythm): volleyS and spinUpS.
- "autos": which design each Auto was simulated as (the first folder's request decides).
- "autoFacts": what differs by Auto (where its FLOWER and GARDEN are): pickFlowerS and
  gardenGatherS, from that Auto's runs on its own design.

    git fetch origin sim-results
    python3 tools/sim-timing/sim_timing.py r-no-cross/<commit> [more <auto>/<commit> folders]
    python3 tools/sim-timing/sim_timing.py TeamCode/build/local-sim/r-solo/<stamp> [...]

Each folder is a "Simulate Auto" run on the sim-results branch, or a local run of
tools/simulate-auto/simulate_auto.py (a folder on disk, its Auto the folder under local-sim/). Every run in it, every entry and
seed, is read: a robot's design is the request's "design" for our Auto and "partnerDesign" for
the partner's. A step's time is from its start to the robot's next step start in the run's
timeline (the same moments the simulator's log shows).

- volleyS: a LaunchAll or LaunchAllAimed that is not the robot's first launch (launcher at speed).
- spinUpS: from SpinUp (0 s) to the end of the first volley, less volleyS: when the wheels let
  the first volley start, as the preview counts it. Only a first volley no wait came before
  (a robot that waits for a TIP first has its wheels up long before it fires).
- pickFlowerS, gardenGatherS: the PickFlower and GardenGather steps, per Auto.

Medians, rounded to 0.05 s. Shared facts and every note the team wrote are kept, and so is any fact
in these sections whose source starts with "measured" (a robot's log beats the simulator): it is
reported, not overwritten. Delete it from timing.json to take the simulator's again.
"""
import json
import re
import statistics
import subprocess
import sys
from pathlib import Path

REF = "origin/sim-results"
TIMING = Path(__file__).resolve().parents[2] / "TeamCode" / "autos" / "timing.json"
START = re.compile(r"^\s*(\d+\.\d+) (command|path|wait|parking) (\S+)")


def git(*args):
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout


def results(folder):
    local = Path(folder)
    if local.is_dir():
        auto = local.resolve().parent.name
        for path in sorted(local.rglob("result.json")):
            r = json.loads(path.read_text())
            if not r.get("auto"):
                r["auto"] = auto
            yield r
        return
    for name in git("ls-tree", "-r", "--name-only", REF, folder + "/").split():
        if name.endswith("/result.json"):
            yield json.loads(git("show", f"{REF}:{name}"))


def steps(timeline):
    """(start, kind, name, seconds to the next step start) for each step."""
    starts = []
    for line in timeline:
        m = START.match(line)
        if m and "timed out" not in line and "not starting" not in line:
            starts.append((float(m.group(1)), m.group(2), m.group(3)))
    out = []
    for i, (t, kind, name) in enumerate(starts):
        nxt = next((s[0] for s in starts[i + 1:] if s[0] > t + 1e-6), None)
        if nxt is not None:
            out.append((t, kind, name, nxt - t))
    return out


def collect(folders):
    times = {}
    autos = {}
    places = {}
    for folder in folders:
        for r in results(folder):
            ours, partner = r.get("design"), r.get("partnerDesign") or r.get("design")
            our_auto = r.get("auto")
            for run in r.get("runs", []):
                for robot in run.get("robots", []):
                    design = ours if robot["auto"] == our_auto else partner
                    if not design:
                        continue
                    t = times.setdefault(design, {k: [] for k in ("volleyS", "firstVolleyEnd", "firstVolleyDrive")})
                    first = True
                    waited = False
                    ran = steps(robot["timeline"])
                    if not any(kind == "command" and name != "SpinUp" for _, kind, name, _ in ran):
                        continue  # a still partner
                    autos.setdefault(robot["auto"], design)
                    place = places.setdefault((robot["auto"], design), {"pickFlowerS": [], "gardenGatherS": []})
                    for start, kind, name, seconds in ran:
                        if kind == "wait":
                            waited = True
                        if kind != "command":
                            continue
                        if name in ("LaunchAll", "LaunchAllAimed"):
                            if first and not waited:
                                # Only a first volley nothing waited for times the wheels.
                                t["firstVolleyEnd"].append(start + seconds)
                                t["firstVolleyDrive"].append(start)
                                first = False
                            else:
                                t["volleyS"].append(seconds)
                        elif name == "PickFlower":
                            place["pickFlowerS"].append(seconds)
                        elif name == "GardenGather":
                            place["gardenGatherS"].append(seconds)
    return times, autos, places


def measured(facts, fact):
    """Whether the team measured this fact on the robot (its source says so): keep it."""
    return str(facts.get(fact, {}).get("source", "")).startswith("measured")


def r05(x):
    return round(round(x / 0.05) * 0.05, 2)


def main(folders):
    times, autos, places = collect(folders)
    data = json.loads(TIMING.read_text())
    robots = data.setdefault("robots", {})
    source = "Java simulator, " + ", ".join(
        "local " + "/".join(Path(f).parts[-2:]) if Path(f).is_dir() else f for f in folders)
    for design, t in sorted(times.items()):
        facts = robots.setdefault(design, {})
        def put(fact, values, note):
            if values and measured(facts, fact):
                print(f"{design} {fact}: kept the measured {facts[fact]['value']} "
                      f"(the simulator's {r05(statistics.median(values))})")
            elif values:
                facts[fact] = {"value": r05(statistics.median(values)), "source": source,
                               "note": f"{note}; median of {len(values)}."}
        put("volleyS", t["volleyS"], "LaunchAll / LaunchAllAimed step after the first, launcher at speed")
        if t["firstVolleyEnd"] and "volleyS" in facts:
            # From SpinUp at 0 s: the first volley ends at firstVolleyEnd; it would have ended at
            # max(drive, spinUpS) + volleyS, so the wait for the wheels is what is left over.
            end = statistics.median(t["firstVolleyEnd"])
            drive = statistics.median(t["firstVolleyDrive"])
            spin = max(0.0, end - facts["volleyS"]["value"])
            if measured(facts, "spinUpS"):
                print(f"{design} spinUpS: kept the measured {facts['spinUpS']['value']} (the simulator's {r05(spin)})")
            else:
                facts["spinUpS"] = {"value": r05(spin), "source": source,
                                    "note": f"SpinUp to the first volley's feed: it ended {end:.2f} s in, after a {drive:.2f} s drive; median."}
    data.setdefault("autos", {}).update(autos)
    auto_facts = data.setdefault("autoFacts", {})
    for (auto, design), t in sorted(places.items()):
        if data["autos"].get(auto) != design:
            continue
        facts = auto_facts.setdefault(auto, {})
        for fact, note in (("pickFlowerS", "PickFlower step"), ("gardenGatherS", "GardenGather step")):
            if t[fact] and measured(facts, fact):
                print(f"{auto} {fact}: kept the measured {facts[fact]['value']}")
            elif t[fact]:
                facts[fact] = {"value": r05(statistics.median(t[fact])), "source": source + f", as {design}",
                               "note": f"{note}; median of {len(t[fact])}."}
    TIMING.write_text(json.dumps(data, indent=2) + "\n")
    for design, facts in sorted(robots.items()):
        print(design, {k: v["value"] for k, v in facts.items()})
    print("autos", data["autos"])
    for auto, facts in sorted(data["autoFacts"].items()):
        print(auto, {k: v["value"] for k, v in facts.items()})


if __name__ == "__main__":
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    main(sys.argv[1:])
