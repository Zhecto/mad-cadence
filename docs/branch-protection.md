# Branch protection

How `main` was protected with a GitHub ruleset (Milestone 0). Every change now goes
through a pull request with a passing CI check.

## Steps

1. Open **Settings**, then **Rules**, then **Rulesets**. Click **New ruleset**, then
   **New branch ruleset**.
2. Set the name to `main` and **Enforcement status** to **Active**.
3. Leave the **Bypass list** empty, so the rules apply to the repository owner too.
4. Under **Target branches**, click **Add target**, then **Include default branch**.
5. Turn on these rules:

| Rule | Setting | Why |
|---|---|---|
| Restrict deletions | On | `main` cannot be deleted |
| Block force pushes | On | Published history cannot be rewritten |
| Require a pull request before merging | Required approvals: 0 | Every change goes through a PR; a solo developer cannot approve their own |
| Require status checks to pass | Check: `build` (GitHub Actions) | A red CI run cannot be merged |

6. Leave these off:
   - **Require branches to be up to date before merging.** It means extra updating for one person working alone.
   - **Do not require status checks on creation.** It only affects newly created branches, and `main` already exists.
7. Click **Create**.

## Check it

```powershell
gh api repos/Zhecto/mad-cadence/rules/branches/main -q '.[].type'
```

The output must list `deletion`, `non_fast_forward`, `pull_request` and
`required_status_checks`.

## Decisions

| Decision | Why | What would change it |
|---|---|---|
| Ruleset, not classic branch protection | GitHub's current system; rules are visible to anyone who can read the repo | Nothing likely |
| Empty bypass list | The rules only mean something if they apply to everyone | An emergency fix while CI is broken; add a bypass temporarily, then remove it |
| No required approvals | A solo developer cannot approve their own pull requests | A second contributor joining |
