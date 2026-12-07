# Printed parts on the robots: what to print

The printed parts on both competition robots for States (7 Dec 2026, mentor), and where each one's files are.
Onshape's Robot assembly is out of date for some of these, so print from these files, not from Onshape.
Millimetres throughout. If a part loads tiny, it was read as inches: scale it by 25.4.

| Part | Files | Spares |
|---|---|---|
| Launcher hood K and its side plates | `cad/launcher-hood/` (K's 7 Dec reprint) | 2 hoods, 1 pair of plates |
| Launch guide v3 (no leaves) | `cad/feed-centering/nectar_launch_guide_v3.*` | 1 |
| Feed gate V3 | Only in the mentor's Onshape (the 2 Dec launcher export on Drive) | 1 |
| FLOWER poker, 1.7 in | `poker_f17.stl` / `.step` (here). It mounts on the intake's front channel and reaches 1.7 in ahead of the intake face, held by the front M4 screw (2 mm longer than the one already there) and one zip tie. PETG, 5 walls, 30%, support under the front lip only | 2 |
| FLOWER stick mountain | `mountain_wide_2in.stl` (here). The blade on the stick's 312 mm shaft, 201 x 51 x 15 mm; it is Onshape's `Flower Ramp`. PETG, 5 walls, 40%, no supports | 1 |
| FLOWER printed arm | `flower_arm.stl` / `.step` (here; its design is on `claude/flower-arms-take2`, `cad/flower-printed-arms/`) | 2 per robot; one spare set on hand (mentor, 7 Dec 2026) |
| Intake beam break rail saddle, bolted | `cad/rail-beam-clip/rail_saddle.*` (M4 screws into the goRAIL end's tapped holes); how it fits: `cad/rail-beam-clip/SADDLE.md`. Supports on, build plate only. Not the snap-on `rail_saddle_snap*` (retired, mentor, 7 Dec 2026) | 2 per robot |

Not marked as on the robots (mentor, 7 Dec 2026): check before printing. The gate beam's `cad/gate-beam/`, the
older rail clips in `cad/rail-beam-clip/`, `cad/corner-wheels/`, and the Feeder Ramp V4 and feeder guide V2 (Onshape only).

Print settings, unless a row says otherwise: PETG, 0.2 mm layers, 4 walls, 40% infill.
