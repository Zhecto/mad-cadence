# CI setup

How continuous integration was added with GitHub Actions (Milestone 0). The workflow is
`.github/workflows/ci.yml`.

## 1. Create a branch

```powershell
git switch main; git pull
git switch -c chore/m0-ci
```

## 2. Add the workflow file

| Block | What it does |
|---|---|
| `on` | Runs on every pull request, and on every push to `main` |
| `permissions: contents: read` | The job's token can only read the code (least privilege) |
| `concurrency` | Cancels an older run when you push again to the same branch |
| `timeout-minutes: 15` | Stops a hung build (the default limit is 6 hours) |
| `checkout` | Downloads the repository onto the runner |
| `setup-java` | Installs Temurin 21, the same as the local JDK |
| `setup-gradle` | Caches Gradle downloads and checks that the wrapper JAR is genuine |
| `./gradlew build` | Compiles everything and runs the tests |
| `upload-artifact` | Only on failure: saves the HTML test report |

## 3. Add the status badge

The first lines of `README.md` show whether CI passes on `main`.

## 4. Open a pull request

The pull request starts the first run. Watch it with:

```powershell
gh pr checks --watch
```

## 5. Prove it can fail

Break the assertion in `SmokeTest`, commit and push. The `build` check must fail and a
`test-report` artifact must appear on the run page. Then undo it:

```powershell
git revert HEAD --no-edit; git push
```

## Reading a failed run

1. Open the pull request, then **Checks**, then `build`.
2. Expand the red step and read the first error, not the last line.
3. If a test failed, download `test-report` from the run's summary page and open `index.html`.
4. Reproduce it locally with `.\gradlew build`.

## Failures that are not your code

`Received status code 429 ... Too Many Requests` means Maven Central rate-limited the
shared GitHub runner while Gradle was downloading dependencies. This happened during
setup. Re-run the failed job (**Re-run failed jobs** on the run page, or
`gh run rerun <run-id> --failed`). Do not change code to work around it.

## Decisions

| Decision | Why | What would change it |
|---|---|---|
| Linux runner only | Fast and free; the tested code has no platform-specific parts | A bug that only shows on Windows |
| Java 21 | `gradle/gradle-daemon-jvm.properties` asks for it; code still targets 17 | Upgrading the local JDK |
| `cache-provider: basic` | MIT-licensed; the default provider has separate terms of use | Builds becoming slow enough to matter |
| Major version tags (`@v7`) | Gets fixes automatically | Stricter supply-chain needs, then pin commit SHAs |
