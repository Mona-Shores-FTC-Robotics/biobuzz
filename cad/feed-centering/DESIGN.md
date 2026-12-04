# Launch guide v5: engineering report

FTC 2026–27, BIOBUZZ. The printed guide each side of the launcher's vertical feed column, between the feeder wheels
and the flywheels. This report answers the independent review of v4, says what v5 is and why, and states what is
known, what is estimated and what is not known. Every number in it is produced by a script in this folder
(`verify.py`, `leaf_model.py`); their outputs are in `checks/` in the package.

## 1. Recommendation

1. **For the State Championship, the robot keeps v3 (the guide on it now) and runs no leaves.** v3 is proven on the
   robot. v5's rigid guide improves NECTAR's centring at the flywheels' grab from about ±2.5 mm to ±1.8 mm and
   removes nothing that works; it is worth fitting when the guide is off for another reason, not worth a 2–4 hour
   swap on its own before States.
2. **Do not print or fit v4.** The leaf model below shows v4's leaves pressing a coasting NECTAR hard enough that it
   needs 2.8–4.7 m/s out of the feeders to reach the flywheels (0.75 m/s without leaves). The feed speed is not
   measured; from the CAD's motors and wheels it is probably 1.6–2.3 m/s. v4 would likely jam NECTAR in the column.
3. **The flexible POLLEN leaves do not deliver the ±3 mm the hood analysis hoped for**, in v4 or in any of 36 v5 leaf
   designs searched. The best (1.0 mm, `launch_guide_v5_leaf_test` with `pollen_leaf_v5_1p0mm`) reduces a large POLLEN
   offset by about a quarter and turns part of it into sideways speed, at a modest cost to NECTAR's margin. It is
   packaged as a **bench experiment only**, with a lock that needs no flexing plastic.
4. **The cheapest likely gain for POLLEN is upstream**: in the CAD the two feeder wheel stacks are 6.25 mm out of line
   across the lane (one 4.6 mm one way of the flywheels' centre, the other 1.65 mm the other). That is a systematic
   offset and a spin source before the ball reaches any guide. Measure it on the robot; spacers fix it.
5. **The measurement that decides the rest** is one slow-motion film (section 9): the feed speed, and POLLEN's actual
   offset at the flywheels and at hood height. Until it exists, design the hoods for POLLEN anywhere within about
   ±12 mm along the shot.

## 2. The review's findings, checked

| # | Finding | Verified against the CAD | v5 |
|---|---|---|---|
| 1 | v4's leaf root blocks protrude into the funnel | **True.** Complete-sphere clearance for a centred NECTAR at z 45–55: 1.4–1.8 mm with the blocks, 7.3–5.5 mm in v5. Worse than reported: the model also shows v4's leaves press a coasting NECTAR with up to 13 N each (centred) where they are stiff near the root | Root buried behind the funnel surface (a 1.3–1.4 mm lip in front), above the M4 screws; nothing rigid inside the nominal surface (0.0000 mm³). The leaf stays 1 mm behind the surface until z 95 |
| 2 | 95 mm bore | Agreed, with a caveat: v3 at 94 works on the robot, so 94 is not shown to rub. But v5's tight bore runs z 100–158 (58 mm) where v3's is mainly z 140–158; a NECTAR coasting with 1.3 mm a side over 40 more mm is the risk. The cost is 0.5 mm of NECTAR precision, small beside any hood's tolerance | 95 mm, reached at z 100 (before the grab at ~103). NECTAR ±1.8 mm |
| 3 | 70 mm leaf opening | The static argument holds, but statics is not the question (section 5). Dynamically the opening matters little; the leaf's stiffness where the ball meets it, and where that is, decide everything | 70.0 mm in the leaf test (the search's 70.5 was slightly better for NECTAR than 69.5, the same for POLLEN; 70.0 is between) |
| 4 | Keep 1.0 / 1.2 / 1.5 mm leaves | 1.5 mm dropped: about twice 1.2 mm's force on NECTAR, and it stalls POLLEN in more cases. 1.0 mm is the model's best, not 1.2 | 1.0 (start) and 1.2 |
| 5 | Snap catch fragile | Agreed (0.8 mm fin, 1.8 % strain each pass, debris if it breaks) | Drop-and-slide lock: nothing flexes (section 6) |
| 6 | `makeSphere` builds a half sphere | **True** (CadQuery 2.8, `angleDegrees1=0` by default). Every earlier ball check used upper hemispheres; the reviewer's corrected numbers reproduce exactly. v3 rechecked with complete spheres: still at least 1.30 mm everywhere | `verify.py` makes every ball with `full_sphere()`, which asserts the volume |
| 6 | Positive overlaps with U-channels | **Genuine, not artefacts**, but 0.049–0.051 mm deep: the channels' faces are at D 59.95, the guide's outer face at 60.00. Proof: moving the guide 0.1 mm away removes them (0.05 mm did too). v2 (and so v3 on the robot) has the same overlap with the upper channel. Not changed: the outer face is the print's bed face, and a 0.1 mm relief would lift the new section off the bed; 0.05 mm is below print tolerance | Same, documented |
| 6 | M4 screws | The export's two M4 × 10 screws overlap the guide by 4 mm: real. The fitting uses M4 × 6 (tip D 56.5), modelled: they thread into 5 mm pilots and clear the leaf slot by 1.1 and 1.6 mm | Checked in `verify.py` |
| 7 | 16 zero-area triangles per guide mesh | **True** for v4 (CadQuery's STL export) | Every mesh is cleaned and checked watertight before it is written; all 8 files: 0 zero-area triangles, watertight, consistent winding |
| 7 | 33 mm bridge, 0.15 mm slot clearance | See section 8 | |
| 8 | Hood: ±3 mm POLLEN would help all three hoods | The sensitivity is plausible; the leaves cannot provide it (section 5) | Section 10 |

Also found and fixed: a 0.05 mm hairline where the new section met v2's bore edge (now fused); v4's leaf tips would
have swung about 6 mm past their own pocket floor under a NECTAR (so v4's real forces were higher still).

## 3. v3, v4 and v5 compared

All from the scripts (complete spheres; leaf model as in section 5; ball speeds are assumptions, the comparison is like
for like).

| | v3 (on the robot) | v4 (not built) | **v5** (competition) | v5 leaf test, 1.0 mm (bench) |
|---|---|---|---|---|
| Bore at the flywheel midline | 94 | 94 | **95** | 95 |
| NECTAR play along D at its grab (z 103) | 2.46 mm | 1.37 | **1.80** | 1.89 |
| NECTAR play at the midline (z 150) | 1.29 | 1.29 | **1.80** | 1.80 |
| Rigid geometry inside the funnel | none | root blocks (NECTAR gap 1.3 mm at z 50) | **none** | none |
| POLLEN play along D at its grab (z 132), rigid guide | 11.5 | 12.3 | **11.9** | 12.9 (leaves act inside it) |
| NECTAR's minimum speed out of the feeders to reach the flywheels | 0.75 m/s | 2.8–4.7 | **0.75** | 1.01 |
| POLLEN's minimum speed (worst offset) | 1.19 m/s | 2.5–3.7 | **1.19** | 1.50 |
| Most force on a leaf from a NECTAR | – | 27–73 N | – | 0.9 N |
| POLLEN 3 / 6 / 11 mm off at the feeders, at its grab (2.5 m/s) | 3 / 6 / 11, straight | stalls or 1–10 mm, up to 0.9 m/s sideways | **3 / 6 / 11, straight** | 2.7 / 5.1 / 8.0 mm, 0.06 / 0.15 / 0.37 m/s sideways |
| Leaf retention | – | 0.8 mm snap fin | – | drop-and-slide lock, nothing flexes |
| Leaf change without removing the guide | – | yes | – | yes |
| Print meshes | – | 16 zero-area triangles | **watertight** | watertight |

## 4. The v5 rigid guide

![Section](pictures/1-section-v5.png)

- **v2, extended down.** v2's top 60 mm, its flat outer face (D 60) and all its mounting unchanged, so it fits where v2
  and v3 go. Both sides are one print, turned half a turn about the column.
- **Funnel:** 116 mm at z 31.5, a parabola (no corner) to **95 mm at z 100**; straight to z 158; a parabolic flare to v2's
  bore (107 mm) by z 172, so a squeezed, bulging NECTAR is not dragged once gripped.
- **Clearances, complete spheres:** a centred NECTAR clears the guide by at least 1.80 mm from z 100 to 158, more
  elsewhere (`checks/verify.txt`). POLLEN is free (11.9 mm of play at its grab).
- **Mounting:** as v2; the 3-hole channel on the new lower outer face takes M4 × 6 into two 3.3 mm × 5 mm pilots.
- **Against the robot:** nothing within 0.5 mm on either side but the 3-hole channels (0.05 mm, as v2) and the export's
  M4 × 10 screws (replaced by M4 × 6). Flywheels and feeder wheels: clear. (That run used the files from just before
  a 0.05 mm hairline inside v2's outline was closed; the outside surfaces it checks are identical.)

## 5. The POLLEN leaves: what the model shows

![Leaf dynamics](pictures/4-leaf-dynamics.png)

**Method (`leaf_model.py`).** The leaf is a curved 2D beam (Euler–Bernoulli frame elements along its real centreline,
its real thickness including the 3 mm root, clamped at the slot's mouth). A ball is a rigid circle in the plane through
the column's axis; contact is solved exactly for that model, by non-negative least squares on the leaf's compliance.
Then a ball leaves the feeders (POLLEN at z 60, NECTAR at z 75) at a given speed and offset, and its sideways and
vertical motion is stepped in time under gravity, both leaves (friction included) and the rigid bore, to its grab.
The model reproduces the no-leaf case exactly (0.75 and 1.19 m/s are the speeds to coast against gravity alone).

**Why the leaves cannot both centre POLLEN and pass NECTAR.**
- The leaf's stiffness where it is touched changes a hundredfold along it: 14.8 N/mm at z 70, 0.53 at z 90, 0.06 at
  z 120 for 1.0 mm. A single "stiffness" (v4's 0.089 N/mm) describes none of it.
- To move a 25 g POLLEN 10 mm across in the ~10 ms it spends between the leaves, without it oscillating, the leaves
  must be nearly rigid to it: about 1–2 N/mm where it presses.
- A NECTAR must push those same leaves back about 11 mm. At 1–2 N/mm that is 11–22 N per leaf, against a ball no wheel
  is driving between z 75 and 103. It slows or stops.
- Two soft leaves and a POLLEN form a spring–mass oscillator: about 11 Hz with 1.0 mm leaves, 15 Hz with 1.2 mm (their stiffness at the hold). A moving POLLEN does not
  settle in the time it has; it swings, and arrives off centre and moving sideways. Damping does not rescue it:
  sideways, the ball and the leaf it presses move together, so friction barely acts, and PETG's own damping is 1–3 %.

**The search.** 36 v5 leaf shapes (where the leaf leaves the wall: z 85, 95, 102; where the hold starts: z 110, 115,
120; opening 69.5 or 70.5; 1.0 or 1.2 mm), each run for NECTAR at offsets 0–3 mm and POLLEN at 1.5, 2.5 and 3.5 m/s,
offsets 0–11 mm. No design delivered POLLEN within ±3 mm from an 11 mm start. The best kept NECTAR's speed margin near
the no-leaf case only by keeping the leaf out of NECTAR's coast, which leaves too little height to centre POLLEN.

**The leaf test design** (the search's best, then its tip shortened so it cannot swing into the pocket floor): leaf
along the wall 1 mm behind the funnel until z 95, ramp in to the hold, hold 70.0 mm apart from z 120 to 127, curl out
to z 130. With 1.0 mm leaves: NECTAR presses each at most 0.9 N, lifts it at most 0.7 N; strain at most 0.48 %;
the leaf's back stays 2.9 mm off the pocket floor. Results for every case are in `checks/leaf_model.txt`.

## 6. The leaf lock (leaf test only)

![Lock](pictures/3-lock.png)

The leaf goes down its slot 3 mm to one side (+U) and rests on a step; slid 3 mm across, it drops 1 mm onto the
lower floor and the 3 × 3 mm tab on its other edge sits 1.2 mm under a solid ledge. To come out it must be lifted 1 mm
and slid back. A ball pushes a leaf up (at most 0.7 N, 1.0 mm leaf) or down, never sideways, so no ball can free it;
the ledge holds it up (forward feeding), the floor down (reverse). Nothing flexes, so nothing fatigues or breaks off;
the lock is entirely behind the funnel surface. Checked on the solids (`verify.py`): locked, or lifted 1.05 mm, it is
clear; lifted 1.4 mm the ledge stops it; slid without lifting, the step stops it; lifted and slid, it is free.

![The root, buried](pictures/2-section-leaf-test.png)

## 7. Assumptions and risks

**Not measured (each changes numbers, not the comparisons):**
- **Feed speed out of the feeders.** The decisive unknown for the leaves. Lower bounds from the robot working today:
  above 1.19 m/s for POLLEN, 0.75 for NECTAR. Estimate from the CAD's motors and wheel sizes: 1.6–2.3 m/s.
- PETG's modulus (2000 MPa taken) and friction against the balls (0.3 taken); both balls treated as rigid. A ball's own
  give and a lower modulus would soften every leaf force somewhat; not by the factor of 3–6 v4 would need.
- POLLEN's real offset at the feeders: ±11 mm is the geometric limit, not a measurement. If it is really ±3 mm, no
  leaf is needed; if it is a steady offset, its cause (the feeder stacks) is the fix.
- Ball masses (POLLEN 24.9 g, NECTAR 41.3 g) and diameters are the team's.
- Grab heights (NECTAR z 103, POLLEN z 132, Simba release z 60 / 75) are geometric from rigid wheels and balls; soft
  tread grips a little earlier.
- The CAD matches the robot (the feeder stacks' 6.25 mm offset especially).

**Risks:**
- **v5 rigid:** a NECTAR that bulges more than 1.8 mm a side where it is squeezed (z ~130–158) would rub; the flare
  above 158 limits the length. v3 at 1.3 mm works, so this is unlikely.
- **v5 rigid:** the guide's outer face meets the 3-hole channels with a 0.05 mm overlap in the CAD, as v2 and v3 do.
- **Leaf test:** the 1.3 mm lip of PETG in front of each slot, bridging the slot's 34 mm width, is the funnel's surface
  there; an off-centre NECTAR striking it hard could crack it. A centred NECTAR clears it by 4.7 mm at z 60, but its
  play there is 5.0 mm, so one at its most off-centre can touch it.
- **Leaf test:** if the real feed speed is under about 1.5 m/s, a POLLEN that starts 9–11 mm off centre could stall in
  the leaves. This is the reason it is bench only.
- **Leaf test:** a leaf left half-locked (not slid fully across) can be lifted out by a ball. The install check below
  must be done every time.

## 8. Printing (PETG)

| Part | One robot | Orientation | Settings | Notes |
|---|---|---|---|---|
| `launch_guide_v5` | **2** (one each side) | outer flat face on the bed (26.3 mm tall) | 0.2 mm layers, 4 walls, 40 % gyroid, no supports | competition part |
| `launch_guide_v5_leaf_test` | 2 (bench) | as above | as above | the slot's roof (the lip) is a bridge about 34 mm wide over the slot and lane: check it prints flat; the 0.15 mm slot clearance assumes a calibrated printer: if a leaf binds, scale the slot or sand the root, never force it |
| `pollen_leaf_v5_1p0mm` | 2 + 2 spares (bench) | standing on edge, tab up, as exported | 100 % infill or 3+ perimeters, 0.2 mm layers, a brim | every layer runs the leaf's length, so it bends along its lines; no supports; nothing to remove from a working face |
| `pollen_leaf_v5_1p2mm` | 2 (bench, stiffer) | as above | as above | |

## 9. Installation and the test that decides

**v5 rigid (when the guide is off anyway):** fit it where v3 was, the same way. On the new lower outer face, the
3-hole channel's two screws are **M4 × 6** into the pilots (an M4 × 10 reaches through). Before power: pass a NECTAR
and a POLLEN up and down the column by hand; both must move freely the whole way.

**Leaf test (bench only):** with the hood off, lower a leaf down the column into its pocket on the pocket's wide side,
tab edge toward the narrow side, until it rests on the step. Push it 3 mm toward the narrow side until it drops 1 mm.
**Check every time:** it will not lift more than about 1 mm, and it springs back by hand without rubbing. To remove:
lift 1 mm, slide toward the wide side, pull up. Both guides are the same part, so the wide side is on opposite sides
of the column for the two.

**The film (one session, no new parts):** turret at home, hood off, a phone at 240 fps side-on along the wheel axles,
a ruler in frame, 10 POLLEN and 10 NECTAR with v3 as it is. From it: the speed each ball leaves the feeders (frames
per 10 mm), and each ball's offset at the flywheels' midline and at hood height. Then: measure the feeder stacks'
centres; if they differ, space them into line and film again.

## 10. For the hoods

Model POLLEN as arriving anywhere within about ±12 mm along the shot at any turret angle (v3: 11.5 mm of play at its
grab) until the film says otherwise, and NECTAR within ±1.8 mm (v5) or ±2.5 mm (v3) at its grab. From the hood review's
flat-face figures (faces from 345 to 450 mm), a face catches POLLEN up to about 9 mm off at 13°, 11 mm at 14° and
12.5 mm at 15°: of the three candidates, C (15.5°) covers the whole play; A (14°) most of it.

## 11. Files

`geometry.py` (every dimension), `parts.py` (builds the parts and print files), `leaf_model.py` (the leaf and ball
model), `verify.py` (CAD checks), `drawings.py` (the pictures). Rebuild: `pip install cadquery scipy numpy trimesh
networkx matplotlib`, then `python3 parts.py`, `python3 verify.py`, `python3 leaf_model.py`.
