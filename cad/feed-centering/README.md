# Launch guide (feed centring)

The printed guide each side of the launcher's vertical feed column, between the feeder wheels and the flywheels.
**Read `DESIGN.md`**: the engineering report, with the recommendation, the review of v4, the v3/v4/v5 comparison, the
leaf analysis, printing, installation, and the assumptions and risks.

In short:

- **On the robot: v3**, `nectar_launch_guide_v3.stl` / `.3mf` / `.step` (as of commit `8810d8a`, the bottom raised 1.5 mm clear of the channels below), with no leaves. Keep it for the State Championship.
- **`launch_guide_v5`**: the competition guide for the next time the guide comes off: rigid, no leaves, a 95 mm bore
  reached at z 100 so a NECTAR is within ±1.8 mm when the flywheels grab it. Two per robot, one each side (one part,
  turned half a turn).
- **`launch_guide_v5_leaf_test`** with **`pollen_leaf_v5_1p0mm`** / **`1p2mm`**: POLLEN leaves, **bench test only**. The
  leaf model shows no leaf design centres a moving POLLEN to the ±3 mm a hood would like without costing NECTAR margin.
- **v4: do not build.** Its leaves would likely stop a NECTAR in the column (DESIGN, section 3).

| File | What |
|---|---|
| `geometry.py` | every dimension, and the funnel's and leaf's profiles |
| `parts.py` | builds the guides and leaves: STEP in the launcher assembly's coordinates (insert at origin), STL and 3MF oriented to print, every mesh checked watertight |
| `verify.py` | the CAD checks: complete-sphere ball clearances and play, the leaf lock, the screws, and (given the launcher export) every part of the robot near either guide |
| `leaf_model.py` | the leaf as a curved beam, and a ball moving between two leaves |
| `drawings.py` | the sections, renders and plots in DESIGN |
| `nectar_launch_guide_v2_source.step` | v2, cut from the launcher export, that v3 and v5 are built on |

```
pip install cadquery scipy numpy trimesh networkx matplotlib
python3 parts.py && python3 verify.py && python3 leaf_model.py
```
