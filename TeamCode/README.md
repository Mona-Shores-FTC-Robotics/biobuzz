# TeamCode — external tooling

This module builds on the stock FTC SDK (`12.0.0`) with a small set of external
libraries. This doc records what's included, what was deliberately left out,
and why — so the reasoning survives past whoever added it.

> **History note.** An earlier version of this file documented a Pedro Pathing
> `2.1.2` stack and presented it as a considered choice. It wasn't — it was
> copied forward from the previous season's project before Pedro 3 shipped, and
> then never revisited. Pedro 3 is a re-architecture, not a version bump, so
> treat anything you remember from that doc as stale rather than as a decision
> someone made.

## Included

| Library | Artifact | Purpose |
|---|---|---|
| Sloth | `dev.frozenmilk.sinister:Sloth:0.3.2` (+ `dev.frozenmilk:Load:0.3.2` Gradle plugin) | Hot code reload — pushes only TeamCode to the robot, turning a ~40s reinstall into under a second (see [Deploying to the robot](#deploying-to-the-robot)). Also gives fast dex scanning at OpMode discovery, roughly 50% faster init than the SDK's reflective scan, and is the discovery mechanism AutoTune is built on, so it is no longer optional. |
| Pedro Pathing (core) | `com.pedropathing:core:3.0.2` | Pathing, geometry and math. Pure Java — no Android or FTC SDK types. |
| Pedro Pathing (revhub) | `com.pedropathing:revhub:3.0.2` | The REV hardware layer: mecanum/swerve drivetrains, Pinpoint/OTOS/OctoQuad/dead-wheel localizers, hub IMU. Brings `core` transitively; `core` is still declared explicitly so its version is pinned in one place. |
| Pedro AutoTune | `com.pedropathing:tuning:1.0.3-beta.1` | Robot-hosted tuning webpage. Backs the procedures in `org.firstinspires.ftc.teamcode.pedro`. |
| Ivy | `com.pedropathing.ivy:pedro:1.1.1` | Command-based control flow (scheduler, `Command`/`CommandBuilder`, subsystem requirements/priority). Pedro Pathing's own command framework. NextFTC v2 is built on it too; we use it directly — see § "Deliberately excluded" for why. |
| CachingHardware | `dev.frozenmilk.dairy:CachingHardware:1.0.0` | Wraps motor/servo writes to skip redundant `setPower`/`setPosition` calls when the new value is within tolerance of the cached one. |
| Panels | `com.bylazar:fullpanels:1.0.20` | Live dashboard: real-time tuning of constants, field/pose overlay, wireless Limelight pipeline tuning, telemetry graphs. Upstream is Sloth-native from 1.0.16; the Dairy fork `com.bylazar.sloth:fullpanels:0.3.2+1.0.13` we used until Oct 2026 is frozen at that version. |


FTC Dashboard used to be the tenth row of that table. It is gone — not because it
is unwanted, but because it and Panels cannot both be installed on this robot.
See [Why FTC Dashboard is not in the dependency set](#why-ftc-dashboard-is-not-in-the-dependency-set).

Limelight3A support (`com.qualcomm.hardware.limelightvision`) needs no separate
dependency — it ships as part of the SDK's `Hardware` artifact in
`build.dependencies.gradle`.

### No `maven.pedropathing.com`

Pedro 3.x publishes `core`, `revhub` and `tuning` to **Maven Central**, as does
Ivy. The `https://maven.pedropathing.com` repository entry that 2.x required is
gone from `TeamCode/build.gradle`; don't re-add it.

### Why the versions are locked together

Four constraints pin this stack. Bump any one of them and you have to move the
others in the same commit:

1. **AutoTune requires Sloth `0.3.2`.** `com.pedropathing:tuning` discovers
   `@Tuner`-annotated fields via `TunerScanner`, which is a Sinister `Scanner`
   — i.e. AutoTune does not work without the Sloth runtime.
2. **Panels declares its own Sloth dependency.** Since FullPanels 1.0.16
   (3 Oct 2026, when Oscar's Sloth support was merged upstream) the plain
   `com.bylazar` artifacts depend on `dev.frozenmilk.sinister:Sloth` directly —
   1.0.20 asks for `0.3.2` — and `configurables` / `opmodecontrol` are Sinister
   `Scanner`s. So the Sloth version Panels wants, the one AutoTune wants and the
   one we declare must agree, and `dev.frozenmilk:Load` (the Gradle plugin)
   must match too. Before that, the same lock was expressed by the Dairy fork's
   `0.3.2+…` version prefix (`com.bylazar.sloth:fullpanels:0.3.2+1.0.13`, the
   last one published; the fork is frozen there and we moved off it in #220).
   The Sloth build of FTC Dashboard (`com.acmerobotics.slothboard`) still uses
   that prefix scheme.
3. **Panels (`panels` 1.0.9, inside FullPanels 1.0.20; the same since
   `0.3.2+1.0.5`) declares `androidx.appcompat:appcompat` as
   `{strictly 1.2.0}`.** That is why `build.dependencies.gradle` pins appcompat
   at `1.2.0` and not something newer. A Dependabot PR raising appcompat will
   fail to resolve — close it rather than trying to force the version, since
   `strictly` is Panels telling us it means it. `1.2.0` is also what the stock
   FTC SDK and the Pedro Quickstart both declare.

   **The `1.7.1` this replaced was not fixing anything** — checked, because a
   silent downgrade of something load-bearing would be a nasty surprise later.
   The trail: DECODE `5b9446e` (2026-05-16) raised it `1.2.0` → `1.7.1` as one
   bullet in a six-line bulk dependency refresh, no reason given, "not yet
   verified on robot"; this repo's `f71afce` then copied it across "to match",
   and the README that commit added — which documented everything else, down to
   libraries deliberately *not* included — never mentions appcompat at all.
   Nothing in either stack ever asked for it: `CachingHardware:1.0.0` and
   Panels `0.2.4+1.0.5` both declare appcompat **`1.2.0`**, as ordinary
   (non-strict) `requires`, so Gradle silently resolved them up to `1.7.1`
   because higher wins. Building `master` with appcompat forced to `1.2.0`
   succeeds. So there is no latent bug waiting to resurface: the downgrade
   restores the version two of our own dependencies were asking for.

4. **`TeamCode/build.gradle` reaches into Load's `dexSloth` task and AGP's R
   jar** to keep bundled configs alive across a Sloth Load. A Load or AGP bump
   must re-check it — see
   [Sloth Load and `R$xml`](#sloth-load-and-rxml-issue-71).

One non-obvious consequence: `Load:0.3.2` pulls `com.android.tools.build:gradle`
transitively, so the `buildscript` block in `TeamCode/build.gradle` needs
`google()` in its repositories. `Load:0.2.4` did not.

## Deploying to the robot

Two buttons, from the run-configuration dropdown next to the green ▶ in Android
Studio. You do not need a terminal for either.

| Dropdown entry | What it does | Speed |
|---|---|---|
| **TeamCode** | Full APK rebuild, uninstall, reinstall | ~40s |
| **Sloth Load** | Hot-reloads only your TeamCode classes | under 1s |

`Sloth Load` comes from `.run/Sloth Load.run.xml`, committed at the repo root, so
it appears for everyone who clones — no per-laptop setup. (It runs
`:TeamCode:deploySloth` underneath, if you ever want it from a terminal.)

### First-time setup, once per laptop

1. Open the **TeamCode** run configuration and set **Module** to the real
   TeamCode module. On a fresh clone it defaults to `<no module>`, and deploys
   fail in a way that does not obviously point at this.
2. Connect the robot — USB-C, or over Wi-Fi with
   `adb connect 192.168.43.1:5555` (Control Hub) or `192.168.49.1:5555`
   (phone RC).
3. Run **TeamCode** once. Sloth reloads code into an app that is already
   installed; it cannot do the first install itself.

After that, **Sloth Load** is the everyday button.

### When Sloth is not enough

Sloth only reloads classes under `org.firstinspires.ftc.teamcode`. Use the full
**TeamCode** install whenever you have changed:

- any `.gradle` file
- dependencies (added, removed, or version-bumped)
- anything in `FtcRobotController/`
- anything under `TeamCode/src/main/res/`: adding, removing or renaming a robot
  config (see [What Sloth Load does to the robot configs](#what-sloth-load-does-to-the-robot-configs))

Symptom of getting this wrong: the robot keeps running the *old* behaviour and
nothing looks broken. If a change seems to have had no effect, do a full install
before debugging anything else.

### What Sloth Load does to the robot configs

Nothing you should notice: after a Sloth Load the bundled configs stay in the
Driver Station list, and the active one stays active. That holds only because
`TeamCode/build.gradle` adds TeamCode's `R$xml` to the Sloth Load dex — Sloth
alone leaves it out, and then every bundled config vanishes from the list after
the first Sloth Load (issue #71; the mechanism is in
[Risk: bundled configs depend on Sloth](#risk-bundled-configs-depend-on-sloth-not-just-the-sdk)).

What a Sloth Load **cannot** do is change the configs themselves. The XML is a
resource in the installed APK, and Sloth reloads classes, not resources. A new
or edited `robot_<name>.xml` reaches the robot only through a full **TeamCode**
install. A Sloth Load after you add or remove a config, without that install, is
worse than nothing: its `R$xml` IDs come from the new build but point into the
old APK's resources, so the list can show the wrong configs.

If the configs are ever missing after a Sloth Load: do a full **TeamCode**
install, then check the config is still active (**Configure Robot → select it →
Activate**). **Restart Robot** alone does not help: Sloth reloads its saved dex
at boot, and only a new APK makes it discard that dex.

### When a Wi-Fi deploy fails

Deploying over Wi-Fi has worked only some of the time, both last season
(DECODE) and now, and nobody has pinned down why. USB-C has always worked. This
section records what we know, what we only suspect, and what we ruled out, so
the next person does not start from zero. **Nothing below has been confirmed as
*the* cause on our robots yet.** When one of these fixes clearly works (or
clearly doesn't), update this section and say which.

#### Checklist — do these in order, stop when it works

Run the commands in the Android Studio **Terminal** tab. If `adb` is "not
recognized", use the full path:
`%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`.

1. **Is the laptop on the robot's network?** Check the Wi-Fi menu: the robot
   adapter should show the robot's own network as *Connected*, even though it says "No internet". If it has dropped off, click
   **Connect** on it by hand (see *Windows drops the robot network* below for
   why by hand matters).
2. **Can the laptop reach the hub at all?** In a PowerShell terminal:
   `Test-NetConnection 192.168.43.1 -Port 5555`.
   `TcpTestSucceeded : True` means the network is fine and the problem is adb —
   go to step 3. `False` means it is a network problem — go to step 5.
3. **Look at what adb thinks:** `adb devices`.
   - `192.168.43.1:5555  device` — adb is fine; re-run the deploy.
   - `… offline`, or nothing listed — continue.
4. **Reset the connection:** `adb disconnect`, then
   `adb connect 192.168.43.1:5555`, then `adb devices` again. If it still says
   `offline`, or you saw a message like `adb server version (…) doesn't match
   this client (…); killing…`, run `adb kill-server`, then connect again.
   Deploy.
5. **Check Windows is using the right adapter:**
   `Find-NetRoute -RemoteIPAddress 192.168.43.1 | Select InterfaceAlias`.
   It must name the adapter joined to the robot. If it names the other adapter,
   that adapter is also on a `192.168.43.x` network (a phone hotspot is the
   usual culprit) — join a different internet network, or turn the second
   adapter off while you deploy.
6. **Still failing:** power-cycle the robot, wait for its Wi-Fi to come back,
   rejoin it, and start at step 1. If it fails again, plug in USB-C and move
   on — then note what you saw in the tracking issue.

#### Candidate causes

| Cause | Status | Why it would look intermittent | Fix |
|---|---|---|---|
| Sloth Load disconnects Wi-Fi adb after it deploys | **Confirmed in Sloth's code**, not yet watched happening on the robot | Depends on whether adb was already connected when you pressed the button | Run `adb connect` yourself before deploying (checklist step 4) |
| Windows drops the robot network ("soft disconnect") | Hypothesis — documented Windows behaviour | Only happens once the network has been idle for a while, and after sleep/restart | Connect to the robot network by hand each session |
| adb holding a dead connection | Hypothesis — very common adb behaviour | Appears after the robot reboots or the laptop sleeps | `adb disconnect` / `adb kill-server` (checklist step 4) |
| Two copies of adb restarting each other | **Partly tested** — see below | Only when the other program is running | Use one adb; close other adb tools while deploying |
| Laptop routes `192.168.43.1` out the wrong adapter | Hypothesis | Depends on which network the second adapter is on that day | Checklist step 5 |
| Wi-Fi congestion | Hypothesis — likely at events, unlikely in our room | Worse when many robots are powered on | Move the hub to 5 GHz, if our USB adapter supports it |
| USB Wi-Fi adapter power-saving | Hypothesis | Adapter naps when the laptop thinks it is idle | Turn power-saving off (below) |

**Sloth Load disconnects Wi-Fi adb after it deploys.** Read from the compiled
`dev.frozenmilk:Load:0.3.2` plugin (not its docs — it has none on this). Its
default `autoconnect` mode is `MAINTAIN`, aimed at `192.168.43.1`. Before
deploying it runs `adb devices`; if nothing is listed it runs
`adb connect 192.168.43.1` itself, deploys, and then runs `adb disconnect`
**with no address** — which drops *every* Wi-Fi adb connection, not just its
own. So a Sloth Load that started with nothing connected leaves nothing
connected, and the **TeamCode** install you try next finds no robot. It also
means that if `adb devices` lists anything at all — even a stale `offline`
entry — Sloth assumes it is connected and does not reconnect. Connecting by
hand first (checklist step 4) avoids both. The setting can be changed in
`TeamCode/build.gradle`, but that is a Gradle change and deliberately not made
here; try the habit first.

**Windows drops the robot network.** With two Wi-Fi adapters, Windows'
connection manager by default tries to keep only the connections it needs.
Microsoft documents that it keeps networks you **connected to by hand this
session** and the preferred internet connection, and "soft-disconnects" the
rest: it stops sending new connections over that network, then disconnects it
once traffic drops below a threshold (checked every 30 seconds). The robot
network has no internet, so if Windows joined it *automatically* — at startup
or after sleep — it is a candidate to be dropped as soon as nobody is using it.
That fits the pattern of deploys working while you are actively deploying and
failing after a break. It also fits the observation that **having the REV
Hardware Client open seemed to help**: the Hardware Client keeps talking to
the hub, so the network never goes idle. That link is a guess, not a
measurement. The laptop-wide fix is the Group Policy setting *Minimize the
number of simultaneous connections to the Internet or a Windows Domain* set to
`0`; that changes Windows behaviour for the whole laptop, so it is a
mentor decision, not a checklist step.
([Microsoft: Windows Connection Manager](https://learn.microsoft.com/en-us/windows-hardware/drivers/mobilebroadband/understanding-and-configuring-windows-connection-manager))

**Two copies of adb.** Only one adb *server* runs per laptop, and every adb
program talks to it. If a program with an **older** adb starts, it kills the
server and starts its own, dropping every connection — the telltale is the
`doesn't match this client … killing` message. Candidates on our laptops:
Android Studio's copy (the one Sloth and the TeamCode install use), the copy
DECODE committed at `adb/adb.exe`, and any copy the REV Hardware Client or
tools like scrcpy bring along. **Tested on one mentor laptop:** DECODE's copy
(platform-tools 36.0.0) and Android Studio's (37.0.1) share a server without
killing each other — both speak adb protocol 41 — so that pair is not the
problem there. The REV Hardware Client's copy has not been checked; run
`adb version` on each copy you find and compare the first line. Note this
cause would make things *worse* with the Hardware Client open, so it does not
explain the "Hardware Client helps" observation.

**The hub's adb port.** The Control Hub listens for adb on port 5555 out of
the box; REV's docs say it "is configured to support ADB wireless connections
on port 5555". We found nothing saying the REV Hardware Client turns that port
on or off, so do not open the Hardware Client as a ritual — if it helps, it is
more likely for the keep-the-network-busy reason above.
([REV: Deploying code wirelessly](https://docs.revrobotics.com/duo-control/managing-the-control-system/android-studio-using-wireless-adb))

**Wrong route.** Every Control Hub hands out `192.168.43.x` addresses, and so
do many Android phone hotspots. If the internet adapter is on a phone hotspot,
Windows has two networks claiming `192.168.43.1` and may send adb to the
phone. Checklist step 5 shows which one it picked.

**Congestion and power-saving.** Busy 2.4 GHz channels at events can make
connections slow enough to time out. The hub's band and channel can be changed
from its Manage page (`http://192.168.43.1:8080`); only move to 5 GHz if the USB
adapter can see it. For power-saving: Device Manager → Network adapters → the
USB Wi-Fi adapter → *Power Management*, untick *Allow the computer to turn off
this device to save power*; also set *USB selective suspend* to *Disabled* in
the power plan's advanced settings.

**Ruled out or out of scope.**
- *Static electricity* — it is a real cause of robots dropping out *on the
  field*, but it would not make a laptop on a desk fail to reach a hub that is
  otherwise running normally. Not pursued.
- *DECODE's robot-identity code*, which read the hub's own Wi-Fi name through a
  hidden Android API, ran on the robot and never touched the laptop's
  connection. It is being replaced separately.

#### When to just use USB-C

Use the cable, and don't debug, when:

- you are at a competition, or a meeting is about to end — debug Wi-Fi on
  practice time, not match time;
- the checklist has failed once already this session;
- you are doing a full **TeamCode** install and Wi-Fi has been flaky today — a
  half-finished reinstall over a dropping link can leave the robot without a
  working app until the next good install.

USB-C needs no `adb connect`: plug in, check `adb devices` shows a serial
number, and deploy.

## Robot configuration

The hardware configuration lives in this repository, ships inside the APK, and
is read-only on the Driver Station. Nobody hand-edits a configuration on the DS,
and nothing is pushed over adb.

| | |
|---|---|
| The configs | `TeamCode/src/main/res/xml/robot_19429.xml`, `robot_20245.xml` — one per robot — plus `robot_launcher_bench.xml` for the launcher bench rig |
| The names in Java | `hardware/DeviceNames.java` — the only place a device name may be written |
| The build-time check | `RobotConfigXmlTest` — fails CI if the XML and `DeviceNames` disagree |
| The run-time check | the **Check: Hardware** OpMode (Utility menu) |

### How it reaches the robot

Install the app. That's it — a bundled `res/xml` config appears in the DS
configuration list automatically.

**One manual step survives, once per robot: select the config and Activate it.**
The active configuration is a `SharedPreferences` value on the Robot Controller.
An APK cannot set it, so this cannot be automated — the design works around it
rather than pretending otherwise. It survives reinstalls, so it really is once
per robot (until a factory reset or a new hub).

### Changing ports, and adding a robot

**Ports in these files are a specification, not a description.** If a robot is
wired differently, either rewire it to match the file or edit the file to match
the robot. Either is fine. What is not fine is the two disagreeing silently,
which is what the test prevents.

Adding a device is three edits — a constant in `DeviceNames`, an entry in the
device list of each robot that has it (`DeviceNames.COMPETITION_ROBOT` for both
competition robots), and the element in each of those robots' `robot_*.xml`.
Miss the third and the test names the file.

Adding a robot is two edits — a `res/xml/robot_<name>.xml` and a matching
`RobotIdentity` constant, which names the `DeviceNames` list it carries. The test asserts those two sets match exactly.
A robot that carries the drivetrain also needs its Pedro values — one file and one
line, see [One file of tuned values per robot](#one-file-of-tuned-values-per-robot) —
and CI fails until it has them. At that
price there is no reason to cap the number of robots: a spare chassis, or last
season's bot kept as a test mule, costs one file.

Each configuration is checked against **its own robot's** device list: it must
declare every device on that list and nothing else. `DeviceNames.ALL` is now the
union of the lists — every name the code knows — and is a requirement on no one
file.

> **History note (26 Sep 2026).** This paragraph used to say "the test requires
> every robot to declare every device", and called that a known limit that
> "hasn't bitten yet". It bit with the first bench rig: a two-wheel pinch
> launcher on its own Control Hub (since retired), which had one motor and nothing
> else. Rejected alternatives: naming the rig's file something other than
> `robot_*.xml` so the tests skip it (smallest change, but then a typo in its
> motor name is found at a meeting, which is the thing this whole section
> exists to prevent); and adding the rig's motor to both competition robots' XML
> (would declare a device neither robot has). `Check: Hardware` likewise now
> checks the live hardware against the active robot's list.

### Device names are never string literals

`DeviceNames` is the only place a hardware name may be written. Not a literal in
an OpMode, and above all not a field on a tunable config object.

Last season's project had a five-constant registry (`Constants.HardwareNames`)
that covered five of twenty-one devices. Every other name lived as a mutable
`public String motorName = "launcher_left"` on a config object held by an
`@Configurable` static field — which meant **the device name was live-editable
from the Panels dashboard**, two clicks from a launcher gain. Two OpModes
bypassed the registry with raw `"lf"` / `"rf"` literals anyway. A device name is
identity, not tuning.

### No silent hardware lookups

Never write a lookup helper that swallows a missing device. Last season's
`CachedHardware.tryMotor` caught `IllegalArgumentException` and returned `null`,
and every subsystem used it. Three lane colour sensors were commented out of
both robot XMLs during a driver rollback and never restored — the Java kept
asking for `lane_left_color`, got `null`, and degraded quietly for weeks. The
"could not find device" crash this pattern was meant to avoid is *more*
informative than what replaced it. If a device is genuinely optional, make that
an explicit, named decision.

### Robot identity comes from the active config

`ActiveConfig.requireIdentity()` reads the active configuration's name and maps
it to a `RobotIdentity`. Somebody already has to pick a config once per robot,
so that pick does double duty — and wiring and per-robot constants can never
disagree about which robot this is.

An unrecognised config **fails loudly**. Last season had four disagreeing
fallbacks: an initial `"UNKNOWN"`, a `setRobotName(null)` that became 19429, a
log line announcing 19429, and a profile builder that actually used 20245. A
robot could run one robot's tuning while telling you it was using the other's.

Rejected:

- **Control Hub WiFi SSID** (what DECODE used) — needs a hidden Android API via
  reflection, and resolves *after* the class load that needs it. That ordering
  bug is why that project needed `RobotProfile.invalidate()` plus a
  hand-maintained list of `reloadProfileConfigs()` calls; forget to extend the
  list when you add a subsystem and you silently get stale values.
- **Hub serial number** — stable but opaque; a hub swap becomes a hex-string
  hunt.

### When one robot has to be different: `RobotDifferences`

The robots are meant to be identical, so every mechanism value is one
`@Configurable` field in its subsystem, shared by both. When one robot turns out
different (a swapped motor that turns the other way, a servo re-splined to a new
position, a mechanism that is not fitted yet), that is one line in
`RobotDifferences.java`, under that robot:

```java
differs(RobotIdentity.TEAM_19429, "Intake motor swapped, turns the other way (5 Nov 2026)",
        () -> IntakeSubsystem.reversed = false);
```

Then Sloth Load. `RobotOpMode` applies the active robot's lines before the robot
is built, and the match log's Metadata tab lists them, so a log always says which
robot ran with which differences. Pedro's values are not here (they are
`pedro/robots/`), nor are ports (the robot's XML).

Each robot's lines are applied once per app run, so a Panels edit made later
sticks across OpModes, as it does today. If the active config changes to another
robot after a robot with lines ran, the next OpMode refuses to start until the
Robot Controller app is restarted: running one robot with the other's values is
last season's bug.

Rejected: a field per robot in each subsystem (`reversed19429`), which doubles
every number whether it differs or not; and `if (robot == 19429)` in subsystem
code, which scatters the differences where nobody can list them.

### Why bundled, and not DECODE's `adb push`

Last season shipped `deploy_config19429.bat` / `deploy_config20245.bat`, which
`adb push`ed an XML from the repo root to `/sdcard/FIRST/`. It worked. Bundling
beats it on every axis: no adb, no Wi-Fi-to-robot step, no Windows-only script
with a hardcoded `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`, no "did
anyone re-run the bat after pulling?", and adding a third robot no longer means
copy-pasting a third 58-line script.

The one that matters most: a config in `/sdcard/FIRST/` **is editable in the DS
editor**, and an edit there silently diverges from the repo copy until someone
re-runs the script and clobbers it. A bundled config is read-only, so that drift
path is closed rather than discouraged. Run **Check: Hardware** to find out
whether the active config is bundled (`RESOURCE`) or somebody's hand-made one
(`LOCAL_STORAGE`).

### Why a test, and not code generation

Generating the XML from Java (or Java from the XML) would make drift impossible
rather than merely detected. It was rejected: it needs a Gradle codegen task
wired into generated source or resource directories, against a build whose
Sloth / Load / AGP versions are locked together as described above. A plain JVM
test gets the same practical guarantee with no build-tooling risk, better error
messages, and it runs in a `testDebugUnitTest` CI job that already existed with
nothing in it. Cheap beat clever.

### `<Robot>` carries no `name` attribute — deliberately

`RobotConfigFileManager.getXMLFiles()` names a bundled config from the `<Robot>`
element's `name` attribute, **falling back to the resource entry name**:

```java
RobotConfigResFilter.getRootAttribute(parser, "Robot", "name",
                                      resources.getResourceEntryName(id))
```

Omitting `name` means the filename is the one and only string identifying a
robot, it is visible in the repo, and it is greppable. Adding one would create a
second identity string free to disagree with the first — a new drift surface in
a change whose whole point is closing them. The test enforces its absence.

### I2C: `bus` is the attribute that matters

`LynxI2cDeviceConfiguration.deserializeAttributes` reads `bus`, and only falls
back to `port` when `bus` is absent. `port` is otherwise vestigial for I2C
devices. DECODE's two robots declared the Pinpoint as `port="1" bus="1"` and
`port="0" bus="1"` and behaved identically, which is why — the `port` difference
was cosmetic. These files keep the two equal so the file cannot be misread.

### The turret: a servo on a servo port, an encoder on a motor's encoder socket

The turret has no motor port: all eight are taken. It turns on a goBILDA 25-3
Speed servo in continuous mode, a `<ContinuousRotationServo>` element and a
`CRServo` in code, on Expansion Hub servo port 5 on both robots. The SDK builds a
`CRServo` from that element, a different class from the `Servo` a `<Servo>`
element gives, so `DeviceNames.Kind` has `CR_SERVO` beside `SERVO` (the prefeed
and the intake's stars use it too): `ValidateHardware` asks the hardware map for
the right class, and `RobotConfigXmlTest` still treats the two as sharing the
six servo ports. The servo's mode is set on the servo itself, with the goBILDA
programmer, and the XML has to match it: a positional servo sent a continuous
servo's pulses swings to an end and stays there.

Its angle comes from a REV Through Bore Encoder on the turret's drive gear
(the 64T gear on the 176T ring: 2.75 encoder turns per turret turn).
The encoder's quadrature output (8192 counts per encoder turn, both edges of
both channels) plugs into the **encoder socket beside Expansion Hub motor port
0**, the intake's (the mentor's call at the robot, 17 Nov 2026; until then a
Studica Cypher Max, 2048 counts, in the feeder's socket beside port 3). The SDK
reads whatever is in a socket as that motor's position, so the intake's
position and speed are the turret's on a competition robot, and the intake runs
without an encoder of its own. That costs the intake three things, all switched
off by `IntakeSubsystem.ownEncoder` and `RobotOpMode` while the turret's encoder
is there: the position hold on a full lane (it falls back to the power hold;
left on, the hub would run the roller after the turret's count), the wedge
clear (a still turret would read as a stalled roller), and the stall event in
the match log. The feeder's socket is empty, so the feeder has no stall event
either. `TurretSubsystem.encoderHostName()` names which motor that
is; turret code asks for that motor and reads only its encoder, and nothing
but the turret code may reset its count.

**Moving it to a drive wheel's socket (for the State Championship).** To give
the intake its encoder back (the wedge clear, the position hold, the stall
event, and a roller stall that calls a stuck feed sooner, `FeedJamClear`), the
turret's cable moves to the **encoder socket beside Control Hub motor port 2**,
`backRight`'s (`DeviceNames.TURRET_ENCODER_DRIVE_HOST`), one robot at a time,
each with a `RobotDifferences` line turning `TurretSubsystem.encoderOnDriveMotor`
on. A drive wheel's encoder is free for it: odometry is the Pinpoint, so the
four wheel encoders are only logged (`/Drive/WheelTicksPerSec/*`, which then
logs NaN for back-right), and nothing sets a drive motor's run mode or resets
its count (Pedro 3.0.2's `Mecanum` sets only direction, zero-power behaviour and
power; `DriveSubsystem` only reads speed). The one thing that must never happen
is a drive motor in `RUN_USING_ENCODER`: the hub's velocity loop would then
drive that wheel from the turret's count. Back-right, not back-left: 20245's
back-left socket read 0 at Belding and Fruitport, and losing a right wheel
leaves 20245 one logged wheel on each side and each diagonal. The direction
sign is unchanged: `hostSign` undoes the host motor's direction, so the count is
the hub's own wherever it is plugged in. The cost is loop time: the turret is
read every loop, so the Control Hub's bulk read (about 1 ms, which the wheels
read only ten times a second to avoid) is paid every loop, as it will be anyway
once a beam break is wired to that hub. The feeder's own encoder goes back in
its empty socket the same day, with `FeederSubsystem.encoderFitted`: its speed is
logged, the match log gets its stall event, and a feeder stopped while feeding
is a stuck feed. The count is relative: zero
wherever the encoder sat at hub power-up, kept across OpModes while the hub
stays on. Nobody has to remember to zero it: the match-start rule is that the
turret sits at its home mark, so an Autonomous zeroes it where it stands at INIT
and holds it at its home angle until PLAY (so a turret off its mark shows at
INIT: re-seat it and INIT again), a TeleOp with no Auto before it zeroes at PLAY, and a TeleOp
that follows an Autonomous (or a TeleOp restarted after a crash) takes the earlier zero instead, through `Handoff`
(the count is still good, and the Auto may have turned the turret away from
home; zeroing at PLAY there would call that spot home). The TeleOp's INIT
says which set the zero (`TurretZeroPolicy`). The one case it gets wrong is
someone re-homing the turret by hand between an Auto and the TeleOp; the home
switch's next pass fixes that. There is no zero button: it was removed because
nobody could say when a drive team should press it (mentor, 29 Nov 2026).
Considered and not done: zeroing only by button (a forgotten press is silent:
nothing can tell the turret was not at home), and a check that the count is
still where the Auto left it (it cannot tell a bump from a re-home). Two
absolute encoders on the ring, which would know the angle at power-on with no
home mark, are parked on the branch `claude/great-pasteur-qhypqt`. Set the
encoder's voltage switch to 3V3.

**The home switch.** A REV Magnetic Limit Switch on the chassis
(`DeviceNames.TURRET_HOME`, a `<DigitalDevice>` in the Control Hub's digital
connector 0-1, so `DeviceNames.Kind.DIGITAL`) sits under a magnet on the back of
the turret, over it when the turret is on its mark. It is an optional device
(`DeviceNames.TURRET_HOME_SWITCH`, the beam breaks' pattern): both robots' XML
declare it (20245's port is the same as 19429's until it is checked), and
`TurretSubsystem.homeSwitch`, off shared, is on for a robot by its
`RobotDifferences` line once **Bench: Turret** has seen it read the magnet; on
with no `turretHome` in the XML, the turret fails at init with what to add. It
does not replace the rules above, which assume the
mark; it checks and corrects them. A Hall switch is on across a band a few
degrees wide, so one reading only says "near the mark": a *pass*, the turret
entering the band on one side and leaving it on the other, still turning the
same way and slower than `homeSwitchMaxPassDps`, puts the mark at the band's
middle plus `homeSwitchOffsetDeg` (measured on **Bench: Turret**), and the zero
moves there (`TurretHomeSwitch`, `TurretZeroPolicy.atSwitchPass`). The switch
and the encoder are in the same bulk read, so each edge is placed to half a
loop's travel. A pass is taken any time, INIT included, since reading a switch
moves nothing: a turret turned by hand across its mark in a TeleOp's INIT zeroes
itself, and one whose zero drifted is put right the next time it swings through
straight ahead. The correction is wrapped, so a turret wound a turn round keeps
its winding. A pass more than
`homeSwitchMaxCorrectionDeg` from the zero is logged and not taken. In INIT the
switch is also a check: a TeleOp about to zero at PLAY with no magnet over the
switch warns that the turret is off its mark (`InitWarnings.Kind.TURRET_MARK`).

**The sweep (an Auto's INIT only).** An Autonomous's INIT may move the turret
(R103.B; the mentor's call, 21 Nov 2026), so with `homeSweep` on it zeroes where
the turret stands and then looks for the mark (`TurretHomeSweep`), each leg a
moving target with its rate fed forward:

1. **Search**: counter-clockwise at `homeSweepSearchDps` (60°/s) for up to
   `homeSweepRangeDeg` (370°). With no stops and no cables, a full turn always
   crosses the magnet, wherever the turret was left.
2. **Past and back, twice**: once the turret leaves the switch's band it goes on
   `homeSweepOvershootDeg` (10°) past, turns back and crosses the band slowly
   (`homeSweepFineDps`, 15°/s), goes 10° past the other side, and crosses it
   slowly once more the first way.
3. **The mark** is the average of the two slow passes. A Hall switch turns on a
   little late one way and off a little late the other, and the loop places each
   edge a little behind the turret: both errors go with the direction of travel,
   so two passes in opposite directions cancel them. The zero moves once, onto
   that mark (unwound, whatever the search's turn), and the turret turns to its
   home angle and holds.

A full search is about 6 s and the slow passes about 4 s more. No magnet in the
range, or `homeSweepTimeoutS` (20 s), leaves the zero where the turret stood and
warns (`Turret: the sweep did not find the magnet`); a fast pass with no slow one
after it gives that pass's mark and a log line. PLAY, a hand zero or a dropped
hold stops it. A TeleOp's INIT, which
runs between AUTO and TELEOP, never moves the turret: there the drive team
turns it by hand across the mark. With `homeSweep` off, an Auto's INIT only
warns when the switch saw no magnet where it zeroed. **`homeSweep` is off shared
and on no robot yet** (22 Nov 2026): it has not run on a robot, so each robot's
`RobotDifferences` line turns it on only once its bench checks in
`doc/robot-todo.md` pass (both sides of the mark, the zero on the mark, the
time).

**The loop.** A continuous servo is sent a speed and has no feedback, so
nothing holds the turret but the code: `TurretSubsystem.update()` reads the
encoder and sends one power a loop, worked out by `subsystems/TurretServoControl`
(pure, unit tested against a model of the servo). The turret has no stops and no
cables, so an angle is a direction and the error is always the shortest way
round. The power is a correction (`kP` times the error, less `kD` times the rate
at which the turret closes on the target, so it slows onto it; nothing inside
`holdToleranceDeg`), plus a feedforward, lifted over the servo's floor
(`minPower`, below which it does not turn).

**Cancelling the robot's turning.** The target is a chassis-frame angle, so a
CELL that stands still on the field moves across the chassis at minus the
robot's turn rate. Waiting for that to show up as an error would leave the
turret trailing every turn, so `TurretAimer` passes the rate with the angle
(`aim(deg, rateDps)`, the Pinpoint's heading rate) and the servo is told that
speed at once: the feedforward is the target's rate over `topSpeedDps`. The
25-3 Speed's top speed through 2.75:1 is 196°/s (data sheet); at Belding the
drivers turned faster than that for 2.4% of TeleOp, and in those moments the
turret falls behind and catches up after. Driving past the CELL moves the
target too, slowly, and the correction takes that up.

**When it goes wrong.** With no stops there is no "too far", so a wrong sign
would spin the turret for ever and an unplugged encoder would drive it blind.
`TurretDriveWatch` compares the power with the encoder's rate: driven one way
and turning the other, or driven hard and not turning, drops the hold (limp)
and says which on the Robot page; the next request tries again.

Before PLAY the servo is not written (limp) except in an Autonomous's INIT
(R103.B, `Robot.holdForAutoInit()`), so the drive team sets the turret at home
by its mark: an Auto zeroes and holds it from INIT, a TeleOp from the zero at PLAY. Where the
shots go straight ahead need not be where the mark points:
`TurretSubsystem.aimOffsetDeg` is that angle, counter-clockwise from the mark,
per robot (a `RobotDifferences` line; 0 on both today), and every angle the turret holds
or reports is counted from there. The drive team still sets the turret on the
mark; at PLAY it turns to the offset and holds. The Robot page's turret line
shows the offset, and it is a Panels number that moves the turret as it is
typed. While
`TurretSubsystem.lockedForward` the same loop holds 0 and nothing else.
`subsystems/TurretEncoder` is the pure math (counts to degrees, with the gear
ratio and direction). `Bench: Turret` measures the encoder's direction and
ratio, the servo's sign, stop power, floor and top speed, and runs the hold;
its javadoc is the checklist. The loop's values are starting values until that
bench has run (`doc/robot-todo.md`). The position-servo turret of 6 Nov 2026
(`homePosition`, `TurretRehome`) and the SWYFT burst experiment
(`Bench: Turret Burst`) are in git history.

### The Limelight: an Ethernet device, not a hub device

A Limelight 3A has no hub port. SDK 12 models it as an `<EthernetDevice>`
(`BuiltInConfigurationType.ETHERNET_OVER_USB_DEVICE`), which
`ReadXMLFileHandler.parseRobot` reads only as a **direct child of `<Robot>`**,
beside `<LynxUsbDevice>`. `HardwareFactory.mapEthernetOverUsb` then builds the
`Limelight3A` from two attributes: `name`, and `ipAddress`, where the RC sends
its HTTP requests. `172.29.0.1` is the 3A's factory address on a Linux/Android
USB-Ethernet link. `serialNumber` is only a hardware-map key: it has to start
`EthernetOverUsb:` (the `Limelight3A` constructor stores it as an
`EthernetOverUsbSerialNumber`), and nothing compares it with what is plugged in.

So `DeviceNames.Kind` has a fourth value, `ETHERNET`, and `RobotConfigXmlTest`
checks it in its own way: the element sits under `<Robot>`, `ipAddress` is a
dotted IPv4 address no other Ethernet device uses, and `serialNumber` parses.
No port range check (#64).

**Consequence: a configured Limelight is always "found".** The SDK builds it from
the file, so an unplugged camera, or one moved to a static IP that the file does
not name, is in the hardware map and never answers. `LIMELIGHT NOT FOUND` now
means the active config is wrong. A dead cable shows as **Link: NO RESPONSE** in
every Vision OpMode, and as a FAULT on the Robot page.
`LimelightVisionSubsystem.isConnected()` is the accessor (the SDK's own
250 ms test).

Rejected: `USB` or `PORTLESS` as the kind. The webcam is also portless, but it
is a different element (`<Webcam>`) with a per-unit serial number, so one kind
for both would mean "not on a hub", not "checked like this". The webcam is still
on `DeviceNameLiteralTest`'s allowlist, waiting on its own decision.

### Risk: bundled configs depend on Sloth, not just the SDK

**This is load-bearing and completely non-obvious.** Sloth reflectively
overwrites `ClassManager`'s `filters` field with
`dev.frozenmilk.sinister.sdk.FalseEmptySet` (see
`dev.frozenmilk.sinister.sdk.SDKClassFilterRemover`), which drops **all** SDK
class filters — including `RobotConfigResFilter`, the thing that discovers
app-bundled configs.

Bundled configs work anyway only because Sloth ships its own replacement:
`dev.frozenmilk.sinister.sdk.RobotConfigResScanner`, whose `IdResFilter` and
`IdTemplateResFilter` call `RobotConfigFileManager.setXmlResourceIdSupplier` /
`setXmlResourceTemplateIdSupplier`. Sloth also ships `ConfigurationTypeScanner`,
which is what keeps custom `@DeviceProperties` drivers registering.

So config discovery is a **Sloth 0.3.2** feature here, not an SDK one. A Sloth
bump can break it with no compile error. **Symptom: the configs simply stop
appearing in the Driver Station list.** If that happens after a dependency
change, look here first, and add it to the version-lock constraints above.

#### Sloth Load and `R$xml` (issue #71)

`RobotConfigResScanner` keeps one list of config IDs per class loader. When a
loader is scanned it clears that loader's list and refills it from every class
whose name ends `R$xml`, keeping the IDs whose XML root is
`<Robot type="FirstInspires-FTC">`. The Driver Station is offered the union.

A Sloth Load replaces the TeamCode class loader with one over the uploaded dex,
and unloads the old one, so after a Sloth Load the list holds exactly the
`R$xml` that dex contains. Out of the box that is none: the Load plugin's
`dexSloth` task packs `dexBuilderDebug`'s output with `exclude "*.jar"`, and AGP
dexes the R classes into precisely those jars. Built and checked off the robot
(Sloth 0.3.2, AGP 8.13.2): before the fix `to_load.jar` held no
`org.firstinspires.ftc.teamcode.R*`, so every bundled config disappeared on
every Sloth Load, on every robot, and stayed gone across a restart.

The fix is in `TeamCode/build.gradle`: `extractSlothRClasses` copies TeamCode's
`R.class` and `R$xml.class` out of AGP's `R.jar`, `dexSlothR` dexes them with
D8 (the same D8 Sloth's `assembleSloth` uses), and `dexSloth` packs the result.
Only those two classes, so the Sloth Load stays small. Their IDs are the
installed APK's IDs as long as no resource was added or removed since the last
full install — checked with `aapt2 dump resources` against the APK — and adding
a config needs a full install anyway.

**This depends on Sloth's and AGP's internals**, which is why it is part of the
version lock: the `dexSloth` task name, its `Jar` type, and AGP's
`intermediates/compile_and_runtime_not_namespaced_r_class_jar/debug/processDebugResources/R.jar`.
If a bump moves the R jar, `extractSlothRClasses` fails the build rather than
shipping a Sloth Load with no configs. After any Sloth, Load or AGP bump, run
`./gradlew :TeamCode:assembleSloth` and check that
`TeamCode/build/libs/sloth_intermediate.jar` contains
`org/firstinspires/ftc/teamcode/R.sloth.dex`.

Options considered and rejected:

| Option | Why not |
|---|---|
| A TeamCode class that references `R.xml`, so it gets packaged | Does nothing. Every R class is dexed into the excluded jars whatever references it, and `SlothClassLoader` will not fall back to the APK for a class under `org.firstinspires.ftc.teamcode` |
| Register the IDs ourselves at startup with `RobotConfigFileManager.setXmlResourceIdSupplier` | Fights Sloth's `IdResFilter` for the same static hook, so it depends on initialisation order, and adds runtime substrate to maintain. The build fix leaves Sloth's own mechanism doing the work |
| Go back to configs pushed to `/sdcard/FIRST/` | Reopens the drift path in [Why bundled](#why-bundled-and-not-decodes-adb-push) |
| "Full install only" on robots with bundled configs | Gives up the under-a-second deploy that is the reason Sloth is here |
| Wait for a Sloth release | Versions are locked to AutoTune, so a Sloth bump cannot be the fix on its own |

## The subsystem convention

Every mechanism is a class in `subsystems/` implementing `Subsystem`, built in `Robot`,
and reached from an OpMode that extends `RobotOpMode`. Four files carry the whole pattern:

| File | What it is |
|---|---|
| `subsystems/Subsystem.java` | The contract: `initialize()`, `start()`, `update()`, `stop()`, plus a `default periodic()` you get free |
| `subsystems/ExampleSubsystem.java` | An empty subsystem to copy. No hardware, on purpose |
| `Robot.java` | The parts list — every subsystem, built once |
| `opmodes/RobotOpMode.java` | The base OpMode. Owns the loop: bulk caching, loop timing, the scheduler, teardown |
| `subsystems/DriveSubsystem.java` | The drivetrain — the worked example of a real subsystem |

The point is not elegance, it is having an answer to *"where does my code go?"*. Adding a method
to `IntakeSubsystem` is a task a beginner can take; writing an intake is not.

### `update()` is the contract, `periodic()` is an adapter

> **History note.** This section used to say "prefer calling `update()` directly in TeleOp", and
> `RobotOpMode.useScheduler()` let an OpMode switch the scheduler off. Both are gone: the scheduler
> is always on. The reasoning below replaces the old advice; the rejected option is kept.

`update()` is one step of the mechanism's work, called once per loop. `periodic()` wraps that same
method as an Ivy `Command`, and `RobotOpMode` schedules every subsystem's `periodic()` (the same
command with a timer around `update()`, so each subsystem's time is in the match log as
`/Loop/Subsystem/<Name>Ms`) and runs the `Scheduler` every loop, TeleOp and Autonomous alike. An OpMode never calls `update()`; it tells a
subsystem what it wants (`robot.drive.drive(...)`) and the scheduler does the rest.

`RobotOpMode.loop()` runs in a fixed order: clear the bulk cache, `onLoop()`, then
`Scheduler.execute()`. Inputs are read and intents set *before* subsystems update, so a stick
movement reaches the motors in the same loop rather than the next.

**Why always on.** BIOBUZZ TeleOp will have macros a driver can interrupt, which is arbitration —
the scheduler's job. One execution model means a command written for Autonomous binds to a button
unchanged, and students learn one way things run.

**Rejected: an opt-out for TeleOp.** `Scheduler.execute()` allocates roughly three objects on every
call even when nothing is scheduled — it copies its running-command deque and iterates the copy,
then does an `O(n·m)` `removeAll`. That is **microseconds, not milliseconds**, and it is not a
loop-time problem. The opt-out cost more than it saved: a second way for an OpMode to run, and a trap
in it — an OpMode that turned the scheduler off had to update every subsystem itself, or look alive
while updating nothing. If `LoopTimer` ever shows the scheduler mattering, revisit with the number.

### The lifecycle is on the interface

> **History note.** The first version of #63 put only `update()` on `Subsystem` and said, here,
> that `initialize()` and `stop()` were deliberately left off because they meant different things
> in different classes, so `Robot` named each subsystem by hand. That was stale before it merged:
> review found the add-a-subsystem steps said "add it to the list", and a subsystem that was only in
> the list got stepped but never started or stopped. The mentor's call was to put the whole
> lifecycle on the interface. The old reasoning is kept below as a rejected option.

| Method | Called | Put here |
|---|---|---|
| constructor | once, when `Robot` is built | `hardwareMap` lookups, nothing else |
| `initialize()` | once, in OpMode init, after every subsystem is built | starting state: motor modes, starting a camera. Nothing that moves |
| `start()` | once, at PLAY | remembering that the match has started: from here on the mechanism may move |
| `update()` | every loop, INIT loops included | one step of the work; before `start()`, nothing that moves |
| `stop()` | once, when the OpMode ends | teardown: cut power, stop devices, clear state |

All four are abstract, so the compiler makes a beginner decide each one, even if the answer is an
empty body. `Robot.initialize()`, `Robot.start()` and `Robot.stop()` walk the `subsystems` list (stop
in reverse), so the list is the single place a subsystem is registered.

### Nothing moves before PLAY

`update()` runs in the INIT loops too, because the camera and the pose need them, but until `start()`
it moves nothing: no servo is written at all, and no motor gets power but zero. Two rules in the
2026–27 Competition Manual make this ours:

- **G304.H.** A robot on the field must be *"fully motionless following completion of OpMode
  initialization."* A servo still swinging, or a continuous servo creeping on a stop trim that is
  not quite right, holds up the match or gets the robot DISABLED.
- **G403.** *"Any powered movement of the ROBOT or any of its MECHANISMS is not allowed during the
  transition period between AUTO and TELEOP."* The drive team INITs the TeleOp in that break, and
  the rule's note is explicit: if INIT makes actuators *"move or twitch in any way"*, wait for TELEOP
  before pressing INIT. A VERBAL WARNING, or a MAJOR FOUL and a YELLOW CARD if STRATEGIC.

**R103.B** lets an OpMode pre-position and hold servos at INIT to keep the 18 in starting size. We
use it in an Autonomous's INIT only: `RobotOpMode` calls `robot.holdForAutoInit()`, which takes the
FLOWER stick in and closes the feed gate (so the preloads stay behind it) and holds both until PLAY;
they settle within a second, well before the match starts (G304.H). Never in a TeleOp's INIT: it runs
during the Auto → TeleOp break, where any movement is a G403 foul. So in a TeleOp, and for every other
mechanism, one that doesn't stay inside the starting size unpowered gets a mechanical stop or latch
(R103.A). An unwritten servo is limp: a servo port sends no pulse until it is written, and the SDK
cuts every pulse when an OpMode ends. So the turret and the intake's star wheels get their first
write at PLAY, as do the stick and the gate in a TeleOp. The indicator light is on a servo port but moves nothing, so it lights
during INIT.

`InitMovesNothingTest` runs each mechanism through `initialize()` and INIT loops on recording fakes,
and fails on any servo write or any non-zero motor power (it runs the Auto hold on its own, and
checks that only `RobotOpMode`, for an `@Autonomous`, asks for it); a subsystem that looks up hardware must be
run there or say in the test why it cannot move before PLAY.

**`stop()` means teardown and only teardown.** The disagreement that kept it off the interface was
real: the old standalone launcher rig's `stop()` cut power and kept the object live, where
`LimelightVisionSubsystem.stop()` ends it. The resolution is to name it, not paper over it — "stop
the mechanism for a moment" gets its own name (`idle()`, `spinDown()`).

**If the interface makes your subsystem awkward, change the interface — do not work around it.** It
was designed against one existing subsystem and will meet its second one soon.

### This does not supersede "No command framework"

The bench OpModes stay plain OpModes — no Ivy `Command`, no scheduler — as the old standalone
flywheel rig did. The reasoning has not changed: a rig with one behaviour has nothing for a scheduler
to arbitrate. Sequencing shots against an intake is what the commands are for, and it happens in a
`Subsystem`, not in a rig.

### Why this shape, and what was rejected

Checked against `core-1.1.1-sources.jar` rather than DECODE's Ivy 1.0.0 usage:

| | Finding |
|---|---|
| A `Subsystem` type in Ivy | **None** — 20 source files, no base type. Ours is not a reinvention |
| `requiring()` | `requiring(Object...)`; `requirements()` is `Set<Object>` — so a `default periodic()` on an interface compiles |
| Default commands in `Scheduler` | **Not in 1.1.1** — [Ivy PR #7](https://github.com/Pedro-Pathing/Ivy/pull/7), unlanded. DECODE's priority-0 `defaultDrive().schedule()` is a workaround for that gap, and copying it here would be cargo-culting a missing feature |

**Ivy itself recommends none of this.** Its docs say *"a requirement can be any object"* and
[Scheduling and OpMode use](https://pedropathing.com/docs/ivy/creating-opmodes) shows
`Scheduler.reset()`/`execute()` written inline in a `LinearOpMode`, with no base class. We follow the
pattern Ivy's [example repos](https://pedropathing.com/docs/ivy/example-repos) converged on instead —
#22131 Traffic Cones has exactly this `Robot` + `RobotOpMode` pair — and we do it knowingly.

Rejected along the way:

- **Porting DECODE's architecture wholesale.** Its skeleton is ~260 lines, but its subsystems are
  6,098 and `DriveSubsystem` alone is 1,713 — a season of aim assist and vision relocalisation
  accreted onto one class. And you cannot port subsystems for mechanisms that do not exist: BIOBUZZ
  has no intake, launcher or lighting designed yet, so `IntakeSubsystem`'s 1,307 lines would be
  inherited assumptions about last season's hardware.
- **A throwaway experiment branch, deleted either way.** It wastes the work, and rebuilding from
  scratch afterwards is precisely what a green student cannot do.
- **`update()` alone on the interface**, with `Robot` calling each subsystem's `initialize()`/`stop()`
  by name. That was the first version. It avoided forcing one meaning of `stop()` on classes that
  disagreed, but it gave a subsystem two places to register, and the docs got it wrong on the first
  review. Superseded by the lifecycle above.
- **No interface at all**, which is what both Ivy and DECODE do. Most honest to the library — but
  then the compiler tells a beginner nothing, which is the one thing this is for.

## The `pedro` package

`TeamCode/src/main/java/org/firstinspires/ftc/teamcode/pedro/` is copied verbatim
from the official Pedro Pathing Quickstart at tag `v3.0.2`. It is upstream code,
not ours — when Pedro releases a new Quickstart, re-copy it rather than patching
it in place.

Two of those files are deliberately stubs upstream, and are where our robot
configuration goes. Both are now filled in. Beside them are two more pieces
that are ours and have no upstream counterpart — `RobotConstants.java` and the
`robots/` directory, which hold the per-robot tuned values. Everything else in
the package is still untouched upstream code.

- **`Constants.java`** — picks the running robot's tuned values and holds the
  factory methods AutoTune and our OpModes call (`createDrivetrain`,
  `createLocalizer`, `createAlgorithm`, `create`). **The tuned values themselves
  are no longer in it** — they are one file per robot, see
  [One file of tuned values per robot](#one-file-of-tuned-values-per-robot).

  **The argument order in the old stub comment was wrong.** It suggested
  `new Follower(drivetrain, localizer, foresight)`; the real 3.0.1 signature is
  `Follower(Localizer, Drivetrain, Algorithm)` — localizer first. Upstream's own
  `procedures/Tests.java` builds it in the correct order, so the comment was the
  outlier, not the library.

- **`Tuning.java`** — registers the procedures that match our hardware.

  **`@Tuner` goes on a method, not a field.** The earlier wording here said
  "`@Tuner`-annotated fields", which does not work: the annotation is
  `@Target(METHOD)`, and `TunerScanner.scan` walks `getDeclaredMethods()`
  requiring each one to be **static, zero-argument, and to return `Procedure`**.
  It throws `IllegalArgumentException` otherwise — *"Method %s.%s is annotated
  with @Tuner, but is not static."* — during OpMode discovery, so a mistake here
  takes down robot startup rather than failing quietly.

**Nothing in this package registers an OpMode**, and that is still true now that
the stubs are filled in — there is not a single `@TeleOp` or `@Autonomous`
annotation in it. AutoTune creates its tuning OpModes at runtime from the
registered procedures; they never exist as annotated classes here.

### Our hardware, and what still needs measuring

| | |
|---|---|
| Drivetrain | Mecanum — `frontLeft`, `frontRight`, `backLeft`, `backRight` |
| Localizer | goBILDA Pinpoint (`pinpoint`), goBILDA 4-bar odometry pods |

Three groups of values in **each robot's file** (`pedro/robots/Robot19429.java`,
`pedro/robots/Robot20245.java`) are **placeholders that AutoTune replaces**, and
that robot will not drive correctly until it has:

1. Motor directions — currently the conventional left-reversed guess.
2. Pinpoint pod directions and X/Y offsets — currently `FORWARD` and `0.0`.
   Zero offsets treat the pods as sitting on the tracking centre, so heading
   changes corrupt the position estimate.
3. All of `foresightConfig` — currently empty, see below.

Both robots' files start with the same placeholders. They are expected to diverge:
the robots have identical hardware, but motor directions can differ with wiring,
and pod offsets and every Foresight value are measurements of one physical robot.

### One file of tuned values per robot

> **History note (27 Sep 2026).** Until #88 this section, and `Constants.java`,
> held **one** `drivetrainConfig` / `localizerConfig` / `foresightConfig` for
> both robots, so tuning the second robot would have overwritten the first
> robot's numbers. Anything saying "paste into `Constants.java`" or naming
> `Constants.foresightConfig` is stale.

| Piece | What it is |
|---|---|
| `pedro/robots/Robot19429.java`, `Robot20245.java` | That robot's three blocks, in exactly the shape the tuners emit. **The only place tuned numbers go.** |
| `Constants.ROBOTS` | One line per robot: `RobotIdentity` → its file |
| `Constants.forRobot(identity)` | Pure lookup, unit tested. Throws, naming the identity, for a robot with no drivetrain (`LAUNCHER_BENCH`) or with no file |
| `createDrivetrain` / `createLocalizer` / `createAlgorithm` / `create` | Unchanged signatures; call `forRobot(ActiveConfig.requireIdentity())` |
| `RobotConstants` | Wraps one robot's three blocks, and sets the **device names** on them from `DeviceNames` |

**Which file is used is decided by the active Driver Station configuration** —
the same pick that selects the robot's wiring (see
[Robot identity comes from the active config](#robot-identity-comes-from-the-active-config)).
Activate `robot_19429` and 19429's numbers are used. There is no default: an
unknown or drivetrain-less configuration stops the OpMode at init with a message
naming it. Last season a silent 19429/20245 fallback ran one robot on the other's
tuning, and that is the bug this layout exists to prevent.

**Pasting a tuner's output.** Each tuner's generated block starts
`public static <Type> <field> = ...`. Paste it over the field of the same name in
**the file of the robot you ran the tuner on**, **exactly as the tuner shows it**
— name lines included, nothing to delete. Device names are the same on every
robot and are set once, from `DeviceNames`, in `RobotConstants`, whatever the
robot file says. `PedroRobotsTest` fails the build only if a pasted name
*differs* from `DeviceNames`, which means the tuner was run with a mistyped name
and its result should not be trusted. The Foresight imports (`Controller`, `Matrix`, `Vector2D`) are already
in each robot file, so that paste compiles as-is.

**Adding a robot with a drivetrain** (a test mule, a spare chassis) is the two
edits under [Changing ports, and adding a robot](#changing-ports-and-adding-a-robot),
plus **one file and one line**: copy `Robot19429.java` to `Robot<name>.java` in
`pedro/robots/` (Android Studio renames the class references for you), and add
`ROBOTS.put(RobotIdentity.<NAME>, Robot<name>::constants);` to `Constants`.
Skip either and CI fails: `ConstantsTest` requires values for every identity whose
device list includes a drive motor or the Pinpoint, and `PedroRobotsTest` rejects
a robot file no entry points at.

**What the tests pin.** Both competition robots resolve to their own file and to
*different* config objects (a copied file still pointing at the other robot's
fields passes everything else); `LAUNCHER_BENCH` is refused by name; every
drivetrain robot has values; every robot carries the shared device names; and
each untuned robot's `createAlgorithm` still fails with the robot and file in
its message.

**Rejected alternatives.**

- *Both robots' blocks side by side in `Constants.java`* (`drivetrainConfig19429`
  …). The tuners emit `drivetrainConfig`, so every paste would need a hand rename,
  and pasting into the wrong-numbered block is a one-character mistake nobody sees.
- *Only per-robot differences, as overrides on a shared base.* Smaller files, but a
  tuner's block can no longer be pasted whole, and "what is this robot actually
  running?" takes two files to answer.
- *A method on `RobotIdentity` returning the configs.* Puts Pedro types into
  `hardware/`, which is deliberately free of them so it stays unit testable.
- *Name lines banned from robot files* (what #89 first shipped). It made every
  Mecanum and Pinpoint paste a two-step job — paste, then find and delete the
  name lines — and a missed deletion turned CI red for no real reason. That is
  the wrong trade on a robot at a meeting. Since #119 the lines may stay, and
  the test checks them against `DeviceNames` instead of rejecting them, so the
  drift the ban was meant to stop is still caught.

### Reaching AutoTune

There is no OpMode to select. AutoTune's `Hooks` class starts a web server when
the Robot Controller's event loop initializes, so it is running as soon as the
app is: connect to the robot's wifi and open **`http://192.168.43.1:10158`**
(`192.168.49.1` if the RC is a phone rather than a Control Hub). The procedures
registered in `Tuning.java` are listed there.

Run the tuners in this order; each produces the values the next one needs.
**Mecanum Tuner → Pinpoint Tuner → Foresight Tuner → Tests**, on **each** robot.
Each ends on a page of generated Java to paste over the field of the same name
in *that robot's* file in `pedro/robots/` — see
[One file of tuned values per robot](#one-file-of-tuned-values-per-robot). Check
which configuration is active before you start: it decides both which robot
the tuner drives with and which file's values it starts from.

### Foresight cannot be configured off the robot

Each robot file's `foresightConfig` is intentionally an empty lambda. Twelve of `ForesightConfig`'s
variables are declared `ConfigVar.required(…)` with **no default** —
`headingFeedback`, `forwardTranslational`, `strafeTranslational`, `brake`,
`coast`, the linear/quadratic/heading brake coefficients, both
`maxAchievable*Velocity` and both `natural*Deceleration`. Reading an unset one
throws `IllegalStateException("Config variable has not been set")`.

Those twelve are exactly what the Foresight Tuner measures. There is no
"defaults for now" option and nothing here should be guessed: they are
properties of one robot's mass, wheels and battery. `Constants.createAlgorithm()`
probes one of them and fails at init with a message naming the robot and the
file to paste into, because the
bare library error surfaces partway through following a path with no field name
and no hint.

The drivetrain and localizer configs are complete, so the Mecanum, Pinpoint and
Foresight tuners all run today, as do the Tests procedure's localization,
odometry, pose and driving tests. Only its hold, line and curve tests need a
tuned Foresight, since only those build a `Follower`.

### When the robot strafes in an arc: Check: Drive Motors

The Foresight Tuner's **Max Strafe Velocity** step sends full power straight
left, robot-centric, with nothing correcting heading. So it shows the robot's own
strafe, and a robot that arcs there (a "rainbow") has a mechanical problem, not a
tuning one. Two things hide it in everyday driving. Basic Drive ramps its acceleration, and
it is **field-centric** by default, so the Pinpoint heading quietly steers out
the drift. To see what the tuner sees, open **Drive: Robot-centric** (Utility menu),
push straight left (normal speed is full power).

If it arcs there too, run **Check: Drive Motors** (Utility menu, #121) with
**the robot lifted**. It takes about 20 s:

| Step | What it shows |
|---|---|
| Init: press A, then turn each wheel exactly one turn by hand | Encoder counts per turn. Their sizes should match (the sign can differ on reversed motors). One that differs has a **different gearbox**, the one fault the RPM steps cannot see: goBILDA's encoder sits before the gearbox |
| Each wheel alone, full power | Its own top speed (motor-shaft RPM) and current |
| All four: forward, strafe left, strafe right | The same Pedro `Mecanum` call the tuner makes, using this robot's motor directions |

After each step it names any wheel that is off. Every wheel's RPM is also on
Panels as `<wheel>_rpm`, so you can graph them.

| It says | Measured | Likely cause |
|---|---|---|
| `SLOW_DRAG` | ≥5% slower **and** ≥1.25× the others' current | Something resists it: bearing, rubbing wheel, bent shaft |
| `SLOW_WEAK` | ≥5% slower, normal current | Worn motor or gearbox. Swap it |
| `WRONG_WAY` | Spins against its command | Direction in that robot's `pedro/robots` file, or motor wiring |
| `NO_ENCODER` | ~0 RPM while commanded | Encoder cable unplugged. Driving is unaffected, but the wheel isn't measured |

The thresholds, power and timings are `@Configurable` under `DriveMotorCheck` in
Panels. **If every step comes back clean,** the cause is one a lifted robot can't
show: mecanum rollers on the wrong corners (seen from above they should make an
**X** pointing at the centre), weight balance front to back, or the floor.

**Rejected: running it on the floor.** Loaded numbers would be closer to the real
arc, but at full power the robot covers several feet per step. Lifted, a dragging
wheel still draws more current and a weak motor still runs slower, and that is
what separates the causes.

## The `autokit` package: running an Auto from the Auto Builder

An Autonomous is drawn in the Visualizer fork (the Auto Builder), exported as a class in
`opmodes/auto/generated/`, and run by `BuiltAuto` through `autokit`: the cards a generated Auto
calls. There are three kinds of card and one branching block:

- a **command**, by name, with a timeout (`DEFAULT_TIMEOUT_S` when the Auto sets none);
- a **path**, a Pedro `Path` the drivetrain follows to its end;
- **`firstOf`**: wait for a trigger, at most some time, optionally while a command runs, then run
  the cards of whichever exit came first;
- **`guarded`**: the endgame guard. It runs its cards in order and drives the park path instead as
  soon as the time left no longer covers the park plus `GUARD_MARGIN_S`. It cuts a wait or a
  command at that deadline, since the robot is standing on a drawn spot, and never cuts a path: a
  path it has let start runs to its end and the robot parks from there. The same holds inside a
  `firstOf` row's cards: a path there is never cut, and one that would start after the deadline
  does not start (#142). Before that, it goes for the next volley (`AutoRegistry.volley`: LaunchAll)
  when a card, the cards after it up to that volley and the volley's last piece all fit before 30 s,
  and then neither parks nor cuts until the next card: an AUTO TIP is worth 20 points toward the
  POLLINATOR RPs, the AUTO PARK 5, and both robots' LEAVE and end-of-match PARK already make the
  SWARM RP's 16 (mentor, 4 Nov 2026). On the Endgame row's PARK FIRST (`AutoOption.ENDGAME`, mentor, 22 Nov 2026; on R-Solo and the NoCross pair only since 28 Nov 2026, the paired three-TIP Autos always running TIPS FIRST), the
  volley's last piece and then the park must fit by 30 s too. TIPS FIRST, the 4 Nov rule, is the default
  (mentor, 27 Nov 2026); PARK FIRST is the drive team's pick when our park decides SWARM. A launch that is feeding is never
  cut. → `TeamCode/autos/README.md` § "Parking when time runs short"

**Where a path ends, and what settles after it.** A path card is done when `AutoDrive.pathDone()`
says so, which on the robot is Pedro's parametric end: the Follower switches to holding the end pose
and brakes, and the robot is still rolling (10 to 24 in/s at the hand-over in the 29 Oct to 2 Nov
2026 logs, under 8 in/s 0.1 to 0.2 s later, under 2 in/s 0.1 to 0.5 s later). The kit adds no
settle of its own. A `LaunchAll` right after a path opens the gate on the approach (below); failing
that, a launch card waits for `PathEndSettle`: aimed at the end heading and slowing under
`slowSpeedInPerSec` (6 in/s), not still (under 2 in/s until 4 Nov 2026). A grab waits for its
own hand-over speed, `settledInPerSec` in `FlowerPicker` and `GardenGather` (8 in/s since 3 Nov 2026,
from 2): a pick squares up on its own and ends on contact, a gather ends on the wall, so neither
needs the robot still (mentor, 3 Nov 2026). Before that, the whole 0.7 s between a drive's end and
the push was the stick's `stickDownMs`, since the stick went down only when the pick card started.

**A path card before a command runs the command's approach.** `AutoRegistry.Approach` is what a
command does on the drive in to it (a grab or a plain command; registered with
`AutoRegistry.grab(..., approach)` or `command(..., approach)`). `sequence`, `guarded` and a
`firstOf` row's cards pair each path card with the command card right after it; while the path
drives, the kit tells the approach where the robot is and how far it has to go. It cancels the
approach if the path is cut short, if the guard refuses the command or parks instead of starting
it, or if another path starts first. `FlowerPicker.approach` lowers
the stick and starts the intake over the last `lowerWithinIn` (18 in) of the drive, for the FLOWER
the pick will go for from the drive's end; the pick then counts its stick time from when the stick
was asked out (`FlowerStickSubsystem.extendedSinceNs`, `GrabRoutine.readySinceNs`), so the wait is
usually over. The cards stay what they are: the drive ends where it was drawn and the pick is still
the whole pick, which works on its own from the button. Merging the drive into the push (ending the
drive at the contact standoff) was considered and rejected: the pick would no longer be a unit that
works in isolation. `GardenGather.approach` does the same for a gather (`GardenGather.AutoStick`,
`lowerOnDriveIn` on): the stick goes down and the intake starts within `approachLowerWithinIn`
(24 in) of the drive's end, but only once the robot's turn is over and it has held facing the
GARDEN, to `approachFacingDeg`, for `facingHoldMs` (200 ms), never while it is turning. That
facing rule is what keeps the stick off the wall: lowered early in the corner with the robot still
swinging, it came down on the wall (30 Oct 2026). A drive that turns all the way in leaves the
stick to the card, standing, as before; draw the turn finished early to gain the time.

`FlowerPicker.routine` (Panels) picks which pick runs. `MASTER` is the pick as it ran
at the Belding Qualifier. `FAST` is the same one push with the waiting taken out: no wait to slow
after the drive in, a 1.0 s dwell counted from contact (not from the stall call 0.27 s later), and
the pick ends 6 in into the back-out, still rolling, the stick lifting on its own once clear; about
2.2 s expected against Belding's 3.66. `MULTI_PUSH` is FAST with two pushes and a 3 in back-off
between them, stick down and intake on (`GrabRoutine.Phase.BACK_OFF`), because at Belding the last
piece came in as the robot backed off, not during the dwell; about 3.0 s expected. `FAST_PLUS` is
FAST that pushes a second time, as MULTI_PUSH does, only when no piece arrived at the entrance colour
sensor during the first push and its dwell (`GrabRoutine.pushAgain`, an Auto asking its endgame guard
for `fastPlus.pushAgainExtraS` first): 19429's FAST Auto picks of 1 Dec came back empty about one
time in four, every one that fired nothing having seen no arrival, while MULTI_PUSH's second push on
every pick cost about 1.1 s (3.6-3.7 s a pick on 3-4 Dec) for 0.2 to 0.5 more balls. It is the
shared default, on the button and in Autos, with 19429's stick and back-off numbers (13 in, 16 in an
Auto, a 2 in back-off) and an Auto's pick taking in past full: 19429 from 5 Dec 2026, both robots
from 6 Dec 2026 (mentor). Neither is
measured: `doc/robot-todo.md` §4 has the 20 picks per FLOWER per robot that decide the default. The
measured breakdown of a Belding pick is on `FlowerPicker.routine`; the simulator reads the pick's
length from `FlowerPicker.atFlowerCapMs()` for whichever routine is set.

**A `LaunchAll` after a path launches on the approach**, as a good TeleOp driver does (mentor,
4 Nov 2026). `LaunchCards.approach()` opens the gate once three things hold: the robot is within
`PathEndSettle.launchWithinIn` (6 in) of the path's end, within `aimToleranceDeg` (3°) of the end
heading and turning slower than `launchTurnDegPerSec` (30°/s) (`PathEndSettle.readyOnApproach`),
and the launcher is at speed. The `LaunchAll` card then waits for nothing and ends
`launchAllFeedS` after that gate opened. An approach that turns late, swinging onto the HIVE only
at the stop, never meets the condition, and the card waits for the settle as before.
`LaunchCards.launchOnApproach` switches it off. Why: in the 3 and 4 Nov R-Solo logs, arriving at
LEFT_LAUNCH_OFFSET to the first ball took 1.9 to 2.0 s. Path end to gate open was 0.98 to 1.12 s
of that (a 0.38 to 0.57 s settle, then a launcher overshoot), although the robot was already within
1.2° and 0.35 in of its end pose at about 10 in/s. The knobs are not measured. The hit rate firing
on the approach against firing still is a robot check in `doc/robot-todo.md`.

Names come from `AutoRegistration`, the only list of commands and triggers an Auto may use;
`requireAll` at INIT stops an Auto that uses an unregistered name. Names whose mechanism does not
exist yet are registered as explicit placeholders (`PLACEHOLDERS`; a command that finishes at
once, a trigger that never fires), shown on the Driver Station at INIT, so an Auto drawn for the
finished robot runs on today's robot as a timed script. `auto-registry.json` is the same list for
the editor; `AutoRegistrationTest` keeps the two in step.

**The partner wait.** The robot fires on the camera's `CellUp`; a partner wait's number is only when
it stops waiting. The Driver Station reads "waiting for TIP 1 until 9 s" (the TIP the drawing names), a row of the
Auto's INIT menu on gamepad 1's D-pad (`InitOptions`: up/down selects a row, left/right changes it;
the wait moves 1 s a press, and the park is a row too). The drive team asks a partner "do you shoot
your preloads right at the start?" and changes it only if the answer is not yes. The wait is the
Auto's one wait drawn "until the match clock reads …" and offered in INIT
(`AutoOption.matchSeconds`, exported as `kit.atMatchSeconds(kit.seconds(...))`). Its drawn value
comes from `AutoRegistration.PARTNER_TIP_LAG_S`: 5.5 s after the partner's last ball, a give-up
limit covering the shot's flight, the rocker's creep and swing and the camera settling (3.6 to
4.3 s in four films at the Belding Qualifier, up to 6.7 s over all of them:
`TeamCode/autos/timing-terms.md`).
`partnerTipLagS` in `TeamCode/autos/timing.json` is the same number, and `PartnerWaitTest` keeps the
two equal; the simulator, which is told a stand-in's last shot, sets the wait from it. Nothing
entered, the wait runs as drawn. It is still a time limit: a feed that has started finishes first.
L-Partner's "Wait for TIP or CELL up" is the one partner wait on master.

`autokit` depends only on Ivy and Pedro, so `AutoKitTest` runs every card through Ivy's real
`Scheduler` against a fake drivetrain, on a laptop.

### Simulating an Auto

The simulator runs a generated Auto through the same `AutoKit` on a simulated field and robot,
and writes a `.wpilog` you open in AdvantageScope like a match log. It is test code only
(`src/test/java/.../logging/`), so nothing here reaches the robot.

- **The robot** is `RobotDesign.real()`, the team's robot, in four variants: turret or turret
  locked forward, each POLLEN + NECTAR or POLLEN only. Its frame comes from
  `ResetPositions.WALL_TO_CENTRE_IN`, the FLOWER pick from `FlowerPicker`, the feed from
  `LaunchCards`; every other number is a placeholder until a match log measures it. The `"19429"`
  and `"20245"` designs (`RobotDesign.robot19429`, `robot20245`) are the real robot with each
  robot's own measured transfer: its feed rhythm (gate to first ball, shot interval) and a share of
  shots in that replaces the calibration's rows (a request's `"ourInRate"` / `"partnerInRate"`
  still wins). A request's `"design"`, ours or a partner's, may name either.
- **On a laptop**, write a `request.json` into a folder and run `SimRunTest` on it; a few seeds
  take about 15 s:

  ```bash
  BIOBUZZ_SIM_RUN=/path/to/folder ./gradlew :TeamCode:testDebugUnitTest --tests '*SimRunTest*' --rerun
  ```

  `{"spec": "RSoloAuto@50", "design": "real robot", "seeds": [1, 2, 3], "alliance": "RED"}` (the
  number after `@` is our speed, in/s). The folder gets `result.json` and one `.wpilog` per seed.
- **Partners: the simulator acts as the driver.** The request's `"partners"` list runs the Auto
  again beside each stand-in from `TeamCode/autos/partners/`, told the one number a team gives:
  `{"name": "last shot at 8 s", "partner": "PartnerRLaunchParkAuto", "lastShotS": 8}`. From it
  `AutoStudyTest.PartnerTiming.derive` works out the stand-in's start delay and seconds per volley
  so its last preload leaves at that second (the spin-up, then a volley every interval: at the
  robot's own interval starting late, or faster from PLAY), and our Auto's partner wait is set as
  the driver would set it: the simulator hands the generated Auto the same INIT pick
  (`AutoKit.Picks`) that `InitOptions` does on the robot. A left stand-in fires only once its CELL is up, so its last shot can
  come later than asked; the table shows when it did.
- **A partner fails in two ways, nothing in between.** `"fails": "misses"`: every shot goes
  `AutoSim.MISS_WIDE_IN` to the side of the CELL, so it causes no TIP, and it carries on with its
  Auto and parks on schedule. Dead on its start: a broken-down stand-in (`PartnerRBrokenDownAuto`,
  `PartnerLBrokenDownAuto`), with `lastShotS` still setting our wait, as their team would have said it.
  "Later than they said" is not modelled (mentor, 3 Nov 2026).
- **The raw knobs stay, for studies:** `"timing": {"startDelayS": 3, "speed": 40, "launchS": 1.6,
  "pickS": 4}` (each optional: seconds before its first card, its drive profile, seconds per
  launch volley, seconds at a FLOWER; `AutoSim.startDelay`, `speed`, `launchSeconds`,
  `pickSeconds`); one given wins over what `lastShotS` derives.
- **A LaunchAll fires as the robot's does.** `LaunchCards.launchAll` feeds for `launchAllFeedS`
  once spun up and settled, whatever the CELL and the range, and the turret aims at our CELL at
  the robot's end of the field (`TurretAimer`). So the simulated LaunchAll fires there, up or not,
  from any range: a shot at a down CELL is a wasted preload, counted in the results, where it
  used to hold fire and time out holding 4. StreamOn, which master's Autos do not use, still holds
  fire for a raised CELL in range.
  Its timing is not the robot's. The simulator fires once the path is done and the robot is
  under `SimDrive.FIRE_SPEED_IN_PER_S` (6 in/s), with no settle wait, no gate-to-first-ball delay
  and no gate opened on the approach (`LaunchCards.approach()`, 4 Nov 2026). So it cannot show
  what launching on the approach saves. That would need three things: `LaunchAll` registered with
  an approach that starts the volley under `PathEndSettle.readyOnApproach`'s rule; the measured
  0.8 to 0.9 s from gate open to first ball; and a hit model for a ball fired while the robot
  still rolls.
- **The GARDEN.** Each alliance's GARDEN is in the simulator as the manual has it (TU03 §9: about 23 in by 2
  in, along the audience wall from the red-side wall for red, blue's turned half a turn), with its 4 POLLEN in
  a line from that corner, where the field model stages them. A `GardenGather` card runs master's
  `GardenGather` routine from where it is called, with GardenGather's own numbers: intake on, a drive in at
  `inSpeed` toward master's in pose (the gather pose plus `extraDepthIn`, `laneTowardWallIn` or `towardWallIn`,
  turned `intoCornerDeg` into the corner), ended by its stall (`stallMs`) once the walls stop the frame, a
  `dwellMs` dwell, and a drive back at `backSpeed`. Pressed on the row, the mouth takes every GARDEN POLLEN it
  touches at once, not one per `intakeIntervalS` (that is for loose pieces). Checked against 19429's button
  gathers of 18 Nov: 2.0 to 2.2 s against the robot's 2.26 to 2.50 s, but 3 POLLEN by touch against its 4 (the
  square frame turned 15° in the corner stops the mouth about 0.9 in short of the corner piece). With the Belding
  calibration, a robot with the roller FLOWER stick (19429, `BeldingCalibration.rollerStick`) fills its lane on
  every FLOWER pick and GARDEN gather that runs to its end, in place of the Belding draw and the touch model: the
  mentor's observation of 19 Nov, "4 POLLEN every time", still to confirm with volleys of 4 counted from the
  launcher wheels' dips. 20245, with the passive stick, keeps both. The corner wheels (both robots, 26 Nov
  2026) are in it (`FieldSim.rake`, `doc/corner-wheels.md` §5): a POLLEN touching the front in the corner strip
  beside the mouth is raked in, one at a time at 6.3 in/s, so the corner gather takes 4 (3 by touch, the corner
  piece off the right wheel) and `GardenGatherAlongWall`, whose row lies outside the mouth, takes 4 off the left
  wheel; where the wheel sits, its pace and "never lost" are placeholders. **Measured:**
  the GARDEN's size and its pieces (manual), the gather pose (20245's frame, 30 Oct). **Placeholder:** the
  whole gather takes no less than `AutoRegistration.GARDEN_GATHER_TYPICAL_S` (3 s, which covers the
  button gathers 19429 ran on 18 Nov with today's values, 2.26 to 2.50 s without their line-up; no Auto
  gather has run on them yet). The FLOWER stick goes down as master's does (`AutoSim.GardenApproach` on the drive in,
  else the card, standing `stickDownMs`), stays down through the gather and rises `raiseAfterStopMs` after the drive
  back; it is shown (`/Extractor/Down`) and timed but takes no GARDEN piece: those go by the mouth's touch.
- **Hits on the HIVE.** The rocker's static balance is fitted to the Field Setup Guide's placed cases
  (`HiveCalibration`). On top of it, a launched piece striking a CELL hands the rocker the angular momentum
  about the axle the hit took from it (`FieldSim.kick`): the rocker is damped, so a hit moves it a step,
  and a load just under the tipping weight knocked far enough goes on over. Only pieces arriving at 30 in/s
  or more count, so settling pieces do not walk the rocker. Its strength,
  `FieldSim.PLACEHOLDER_IMPULSE_SCALE` (0.6 of the hit's angular momentum), is a placeholder set to the
  mentor's videos (4 Nov 2026): the real robot's 4-ball volley from RIGHT_START onto 4 POLLEN + 2 NECTAR (7.3
  weights) tips 13 runs in 20, onto 7 POLLEN 1, onto 6.3 weights or less never. `HiveImpulseTest` (`BIOBUZZ_SIM_CHECKS=1`) checks that
  and the Guide's six §12.3 rows; `BIOBUZZ_SIM_SWEEP=0.5,1,2` prints every case at each strength, for
  refitting it to the video counts in `doc/robot-todo.md`. **Off by default since 22 Nov 2026** (`FieldSim.impulseScale`
  0): with it on, a hit knocked a CELL off its stop as the deciding ball landed, so every TIP came about 1 s after the
  last ball, and no Belding film shows a CELL knocked over under its weight. A study that wants the hits sets
  `FieldSim.impulseScale` to the placeholder, as `HiveImpulseTest` does.
- **The TIP lag** (`FieldSim.tipDwellRange`, since 22 Nov 2026 in every run). A raised CELL over its tipping weight
  sits on its stop for a dwell counted from the last piece to land, then swings. Up to 2 POLLEN past its weight it
  is "at its tipping weight" and draws 2.0 to 5.1 s, skewed to the short end; from 2.5 POLLEN past it is "well past"
  and waits 1.1 s. With the flight and the swing, the last ball leaving to the CELL settled comes out as Belding's
  films (`TeamCode/autos/timing-terms.md`): four POLLEN on the three starting NECTAR 2.8 to 6.2 s, median 3.9
  (films 3.4 to 6.5, median 3.9); eight in an empty CELL median 4.3 (films 3.8 and 5.0); six POLLEN on the three
  NECTAR median 2.4 (films of nine or more pieces 2.2 to 2.5). `TipLagTest` (`BIOBUZZ_SIM_CHECKS=1`) checks it. A
  request's `"tipDwellS"` with the Belding calibration still replaces it. Before, the default was Saline's 0.25 to
  3.4 s from the ball that took the CELL over, with the hits on: about 1 s from the last ball.
- **Where a field's HIVEs tip.** The Guide's cases leave a band: a CELL tips somewhere above 7.0 POLLEN
  weights and at or below 7.95. The simulation tips in the band's middle (`HiveCalibration.GUIDE_MIDDLE`).
  **Measured** at the Belding Qualifier (7 Nov 2026, stream video and the 44 scoresheets): Field 1 tipped at
  about 7.0, the lower edge (it tipped on 6.95 and on 7 POLLEN, loads the Guide says must hold, but also held
  them for long stretches and once held 7.95 for 7.5 s); Field 2 tipped at about 7.95–8.0, the upper edge,
  slowly. Each field's two HIVEs agreed. `BIOBUZZ_AUTO_HIVE_FIELD=belding1` or `belding2` runs a study at
  either edge (`HiveCalibration.BELDING_FIELD_1`/`_2`); `HiveFieldTest` (`BIOBUZZ_SIM_CHECKS=1`) checks that
  both still pass the Guide's placed cases.
- **Which calibration.** A realistic run is `"calibration": "fruitport"` (below): Belding's shot rates are out of
  date (mentor, 28 Nov 2026). A report shows the best case (`"scenario": "best"`, which needs no calibration
  named) and Fruitport beside it. The Belding calibration stays as the engine both run on and as the source of
  the few numbers Fruitport's logs do not have.
- **The Belding calibration** (`BeldingCalibration`, off by default): `BIOBUZZ_AUTO_CALIBRATION=belding` on a
  study, or `"calibration": "belding"` in a request, replaces placeholders with what the Belding Qualifier's 17
  Auto logs, stream video and official scores showed (7 Nov 2026):
  - **How many pieces a volley after a FLOWER pick fires,** drawn from what each robot's volleys fired there,
    counted from the launcher wheels' dips (`read_logs.py volleys`; within one ball of the video on the nine
    volleys also counted on video). Infrared's WALL FLOWER volleys fired 0, 2, 4, 2, 1 and its SCORING FLOWER ones
    0, 4, 3, 4, 2, 0, 4, 4; Ultraviolet's fired 4 six times at the WALL FLOWER and 1, 4, 4 at the SCORING FLOWER.
    `BIOBUZZ_BELDING_ROBOT=19429`, `20245`, `both` (the default) or `full` (every load is four).
    `BIOBUZZ_BELDING_ROBOT_OURS` and `_PARTNER` set it for one robot of a pair (ours is the request's `spec`),
    so a pair runs with each of our robots as R in turn.
  - **The share of launched pieces that stay in the CELL, by launch range:** 0.95 from the CATCH spots (42.4
    in), 0.90 from RIGHT_START (53.9 in), 0.70 from the CLOSE spots (36 in, on thin evidence). A piece that
    reaches a raised CELL stays in; the ones lost go wide, fall short or go at a down CELL.
    A request's `"ourInRate"` and `"partnerInRate"` (0 to 1) replace these rows for our Auto and for every other
    robot: 0.92 is our robots' share from the AUTO launch spots (mentor, 19 Nov 2026).
  - **No knock from a hit,** as every run now has by default: every AUTO TIP there sat out its dwell. The dwell
    itself is every run's (above), measured on Belding's films.
  - **Where the HIVE tips:** Field 1's point on odd seeds, Field 2's on even ones, both set for launched pieces:
    Field 1 wandered, so seven launched POLLEN tip it on two odd seeds in three and eight on the third; eight tip
    Field 2.
  - **How long a volley and a pick take:** the shot counter undercounted after every FLOWER pick, so those feeds
    run their whole set time; a pick stays 0.7 s longer.
  - `BIOBUZZ_AUTO_ENDGAME="TIPS FIRST"` runs the endgame guard as the Belding build did (master at 7ed351f: a
    volley before the park), for replaying the Autos that ran there: the Endgame row picked for every Auto that
    has the row and no pick of its own (a request's `"picks": {"Endgame": "TIPS FIRST"}` does the same per entry).
    Without it the guard is TIPS FIRST anyway, the default since 27 Nov 2026; a request picks `"Endgame": "PARK FIRST"`
    to see the park-keeping guard, on an Auto that has the row: the simulator reads each Auto's menu from its OpMode
    (`BuiltAuto.menu()`), and `SimRequestsTest` fails a request that picks PARK FIRST for a paired three-TIP Auto. (It was `BIOBUZZ_AUTO_BELDING_GUARD=1` until 22 Nov 2026.)

  With both, 60 seeds each, with each robot's own loads:

  | | Belding | Simulator, calibrated | Simulator, uncalibrated |
  |---|---|---|---|
  | First TIP from the preloads | 7 of 9 | 57 of 60 | 20 of 20 |
  | When that TIP comes | about 7.5 s (Q-4) | 7.1 s | 4.3 s |
  | R-Solo, Infrared: second TIP | 0 of 5 | 0 of 60 | 20 of 20 |
  | R-Solo, Ultraviolet: second TIP | 0 of 2 | 6 of 60 | 20 of 20 |
  | L-NoCross, Infrared: second TIP | 1 of 3 | 22 of 60 | 20 of 20 |
  | L-NoCross, Ultraviolet: second TIP | 2 of 2 | 29 of 60 | 20 of 20 |
  | Partner's last shot to our CellUp | 3.6 to 4.3 s (M-3, M-4, M-10 twice; re-measured 11 Nov, `TeamCode/autos/timing-terms.md`) | 3.9 to 4.5 s, median 4.1 | 0.7 s |
  | R-Solo: arrives LEFT, second volley ends, third volley, park starts | 13.0, 16.9, 23.1 to 26.8, 26.8 s (medians) | 13.0, 16.7, 22.7 to 26.4, 26.4 s | 12.0, 14.8, 21.0 to 23.8 s |

  ```bash
  BIOBUZZ_AUTO_CALIBRATION=belding BIOBUZZ_AUTO_ENDGAME="TIPS FIRST" \
    BIOBUZZ_AUTO_STUDY="RSoloAuto@50;LNoCrossAuto,PartnerRLaunchParkAuto@50" \
    BIOBUZZ_AUTO_DESIGNS="real robot, turret locked forward" BIOBUZZ_AUTO_RUNS=60 \
    ./gradlew :TeamCode:testDebugUnitTest --tests '*AutoStudyTest*' -i
  ```
  **What-ifs** for "what would the robot need": `BIOBUZZ_BELDING_STAY_CATCH` / `_START` / `_CLOSE` set a launch
  spot's share that stays in, `BIOBUZZ_BELDING_WHOLE_FEED=0` ends every volley at its fourth shot (a shot counter
  that works), `BIOBUZZ_BELDING_ROBOT` whose loads are drawn. `doc/one-robot-two-tips.md` has the ranking for one robot.
  **What it shows about master today:** with Belding-length volleys, master's guard (the park must fit after a
  volley) parks R-Solo after its second volley in every run, 0.4 s short of going for the third.
  **Not calibrated:** drive times beyond what the simulator's own drive gives, and contact with other robots (Q-27). The 0.70 is the weakest number: fire
  counted volleys from a CLOSE spot (`doc/robot-todo.md` §7d).
- **The Fruitport calibration, the realistic one** (`FruitportCalibration`, off by default):
  `BIOBUZZ_AUTO_CALIBRATION=fruitport` on a
  study, or `"calibration": "fruitport"` in a request, runs the same engine with what the Fruitport Qualifier's 15
  match logs (`events/2026-11-fruitport`, 21 Nov 2026) and its official AUTO TIP counts showed, and keeps Belding's
  number wherever Fruitport has no evidence. Every count is `read_logs.py steps` on those logs.
  - **The share of launched pieces that stay in: 0.94 at 39.2 in,** the one range Fruitport's Autos fired from
    (`RIGHT_AUTO_HIVE` and its twin `LEFT_AUTO_HIVE` are the same distance from their CELLs). It is the share that
    best fits both ends together, 89 shots: the preloads made the first TIP in 14 of 14 runs (51 shots, three of
    the volleys only 3 balls, which all had to stay in); eight fired at the empty LEFT CELL made the second TIP
    once in three (Q-42 yes, Q-11 and Q-28 no) and seven fired never (2 of 2). Taken apart the ends read 0.95 or
    better and 0.87, but three volley pairs do not show that they differ. **Kept from Belding:** 0.90 at 53.9 in
    (nothing was fired from further out than 39.2 in, so `RIGHT_AUTO_OFFSET`, 51.2 in, rests on Belding) and 0.70
    at 36 in (nor from nearer). `"ourInRate"` / `"partnerInRate"` still replace every row.
  - **How many pieces a volley after a FLOWER pick fires: four in 9 of 10, for both robots.** Ultraviolet's ten
    logged volleys fired 4 six times after the WALL FLOWER and 0, 4, 4, 4 after the SCORING FLOWER. Infrared is
    given the same loads on the mentor's word (28 Nov 2026: its stick was fixed, and it was 9 of 10 or better by
    its last Fruitport matches). The logs do not show it: 19429's ten volleys fired 1, 3, 4, 3, 4, 1 and 3, 4,
    4, 2, four in 4 of 10, its last three matches 3, 4, 4, 2 and 1; `BIOBUZZ_FRUITPORT_19429_LOADS=logged` runs
    with those. `BIOBUZZ_BELDING_ROBOT` and its `_OURS` / `_PARTNER` choose whose loads, as for Belding.
  - **How long a pick and a volley take:** every pick stays master's whole 2 s dwell (the 22 picks took 3.0 to
    4.0 s card to card, the lane-full signal ending none early); a volley of four after a robot's first runs its
    whole set feed 4 times in 13 (the shot counter missed a ball: 9 of 13 ended at the fourth shot); and a volley
    of fewer than four, or of none, always runs the whole set feed (8 of 8 did), where the simulator's own
    shortcut ends it at its last ball and an empty one at once.
  - **Kept from Belding:** where the HIVE tips (odd and even seeds: Fruitport's counts fit both fields' points and
    fix neither), the TIP lag, no knock from a hit. **The simulator's own:** GARDEN gathers (no Fruitport Auto
    gathered the GARDEN) and drive times.

  R-Solo with it, 60 seeds a robot with that robot's own loads (`BIOBUZZ_AUTO_CALIBRATION=fruitport
  BIOBUZZ_BELDING_ROBOT=19429` or `20245`, the study line above with `RSoloAuto@50` and `real robot`):

  | | Fruitport | Simulator, Fruitport calibration |
  |---|---|---|
  | First TIP from the preloads | 14 of 14 | 120 of 120 |
  | R-Solo, Infrared: second TIP, with its logged loads (`BIOBUZZ_FRUITPORT_19429_LOADS=logged`) | 0 of 5 | 7 of 60 |
  | R-Solo, Ultraviolet: second TIP | 1 of 4 | 28 of 60 |

  The 0.94 is the weakest number: it leans on three LEFT volley pairs. The next event's logs go through the same
  count (`read_logs.py steps`, then the official AUTO TIPs).
- **The human player's NECTAR, and `PickNectar`.** One NECTAR is owed for each TIP of our HIVE (G426.A). By
  default it is dropped mid-zone 2 s after the TIP (`AutoSim.HUMAN_DELAY_S`), and now only once no robot's frame
  is in the LOADING ZONE or within 2 in of it (G427.C: its first touch is the tile). The drop is a placeholder
  and a rough one: about one in five rolls off the tape. `BIOBUZZ_AUTO_HUMAN_ENTRY=aim` is the aimed roll, and
  `BIOBUZZ_AUTO_HUMAN_AIM_ROLLS` gives each NECTAR its own, `spot | from | speed | facing` with `;` between:
  `"32.8,122.7,195.7|9,116|15|facing;RIGHT_AUTO_OFFSET|5.5,96|18"` rolls the first at a robot standing on that
  pose from (9, 116) at 15 in/s once the robot's intake faces it and 0.5 s more (the human watches the robot
  turn; nobody signals anybody), and the second at `RIGHT_AUTO_OFFSET` as soon as it is owed. Every roll number
  is a placeholder until a floor drill.
  `PickNectar` is the card that takes it (`AutoSim.pickNectar`), a grab as `GardenGather` is: from where it is
  called, facing the zone, it drives the intake onto our NECTAR lying in or within 12 in of the zone at 30 in/s
  and comes back; a NECTAR it sees rolling toward it it waits for instead (2.5 s at most, and goes to get it if it stops short within reach); with none in the
  webcam's view it gives up after 1 s (`BIOBUZZ_SIM_NECTAR_GIVE_UP_S`), and with a full lane it does nothing.
  **On the robot it is a placeholder** (`AutoRegistration.PLACEHOLDERS`): the card ends at once and the match log
  says so. A FLOWER pick after it keeps the NECTAR and tops the lane up to four.
  The three real cards are simulated as the robot's are: `CatchNectar` (the intake on while a wait runs it
  alongside), `NectarIn` (the lane holds our own NECTAR) and `LaunchOneAimed` (one piece on the turret, ended at
  its shot, `LaunchCards.launchOneAimedFeedS` its backstop; a design with its turret locked refuses and keeps the
  piece). A request's `"humanAimRolls"` is the same roll list (an entry may set its own; `"none"` is the drop, and
  a fifth field holds a roll back that many seconds after the TIP), and `"launchOneFeedS"` sets a `LaunchOne`'s
  feed in the simulator: the robot's 0.5 s ends before the simulated first ball (0.85 s), so a simulated
  `LaunchOne` after a drive fires nothing. The study and the draft that use them are in
  `doc/human-nectar-auto.md` § "28 Nov 2026"; the robot checks in `doc/robot-todo.md`, "Human NECTAR in AUTO".
- **The launcher fires at the robot's one setpoint.** The real robot's designs fire every shot at master's
  `LauncherSubsystem.targetTicksPerSecond` (`RobotDesign.fixedSetpoint`), at one pitch, whatever the distance,
  so a shot from nearer or further than RIGHT_START goes long or short. **Measured:** the setpoint, and that it
  is the middle of the window at RIGHT_START (1 Nov: 1575 short, 1625 long; 4 Nov: 4 of 4), which fixes the
  ticks-to-exit-speed conversion: the simulator finds the speeds that score from RIGHT_START and puts 1595 in
  their middle. **Placeholders:** the pitch, 75° (`setpointPitchDeg`; no hood angle is in master's code), fitted
  to the 4 Nov video's volley from LEFT_LAUNCH_OFFSET (41 in) going long (the simulator scores about 1 in 8
  there; it scored all of them at the ideal speed); the shot-to-shot spread (`setpointSpeedSpread`,
  `setpointAngleSpreadRad`, the old 1.5% and 0.8°). The simulated CELL is more forgiving than the field's:
  from RIGHT_START it keeps pieces from about 1500 to 1650 ticks/s where the robot's tuning shows about ±1.5%
  (a real CELL spits a piece that hits its back or lip too fast). `LauncherSetpointTest`
  (`BIOBUZZ_SIM_CHECKS=1`) checks both spots; `BIOBUZZ_SIM_IDEAL_SPEED=1` puts back the speed per distance.
- **A loose row, and the what-ifs for `doc/three-tips.md`** (11 Nov 2026). All sim only; the robot has none of these cards.
  - `SweepRow`: the robot creeps straight ahead with the intake on over a row of loose pieces lying along its
    line (a partner's 4 preloads left on the tiles, or the GARDEN's row along the wall), until it is full or has
    gone 18 in. At driving speed the simulated intake takes the first piece and knocks the rest away, since it
    takes one piece every `intakeIntervalS`. **Placeholder:** the creep, 6 in/s (`AutoSim.sweepRowSpeedInPerS`,
    `BIOBUZZ_SIM_SWEEP_SPEED`): three quarters of a POLLEN's width every 0.35 s. Nobody has timed the robot over
    a loose row; its GARDEN gathers in practice took 0 to 2 of 4 (#508).
  - `CollectSeen` now reaches a piece with the real robot's intake, which takes on contact: its chase used to
    stop a path's last 4 in short of the piece.
  - A stand-in whose class name has `Stage` sets its 4 preloads along its left side at its own start
    (`partner-l-stage-park` waits 2 s, then drives off and parks, leaving them); `StageFront` sets them across its front.
  - `StreamOn` with `BIOBUZZ_AUTO_DESIGN_SET="compensatesMotion=true"` is launching while moving: the shot is
    led for the robot's own speed. **Placeholder:** the lead is perfect, and a moving shot stays in as often
    as a standing one from that range. Without the lead the robot's speed is added to the ball and most miss.
    `BIOBUZZ_AUTO_FIRE_STILL=1` is the opposite what-if: no shot leaves unless the robot is still, so `StreamOn`
    fires only at stops (seated on a FLOWER, or waiting at a spot).
  - `BIOBUZZ_AUTO_DESIGN_SET="shotIntervalS=0.47"` sets the seconds between shots (the simulator's own is the
    3.5 s set feed over 4; Belding's balls left 0.47 s apart after a first at 0.75 s).
  - `BIOBUZZ_SIM_PRELOADS_MISS=1` (or `2`) sends that robot's first four shots wide, for a pair run as
    `BIOBUZZ_AUTO_STUDY="A,B"`: 1 is the first Auto, 2 the second. `BIOBUZZ_AUTO_PARTNER_SPEED` sets the
    second robot's speed, so `"A,B@40"` with it at 50 is "the first robot 20% slow".
  - `BIOBUZZ_SIM_LAUNCH_ALL_FEED_S` sets a LaunchAll's set feed time in the simulator only (the robot's is
    `LaunchCards.launchAllFeedS`), for "what would a shorter feed buy".
  - `BIOBUZZ_SIM_TYPICAL_LAUNCH_ALL`, `_PICK_FLOWER`, `_GARDEN_GATHER`: the typical seconds the endgame guard
    plans with, in place of master's `AutoRegistration` constants. A what-if that speeds a mechanism up sets
    its typical time to match, or the guard parks for a volley that would have fitted.
    `BIOBUZZ_SIM_GARDEN_S` sets the least a `GardenGather` takes.
  - `BIOBUZZ_SIM_CORNER_WHEELS=off`: the real robot without its corner wheels, for a before-and-after.
  - Every STUDY line is followed by `by 30 s: TIP1 a/n TIP2 b/n TIP3 c/n`: the same TIPs counted only when
    complete by the end of AUTO's 30 s. The STUDY line itself also counts a TIP that completes in the
    transition (§10.5 B), which the endgame guard does not plan on.
  - `BothCellsSpotScanTest` (`BIOBUZZ_SIM_BOTH_CELLS=1`): the share of shots the simulated CELLs keep from a
    grid of spots, at each CELL. No spot keeps both: the CELLs open away from each other.
- **The human's long roll** (`BIOBUZZ_AUTO_HUMAN_ENTRY=aim`, for PR #424's study): each owed NECTAR is rolled
  from the LOADING ZONE (released on the tile at `AutoSim.humanAimFrom`, (5.5, 95) for red) at the intake mouth
  of a robot on a team spot (`BIOBUZZ_AUTO_HUMAN_AIM_SPOT`, a `spots.json` name or `x,y,heading`;
  (41, 20, 68.7°) by default, the old RIGHT_LAUNCH_OFFSET spot), at 21 ± 2 in/s (`_AIM_SPEED`) with a 2° aim spread (`_AIM_SPREAD_DEG`), once
  no robot is within 12 in of the release and not before `_AIM_AT_S` on the match clock if set;
  `BIOBUZZ_AUTO_HUMAN_BANK=N` banks them. Every number is a placeholder until the long-roll drill measures it.
  Off by default; `HumanRollTest` (`BIOBUZZ_SIM_CHECKS=1`) checks a dead-on roll reaches the spot's robot.
- **Results.** Each partner run gets its own folder, `<partner .pp name>/<timing name>/`, with its
  `result.json` and logs, and the top `result.json` carries `entries`: one row per run with the
  points, our launches (and how many went at a down CELL), the TIPs and when, the partner's last
  shot and our first CellUp (the TIP lag, seed by seed), how our first wait ended and when, the
  first robot collision and whether we parked. Which partners each Auto runs with is in
  `TeamCode/autos/README.md`.
- **A paired Auto** (R-Clockwise beside L-Clockwise, `TeamCode/autos/clockwise.md`) is run as our Auto with
  the other half as a `partners` entry, and a request may also say:
  - `"loop": "clockwise"`: both robots are checked against the one-way loop. Beside the HIVE (21 in either
    side of the field's centre line), a robot at x 45 in or beyond, as drawn for RED, is in the lane under
    the HIVE and may only go from the left end to the right; nearer the wall it is in the outside lane and
    may only go from the right end to the left. More than 3 in the other way is reported (`againstLoopAt`,
    `againstLoopLane`); nothing is stopped.
  - `"picks"` and `"partnerPicks"` (the request's, or an entry's own): each robot's INIT menu, by row name:
    a choice by its name (`{"Pickup": "GARDEN"}`, `{"Shot trigger": "TIMER"}`) or a time in seconds
    (`{"T2 LEFT up by": 13}`). The simulator hands them to the generated Auto as `InitOptions` does.
  - `"oursFails": "misses preloads"` on an entry, or `"fails": "misses preloads"` for its partner: that
    robot's first volley goes wide, as `"misses"` sends every one, and the rest are aimed as usual. For
    forcing a pair onto its fallback rows.
  - `"ourSpeed": 40` on an entry: our own drive profile for that entry, so either robot of a pair can be
    the slow one.
  - `"ourLaunchS": 0.45` on the request or an entry: a what-if, the seconds between our own shots (the
    partner's is its `"timing": {"launchS": …}`). With `BIOBUZZ_SIM_VOLLEY_PLANNED_S=2.4` the endgame guard
    plans a volley at that length, where it otherwise plans master's `LAUNCH_ALL_TYPICAL_S`. Together they
    ask what a shorter volley would let an Auto go for; neither is the robot.

  Each row then also carries `tipsBy30` (TIPs complete at 30 s; `autoTips` also takes one that completes in
  the transition), `hitHiveAt` and `partnerHitHiveAt`, `crossedAt` and `partnerCrossedAt` (a corner over the
  field's centre line), and `againstLoopAt` and `partnerAgainstLoopAt`.
- **From the Visualizer**, Save & Simulate to `master` commits the `.pp`, its Java and the Auto's
  own `TeamCode/sim-requests/<name>.json` to an `auto/<name>` branch and opens a pull request that
  merges itself once CI passes (the fast lane, `.github/CONTRIBUTING.md`). The "Simulate Auto"
  workflow runs the request on that branch, the Auto alone and then each partner run, and
  publishes the result and the best and typical logs to the `sim-results` branch, where the
  Visualizer reads them back: the Auto alone at `<auto>/latest.json` as before, each partner run at
  `<auto>/<commit>/<partner>/<timing>/` and `<auto>/with/<partner>/<timing>/latest.json`, and the
  job summary shows the results table. Partner runs take fewer seeds so the job stays under about
  five minutes.
- **Its points are shown, never enforced.** No test fails an Auto for scoring less: when time is
  short, a check like that could keep a needed fix off the robot (31 Oct 2026). Only
  `SimulatorSmokeTest` (one seed of R-Solo, about a second) runs with the unit tests; the other
  simulator tests are opt-in by environment variable, so CI stays fast.

The simulator grew on the `claude/simulator` branch, with 88 what-if robot designs; it came to
master with only the real robot. That branch's README has the studies of the old designs.

## The `vision` package

`TeamCode/src/main/java/org/firstinspires/ftc/teamcode/vision/` tracks the BIOBUZZ
HIVE CELLs with a Limelight 3A. It reports where a cell is **relative to the
robot** — range, bearing and elevation in the chassis frame — and deliberately
produces no field pose.

### Why it does not produce a field pose yet

BIOBUZZ publishes no AprilTag field positions. Not imprecise ones — none:

```
AprilTagGameDatabase.getBioBuzzTagLibrary()
  getAllTags()      -> empty
  lookupTag(30..45) -> null for every id
  getAllClusters()  -> 4 clusters, every fieldPosition = (0, 0, 0)
```

Those zeros are deliberate rather than an unfilled TODO — the same convention FIRST
used in DECODE, where the fixed goal tags 20/24 carried real coordinates while the
Obelisk tags 21-23, repositioned between matches, were published as zeros. The SDK
12.0 release notes say why, in bold: *"Unfortunately, since BIOBUZZ AprilTags move,
they are not suitable for absolute Field Localization."*

**Read that statement carefully — it is narrower than it first looks.** FIRST cannot
ship one field position per tag in a library every team shares, so their library does
not support localization. That is not the same as the poses being unknowable. The
HIVE CELLs are bistable: they pivot between two mechanically-defined positions and
dwell there (hence `Goal Pivot Assembly` and the flanged bearings in the field CAD).
Two known poses per cluster is a perfectly tractable thing to model — it is just
something a team has to measure and maintain itself, which is exactly why FIRST
cannot do it for everyone.

So the plan is a field pose derived from **eight** measured cluster poses — four
cells, two states each — plus a state classifier and a transition filter. See
"Open work" below. Until those poses are measured, this package reports only
robot-relative geometry, which is what a turret needs anyway and is the substrate
the field-pose layer will sit on.

#### Why we will compute it ourselves rather than use MegaTag

`Limelight3A.uploadFieldmap()` exists, so uploading a per-state `.fmap` and letting
MegaTag solve looks tempting. Don't: **the four cells can be in different states at
the same time**, so no single field map is ever correct. Solving from whichever cells
are visible, each with its own state, handles mixed states naturally. Runtime map
swapping would also be slow and would still be wrong half the time.

Nothing here calls `getBotpose()`, `getBotpose_MT2()` or `updateRobotOrientation()`,
and the field-pose layer should not either.

#### Localization from these tags is a correction, not a reset

A damped, pivoting, volunteer-assembled game element will not return to precisely the
same pose on every tip. A hive-derived pose deserves considerably larger covariance
than a wall tag would, should be gated against odometry, and should never hard-reset
the pose estimate. The spread across many tips is worth measuring: in **Vision: HIVE &
Pose**, hold still facing a cell, tip it by hand between readings, and watch the camera
jitter line.

### What the SDK does publish, and how we use it

Cluster-internal geometry is real and useful. Each cell carries four tags at
published offsets from the cluster origin, and that origin sits at the centre of
the cell opening rather than on the tags themselves:

| Cell | Tag ids | Member offsets (in, cluster frame) |
|---|---|---|
| `RED_SCORING` | 30-33 | x = -6.5 / -2.75 / +2.75 / +6.5 |
| `RED_AUDIENCE` | 34-37 | y = +7.1874 (all members) |
| `BLUE_AUDIENCE` | 38-41 | z = -5.6220 (all members) |
| `BLUE_SCORING` | 42-45 | tag size 3.25" |

So one visible tag locates the cell, and two or more locate the centre of the tag
row *exactly* — the lateral axis falls out of the tag positions, no orientation
convention needed. That is what keeps the aim point from jumping as members drop
in and out of view, which is the failure mode of picking a single best tag each
frame. With only one tag visible the lateral direction is unknowable and the point
can sit up to 6.5" off along the row; `CellSighting.lateralCorrectionApplied()`
reports that case rather than hiding it.

Cell *identity* is read from the SDK at runtime through the public
`AprilTagLibrary.lookupCluster(int)`, so a future correction is picked up for free.
The member offsets are not reachable through public API — `clusterMembers` is
package-private — so they are transcribed in `BiobuzzTags` and `BiobuzzTagsTest`
reads the SDK's real values reflectively and fails if the two ever drift apart.

### Two conventions that need ten minutes on the robot

Everything above is verified against the SDK and covered by unit tests. Two things
cannot be settled without hardware, and both are isolated to one place each:

1. **The camera's axis convention.** Limelight documents `targetpose_cameraspace`
   as +X right, +Y down, +Z forward, but the FTC SDK wrapper passes the three
   numbers straight through from the camera's JSON without normalising them, so
   nothing in the SDK proves it. Checked on 19429 on 3 Oct 2026 (#156): range within
   about an inch and row height within 0.2 in of a tape. If it is ever in doubt again,
   fix `CameraMount.cameraAxesToRobotAxes` — one method, and `CameraMountTest` covers
   the rest of the chain. (The raw per-tag check OpMode, `VisionTagDump`, is in git
   history.)
2. **The offset from the tag row out to the cell opening.** A fixed
   `(0, +7.187, -5.622)` inches in the cluster plane, but applying it needs the
   cluster's 3D orientation, which needs the Euler convention the Limelight reports
   yaw/pitch/roll in — also not pinned down by the SDK. It is mostly vertical and
   depthward, so it barely affects bearing. **A turret aiming on bearing can ignore
   it; a shooter solving for elevation cannot.**

### Setup this depends on

- Limelight in the hardware map as `DeviceNames.LIMELIGHT` (`limelight`), which
  both competition robots' `robot_*.xml` declare. See
  [The Limelight: an Ethernet device](#the-limelight-an-ethernet-device-not-a-hub-device).
  Check **Link: ok** before reading anything else.
- An AprilTag pipeline with tag size set to **3.25"**. Get this wrong and every
  range is off by a constant factor, with nothing about the output looking broken.
- That pipeline emitting **full 3D pose**. Without it no sighting can be built at
  all; `LimelightVisionSubsystem.framesMissing3dPose()` counts the case and **Vision:
  HIVE & Pose** says so in its Tags section, so the failure says what it is instead of
  just reporting "no target".

### The vision OpMode

There is one: **Vision: HIVE & Pose** (Utility menu). It shows the HIVEs, every CELL in
view (state, row height, range, bearing), odometry against the camera, each tag's gate
verdict and residual, the stationary fix, and how much the camera jitters while still.
It needs no setup: it starts from the red audience start, its buttons switch what it
tests, and the match log keeps its numbers. Anything new to try with the camera goes
into it, not into another OpMode. The four single-purpose vision OpModes it replaced
(Raw Tag Dump, Sighting Diagnostics, Noise Tuner, Tag Tilt) are in git history.

### Published HIVE geometry

`HiveGeometry` transcribes what the Competition Manual does publish, each value
tagged with the figure it came from. `HiveGeometryTest` cross-checks the numbers
against each other, because the manual over-determines the geometry and that
redundancy catches a misread figure at build time rather than on the field.

| | | source |
|---|---|---|
| Pivot axis above tiles | 43.95 in | §9.6.1, Fig 9-8 |
| CELL tilt from horizontal | 30° | Fig 9-10 |
| CELL spacing within a HIVE | 18.84 in | Fig 9-9 |
| Red↔blue HIVE centre spacing | 25.5 in | Fig 9-10 |
| Bottom of HIVE above tiles | 25.5 in | Fig 9-10 |
| Raised opening, bottom / top | 53.5 / 65.6 in | Fig 9-10 |
| Frame width × depth | 49.46 × 38.95 in | §9.6.1 |
| CELL opening | 20 × 14 × 12 in | §9.6.2, Fig 9-11 |

The one derived number that matters: **a given cell's tags rise about 9.42 in
between its lowered and raised positions.** For any point rigidly attached to the
rocker the difference works out to `2 · dx · sin(tilt)`, where `dx` is its
horizontal distance from the pivot with the rocker level — the vertical component
cancels — so it comes out to `CELL_SPACING_IN · sin(30°)` without needing to know
where the tag plane sits. That is what makes height a usable state discriminator
before anything has been measured, and it is what sets the classifier tolerance.

A useful self-check fell out of this: the manual's own opening heights span
65.6 − 53.5 = 12.1 in, and a 14 in opening tilted 30° from horizontal spans
14·cos(30°) = 12.12 in. That agreement is what confirms the 30° is measured from
horizontal rather than from vertical. It is a test, not a comment.

**What the manual does not publish is any XY coordinate for the clusters.** §9.9
is explicit that the sticker's Reference Holes "can be used to measure the location
of the AprilTag Cluster relative to the rest of the FIELD" — FIRST expects teams to
measure it, and the Initial Field Element Assembly Guide likewise locates the
sticker by hole alignment with no numeric offsets. So the eight cluster poses are
still an open measurement task.

### Cell state: UP, DOWN, or don't ask

Because the cells are bistable, "where is this cell" reduces to "which of two poses,
and what are the two". `CellStateTracker` answers the first half.

It classifies on the **height of the tag row above the floor**, which falls straight
out of the measurement and depends only on the camera's axis convention — not on the
Euler convention for yaw/pitch/roll, which nothing in the SDK pins down. Orientation
would work too and is worth adding as a confirming second opinion later, but height
needs one fewer unverified assumption in the path to a decision that gates
localization.

Two properties are deliberate and worth not "fixing":

- **A height matching neither nominal classifies as UNKNOWN.** That is the transition
  signal — it means the tracker never has to detect motion directly.
- **Confirming a state is slow, losing one is instant.** Establishing UP or DOWN takes
  several consecutive agreeing frames spanning a dwell time; a single contrary frame
  drops it. Briefly reporting UNKNOWN during a real tip costs nothing. Confidently
  reporting a stale UP for a cell that has already dropped injects a badly wrong pose.

`CellStateTracker.Geometry` defaults both nominal heights to NaN, which makes every
cell report UNKNOWN until someone measures them. That is intentional; an unmeasured
field is not a reason to guess. **Vision: HIVE & Pose** prints the measured row height
of each CELL in view, so settling a cell and reading it off is the whole procedure.

### Open work

Ordered roughly by what unblocks what.

1. **Measure the two tag-row heights** and put them in `CellStateTracker.Geometry`.
   Until this happens the state classifier returns UNKNOWN for everything and no
   field pose is derivable. The manual gives the *difference* (~9.42 in, above) but
   not the absolutes. Cheapest possible task — settle a cell, read the labelled row
   height off the diagnostics OpMode, tip it, read it again. The two readings should
   come out about 9.4 in apart; if they don't, something upstream is wrong and worth
   chasing before going further.
2. **Measure the eight cluster poses** — four cells, two states each — in field
   coordinates. Not published, so this comes from the field CAD checked against a
   real field, or from the Reference Holes as §9.9 suggests. This is the actual
   input the field-pose layer needs. `HiveGeometry` constrains the answer: the HIVE
   structure is centred on the field, the two HIVES are 25.5 in apart laterally, and
   each cell sits about 8.2 in horizontally and 4.7 in vertically from its pivot at
   43.95 in.
3. **Build the field-pose layer.** Robot-in-field from cell-in-field composed with
   the measured cell-relative geometry, solving from whichever cells are visible and
   settled, each with its own state. Gate every candidate against odometry so a
   misclassified state or a mid-tip reading is rejected before it reaches the
   estimator.
   > **Update:** built. The estimator is Pedro 3's own `FusionLocalizer` (it ships in
   > `core`); the `localization` package adds only `CellFix` — a settled CELL sighting
   > plus the Pinpoint heading gives the robot position — and `HiveFieldPoints`, the
   > eight row-centre points, NaN until item 2 fills them. No tag orientation convention
   > is needed. Until item 2, the robot runs on the Pinpoint alone. The gate against
   > odometry described above was deliberately left to Pedro's filter: add one only if a
   > robot shows it is needed.
4. **Measure tip-to-tip repeatability.** In **Vision: HIVE & Pose**, hold still facing a
   cell and tip it by hand between readings of the jitter line. The spread across tips — not the frame-to-frame
   noise — is what sets the covariance a hive-derived pose deserves.
5. **Add orientation as a confirming discriminator**, once the Limelight's Euler
   convention has been established on the robot.

#### Settled: can the camera see the lowered cell's tags?

**From the start positions, no — measured on 19429 (#156).** Facing the red HIVE from the
red audience start, the UP CELL's four tags read cleanly; tipped DOWN, its tags face away and
the CELL drops out of the sighting list. Mid-tip, one tag stayed in view while the row fell
about 7 in (50 → 43 in) with the state reading UNKNOWN, then it was lost. So a TIP shows as
"UNKNOWN, height falling" first and "tags gone" second; `HiveTracker` uses both. The DOWN
height in `CellStateTracker.Geometry` is therefore a tape measurement, not a camera reading.
Other viewpoints (far side, steep angles) are untested.

### HIVE tracking and camera localization, end to end (#157)

The measured numbers, all from 19429 on 3 Oct 2026 (#156):

| What | Value | Where it lives |
|---|---|---|
| Camera mount | fwd 4, left 0, up 14 in, pitch 45°, yaw 0 | `CameraMount` |
| Tag row height | UP 50.2 in (camera), DOWN 35.0 in (tape) | `CellStateTracker.Geometry` |
| Row swing | ~15 in, not the 9.4 in `HiveGeometry.STATE_HEIGHT_DELTA_IN` derives: the tags sit ~15 in from the pivot, not at the CELL centre | — |
| CELL field points | All eight from the field CAD (axle on the centre line, row 14.25 in out and 1.52 in below it); the camera put the raised AUDIENCE rows within an inch of it | `HiveFieldPoints` |
| TIP time | ~2.5 s, from one video; provisional | `HiveTracker.Tuning.tipSeconds` |

**TIP tracking.** `CellStateTracker` says what each CELL is now (UP / DOWN / UNKNOWN, by
height). `HiveSubsystem` (`robot.hive`) feeds one `HiveTracker` per HIVE: a CELL seen mid-tip,
or a settled CELL lost while the robot holds still, starts a TIP; after `tipSeconds` the other
CELL is assumed up until the camera says otherwise.

**Localization, DECODE's shape without MegaTag.** Every tag on a settled CELL has a known field
position (`HiveFieldPoints.tagPosition`): its row centre plus its own offset along the row, which a
TIP leaves alone because the row runs along the axle. So **tags in view on both HIVEs give the
robot's whole pose** by a least-squares fit (`CellFix.fit`), the way MegaTag1 did; **one tag plus
the Pinpoint's heading gives the position exactly**. The fit has a heading only when its tags'
lever (root-sum-square distance from their middle) reaches `minFitLeverIn`, 30 in, which tags on
one CELL (lever 10 at most) never do: see "Why heading comes from the Pinpoint" below for the
measurement. `DriveSubsystem` uses it three ways, and the Pinpoint carries the pose in between:

1. **Seed.** No declared start and no Auto handoff: the pose is set once three camera poses in a
   row agree. The driver's field-centric forward does not move.
2. **Relocalize** on demand (`relocalizeFromCamera()`): once the pose is referenced, x and y only,
   heading kept, refused beyond 18 in.
3. **Would-relocalize.** Whenever the robot is still and a settled CELL is in view, record how far
   the camera says the pose is off, without acting. This is the measurement that decides whether
   stationary relocalizing should ever act.

Continuous camera fixes (`LocalizationTuning.continuousFixes`) are **off by default**: a tuned
Pinpoint holds a match on its own, the tags sit on flexing polycarbonate, and a bad fix drags the
pose somewhere false (Chief Delphi thread 524104, #3, #4, #15). #82 session 5 is where that gets
measured.

#### The camera fix: gates, averaging, and how to tune it

**Why heading comes from the Pinpoint.** A CELL's four tags span 13 in. Solving the robot's
heading from them (`CellFix.fit`) divides each tag's position noise, about 0.5 in at 55–60 in, by
the tags' lever (root-sum-square distance from their middle), and at 60 in each degree of heading
moves the position an inch. Measured on 20245, 2 Nov 2026, robot still, camera heading minus the
Pinpoint's: two tags on one CELL (lever 3–7 in) wandered ±12° and sat 22° out for a whole run; a
CELL's four (lever 10) sat 3° out; seven or eight tags on both HIVEs (lever 35–39) agreed within
1°. So the fit returns no heading under `minFitLeverIn` (30 in: both HIVEs, seen well), and
everything that takes a camera heading (the seed, the start override, the heading-checked reset,
the "Heading" line) goes quiet rather than wrong without one. The Pinpoint's heading is far
steadier, so once the pose is referenced each tag gives a position on its own: its field point
minus where the robot sees it, rotated into the field by the Pinpoint heading (`CellFix.position`).

**The gates** (`localization/TagGate`, one frame at a time). They are FRC 3572's (`Robot-2026`,
`Vision.java`), adapted to moving tags and to a camera that reports no ambiguity:

| Check | Drops | Tunable |
|---|---|---|
| Height | a tag whose measured height is off its map height (UP 49.8 / DOWN 35.5 in): pitch error, a flexing CELL, a misread state | `maxTagHeightErrorIn` |
| Range | a tag too far away | `maxTagRangeIn` |
| Outlier | a tag whose position is far from the other tags' median (stands in for Wavelength's ambiguity check) | `tagOutlierIn` |
| Tag count | a frame with too few tags left: one tag cannot be cross-checked | `minFixTags` |
| Field | a frame that puts the robot off the field | — |

UP against DOWN is the tracker's job (`CellStateTracker`, by height), not the gate's: a tag's UP
and DOWN positions are only 1.5 in apart along the floor, but 14 in apart in height.

**Stationary fixes.** While the robot holds still (`stillSpeedInPerSec`, `stillTurnDegPerSec`,
`stillForMs`), `stillFixFrames` gated frames are averaged (`FixAverager`). If they agree to within
`maxFixSpreadIn` and sit within `maxFixJumpIn` of the pose, their mean goes into Pedro's filter
through `addMeasurement`, heading NaN, with one frame's variance. Averaging removes jitter, not a
mount or field-point error, so dividing the variance by the frame count would claim more than it
knows. This is a blend, not a snap, so the filter can still weigh a bad fix against the Pinpoint.
`stillFixes` is **on** since 20 Nov 2026: in L-UnderHive on 20245 the pose ran 1.9 to 2.5 in off
the camera from INIT on (the robot placed about 2.5 in off LEFT_START), uncorrected, and the GARDEN
gather stopped about 1.2 in short of the side wall; with still fixes switched on in Panels the next
run's gather drove into the wall and took all 4. The Robot page says how each batch went
(`APPLIED`; `READY` means it would have applied, with the switch off for that run).

**The reset spots.** `ResetPositions` holds two measured poses per alliance: the corners on its
wall to the driver's left (D-pad left) and right (D-pad right), where the robot squares into both
walls, so heading is known too. The button sets the whole pose, and is the gyro reset as well:
field-centric forward becomes the alliance's driver forward, as at PLAY, since a robot squared into
the corner faces that way. Drivers lose forward and the pose together, and were holding the corner
and then D-pad up (4 Nov 2026); D-pad up alone still squares forward to the robot's facing anywhere.
That also gives a TeleOp started without an Auto handoff a field heading. The driver picks the corner by the button, never "the
nearest corner": picking the nearest corner trusts the pose that is being reset. Each stays NaN
(its button says so) until measured.

**A vision session** (robot, `Vision: HIVE & Pose`, a field with HIVEs). Nothing to set in Panels:
the OpMode starts from a known pose, a button switches fixes, and the match log records every
tag's residual and the jitter. Afterwards, hand the session's match log to whoever changes the
code (a Claude session can read it): the numbers come off the log, not off someone's notes.

1. **Start known.** Place the robot on the red audience start, INIT `Vision: HIVE & Pose`, and
   check the start line agrees.
2. **Mount and field points.** Stand still facing a CELL, then turn on the spot through two more
   headings, then drive to one or two other spots. The Tags section shows, per tag, the robot it
   implies minus odometry, in field axes and in robot axes. A residual that **turns with the
   robot** (steady in robot axes) is the camera mount (`CameraMount`): pitch if it grows with range,
   yaw if it is sideways. One that **stays put on the field** (steady in field axes, at every
   heading) is that tag's field point (`HiveFieldPoints`). A height error the same on every tag is
   pitch or mount height. The goal is under 1 in; the fix goes into the code from the log.
3. **Jitter.** Each time the robot holds still facing a HIVE, the jitter line gives the camera's
   standard deviation at that range: `fixSigmaIn` and `fixSigmaPerInch` come from two or three of
   those.
4. **Fixes.** D-pad right turns stationary fixes on for that run. Push the robot a few inches by
   hand, stop facing a HIVE, and watch the pose come back. Then the real test: Basic Drive on
   #82 session 1's taped path, with `LocalizationTuning.stillFixes` set in code, against without.
5. **Continuous fixes** are their own session, later (#82 session 5).

**The short form: a marked spot and R1.** Put the robot on a calibration spot's marks
(`localization/CalibrationSpots`: red audience, red far wall, blue audience wall, blue far wall,
each a wall plus a seam facing a HIVE) and hold still. Vision: HIVE & Pose's "Camera calibration"
block averages the camera's error against that spot by itself over 50 still frames
(`localization/CameraCalibration`), starting over if the robot moves, and shows the `CameraMount`
forward/left that would zero it; R1 applies them for that run and writes them to the match log
(`CameraCalibration/<spot>` on the Metadata tab), where they are read from to commit. The maths is
one line: a mount wrong by *d* puts every tag's robot at *−d*, so new = old + the residual in robot
axes; `CameraCalibrationTest` closes that loop through `CameraMount` and `CellFix`. One spot cannot
tell a mount error from a HIVE point or a placement that is off on this field, and turning on the
spot is no use (the camera is pitched up at the HIVE): R2 sets the pose to the next spot, the robot
goes on those marks, R1 again, and the "Spots so far" line says AGREE (the mount: commit) or DIFFER
(not the mount). Red audience and red far wall see the same HIVE from opposite sides, the pair that
decides it.
Height is shown and never applied (on 20245 the value that zeroed it, 12 in, contradicted a tape,
14 in; cause unknown, position unaffected).

Which way each row runs along the field (`HiveFieldPoints.clusterXAlongFieldX`) follows from the
SDK's cluster layout: the opening sits at +y, -z of the row in cluster axes, the opening faces away
from the axle and the tags face down, so x = y × z points along +x for an AUDIENCE CELL and -x for
a SCORING one. That predicted RED_AUDIENCE, which was then measured. The other three are derived;
facing each in Vision: HIVE & Pose confirms it (its Tags section lists the ids: highest id on the
robot's right facing +y for AUDIENCE, left for SCORING).

**Seeing it.** `Vision: HIVE & Pose` drives the robot and shows all of it: on the Driver Station
the HIVEs, the CELLs in view, odometry against camera, and the would-relocalize gap; in Panels,
graphs of each CELL's height and rocker angle (a TIP is a clean curve) and a field view with the
odometry robot in the alliance's colour (red, blue, white with none), the camera's robot in amber,
and the CELLs' tag rows as dots. A relocalizes, Y resets field-centric forward.

**The SDK's orientation names are not Limelight's.** The SDK builds a tag's `Pose3D` as
`new YawPitchRollAngles(DEGREES, rz, ry, rx)` (Hardware 12.0.0, `LLResult.createPose3DRobot`),
so `getRoll()` is the turn about camera X, which Limelight's docs call "pitch". The tag tilt of
a tipping CELL seen head-on is in `getRoll()`. Nothing depends on the rotation order (the
tracker reads state from height); the OpMode that was built to settle it, `VisionTagTilt`, is in
git history.

### What was dropped from the DECODE port, and why

| Dropped | Why |
|---|---|
| MegaTag1/MegaTag2 pose, `PoseFrames` MT converters | No single field map is ever correct, since cells can be in different states at once. The field-pose layer will compute this itself |
| `shouldUpdateOdometry()` / relocalization gate | Will return, gated on cell state and innovation rather than on tag freshness alone |
| `setRobotHeading()` / `updateRobotOrientation()` | Only feeds MegaTag2 |
| `FieldConstants` | DECODE game geometry — goals, motif tags, incenter/Chebyshev aim points. None of it transfers |
| `RobotState` global statics | Process-global mutable state written from inside a constructor |
| Mecanum drive code in the pattern-recognition OpMode | Out of scope; there is no drivetrain yet |
| Reflective `getTargetArea` / `getPoseAmbiguity` lookups | `getTargetArea()` is ordinary public API, and `getPoseAmbiguity()` does not exist on `LLResultTypes.FiducialResult` at all — that fallback silently returned 0.0 every time |


## AdvantageScope

> **Superseded, 24 Sep 2026 — read this first.** This section describes running
> AdvantageScope on your laptop against FTC Dashboard's packet stream. **FTC
> Dashboard is no longer installed**, so that stream does not exist and none of
> the instructions below currently work. See [Why FTC Dashboard is not in the
> dependency set](#why-ftc-dashboard-is-not-in-the-dependency-set). Getting
> The section is kept because the reasoning in it is still correct about
> everything except whether the data path exists.
>
> **Settled, 25 Sep 2026.** This banner previously said getting AdvantageScope
> back "is wanted and is tracked separately". It is not being got back. The
> stack is Sloth + Panels + Pedro + Ivy, and Panels' Graph and Capture views do
> this job. See [The Panels stack](#the-panels-stack-seeing-data-and-changing-values-at-a-meeting).
>
> **History note.** From #38 until #56 this section told you to open AdvantageScope
> **on the robot** at `http://192.168.43.1:8080/as/`, via the
> `page.j5155.AdvantageScope:lite` dependency. That dependency wants port 8080,
> which FTC Dashboard already binds — see below. It is gone. AdvantageScope still
> works; it runs on your laptop instead.
>
> **Correction, same day.** #56 was first written up as the *cause* of a Control
> Hub that would not start. It was not. With the dependency removed and a full
> reinstall confirmed on the hub, the Robot Controller kept dying in the same
> `BindException` restart loop. Two NanoHTTPD servers wanting 8080 is a real
> conflict and the removal stands on that alone — but it did not fix the outage,
> and the cause of that outage was still open when this was written. Do not read
> the section below as a closed case.

Run AdvantageScope on a laptop and point it at the robot's **FTC Dashboard**
stream. It is not automatic — you have to tell it where the robot is and which
kind of source it is:

1. In AdvantageScope's preferences, set the **robot address** to `192.168.43.1`
   (the Control Hub) and the **live source** to **FTC Dashboard**.
2. **File → Connect to Robot.**

Once connected, anything published as a `TelemetryPacket` shows up, Pedro
Pathing's output included.

> Nobody on the team has run this end to end yet, so treat the menu names as
> approximate. If your build words them differently, correct this list rather
> than working around it.

Keys are slash-delimited on purpose: AdvantageScope renders `launcher/left/…` as a
browsable tree. Publish flat keys and you get thirty loose series instead of one
node per mechanism.

Field assets are a one-time download from Mechanical-Advantage's
[AdvantageScopeAssets](https://github.com/Mechanical-Advantage/AdvantageScopeAssets/releases/tag/bundles-v1)
(`AllAssetsDefaultFTC.zip`, refreshed 2026-09-12). **It does contain the BIOBUZZ
field** — `Field2d_20262027FTCFieldV1` and `Field3d_20262027FTCFieldV1`, declaring
`"isFTC": true`, `"coordinateSystem": "center-rotated"` and a 143.182-inch square.
DECODE and 2024-2025 are in there too.

It also replays logs: **File → Open Logs** reads Road Runner and PsiKit logs,
including ones recorded before you installed it. Worth knowing for
characterization — nobody reads a spin-up curve well while three wheels are
spinning next to them.

### Why the on-robot build is not here: it takes port 8080

`page.j5155.AdvantageScope:lite` serves its UI from **port 8080**, which is
already FTC Dashboard's port. Both use NanoHTTPD, and the second one to start
cannot bind:

```
FATAL EXCEPTION: Thread-13
java.net.BindException: Address already in use
    at fi.iki.elonen.NanoHTTPD$ServerRunnable.run(NanoHTTPD.java:1763)
```

That kills the thread, the app ANRs, and the Robot Controller never reaches
ready. **What you see on the Driver Station is "no heartbeat" and an empty OpMode
list** — both tabs, every OpMode, including ones that have nothing to do with
AdvantageScope. Nothing points at a port conflict, and it compiles and installs
perfectly.

Worse, `http://192.168.43.1:8080/` still answers, because Dashboard won the race
and is serving normally. So the robot looks half alive, which sends you looking
at deploys and OpMode registration rather than at a bound socket.

**If you try this again**, the two servers have to stop colliding first — drop
FTC Dashboard, or move one of them to another port. Do not just re-add the
dependency; it will take the robot down the same way, and the symptom will not
tell you why.

> **What this section does and does not establish.** The port-8080 collision is
> real and is reason enough to keep the dependency out. What is *not* established
> is that it caused the September 2026 outage: the same `BindException` loop
> continued after the dependency was removed and the hub fully reinstalled. If
> you are debugging a "no heartbeat" RC, this page tells you the shape of the
> failure — one NanoHTTPD losing a socket race — not which library is losing it.
> The stack trace is a bare thread entry point and names nobody, so identify the
> loser from what initialises immediately before the crash.

## Match logs: getting one off the robot

Every run of a `RobotOpMode` writes a `.wpilog` to `/sdcard/FIRST/logs/` on the hub (one file per
match: an Autonomous pauses it and the TeleOp that follows continues it; see
`logging/MatchLog`). AdvantageScope on a laptop opens it. **Nobody types adb for this:**
`tools/pull-logs/` has the one command that connects over Wi-Fi, copies what is new to the team's
shared Google Drive (`Robotics Team 3572 - Wavelength\2026-2027 FTC Biobuzz\Logs\<robot network>\`,
via Drive for Desktop; a laptop without it falls back to `%USERPROFILE%\biobuzz-logs`) and opens
the newest, and a `-Watch` mode that does
it by itself each time an OpMode stops. Its README says what to drag where in AdvantageScope and
how it copes with the adb states described above. Decided in #214. `tools/advantagescope/replay/` sets
any Windows laptop up in one step (the pinned AdvantageScope, the robot drawn from its CAD and the
HIVEs, the match layout) and opens a match with its video synced: `open-match Q-14`.

### What a log says about itself

The 25 Oct 2026 logs from 20245 had to be read three ways round: which code ran was worked out
from where the robot parked (PARK had moved that afternoon), a launcher that "never reached speed"
was a launcher that was not on the robot, and the last runs were on a battery nobody knew was
flat. Each is now a line in the file, on AdvantageScope's Metadata tab or in `/Events`:

| Line | What | Where it comes from |
|---|---|---|
| `Build`, `GitCommit`, `GitBranch` | the commit the APK was built from, `-dirty` if the tree had uncommitted edits, and its branch | `TeamCode/build.gradle` stamps them into `BuildConfig`; `logging/BuildStamp` reads them. A Sloth Load rebuilds `BuildConfig` with the rest, so the stamp follows what was loaded |
| `Hardware/<Subsystem>` | what each subsystem found at init: Pinpoint present or its fault, the Limelight answering or not, the turret zeroed or not | each subsystem's `health()`. **The hub cannot tell an empty motor or servo port from a stalled mechanism**, so a motor-only subsystem says "presence unknown until it moves" and never "present" |
| event `intake: commanded for 1.0 s, encoder never moved`, `launcher: …` | a mechanism asked to move whose encoder never did | `logging/MotionWatch` for the intake and feeder; the launcher's own `fault()` |
| `BatteryAtInit`, event `battery low: …`, event `PLAY: battery …` | the battery at INIT (warned on the INIT page below 12.0 V, nearly empty at rest) and at PLAY | `RobotOpMode` |
| `Tunable/<Class>.<field>` | every Panels knob's value at PLAY, so the run can be repeated | `logging/Tunables`, by reflection over its list; `TunablesTest` keeps the list equal to the `@Configurable` classes outside the benches |
| `AutoSource`, `AutoDrawnFor`, `AutoPlaceholders` | which `.pp` drawing ran, for which alliance, and which of its waits were on placeholder triggers | `BuiltAuto` |
| `/Turret/AngleDeg`, `TargetDeg`, `ErrorDeg`, `Power`, `Zeroed`, `Holding` | the turret, every loop | `RobotOpMode`, beside the launcher's and feeder's keys |
| `/Shadow/Robot` (Pose2d), `/Shadow/X`, `/Shadow/Y`, `/Shadow/OffsetIn`, `/Shadow/Fixes` (count, every loop), event `shadow: still fix N moved it …` (only moves over 0.25 in) | what the pose would be with still fixes on (`localization/ShadowPose`), beside the real one; in AdvantageScope drag `/Shadow/Robot` onto the Field as a ghost, in Panels it is the purple robot (`FieldLayers.shadow`) | `RobotOpMode` |
| `/Prefeed/Power`, `/FeedGate/Feeding`, `/FeedGate/Position` | the transfer: the prefeed's servo power, whether the gate is asked open, and the position last written (absent while the gate's positions are NaN) | `RobotOpMode`; `PrefeedSubsystem` and `FeedGateSubsystem` follow the intake's and the feeder's requests, so no OpMode sets them |
| `/Intake/FeedAssist` | 1 while the roller or the stars run only because the feeder is feeding or reversing (`IntakeSubsystem.rollerFor`), 0 otherwise | `RobotOpMode` |
| `/Launcher/Reversing` | 1 while the flywheels run backwards for an unjam, following the feeder's reverse (`LauncherSubsystem.reverseFor`); at-speed and the shot count sit it out | `RobotOpMode` |

`MatchLog.metadata(key, value)` is how anything learned after the file opened gets on the Metadata
tab; a key sent again shows its latest value. It is for facts, not series: anything that changes
during a run is a channel or an event.

## The Panels stack: seeing data and changing values at a meeting

**The decision, 24 Sep 2026: Panels is the whole dashboard.** Sloth, Pedro, Ivy and Panels; no
FTC Dashboard, no AdvantageScope Lite, no desktop AdvantageScope. Design for Panels rather than
treating it as one of several outputs.

Two things forced it and one thing makes it comfortable. Panels and Dashboard cannot both be
installed (see the next section). AdvantageScope's FTC support is labelled *experimental* by its
own documentation and is not officially supported until the Systemcore transition in 2027-28,
which is not this season. And Panels already covers every job we were splitting across three
tools.

### Getting to it

Join the robot's Wi-Fi, then **`http://192.168.43.1:8001`** on a Control Hub. (Phone RC would be
`192.168.49.1:8001`.) Port 8001 is Panels' own; the `8080` you may remember is the SDK's web
server, which is still there and still serves the RC's own pages.

### Seeing data

| Want | Use | Entry point |
|---|---|---|
| Numeric series, graphable | Telemetry + Graph View | `PanelsTelemetry.INSTANCE.getTelemetry()` → `addData(key, value)` |
| Text lines | Telemetry | same manager → `debug(line)` |
| Robot pose and paths | Field View | Drawn by `RobotOpMode` in every OpMode on it; for more, `util/FieldView.java` — `shouldDraw()` / `drawRobot(x, y, heading)` / `send()` |
| Replay a run afterwards | Capture | browser-side, nothing to write |
| Start/stop OpModes from the laptop | OpMode Control | browser-side |
| Limelight pipeline tuning without a USB cable | Limelight proxy | browser-side |

Call `update()` once per loop after the `addData`/`debug` calls, and wrap the whole block in a
`try`/`catch` that swallows. `LauncherBench.publish()` is the reference
implementation: telemetry must never take a mechanism down mid-run.

**`update(telemetry)` publishes to both.** `TelemetryManager` has a second overload that takes the
SDK's `Telemetry` and mirrors the same lines to the Driver Station, so one set of `addData` calls
feeds the graph on the laptop and the text on the phone. `LoopTimeBaseline.publish()` uses it.
There is no reason to maintain two parallel sets of telemetry calls, and the older OpModes that do
predate this being known.

Keys are flat strings. Panels does not render a `a/b/c` key tree the way AdvantageScope did, so
prefix instead — `left_rpm`, `right_rpm`.

### Changing values live

`@Configurable` on the class, and the fields it exposes must be **`public`, `static`, and
non-`final`**. Primitives, enums, strings, arrays, lists, maps and custom objects all work.

The pattern this repo uses, and the one to copy, is `LauncherSubsystem`: the annotation on the
class and its tunables as `public static` fields on it. Panels reflects through those fields, so one
annotation exposes the whole class. A class with many knobs groups them into folders instead:
a `public static final class` nested in it per group, its knobs plain `public` instance fields, and
one `public static` field holding it (`GardenGather.driveIn.extraDepthIn`, `FlowerPicker.push.pushSpeed`;
18 Nov 2026, as the two grabs' 40-odd knobs were hard to tell apart). Panels shows each group as a
folder, and `logging/Tunables` logs a group's knobs under its name (`Tunable/GardenGather.driveIn.extraDepthIn`).
Group by the phase or feature a knob belongs to, and say in the group's comment when it applies.

Three things that will cost you a meeting if you forget them:

- **A field with no annotation above it simply never appears.** No error, no warning — it is
  just absent from the tree. `CameraMount`'s values once failed to appear this way, in
  DECODE's diagnostic OpMode.
- **It is one-way unless code asks otherwise.** Edits in Panels reach the robot immediately.
  Values changed *in code* reach the browser only when a tab connects, after a browser edit, or
  when the code calls `PanelsConfigurables.refreshClass(TheConfigurableClass.class)`. So any code
  that writes a configurable must call `refreshClass` right after, or the page shows a stale number
  and an edit typed over it looks like it did nothing. `LauncherBench.nudgeFeed()`
  is the example — its d-pad nudges write `FeederSubsystem.feedPower`, then call `refreshClass`.
  > **History note, 26 Sep 2026.** This bullet used to say only "refresh the browser". That was
  > the workaround, not the answer: `refreshClass` is Panels' own call for this (checked in
  > `configurables-0.3.2+1.0.5`, which sends values on connect, on a browser edit, and on
  > `refreshClass`, and at no other time).
- **Read from the source every time.** Do not copy a configurable into a local field at init and
  use the local afterwards — you will be reading the value from before the edit, and it will
  look like the edit did nothing.
  The same goes for values sent to hardware once: `LimelightVisionSubsystem` used to call
  `pipelineSwitch(Tuning.pipelineIndex)` at init only, so editing the pipeline in Panels did
  nothing until a restart. It now re-applies the index whenever it changes.

### The Field view, and why Pedro's drawing helper is not how we get there

> **History note, 25 Sep 2026 — this section replaces a wrong one.** For a few hours this file said
> "Pedro 3 ships a `Drawing` class that prepares Panels Field in Pedro units, and
> `Follower.telemetryDebug()` uses it", and listed calling it as the work to do. That class is not
> in anything we depend on. It was written from Pedro's documentation rather than from the jars.

`Drawing` and `Follower.telemetryDebug()` live in **`com.pedropathing:telemetry`**, which is on the
[deliberately excluded](#deliberately-excluded) list — still published at `1.0.0`, never updated for
Pedro 3. Checked by listing every class in `core-3.0.2`, `revhub-3.0.2`, `tuning-1.0.1`,
`ivy:core-1.1.1` and `ivy:pedro-1.1.1`: no `Drawing`, and no reference to Panels anywhere in the
set. So the choice was re-adding an excluded, Pedro-2-era dependency, or drawing two shapes
ourselves.

Neither, as it turns out. **Panels already knows Pedro's coordinate frame.**
`FieldPresets.PEDRO_PATHING` is one of its four built-in presets, next to the default FTC and Road
Runner frames, so the conversion Pedro's helper would have done is done by a library we already
have. `util/FieldView.java` sets that preset and draws the robot; it is about forty lines.

> **Update, 28 Sep 2026 (#116).** `FieldView` now uses a copy of that preset, not the preset
> itself. The built-in one centres on (72, 72), which assumes a 144 in field. Our field is 141.5 in
> wall face to wall face, the same size the Visualizer uses, so the drawn robot sat 1.25 in off.
> The copy keeps the rotation and flip and centres on `FieldFrame.FIELD_CENTRE_INCHES` (70.75).
>
> Rejected alternatives:
> - Leaving the error in, because it is too small to see. A small disagreement between tools is
>   exactly how last season's frame bugs started.
> - Scaling the drawing so the whole field fits Panels' 144 in canvas. That changes what a
>   position means; re-centring only moves the drawing.
>
> The one-size rule is in CLAUDE.md, and `FieldFrameTest` enforces it.

**The throttle, and why every draw is gated on it.** `FieldManager.update()` sends only when
`canvasUpdateInterval` has elapsed — 100 ms by default. Whether or not it sends, it then clears
the canvas: `update()` is "send if it is time, then reset". So drawing every loop and calling
`update()` every loop does not pile up robots; it shows one, from whichever loop the send landed
on. What it wastes is the drawing. At 200 Hz, nineteen canvases in twenty are built, cleared and
never seen, and the loop-time rule in CLAUDE.md is that nothing is done per loop that does not need
doing. Gate on `shouldDraw()`:

```java
if (fieldView.shouldDraw()) {
    fieldView.drawRobot(pose.x(), pose.y(), pose.heading());
    fieldView.send();
}
```

On most loops that is one boolean read. The gate is also how two `FieldView`s share one canvas
(see "Every `RobotOpMode` draws the robot", below): the first to pass it spends the throttle for
that loop.

`shouldDraw()` also waits `FieldLayers.drawEveryMs` (250 ms, a Panels knob) between sends, on top
of Panels' 100 ms: a send costs the loop 7–8 ms (Panels builds and serialises the canvas on the
loop thread; 20245's logs, 3–4 Nov 2026), and at 10 Hz it was the p95 of `/Loop/PageMs`.

Disabling Panels does not remove that cost by itself: its disable OpMode stops the servers, but a
send still serialises the canvas and builds a log line before it finds no client (read from
`com.bylazar:panels:1.0.8`'s `Plugin.send`). So `RobotOpMode` reads the setting once at INIT
(`util/PanelsSwitch`); with Panels off it builds no `FieldView` and `panelsTelemetry()` returns
null, and the loop pays nothing for Panels. At an event Panels is off, so that is the match
configuration. The match log is separate and records the same pose either way.

> **History note, 25 Oct 2026.** This paragraph used to say that a skipped `update()` "returns
> having done *nothing*, and that includes not clearing the canvas", so an ungated draw shipped
> twenty overlapping robots in one canvas. The library does not do that. Checked by disassembling
> `com.bylazar:field:1.0.10`, the module `fullpanels:1.0.19` pulls in (`javap -p -c
> com/bylazar/field/FieldManager.class`): `update()` sends, stamps `lastUpdate` and copies the
> canvas into `lastCanvas` only when `getShouldUpdateCanvas()` is true, then unconditionally calls
> `canvas.reset()` and zeroes the cursor. The Sloth fork `0.3.2+1.0.7` the old text was written
> against disassembles the same way. The gate and the three-line shape stay; the reason for them is
> loop time, not a smear. The class Javadoc on `FieldView` was corrected in the same PR.

Panels' `Rectangle` takes no rotation, so an oriented chassis outline is not available at all. A
circle at the footprint radius plus a line along the heading is what `drawRobot` draws, and it is
the honest shape rather than a compromise.

**Every `RobotOpMode` draws the robot.** `RobotOpMode` creates one `FieldView` at init and, after
the subsystems have updated each loop (INIT loops included), draws the pose from `robot.drive` with
exactly the gated shape above, inside a `try`/`catch` that swallows. So the Field plugin shows the
robot in Basic Drive and in every Auto with nothing written in the OpMode, and skips drawing when the
drive has no heading (no Pinpoint). An OpMode that wants more on the field — `HiveAndPose` draws the
camera's pose and the turret's ray — makes its own `FieldView` and draws in `onLoop()`: both are
handles on the same Panels field, so its `send()` spends the throttle and the base class's draw that
loop finds nothing to do. No robot is drawn twice.

> **Before 25 Oct 2026** only `HiveAndPose` and `LoopTimeBaseline` drew anything, so the Field
> plugin was blank during a match. Noticed running R-Simple on 20245.

### Bringing the field view up on a robot

In order. Most of a lost morning is steps 1 and 2.

| # | Do | If it goes wrong |
|---|---|---|
| 1 | Deploy with the **TeamCode** run config, not Sloth Load | This branch changes `build.gradle`. Sloth Load hot-reloads classes only, so the robot keeps the old dependency set and every symptom below is a lie |
| 2 | If the upload hangs or is refused, run **Remove Sloth Remote**, then deploy again | A stale payload in `/storage/emulated/0/FIRST/dairy/sloth` can make upload impossible. Sloth's own README calls this common this season |
| 3 | Power-cycle. Wait for the RC to reach `Robot Status: running` and the DS to show a heartbeat | No heartbeat and empty OpMode lists means the `BindException` crash loop is back — check that nothing re-added FTC Dashboard, and that step 1 was a full install |
| 4 | Laptop onto the robot's Wi-Fi → `http://192.168.43.1:8001` → Field plugin | Port **8001**, not 8080. 8080 is the SDK's own web server and will happily serve you an unrelated page |
| 5 | Run **Check: Loop Time**. Watch `field_frames_sent` | Climbing means the drawing path works. Stuck at 0 means it does not, and nothing further down is worth debugging |
| 6 | Look for the white cross at field centre | Visible means canvas, background and coordinate frame are all fine. Absent with frames climbing means the browser, not the robot |
| 7 | Push the robot by hand. The blue circle should move | Does not move, cross is visible, telemetry says `pose: NO LOCALIZER` → the Pinpoint is not in the active config. Run `Check: Hardware` |

**Expect the pose to be wrong, and do not treat that as a broken field view.** The Pinpoint pod
offsets and directions in each robot's `localizerConfig` (`pedro/robots/`) are still zeros and placeholders. A dot that
moves but drifts, or strafes when you push forward, or spins the wrong way, is the *expected* state
before the Pinpoint Tuner runs — it is the thing the field view exists to show you. The field view
is working as soon as the dot responds to the robot moving at all.

That is also the order to work in: field view up first, *then* tune, because watching the dot is how
you tell whether the offsets you just pasted in were right.

### Loop time: `LoopTimeBaseline`

The reference TeleOp, under **Diagnostics**. It does the four things every real loop does — read
gamepads, read odometry, write motor powers, publish telemetry — and times each separately, so a
regression next month points at a culprit instead of at "the loop".

| Key | What it is for |
|---|---|
| `loop_hz`, `loop_mean_ms` | The headline. Note it at the start of a build session and again at the end. |
| `loop_max_ms` | Stalls. A 4 ms loop with one 180 ms hitch per match loses a path segment and moves the mean by almost nothing. |
| `loop_sd_ms` | Separates "steady but slow" (usually a blocking read to cache) from "fast but spiky" (usually GC). |
| `loop_slow_pct` | Fraction of loops over 10 ms. Over a whole match, 2% and 40% are different problems. |
| `cost_odometry_ms`, `cost_drive_ms`, `cost_field_ms`, `cost_telemetry_ms` | Where the time went. |

Graph these rather than reading them as text — a stall is obvious as a spike and nearly invisible
as a number that flickers once.

Two design decisions worth knowing before you change it:

- **It does not use the follower.** `Constants.create()` needs Foresight, and
  `Constants.createAlgorithm()` deliberately throws until the Foresight Tuner has run. A baseline
  OpMode that cannot init on an untuned robot is useless in September. This one takes the
  drivetrain and localizer directly and drives open-loop, which also makes it the right tool
  *during* Pinpoint tuning — the field view shows whether the offsets you just pasted track when
  you push the robot around.
- **Missing hardware degrades it rather than stopping it.** No Pinpoint means no pose, but the
  loop is still measurable. `ValidateHardware` is the OpMode whose job is to name what is missing.

The statistics live in `util/LoopTimer.java`, which has no SDK dependency and is unit-tested
against a fake clock. The rule that test exists to protect: the first `lap()` records nothing,
because the interval spanning init is usually the largest of the run and would own `maxMs()`
permanently.

### What is still not wired up

Recorded here so it is a choice rather than a surprise:

| Gap | Cost |
|---|---|
| Only `LauncherBench` and `LoopTimeBaseline` publish to Panels. The vision and calibration OpModes use Driver Station `telemetry` only. | No graphs for the thing most in need of them. |
| Nothing draws game elements on the field — `FieldView.drawMarker` exists and has no callers. | Vision sightings are numbers in a list rather than dots where the robot thinks they are. |
| No shared telemetry helper, so each OpMode still publishes in its own style. | Key names and update cadence will drift between OpModes. |

## Why FTC Dashboard is not in the dependency set

> **History note.** Everything in this file that predates 24 Sep 2026 assumes FTC
> Dashboard is installed: the `Included` table listed it, the DECODE flywheel rig
> (since removed) published to it, and the AdvantageScope section treated it as the data path.
> Those passages have been corrected in place where they were load-bearing, but
> if you find one that still assumes it, this section is what supersedes it.

**Panels and FTC Dashboard each work perfectly alone. With both installed, the
Robot Controller does not start.** It crash-loops:

```
CoreRobotWebServer      started port=8080
TooTallWebSocketServer  Started WebSocket server on port 8081
... ~3.5 s later ...
FATAL EXCEPTION: Thread-13
java.net.BindException: Address already in use
    at fi.iki.elonen.NanoHTTPD$ServerRunnable.run(NanoHTTPD.java:1763)
```

The thread dies, the RC never reaches `Robot Status: running`, `FtcAccessPointService`
relaunches it about ten seconds later, and it repeats until the battery comes out.
The Driver Station shows **no heartbeat and empty OpMode lists**, which is a
symptom that looks like a code problem and is not one.

| Panels | FTC Dashboard | Result |
|---|---|---|
| yes | yes | crash loop |
| yes | **no** | **boots** |
| **no** | yes | **boots** |

Established on a Control Hub v1.0 (SDK 12.0, Sloth 0.3.2, Panels
`0.3.2+1.0.13`, Dashboard `0.3.2+0.6.0`) on 24 Sep 2026, with **no team-authored
Java in the APK at all** — so nothing of ours is involved. It survives a cold
boot, so it is not an install-time race. Full working in `SPIKE.md` and
`LADDER.md`, including the readings that were wrong on the way. They were
never merged; they live on the git tag `archive/panels-dashboard-ladder`
(`git show archive/panels-dashboard-ladder:SPIKE.md`).

**What is known about the mechanism:** port **8001** — Panels' documented port —
is bound and then requested again *inside a single Robot Controller process*
(`ps` shows one process, and 8001's lifetime tracks it). Neither artifact
declares a dependency on the other; both pull
`org.nanohttpd:nanohttpd-websocket:2.3.1` and both exclude the core `nanohttpd`,
expecting the SDK's bundled `fi.iki.elonen` classes — which is the class in the
crash stack. Beyond that it needs the maintainers, and it is worth reporting
upstream to Dairy Foundation (who build the Sloth Dashboard) and bylazar. The
measurement was taken on the Dairy fork of Panels; upstream 1.0.19 pulls the
same `nanohttpd-websocket` and binds the same port, so assume it still holds.

**Why Dashboard rather than Panels was the one dropped:** seven files import
`com.bylazar.*`; one imported `com.acmerobotics.*`. The cost was one OpMode's
telemetry block against seven files of migration.

**What this costs, and it is not nothing:** the desktop AdvantageScope stream.
AdvantageScope reads Dashboard's packet stream, and with no Dashboard there is
no stream to read. That is a real loss and is not meant to be permanent — see
[AdvantageScope](#advantagescope).

## Deliberately excluded

- **NextFTC** — the previous command framework. Still excluded, but not for the reason this
  bullet used to give.

  **History note, 25 Oct 2026.** This bullet said *"reintroducing it would mean maintaining two
  overlapping command schedulers."* That is no longer true. NextFTC v2 (`dev.nextftc.v2:robot`,
  v0.3.0 tagged 17 Oct 2026) has no scheduler of its own: its `robot` module depends on
  `com.pedropathing.ivy:core:1.1.1`, the same Ivy we use, and `Mechanism.instant`/`infinite` are
  Ivy's `Commands.instant`/`infinite` plus `requiring(this)` — what our `Subsystem.periodic()`
  already does. The scheduler argument is gone. What remains:

  - *Hardware layer.* Its wrappers take device names as string literals in Java
    (`new NextMotor("l")`) or a hub plus port number
    (`new NextServo(RobotController.controlHub(), name, 0)`), and resolve lazily on first use.
    That breaks § "Robot configuration" three ways: names live only in `DeviceNames`, Java never
    knows a port, and a missing device fails in the constructor rather than mid-match.
  - *Loop ownership.* `NextOpMode` owns the loop, bulk caching, scheduler and telemetry flush,
    and registers OpModes by classpath scan. Adopting it replaces `RobotOpMode`,
    `LoopContractTest`, `MatchSetup`, `Display` and `Handoff` rather than adding to them.
  - *Telemetry.* Its backends are the Driver Station, FTC Dashboard and FateWeaver. There is no
    Panels backend, so it is a second telemetry path, and it puts FTC Dashboard (below) back
    within reach.
  - *The locked set.* It pulls Kotlin stdlib 2.3.0 and `kotlin-reflect` transitively next to
    Panels' own Kotlin, and nobody has shown SDK 12 + Sloth 0.3.2 + Panels + NextFTC v2 running
    together: the published BIOBUZZ example
    ([13201 Hazmat](https://github.com/13201Hazmat/BioBuzz-RI30h)) is SDK 11.2.1, Sloth 0.3.0,
    Panels commented out. It is 0.x and changed weekly through October 2026.

  Worth borrowing without the dependency: its trigger table (`debounce`, `toggleOnTrue`,
  `and`/`or`, analog thresholds) as ideas for `controls/Bindings` when a driver asks for them,
  and its standalone `control` module as a possible later spike if the launcher needs
  feedforward velocity control that Pedro does not cover. The investigation is in issue #217.
- **`com.pedropathing:telemetry`** — only existed as a crutch for one
  unmigrated file in the source project this was based on. Don't carry it
  forward; if a file needs it, port that file to the current telemetry API
  instead of re-adding the dependency. (It still exists on Maven Central at
  `1.0.0` and was never updated for Pedro 3.)

  **Also, 25 Sep 2026:** this is where Pedro's `Drawing` class and
  `Follower.telemetryDebug()` live, which is the reason someone will reach for
  it. They are not worth the dependency: Panels ships a `PEDRO_PATHING` field
  preset, so the coordinate conversion is already available, and
  `util/FieldView.java` does the drawing in about forty lines. See [The Field
  view](#the-field-view-and-why-pedros-drawing-helper-is-not-how-we-get-there).
- **Road Runner / `maven.brott.dev`** — not in use; the maven repo isn't
  declared here to avoid an unused, unexplained entry.
- **Marrow** (`io.github.skeleton-army.marrow`) — a newer reactive-behavior
  library that layers on NextFTC/FTCLib/SolversLib. No evidence yet of use by
  competitive teams; worth revisiting, not a default include.
- **AdvantageScope Lite** (`page.j5155.AdvantageScope:lite`) — **excluded
  again, and this time on the merits.** It serves its UI from port 8080, which
  FTC Dashboard already binds; the loser throws `BindException`, the RC ANRs,
  and the robot never reaches ready. See
  [AdvantageScope](#advantagescope) for the full failure and what it looks like
  on the Driver Station.

  **History note, 25 Sep 2026.** This bullet used to end "Desktop AdvantageScope
  covers the same workflow with no port to fight over." That is no longer true:
  desktop AdvantageScope read FTC Dashboard's stream, and Dashboard is gone too.
  Neither *mechanism* in this bullet changed — the port collision is still real —
  but the consolation prize it offered does not exist. Panels' Graph and Capture
  views are the replacement. See [The Panels stack](#the-panels-stack-seeing-data-and-changing-values-at-a-meeting).
- **FTC Dashboard** (`com.acmerobotics.slothboard:dashboard`) — cannot coexist
  with Panels; the RC crash-loops on `BindException` with both installed. Panels
  won because seven files import `com.bylazar.*` and one imported
  `com.acmerobotics.*`. See [Why FTC Dashboard is not in the dependency
  set](#why-ftc-dashboard-is-not-in-the-dependency-set).
- **Desktop AdvantageScope** — not a dependency, but worth recording as a
  rejected *tool*: it consumed Dashboard's packet stream, so it fell with
  Dashboard. Its own documentation calls FTC support experimental and dates
  official support to the Systemcore transition in 2027–28, which is not this
  season. Settled 25 Sep 2026 rather than left open.
  *History:* this entry originally said to add it back "only if that debugging
  workflow is actually resumed"; #38 did exactly that, and #56 took it back out
  on the port collision. #56 was initially written up as the fix for a dead
  Control Hub — it was not; the RC kept crashing identically once it was gone.
  Both reversals are kept visible rather than overwritten. Re-adding it needs the
  port collision solved first.
- **`exportPaths` Gradle task** — a nice-to-have that exports autonomous
  paths as `.pp` files for the Pedro Pathing visualizer. Not added here
  because it depends on a `util.ExportAutoPaths` utility class that doesn't
  exist in this project yet. Add both together when autonomous path code
  exists to export.

## SDK 12.0 compatibility notes

The SDK moved 11.2.1 → 12.0 alongside the Pedro 3 migration. Pedro's `revhub`
artifact is itself compiled (`compileOnly`) against `org.firstinspires.ftc:*`
**12.0.0**, so this keeps us on the SDK combination Pedro is built and tested
against.

- **The one breaking SDK change is AprilTag clusters.** SDK 12 splits
  `AprilTagDetection` into `AprilTagSingleDetection` and
  `AprilTagClusterDetection`; code that iterates detections and reads `.id`,
  `.metadata` or `.center` directly no longer compiles. Six stock samples in
  `FtcRobotController/` were affected and were replaced with the official v12.0
  versions. The `FtcRobotController` module is now byte-identical to the stock
  v12.0 module, so it can be refreshed wholesale on the next SDK bump — we carry
  no local patches in it. **This will bite us again** the first time we write
  vision code: see https://ftc-docs.firstinspires.org/apriltag-clusters.
- Also worth knowing: BIOBUZZ AprilTags move, so per the SDK release notes they
  are **not suitable for absolute field localization**. Don't plan a localizer
  around them.
- **Sloth** is a Gradle plugin as well as a runtime library, so it's the
  dependency most exposed to build-tooling bumps. The project is on Gradle 9.5.1
  + AGP 8.13.2, which requires Android Studio Narwhal 3 Feature Drop or later to
  sync at all.
- **Panels and FTC Dashboard each moved a minor version** (1.0.12 → 1.0.13 and
  0.5.1 → 0.6.0) as part of the Sloth 0.3.2 lock. They compile, but no one has
  run them against a real robot on this stack yet — do a deploy-and-smoke-test
  before relying on either mid-season.
- **CachingHardware** is a plain runtime library, unchanged, and its source repo
  has had no commits in some time. No reported breakage, no explicit
  re-validation either.
