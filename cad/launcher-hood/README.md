# Launcher hood K: the hood on both robots for States

Hood K is on both robots for States (mentor, 7 Dec 2026). It has two faces, 14.5° under 17.5°, with the crease 55 mm
under the lip. This is the 7 Dec reprint, lettered HOOD K, 7 DEC 2026, with three rows of the turret home switch's
holes (six 2.7 mm holes, 16 mm apart across, at 358.8, 366.8 and 374.8 mm up). Its face is the same as the first K's.

| File | What it is | Spares |
|---|---|---|
| `print/K_two_zone_14p5_under_17p5deg_crease_55mm.stl` | Hood K, lying on its side as it prints | 2 |
| `cad/K_two_zone_14p5_under_17p5deg_crease_55mm.step` | The same solid, for Onshape | |
| `print/side_plate_spare_left.stl`, `print/side_plate_spare_right.stl` | The Fruitport hood's two side plates, unchanged, each lying on its inner face: only if a plate on the robot is damaged | 1 pair |

**Print:** PETG, lying on its side exactly as the STL loads (about 103 x 44 mm on the bed, 108 mm tall), 0.2 mm
layers, 5 walls, 35% gyroid. On its side, the layers run along the ball's path.

**Fit:** it goes on where the Fruitport hood came off, between the same two side plates, with the same screws. After
a hood swap, re-check the home switch (Auto INIT, no "off its mark" warning). The launch speed table and the NECTAR
boost are measured on K (`LaunchSpeedTable`, `LauncherSubsystem.nectarBoostRow1..5`).

The other hoods (A to J, Q, T), the scripts that make them and the design reasoning are on branch
`claude/ftc-launcher-hood-review-coea9o` (and `claude/launcher-hood-g` for J and Q).
