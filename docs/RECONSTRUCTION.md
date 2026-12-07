# LarpClient 2.2.6: source reconstruction report

Input: `crackme.medium.jar` (19,778,060 bytes): Fabric mod `larp-client` 2.2.6 for Minecraft 1.21.11,
`flavor=protected`, `buildId=protected-e1db0755-5bd5-4005-8160-5d6d03bbd26f`.

Output: a Fabric Loom project (`../`) whose sources were recovered from the jar. It is not a decompile dump:
- all protection code is removed;
- Minecraft references are remapped to Yarn names;
- identifiers are recovered;
- the result **compiles** (`gradlew build`, 0 errors) into a mod jar that is structurally equivalent to the original.

## 1. Result at a glance

| | |
|---|---|
| Java sources | 828 files, ~124,800 lines, packages `com.larpclient.*`, `com.larp.updater.*` |
| Build | `gradlew build --offline`: **BUILD SUCCESSFUL**, produces `build/libs/larp-client-2.2.6.jar` |
| Mixins | 174 configured mixins (194 classes including inner classes). All resolve in the rebuilt jar, and every one references the **same Minecraft/Sodium targets** as the original after remapping back to intermediary (`tools/verify_jar.py`). |
| Classes | 1,463 original, 1,456 rebuilt: 8 protection-runtime classes removed, 1 relocated (`AuthorizationChangedException`) |
| Modules | 143 user-facing modules (catalogue in section 6) |
| Nested libraries | `MinecraftAuth 5.0.2`, `net.lenni0451.commons:gson/httpclient 1.9.2`. Byte-identical to Maven Central (103/9/70 classes compared), so they are declared as Loom `include` dependencies. |

## 2. Protection layers found and how each was removed

### 2.1 Opaque predicates (constant hiding)
`com.larp.obf.RecoveredRuntimeOperations.m2(id)` returns `GUARDS[id]` from a 576-entry `int[]`. Code was guarded
by `if (m2(513) != 1475127972) goto junk`. Every guard compares against the exact table value, so all 575 call
sites are **opaque predicates**.
`tools/Deobf.java` loads the table from the class initializer and replaces each `m2(k)` with the constant. It then folds
`const/const/if_icmpXX` and `const/ifXX`, and deletes the code that became unreachable (518 instructions).

### 2.2 Operator outlining (keyed switch)
Arithmetic and comparisons were replaced by `m4(a, b, key)` (plus `(Z,I,I)`, `(I,Z,I)` and `(Z,Z,I)` overloads), a
226-key `lookupswitch`. Each key maps to one of `+ - neg ==0 !=0 <0 >=0 <=0 >0 == != < >= <=`.
The deobfuscator classifies every switch target from its bytecode shape and inlines all 227 call sites as native
opcodes. When the result feeds `ifeq`/`ifne`, the comparison is fused into a direct conditional jump.

### 2.3 Runtime admission / licence gates
- `RuntimeAdmission.m0..m4` and `RecoveredRuntimeOperations.m0/m1/m3` had already been reduced to constants in this
  build: `true`, a no-op, the hash `0e8633f2…`, and `flags == 31`.
- `Module.activatePending()` packed its preconditions into a bit mask checked by `m4(mask)`. The reconstruction folds
  this back to the plain condition (all preconditions true).
- `ReleaseMixinPlugin` would verify the release archive in `acceptTargets`. Its switch is hard-wired off, so it was
  dropped from `larpclient.mixins.json`.

### 2.4 Encrypted method bodies and archive integrity (dead in this build)
- `MethodBootstrap` / `ConstantBootstrap` are an `invokedynamic` linker:
  - it decrypts method bodies from `larp/bodies.bin` (magic `0x4C415032`, "LAP2");
  - it checks that the caller's `Lookup` has full privilege;
  - it walks the stack to verify the owning bootstrap.
- `ReleaseArchiveVerifier` checks an **Ed25519-signed** inventory (`larp/integrity.bin`) of every archive entry
  (public key `MCowBQYDK2VwAyEArWjHusXwRacOd8MTDBrSZ7jyqPezfhCqgR/px+YbGH0=`).
- In this jar **no client class uses the indy bootstrap**: every protected body has already been restored inline, and
  `bodies.bin` is absent. The whole `com.larp.obf` runtime is therefore unreachable and was removed, together with
  `larp/integrity.bin`, which would no longer match a rebuilt archive anyway.

### 2.5 Identifier obfuscation
| Obfuscated form | Example | Recovery |
|---|---|---|
| Hashed packages `q[0-9a-f]{16}` | `com.larp.obf.q240a4660874b1b31.qd011e4617e5613bc.qc26c7a5698583805` | `com.larpclient.mixin.render.terrain`; package names are inferred from the `@Mixin` targets. The mixin configs are rewritten through the class map. |
| 1–2 letter classes | `a`, `b_`, `nd`, `module/sf` | 222 classes named by hand (`tools/classes.map`) from strings, members and call sites |
| `Type_x` inner classes | `AttackController$Type_s` | 264 hand-named; 246 named by heuristic (getter name, then enum/record/interface role) |
| `xAsType` methods | `gAsBlockHitResult(BlockPos)` | override families resolved over the full hierarchy, including Minecraft and JDK supertypes; then curated core API (`tools/core.map`), mixin handlers from their injection target (`onTick`, `redirectRender`…), accessors from their fields, and semantic names for the remaining 5,082 families (`tools/members.map`, from `tools/names/`) |
| 1–2 letter fields | `n`, `C`, `keyCodec` | setting fields from their UI label (`"Attack Range"` → `attackRange`), record fields from their components, curated core fields, type-based names for the rest |
| `varN` locals | `var12` | named from the declared type and kept unique per file (`tools/polish.py`) |
| Intermediary Minecraft names | `class_310.field_1724` | remapped to Yarn `1.21.11+build.6`, including mixin target strings and the access widener (now in the `named` namespace) |

## 3. Pipeline (`tools/`)

| Step | Tool | What it does |
|---|---|---|
| 1 | `Deobf.java` (ASM) | §2.1–2.2 folding and inlining, dead code removal, intermediary → Yarn remap of classes, members, annotation strings and JSON |
| 2 | `Renamer.java` (ASM) | §2.3 admission folding; class/package/member recovery from `manual.map`, `classes.map` and `core.map` plus hierarchy-safe heuristics; class-name string constants (mixin plugins) remapped |
| 3 | Vineflower 1.11.1 | decompilation against the Yarn-named Minecraft jar |
| 4 | `polish.py` | local variable and parameter naming; splits re-declared decompiler temporaries |
| 5 | `compile_fix.py` | javac-driven repair of decompiler artifacts: mixin `(Target)(Object)this` bridges, duck-interface casts and `instanceof`, typed for-each over raw collections, lambda-captured non-final locals |
| 6 | `manual_fixes.py` | ~40 hand-reviewed repairs for typing slips the decompiler made (listed with reasons in the file) |
| 7 | `verify_jar.py` | structural comparison of rebuilt and original jars |

`tools/run-pipeline.ps1` runs steps 1–4. Steps 5–6 run against `gradlew compileJava` output until the build is clean.

## 4. Recovered architecture

```
com.larpclient
├── LarpClient                 entrypoint (ClientModInitializer): keybinds, managers, startup
├── module/                    Module base, Category, settings (Boolean/Number/Mode/Color/Text/Keybind),
│                              ModuleManager, rotation engines (Sloth/FunTime/Polar/Matrix/Legit RotationEngine),
│                              TargetSelector, MotorNoiseModel (humanised aim), 143 feature modules
├── mixin/                     174 Mixin hooks into Minecraft; render/terrain (Sodium + vanilla chunk meshing),
│   ├── render/{terrain,camera,model}                            render/camera, render/model
│   └── fakespawner/(+sodium)  "Fake Spawner" feature hooks, CompatibilityMixinPlugin (ShulkerBoxTooltip / Sodium 0.8)
├── account/                   AccountVault (DPAPI/encrypted local storage), MicrosoftAccounts (device-code login via
│                              MinecraftAuth), TokenLogin, ClientAccountState
├── update/                    signed self-updater (UpdateService, UpdateStore, UpdateRuntime, UpdateTransport)
├── *                          GUI (ClickGuiScreen, GuiWorkspace, HudEditorScreen…), rendering engines (bloom, chams,
│                              particles, ribbons, sky shaders, water), cosmetics (capes, wings, hats, pets, emotes),
│                              Discord RPC, media sessions + LRCLIB lyrics, proxy support, profiles/config codecs
com.larp.updater               out-of-process update helper (ArtifactVerifier, ModInventory, UpdateManifest)
```

Core control flow:
1. `MinecraftClientTickMixin.onTick` calls `ModuleManager.enforceAuthorization()`.
2. `ModuleManager.refresh()` arbitrates the shared controllers:
   - `RotationArbiter` decides which module may rotate;
   - `ViewController` decides camera/perspective ownership;
   - `InteractionCoordinator` queues and validates attacks and uses;
   - `BlockPlacementController` handles placements.
3. Modules run in a `Module.TickPhase` (`CAMERA`, `INTENT`, `SIMULATION`, `CONSTRAINT`).

## 5. Behaviour worth knowing (from the recovered code)

| Area | Where | Behaviour |
|---|---|---|
| Licensing | `SessionManager`, `AuthorizationClaims`, `ActivationScreen` | Authenticates against `https://larpclient.com` with Ed25519-signed claims (`assets/larp-client/auth/trust.json`). The hardware id is built from SMBIOS (`HardwareIdentity`, `GetSystemFirmwareTable`) plus `~/.config/larp-client`. |
| Telemetry | `ActivityReporter`, `ActivityCollector` | Activity queue synced to the platform after "dashboard consent", with bounded retry/backoff |
| Accounts | `account/*` | Microsoft device-code login, token login via `api.minecraftservices.com`, local encrypted vault |
| Updates | `update/*`, `com.larp.updater` | Downloads releases from `larpclient.com/download`, verifies them, then launches an installer helper process (`UpdateStore`, `ProcessBuilder`) |
| Third-party APIs | various | `api.donutsmp.net` (auction prices), `lrclib.net` (lyrics), Mojang profile/session servers, Discord CDN |
| Client-side spoofing | `FakePay`, `FakeBalanceRewriter`, `FakeSpawner*`, `NameChanger`, `LARP` | Local-only fake `/pay` messages, fake balance, fake spawners, name and skin copies |

No hidden or encrypted payloads remain. No class is defined at runtime (`defineClass` / `URLClassLoader` are absent).
The only process launches are the Linux media-session query (`LinuxMediaSessions`) and the updater installer.

## 6. Module catalogue

| Category | Name | Class | Description |
|---|---|---|---|
| Combat | Aim Assist | `AimAssist` | Smooth visible aim correction while you actively aim |
| Combat | AnchorTap | `AnchorTap` | Charge and explode an anchor with the use key |
| Combat | AntiKnockback | `AntiKnockback` | Reduce knockback from hits and explosions |
| Combat | AntiTrap | `AntiTrap` | Skip interactions with selected trap objects |
| Combat | Aura | `Aura` | Automatically attacks nearby entities |
| Combat | AutoAnchor | `AutoAnchor` | Automatically place, charge and detonate respawn anchors |
| Combat | AutoCart | `AutoCart` | Release a drawn Flame bow into a freshly placed TNT cart |
| Combat | AutoClicker | `AutoClicker` | Customizable attack and use clicking |
| Combat | AutoCrystal | `AutoCrystal` | Automatically place and break end crystals |
| Combat | AutoTotem | `AutoTotem` | Automatically equip offhand totems |
| Combat | Backtrack | `Backtrack` | Backtracks player position to a hittable state |
| Combat | Criticals | `Criticals` | Help time jumps for critical hits |
| Combat | Crystal Optimizer | `CrystalOptimizer` | Crystals you break disappear at once client-side for faster placement |
| Combat | HoverTotem | `HoverTotem` | Move hovered totems into your offhand or chosen hotbar slot |
| Combat | IgnoreEntity | `IgnoreEntity` | Place blocks, crystals and fluids through entities |
| Combat | Lunge Swap | `LungeSwap` | Swap to your Lunge spear and jab with an activation key |
| Combat | Mace | `Mace` | Select a mace for smash hits, with optional smash assistance and Silent Aim |
| Combat | Reach | `Reach` | Adjust attack and block reach |
| Combat | Rod Swap | `RodSwap` | Cast a hotbar rod at a player, then return to your sword |
| Combat | Shield Breaker | `ShieldBreaker` | Axe hit swap: your hits on a raised shield go out with your best axe, then your slot returns |
| Combat | Spin Bot | `SpinBot` | Spin your player model on your screen only; real facing and movement are unchanged |
| Combat | Totem Hit | `TotemHit` | Hit with your sword while holding a totem, then switch back |
| Combat | TriggerBot | `TriggerBot` | Attack the entity you aim at |
| Combat | W Tap | `WTap` | Briefly release forward after a charged sprint attack |
| Movement | AirStuck | `AirStuck` | Hold your position |
| Movement | Auto MLG | `AutoMLG` | Place water below you before a long fall lands |
| Movement | Auto Pearl Catch | `AutoPearlCatch` | Throw a pearl, then a wind charge it hits in flight, to teleport mid-air |
| Movement | Auto Sprint | `AutoSprint` | Sprint automatically without holding the sprint key |
| Movement | Boat Fly | `BoatFly` | Fly the boat you steer where you look; Jump climbs, Sprint descends |
| Movement | ElytraFly | `ElytraFly` | Control elytra speed and flight |
| Movement | ElytraHelper | `ElytraHelper` | Automate elytra takeoff and fireworks |
| Movement | ElytraMotion | `ElytraMotion` | Stay near your Kill Aura target with elytra |
| Movement | EntitySpeed | `EntitySpeed` | Ride entities faster |
| Movement | Fly | `Fly` | Fly or glide slowly |
| Movement | Grim Speed | `GrimSpeed` | Native sprint jumps with an experimental entity collision boost |
| Movement | Jesus | `Jesus` | Walk on water surfaces; hold sneak to swim normally |
| Movement | No Jump Delay | `NoJumpDelay` | Remove the delay between grounded jumps |
| Movement | NoFall | `NoFall` | Try to reduce fall damage |
| Movement | NoSlowdown | `NoSlowdown` | Reduce item and block slowdown |
| Movement | Scaffold | `Scaffold` | Bridge beneath your feet with visible player aim and free mouse look |
| Movement | Speed | `Speed` | Move faster |
| Movement | Target Strafe | `TargetStrafe` | Automatically circle Kill Aura's target at an adjustable speed |
| Movement | Wind Charge Hop | `WindChargeHop` | Throw a wind charge at the ground for a timed boost, with a silent turn |
| Player | Auto Drain | `AutoDrain` | Scoop up nearby still water with empty buckets |
| Player | Auto Sell | `AutoSell` | Sell chosen inventory items through a validated server sell menu |
| Player | AutoArmor | `AutoArmor` | Automatically equip better allowed armor |
| Player | AutoDisconnect | `AutoDisconnect` | Disconnect at low health |
| Player | AutoEat | `AutoEat` | Automatically eat food |
| Player | AutoGap | `AutoGap` | Automatically eat golden apples |
| Player | AutoRespawn | `AutoRespawn` | Respawn automatically |
| Player | AutoTool | `AutoTool` | Select the best hotbar tool while mining |
| Player | ChestStealer | `ChestStealer` | Automatically loot chests |
| Player | Fake Lag | `FakeLag` | Delay native movement updates |
| Player | Fake Spawner | `FakeSpawner` | Show blocks as spawners; loot buys real items via /shop |
| Player | FakePay | `FakePay` | Show fake local /pay messages |
| Player | Fast Use | `FastUse` | Remove the delay between item uses |
| Player | Freecam | `Freecam` | Explore with a detached camera |
| Player | Home Macro | `HomeMacro` | Delete a numbered home, then set it again after one second |
| Player | InvCleaner | `InvCleaner` | Automatically drop junk items |
| Player | LARP | `LARP` | Copy a skin, cape and name locally |
| Player | MCFriend | `MCFriend` | Add friends with middle click |
| Player | Name Changer | `NameChanger` | Show any name in place of your username. Only you see it |
| Player | No Break Delay | `NoBreakDelay` | Remove the delay between breaking blocks |
| Player | Performance | `Performance` | Render quality for client effects always applies. Turn the module on for smoother chunk updates and an optional recording FPS cap |
| Player | SmoothCamera | `SmoothCamera` | Smooth camera movement as you move |
| Render | 3D UI | `Module3DUI` | Third person shoulder view with your inventory in 3D beside you |
| Render | Chams | `Chams` | Animated gradient outlines, fill and glow on entities |
| Render | Click Pulse | `ClickPulse` | A ring pulses out of the crosshair when you click |
| Render | Crypto Pets | `CryptoPets` | Spinning crypto coins that circle you |
| Render | Crystal Chams | `CrystalChams` | Crystal colors, motion and Gem, Orb or Prism models |
| Render | CustomCrosshair | `CustomCrosshair` | Customize your crosshair |
| Render | EchoHand | `EchoHand` | Colored motion history around first-person hands and items |
| Render | Emotes | `Emotes` | Hold a key to pick an emote from a wheel, like Fortnite |
| Render | ESP | `ESP` | See entities through walls |
| Render | Freelook | `Freelook` | Look around without turning your player |
| Render | Fullbright | `Fullbright` | Brighten dark areas |
| Render | GUI Animation | `GUIAnimation` | Animate menus, chat, camera changes and chunks |
| Render | Hand Chams | `HandChams` | Animated gradient outlines, fill and glow on your hands and held items |
| Render | Holes ESP | `HolesESP` | Find enclosed vertical passages in received terrain |
| Render | HUD | `HUD` | Choose on-screen information |
| Render | Island Lyrics | `IslandLyrics` | The current Spotify lyric line in a movable pill. Song title, artist, album and duration are sent to LRCLIB to find lyrics. |
| Render | ItemESP | `ItemESP` | Highlight dropped items and experience orbs |
| Render | Light Debug | `LightDebug` | Show underground block light brighter than the sky |
| Render | Motion Blur | `MotionBlur` | Smooth camera motion blur |
| Render | Motion Scanner | `MotionScanner` | Detect unusual received skylight patterns below sea level |
| Render | Nametags | `Nametags` | Show names, health and gear above entities |
| Render | No Block Rotation | `NoBlockRotation` | Keep randomized block textures facing consistently |
| Render | NoWeather | `NoWeather` | Hide rain and snow |
| Render | Pets | `Pets` | A local companion with reactive motion and speech bubbles |
| Render | Prime Chunk Finder | `PrimeChunkFinder` | Detect underground light and redstone activity |
| Render | Realistic Water | `RealisticWater` | Rolling waves, reflections, refraction, depth color and shoreline foam |
| Render | Snow Ground | `SnowGround` | Deep powder, wind-shaped snow drifts and dense falling snow |
| Render | Staff List | `StaffList` | Show staff from server rank labels and your Staff Names list |
| Render | StorageESP | `StorageESP` | Highlight storage blocks |
| Render | TargetHUD | `TargetHUD` | Show information about your last target |
| Render | TimeChanger | `TimeChanger` | Set the time shown in your world |
| Render | Tracers | `Tracers` | Draw lines to entities |
| Render | Walk Style | `WalkStyle` | Walking animations with articulated knees and elbows |
| Render | Waving Foliage | `WavingFoliage` | Trees, grass, flowers and crops sway in wind and passing gusts |
| Render | Wet Ground | `WetGround` | Damp soil, reflective puddles and rain rings on exposed terrain |
| Render | World Menu | `WorldMenu` | Opens the ClickGUI on a panel in the world while you keep playing |
| Render | WorldColor | `WorldColor` | Adjust world colors |
| Render | XRay | `XRay` | Highlight ores through blocks |
| Render | Zoom | `Zoom` | Hold a key to zoom smoothly, with wheel adjustment and precise mouse control |
| Visuals | Ambient Particles | `AmbientParticles` | Add sparkles and comets around you |
| Visuals | Animations | `Animations` | Customize swing presets and held-item spin |
| Visuals | Astral Weapon Trails | `AstralWeaponTrails` | Luminous ribbons following the rendered sword or knife |
| Visuals | Block Overlay | `BlockOverlay` | Highlight the block you aim at |
| Visuals | Capes | `Capes` | Wear any official cape, like a MineCon cape. Only you see it |
| Visuals | Celestial Weather | `CelestialWeather` | Meteor showers, floating stardust and luminous rain |
| Visuals | China Hat | `ChinaHat` | Wear a cone hat, kippah, crown, halo or fiery horns |
| Visuals | CustomSky | `CustomSky` | Use animated custom skies |
| Visuals | Damage Markers | `DamageMarkers` | Show dealt damage and your own health loss as floating numbers |
| Visuals | Flame Hands | `FlameHands` | Animated flames attached to first-person hands |
| Visuals | Halloween | `Halloween` | After Dark: harvest moon, drifting cinders and spectral combat |
| Visuals | Headless Korblox | `HeadlessKorblox` | Go headless and swap a leg for the Korblox bone spike, like the Roblox combo |
| Visuals | Hit Sounds | `HitSounds` | Play custom sounds when you hit targets |
| Visuals | HitFX | `HitFX` | Add particles and rings to hits |
| Visuals | Item Physic | `ItemPhysic` | Rest dropped items on the ground, float them in water and tumble them in the air |
| Visuals | JumpFX | `JumpFX` | Show glowing effects on jumps and landings |
| Visuals | KillFX | `KillFX` | Play cinematic finishers when a player you damaged dies |
| Visuals | Line Glyphs | `LineGlyphs` | Show animated angular lines around you |
| Visuals | Pearl Particles | `PearlParticles` | Add glowing trails to ender pearls |
| Visuals | Player Model | `PlayerModel` | Replace your rendered player with Tung Tung Tung Sahur |
| Visuals | Player Trail | `PlayerTrail` | Leave fading trails and player copies |
| Visuals | Removals | `Removals` | Hide screen effects and mute ambient sounds |
| Visuals | SelfVisuals | `SelfVisuals` | Style your player with colors and comets |
| Visuals | Skin Changer | `SkinChanger` | Use a custom or copied skin locally |
| Visuals | Sky Shader | `SkyShader` | Show animated sky effects |
| Visuals | Stretched Res | `StretchedRes` | Widen the world view, keeping the HUD unchanged |
| Visuals | Sword Models | `SwordModels` | Replace held swords with CS:GO knives, a Ledger or a wristwatch |
| Visuals | TargetAura | `TargetAura` | Show glowing effects around your target |
| Visuals | ViewModel | `ViewModel` | Resize, move and rotate each hand's item. Drag hands in chat to place them |
| Visuals | Wings | `Wings` | Wear luminous membrane wings or Ender Dragon wings |
| Visuals | WorldLyrics | `WorldLyrics` | Whole Spotify lyric lines spawn near your crosshair, travel with you and animate letter by letter. Song title, artist, album and duration are sent to LRCLIB to find lyrics. |
| World automation / scanners | Air Place | `AirPlace` | Place held blocks along your crosshair using nearby support faces |
| World automation / scanners | Auto Farm | `AutoFarm` | Harvest mature crops around you while walking through a farm |
| World automation / scanners | Auto Tunnel | `AutoTunnel` | Mine and walk a centered 1x1, 1x2 or 3x3 tunnel, including while menus are open |
| World automation / scanners | AutoTrap | `AutoTrap` | Trap with smooth Legit or fast Blatant aim while looking freely |
| World automation / scanners | AutoWeb | `AutoWeb` | Place cobwebs around opponents |
| World automation / scanners | Base Finder | `BaseFinder` | Find base clues in loaded blocks |
| World automation / scanners | SpawnerFinder | `SpawnerFinder` | Highlight loaded spawners and their mob types |
| World automation / scanners | SusChunkFinder | `SusChunkFinder` | Mark possible player activity from growth and light clues |

## 7. Unresolved / approximate parts (honest accounting)

- **Method names:** all 5,082 method families that had type-derived placeholders (`update3`, `handleDrawContext2`,
  `getVec3dForBox`, `check4`) now carry semantic names chosen from each method's body: calls, string literals,
  fields and return type. Examples: `canAct`, `place`, `setState`, `aimPointFor`, `renderShockwave`, `isLethal`.
  - The names live in `tools/names/b01–b19.txt` (family id → name) and are compiled into `tools/members.map`.
  - They are **reconstructions, not the author's original names** (those were stripped by the obfuscator).
  - They are applied at bytecode level per override family, so every call site and override stays consistent.
  - 157 names received a numeric suffix (e.g. `isPlaceable2`) where a chosen name would have clashed with another
    method of the same signature in the class hierarchy.
- **Field names:**
  - Setting fields carry their UI labels and record fields their component names.
  - About 1,900 private fields are type-derived (`intValue2`, `flag3`, `doubleValue`).
- **Inner types:** 246 inner classes have role-based names (`State`, `Mode`, `Snapshot2`…).
- **Locals:** 255 decompiler `varN` tokens remain, in constructs the polish pass does not rename (e.g. some
  lambda/inner-class parameters).
- **Yarn clash:** Yarn `1.21.11+build.6` maps two `EntityModelLayers` fields to `PLAYER_SLIM`. Two call sites use
  the equivalent `new EntityModelLayer(Identifier.ofVanilla("player_slim"), "main")`.
- **Decompiler artifacts:** artifacts repaired by `compile_fix.py` and `manual_fixes.py` keep their semantics, but
  some explicit casts and `final` copies are additions (e.g. `final Object result = obj4;`).
- **Original source details** are not recoverable: comments, generics on locals, original statement layout.
- **Runtime:** the rebuilt mod was verified at the bytecode and mixin-target level, but **not launched in-game**.
  Licensing would still require the vendor's authorization server.

## 8. Removed dead code

- `com.larp.obf.{ConstantBootstrap, MethodBootstrap, RecoveredRuntimeOperations, RuntimeAdmission,
  ReleaseArchiveVerifier, ReleaseMixinPlugin, ArchiveEntryDigest}`.
- 575 opaque guards and their junk branches; 227 operator stubs; 7 admission stubs.
- `larp/integrity.bin`, `crackme.txt`, `META-INF/jars/*` (replaced by Gradle dependencies), the build manifest.
