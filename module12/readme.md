# Scenario design / Scope

Login is treated as a prerequisite for UI scenarios and is not a separate journey.

The four scenarios exist in the code. The local results available for this assignment are presented in “Test reports”; they do not represent CI results.

| ID | Gherkin scenario | Gherkin file | Covered risk | Expected result / evidence | Verified layers |
|---|---|---|---|---|---|
| PAY-03 | `A payment made in the UI is stored in JSON and SQLite` | `src/test/features/database/ui_sync.feature` | UI-to-database integration: the payment might affect balances or records incorrectly | The 25-unit payment appears as a completed transaction; sender is 7500, receiver is 2500, and the `received` notification is present in JSON/SQLite | UI, JSON, SQLite |
| REQ-02 | `A request made in the UI and accepted in the UI is stored in JSON and SQLite` | `src/test/features/database/ui_sync.feature` | The request might be accepted without synchronizing status, balances, and notification | The pending request becomes accepted and complete; requester is 1500, payer is 3500, and the notification is present in JSON/SQLite | UI, JSON, SQLite |
| REQ-03 | `A rejected UI request is stored without moving money` | `src/test/features/database/ui_sync.feature` | A rejected request might still move money or remain pending | The request is rejected and complete; balances remain 0 for requester and 5000 for payer in both databases | UI, JSON, SQLite |
| PROF-01 | `An API profile update is visible in My Account` | `src/test/features/hybrid/user_profile.feature` | An API update might not propagate to the UI or might affect the wrong user | API returns 204, and My Account displays “API Updated” for the current user | API, UI |

The scope does not include real bank processing, load/performance testing, a broad cross-browser matrix, or external payment integrations.

## Exclusions and known risks

- PAY-04, `A payment above the balance triggers a bank withdrawal`, is excluded until a business requirement explicitly confirms the bank-withdrawal behavior.
- PAY-05, `A negative payment is rejected without changing either database`, is excluded from execution. It conflicts with KI-18, documented in `src/memory/KNOWN_ISSUES.json` and `RWA/tap26/knowledge/known-issues.md`: the known issue indicates that a negative amount may be accepted and change balances.
- PROF-05, `A logged-in user cannot update another user's account`, is excluded while the scenario remains `@ignore` for KI-04. The known issue documented in `src/memory/KNOWN_ISSUES.json` indicates that the API returns `204` instead of `401`.

## How AI was used

AI was used for:

- planning the minimal scope;
- proposing the scenario matrix;
- analyzing the possible cause of the REQ-03 failure;
- organizing and drafting this README.

The proposals were verified against the Gherkin scenarios, step definitions, local catalogs, and relevant code implementation. Unconfirmed results, missing data, and speculative causes are not presented as facts.

## Test reports

### Local results

| Source | Date/time | Run type | Status |
|---|---|---|---|
| Local execution | 2026-12-21 | Maven/Cucumber individual and combined | LOCAL RESULTS AVAILABLE |

| ID | Local result |
|---|---|
| PAY-03 | Individual rerun: 1 scenario and 8 steps passed. The first combined run timed out. |
| REQ-02 | Individual rerun: 1 scenario and 11 steps passed. The first combined run timed out. |
| REQ-03 | Failed twice. After rejection, the requester has balance `1500` in both JSON and SQLite, while the expected value is `0`. |
| PROF-01 | Passed in the initial run of the four scenarios. |

| ID | Gherkin steps | Passed steps | Failed steps | Skipped steps | Scenario status | Observation |
|---|---:|---:|---:|---:|---|---|
| PAY-03 | 8 | 8 | 0 | 0 | Passed | Individual rerun |
| REQ-02 | 11 | 11 | 0 | 0 | Passed | Individual rerun |
| REQ-03 | 11 | 9 | 1 | 1 | Failed | Requester balance `1500` in both JSON and SQLite |
| PROF-01 | 6 | 6 | 0 | 0 | Passed | Initial run of the four scenarios |

### Failed step / failure point

| Feature location | Scenario / step | Expected result | Observed result |
|---|---|---|---|
| `src/test/features/database/ui_sync.feature` | `A rejected UI request is stored without moving money` — requester balance verification | Requester balance `0` in JSON and SQLite | Balance `1500` confirmed in both JSON and SQLite |

### CI

CI is configured to execute and publish results through:

- `.gitlab-ci.yml` — `automated-tests` job and Allure Pages publication on `main`;
- `ci/run-tests.sh` — installs RWA, starts the application, runs Maven, and generates Allure;
- Maven/Surefire — JUnit XML report for the GitLab Tests tab;
- Cucumber — HTML/JSON reports;
- Allure — Gherkin report with steps and scenario artifacts;
- `target/test-artifacts/` — screenshots/traces for failed UI scenarios;
- `target/app.log` — application log for diagnostics.

### Latest CI run

| Evidence | Result |
|---|---|
| Commit / branch | [`adea9e19a3c45890ea0324f668ff9e77875f0646`](https://gitlab.endava.com/tap.juniors.2026/26.internship/-/commit/adea9e19a3c45890ea0324f668ff9e77875f0646) / `miruna.vidican.module12` |
| Pipeline | [#902142](https://gitlab.endava.com/tap.juniors.2026/26.internship/-/pipelines/902142) |
| Run date | 2026-12-22 (UTC timestamps in the job log) |
| Full pipeline duration | 12:55 |
| Job / runner | `automated-tests` / GitLab Runner 19.6.2, Docker executor, `localhost/rwa-tests:latest` |
| Runtime / application versions | Java 25 (`eclipse-temurin:25-jdk`, compiler release 25); Maven 3.9.11; Node.js 22.20.0; RWA `cypress-realworld-app` 1.0.0 |
| Overall result | **Failed** (`BUILD FAILURE`, exit code 1) |
| Allure summary | 128 scenarios: 120 passed, 5 failed, 3 skipped; report status `failed` |
| Cucumber JSON | 128 scenarios: 120 passed, 5 failed, 3 skipped |
| Maven/Surefire | Test execution time: 94.257 seconds; its JUnit XML reports 123 JUnit tests, 5 failures and 3 skipped |
| Generated artifacts | Allure single-file report, Cucumber HTML/JSON, Surefire XML, `target/app.log`, and traces for two failed UI scenarios were included in the supplied artifact archive |
| Artifact access | Reports are included in the pipeline artifacts; no separate published Allure URL was supplied. |

The Surefire JUnit-test count is not the Cucumber scenario count; use the Allure/Cucumber scenario totals when describing scenario outcomes. The Cucumber JSON contains 553 scenario steps (519 passed, 5 failed, 29 skipped), while the supplied console log reports 613 steps (579 passed, 5 failed, 29 skipped). The 60-step difference is unexplained by the available evidence; keep the report-specific totals separate.

#### Results for the selected journeys

| ID | CI result | Cucumber step result | Failure details |
|---|---|---|---|
| PAY-03 | Passed | 8 passed | Payment, balances, transaction and notification were verified in JSON and SQLite. |
| REQ-02 | Passed | 11 passed | Request acceptance, balances and transaction state were verified in JSON and SQLite. |
| REQ-03 | Failed | 8 passed, 1 failed, 1 skipped (10 steps) | The requester balance check failed: JSON still showed balance `1500` instead of `0` while waiting for matching JSON/SQLite rows. The payer-balance step was skipped. This CI output does not establish the SQLite balance value. |
| PROF-01 | Passed | 6 passed | API update returned `204`; My Account displayed `API Updated`. |

The transaction-state assertion for REQ-03 passed in this run. The failure is the balance/database-sync verification; do not infer the SQLite balance from the JSON row in the timeout message.

#### Other full-suite failures and skipped scenarios

The job ran the full suite, not just the four selected scenarios. The other failed scenarios were:

- `An unrelated user cannot read a private transaction` — expected `404`, received `200`.
- `A negative payment is rejected without changing either database` — expected `422`, received `200`. This API test ran in the full suite even though negative-payment behavior is excluded from the selected E2E scope.
- `A user cannot change their own balance through the profile endpoint` — expected `422`, received `204`.
- `Transaction form fields have accessible labels` — the accessible-label checks found zero fields for `Amount` and `Add a note`.

Three scenarios were skipped: the ignored cross-user profile-update scenario and two disabled UI payment examples (amounts 50 and 75). The skip reasons and the failure details are present in the Surefire/Cucumber reports.

## Defects / known risks

### DEF-E2E-REQ03 — rejecting the request changes the balance

| Element | Details |
|---|---|
| Objective | Verify that a rejected request remains `rejected` and `complete`, while requester/payer balances remain `0/5000`. |
| Confirmed local observation | After rejection, the requester has balance `1500` instead of `0` in both JSON and SQLite. The two recent 1500-cent rejected requests had payer balance `3500` in both databases. |
| CI observation (2026-12-22) | REQ-03 failed waiting for JSON and SQLite rows to match; the timeout reports requester JSON balance `1500`. It does not establish the SQLite value for this CI run. |
| Confirmed transaction state | Transaction IDs `tjAz6bWQN` and `BvukzNA1G` are `status=complete` and `requestStatus=rejected` in both JSON and SQLite. |
| Unconfirmed observation | Whether repeated rejection moves balances again; CI/build version for the two local observations. |
| Impact | Incorrect requester/payer balances and potential inconsistent transaction state. |
| Severity | High, because rejected requests changed account balances in both persistent database representations. |
| Status | Observed locally twice and reproduced as a failed REQ-03 CI scenario; requires triage and a fix regression rerun. |

**Reproduction steps**

1. Prepare a requester with balance `0` and a payer with balance `5000`.
2. Sign in as the requester in the UI.
3. Create a 1500-cent request to the payer.
4. Sign in as the payer in a separate UI session.
5. Reject the request in the UI.
6. Verify the requester balance, payer balance, and transaction fields in both JSON and SQLite.

**Concrete evidence currently available**

| Transaction | Requester | Payer | Requester balance | Payer balance | JSON status | SQLite status |
|---|---|---|---:|---:|---|---|
| `tjAz6bWQN` | `_zT9wpq4S` | `xOwssCj0tR` | `1500` | `3500` | `complete / rejected` | `complete / rejected` |
| `BvukzNA1G` | `Dcn5G1kWR` | `DmiU5yrvXV` | `1500` | `3500` | `complete / rejected` | `complete / rejected` |

Both pairs were observed on 2026-12-21. The result contradicts the expected requester/payer balances `0/5000` and is consistent across JSON and SQLite.

**Environment**

- Local RWA execution, not a CI run.
- UI verification and JSON/SQLite databases.
- Requester balances `1500`, payer balances `3500`, and `complete/rejected` transaction states are confirmed for both recent pairs in both databases.
- Whether repeated rejection moves balances again, the CI/build version, and pipeline evidence remain unconfirmed.
- In CI on 2026-12-22, the transaction-state assertion passed, but the requester-balance/database-sync step timed out with JSON balance `1500`; the CI log does not confirm the SQLite balance.

**Possible cause — unconfirmed**

In `RWA/backend/database.ts`, `updateTransactionById` treats every `isRequestTransaction(transaction)` by debiting the payer and crediting the requester, regardless of `edits.requestStatus`. The method then sets the transaction to `complete`.

The `PATCH /transactions/:transactionId` route in `RWA/backend/transaction-routes.ts` calls this method and returns `204`. The behavior is compatible with the confirmed balance change observed in REQ-03, but it does not confirm the cause by itself. The team should verify whether the balance-transfer branch should execute only for acceptance before closing the defect.

### Known risks excluded from execution

| Risk | Known issue | Reason for exclusion |
|---|---|---|
| A negative amount may be accepted and change balances | KI-18 / PAY-05 | PAY-05 conflicts with the known issue, and a negative UI transaction may create a real transaction in the local test environment; it is excluded from scope |
| An authenticated user may modify another account | KI-04 / PROF-05 | The scenario remains `@ignore` because the API returns `204` instead of `401`; it is excluded from execution |

| ID | Observation | Evidence and next step |
|---|---|---|
| DEF-E2E-REQ03 | Rejecting the request changes requester/payer balances unexpectedly | Requester `1500` and payer `3500` are confirmed in both databases for two rejected transactions; verify repeated rejection, implement the fix, and rerun |
| KI-18 | Negative amounts may be accepted | Known issue is documented; exclude PAY-05 and avoid negative UI transactions in the test environment |
| KI-04 | Cross-user profile updates may be incorrectly authorized | PROF-05 remains `@ignore`; reactivate after the API fix |

## Readiness

**NO-GO.** REQ-03 failed both locally and in the 2026-12-22 full-suite CI run. The local observations confirm requester/payer balances `1500/3500` in both JSON and SQLite instead of `0/5000`; the CI run confirms requester JSON balance `1500` but does not establish its SQLite balance. The full CI job also failed four other scenarios, including two API authorization/validation checks and an accessibility check. The exact root cause remains unconfirmed. Readiness must be reevaluated after triage, fixes or approved exceptions, and a passing CI run with verifiable results.

### Exit criteria

- DEF-E2E-REQ03 is confirmed, resolved, or formally accepted through a documented exception.
- Requester/payer balances have been verified in both JSON and SQLite after acceptance and rejection.
- P0/P1 defects are closed or have an approved exception.
- The runner and pipeline are available.
- A CI run has been executed for the minimal scope and the result is attached to this README.
- PAY-03, REQ-02, REQ-03, and PROF-01 have verifiable results.
- Excluded scenarios have a justification, known issue, and status documented.
- The commit, date, pipeline, and Allure/Surefire/Cucumber artifacts are recorded.
