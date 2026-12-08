# Architecture

Mad Cadence is a side-view 2D survival game built on libGDX (desktop only). This page
describes how the code is organised, the rules that keep it that way, and why each
decision was made.

> Status: Milestone 0. Only `MadCadenceGame` and `FirstScreen` exist. The packages
> below are the **planned** layout and get added milestone by milestone.

## Shape in one sentence

Pure game logic in the middle, a thin libGDX shell around it, and a fixed-timestep loop
driving it.

```mermaid
flowchart TD
    screen --> render
    screen --> world
    screen --> save
    render --> world
    render --> combat
    render --> entity
    world --> combat
    world --> entity
    world --> input
    world --> time
    combat --> entity

    subgraph shell [libGDX shell]
        screen
        render
        save
    end
    subgraph pure [Pure logic, no Gdx.*]
        world
        combat
        entity
        input
        time
    end
```

`screen` also uses `combat`, `input` and `entity` directly; those arrows are left out of
the diagram to keep it readable.

## Packages

Base package: `com.swordpattern.madcadence` (in `core/src/main/java`).

| Package | Contents | Kind |
|---|---|---|
| (base) | `MadCadenceGame`: extends `Game`, creates shared services, sets the first screen | Shell |
| `input` | `Action`, `KeyBindings`, `InputState`, `PlayerIntent` | Pure |
| `entity` | `Player`, `Enemy`, `EnemyType`, `Health`, `Projectile` | Pure |
| `combat` | `Strike`, `Weapon`, `Weapons`, `Pattern`, `Attack`, `AttackPhase`, `ComboTracker`, `HitDetector`, `DamageCalculator`, `CombatController`, `InsanityMeter` | Pure |
| `world` | `World`, `WaveManager`, `ScalingRules`, `GameEvent` | Pure |
| `time` | `Clock`, `FixedTimestep` | Pure |
| `save` | `SettingsStore` (interface), `PrefsSettingsStore` | Shell |
| `screen` | `TitleScreen`, `PlayScreen`, `PatternScreen`, `ControlsScreen`, `GameOverScreen` | Shell |
| `render` | `WorldRenderer`, `PlayerRenderer`, `EnemyRenderer`, `Hud`, `GdxInputAdapter` | Shell |

## Dependency rules

```
screen  ->  render, world, combat, input, entity, save
render  ->  world, combat, entity        (reads only, never changes state)
world   ->  combat, entity, input, time
combat  ->  entity
entity, input, time  ->  nothing
```

1. Arrows only point downward. No cycles.
2. Pure packages never import `Gdx.*`, graphics, audio or Scene2D. `Vector2` and
   `MathUtils` are allowed because they work without a window.
3. Renderers only read state.
4. Only `GdxInputAdapter` knows physical keys. Everything else uses the `Action` enum.
5. Saving goes through `SettingsStore`. Tests use an in-memory version.

Rule 2 is what makes the logic unit-testable without opening a window. It may later be
enforced by an ArchUnit test so CI fails when it is broken.

## Per-frame flow

```
key event -> GdxInputAdapter -> InputState

PlayScreen.render(delta):
    steps = FixedTimestep.advance(delta)      delta capped at about 0.25 s
    repeat steps times:
        intent = PlayerIntent from InputState
        world.update(1/60, intent)            all game logic happens here
        inputState.endFrame()                 clear "just pressed" flags per step
    events = world.drainEvents()              sounds and particles
    WorldRenderer.render(world)
```

## Determinism

The simulation uses a fixed `dt` of 1/60 s and a seedable `Random` passed in from outside.
The same input and seed always give the same result, so simulation tests (run the logic
headless for about 600 steps with scripted input) are repeatable.

## Coordinates

libGDX is **y-up**. The earlier Swing prototype was y-down, so gravity and jump signs are
flipped compared with its numbers. The world is 960 x 540 virtual units, shown through a
`FitViewport` and `OrthographicCamera`. The angle convention for swing arcs is defined in
the `world` package docs once it exists, and covered by a test.

## Patterns used

| Pattern | Where | Why |
|---|---|---|
| Fixed-timestep loop | `FixedTimestep`, `PlayScreen` | Same physics at any frame rate; makes tests deterministic |
| State | libGDX `Screen`s; `AttackPhase` enum | Each menu or phase owns its own behaviour; no flag soup |
| Command-style input | `Action` + `KeyBindings` | Rebinding keys changes data, not game code |
| Data-driven content | `Strike`, `Weapon`, `EnemyType` | A new weapon or enemy is a new table row, not a new class |
| Dependency inversion (light) | `SettingsStore` | Tests swap in memory storage for disk |
| Event queue (from Milestone 7) | `World` collects `GameEvent`s, the screen drains them | Logic says what happened; the shell decides how it looks and sounds |

## Rhythm hooks (for after v1.0)

- `Clock` owns game time. It later becomes a `Conductor` that knows the beat.
- All damage goes through `DamageCalculator.calc(strike, powered, timingMultiplier)`.
  `timingMultiplier` is 1.0 until rhythm exists.
- The timestamp of every attack press is recorded.

## Decision log

Each entry: what was decided, why, and what would change my mind.

| Decision | Why | What would change my mind |
|---|---|---|
| Separate pure logic from rendering | Logic can be unit-tested headless and reasoned about without libGDX | Nothing likely; this is the core of the design |
| No MVC | A game redraws everything every frame, so "model notifies view" goes unused | A UI-heavy part where views really update on change |
| No ECS (including Ashley) | ECS pays off with hundreds of entities; this game has a player and a few dozen enemies | Entity counts in the hundreds, or many entity kinds mixing behaviours |
| No Box2D | Combat is custom arc geometry and movement is simple gravity; a physics engine would fight the design | Needing real collisions between many bodies, ropes or ragdolls |
| No MVVM/MVP | Built for form-heavy apps | Same as MVC |
| Shallow inheritance, data over subclasses | New content is data; deep trees get rigid | A behaviour that cannot be expressed as data |
| No singletons, event buses, factories or DI framework up front | Add a pattern when the code hurts, not before | Repeated pain wiring the same services through many constructors |
| Desktop (LWJGL3) only | Fastest path to a playable, shippable build | Demand for a browser version (TeaVM restricts Java features) |
| Target Java 17, build with JDK 21 | JUnit 6 and `record` need 17+; 21 is the current LTS for tooling | A platform that needs an older Java |
| JUnit 6 in `core` only | The logic worth testing lives there | Logic moving into another module |
| CI on Linux only | Fast and free; tested code has nothing platform-specific | A bug that only shows on Windows |
