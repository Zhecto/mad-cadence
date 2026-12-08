# JUnit setup

How unit testing was added to the `core` module (Milestone 0).

## 1. Create a branch

```powershell
git switch main; git pull
git switch -c chore/m0-junit
```

## 2. Add the dependencies

In `core/build.gradle`, inside `dependencies { }`:

```groovy
testImplementation platform("org.junit:junit-bom:6.1.3")
testImplementation "org.junit.jupiter:junit-jupiter"
testRuntimeOnly "org.junit.platform:junit-platform-launcher"
```

| Line | What it does |
|---|---|
| `junit-bom` | Bill of Materials: sets one version for all JUnit artifacts |
| `junit-jupiter` | The API (`@Test`, assertions) and the engine that runs the tests |
| `junit-platform-launcher` | Lets Gradle start the tests; only needed at test runtime |

## 3. Tell Gradle to use the JUnit Platform

At the top level of `core/build.gradle`:

```groovy
test {
  useJUnitPlatform()
}
```

Without this, Gradle's `test` task does not look for JUnit Jupiter tests.

## 4. Write a smoke test

`core/src/test/java/com/swordpattern/madcadence/SmokeTest.java` holds one trivial
assertion. It only proves the wiring works. Delete it once `FixedTimestep` has real tests.

## 5. See it pass, then fail

```powershell
.\gradlew core:test
```

A passing run **prints nothing**, because `gradle.properties` sets
`org.gradle.logging.level=quiet`. Check the result with either of these:

```powershell
$LASTEXITCODE                                       # 0 means success
start core\build\reports\tests\test\index.html      # lists every test
```

Then change the expected value from `4` to `5` and run again. The build must fail with
`1 test completed, 1 failed`. Change it back. This proves the tests really run.

If Gradle says the task is up to date and you want the tests to run again, add `--rerun-tasks`.

## 6. Run the full build

```powershell
.\gradlew build
```

`build` includes `test`, so CI only needs this one command.

## Decisions

| Decision | Why | What would change it |
|---|---|---|
| JUnit 6.1.3 | Current release when this was set up; needs Java 17, which the project targets | A need to target Java below 17 |
| Tests in `core` only | The pure game logic lives there; `lwjgl3` is a thin launcher | Logic appearing in another module |
| BOM for versions | One number to upgrade instead of three | Nothing likely |
