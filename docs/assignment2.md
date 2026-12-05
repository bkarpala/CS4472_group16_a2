# Assignment 2: White-box testing and fault localization

## 1. Process, assumptions, and structural analysis

Analysis baseline: `dev` commit `8e7de9457ad136e87d64a531bce01e2d35c0d8ce`.
Line references below are in `src/main/java/bank/utils/FeesCalculator.java`.
Production code is unchanged. Test inputs come from code structure; expected values come exclusively from the supplied Assignment 2 fee specification. Methods are called directly without mocks. Amounts and balances are dollars, percentages are converted to fractions, and assertions use an absolute tolerance of 1e-9. The method named deposit “interest” is tested against the specified deposit fee. No rounding is assumed.

Withdrawal at exactly $10,000 is unspecified (the text says less than and more than $10,000); it is excluded pending clarification. Java Calendar constants define weekdays/weekends. Negative and non-finite inputs are outside these specified cases. Boundary representatives are used where compatible with the structural paths.

### Withdrawal: backward slice at FinalUse(fee)

The slice contains parameter definitions of amount, accountBalance, student, dayOfWeek; predicates at lines 10, 12, 18, 20; reaching assignments at 13, 15, 19, 21, 23; multiplication at 28; and final use at 30. Declarations at 8 and the method entry complete the source-level context. Control dependencies select the rate, and data dependencies carry amount and rate to fee. No other method is in the slice. W01–W06 cover every executable statement in this slice. Saturday and Sunday cases additionally exercise both ways of satisfying the short-circuit weekend predicate.

### Deposit: definition-clear DU paths

The declaration at 35 is not an initialized definition. There are eight reaching definitions (42, 44, 48, 50, 56, 58, 62, 64), all with a computational use at 70. Each DU segment is `definition → join(s) → 70`, with no intervening redefinition. Predicate prefixes in the table make each segment reachable; line 72 returns the result. The DU segments themselves have no decisions or loops. D01–D08 cover every such segment and its defining statement.

### Transfer: CFG and basis paths

Nodes are line-numbered predicates and rate assignments, plus entry, multiply (142), return (144), and exit. Each leaf assignment flows to 142 → 144 → exit. The adjacency list below is the control-flow graph, with T/F successors. Empty source braces are not nodes.

| Predicate | True successor | False successor |
|---|---|---|
|79|80|110|
|80|81|95|
|81|82|88|
|82|83|85|
|88|89|91|
|95|96|102|
|96|97|99|
|102|103|105|
|110|111|125|
|111|112|118|
|112|113|115|
|118|119|121|
|125|126|132|
|126|127|129|
|132|133|135|

The transfer test and CSV originate from the team’s `test_transfer` branch (commit `6a32995`). T11’s expected fee was corrected to $0.50 because 1% of $50 is $0.50. Entry flows to 79. There are 15 binary decisions, hence cyclomatic complexity V(G) = 15 + 1 = 16. With the nodes defined above, N = 35 and E = 49, so E − N + 2 = 16. T01–T16 are a basis: each contains a distinct leaf-assignment edge absent from every other path, establishing independence, and all 16 are feasible. Each full path starts at entry and ends at exit; those two nodes are omitted from the table for brevity.

## 2. Test-case tables

### Withdrawal bucket

| ID | Amount | Balance | Student | Calendar day | Expected fee | Slice path |
|---|---:|---:|---|---:|---:|---|
|W01|200|500|True|7|0|10T,12T,13,28,30|
|W02|200|500|True|1|0|10T,12T,13,28,30|
|W03|200|500|True|2|0.2|10T,12F,15,28,30|
|W04|200|999|False|2|0.4|10F,18T,19,28,30|
|W05|200|1000|False|2|0.2|10F,18F,20T,21,28,30|
|W06|200|10001|False|2|0|10F,18F,20F,23,28,30|

### Deposit bucket

| ID | Amount | Balance | Student | Expected fee | Definition → use | Predicate prefix |
|---|---:|---:|---|---:|---|---|
|D01|200|1001|True|2|42 → 70|37T,39T,41T|
|D02|200|1000|True|1|44 → 70|37T,39T,41F|
|D03|100|5001|True|0.5|48 → 70|37T,39F,47T|
|D04|100|5000|True|0|50 → 70|37T,39F,47F|
|D05|600|5001|False|6|56 → 70|37F,54T,55T|
|D06|600|5000|False|3|58 → 70|37F,54T,55F|
|D07|500|10001|False|2.5|62 → 70|37F,54F,61T|
|D08|500|10000|False|0|64 → 70|37F,54F,61F|

### Transfer bucket

| ID | Amount | From balance | To balance | Student | Expected fee | Rate definition | Basis path |
|---|---:|---:|---:|---|---:|---:|---|
|T01|50|500|500|true|0.05|83|79T,80T,81T,82T,83,142,144|
|T02|50|500|2000|true|0.025|85|79T,80T,81T,82F,85,142,144|
|T03|50|2000|500|true|0.25|89|79T,80T,81F,88T,89,142,144|
|T04|50|2000|2000|true|0.125|91|79T,80T,81F,88F,91,142,144|
|T05|200|500|500|true|0.1|97|79T,80F,95T,96T,97,142,144|
|T06|200|500|2000|true|0.05|99|79T,80F,95T,96F,99,142,144|
|T07|200|2000|500|true|0.5|103|79T,80F,95F,102T,103,142,144|
|T08|200|2000|2000|true|0.25|105|79T,80F,95F,102F,105,142,144|
|T09|50|500|500|false|0.1|113|79F,110T,111T,112T,113,142,144|
|T10|50|500|2000|false|0.05|115|79F,110T,111T,112F,115,142,144|
|T11|50|2000|500|false|0.5|119|79F,110T,111F,118T,119,142,144|
|T12|50|2000|2000|false|0.25|121|79F,110T,111F,118F,121,142,144|
|T13|200|500|500|false|0.2|127|79F,110F,125T,126T,127,142,144|
|T14|200|500|2000|false|0.1|129|79F,110F,125T,126F,129,142,144|
|T15|200|2000|500|false|1|133|79F,110F,125F,132T,133,142,144|
|T16|200|2000|2000|false|0.5|135|79F,110F,125F,132F,135,142,144|

## 3. Results and coverage

Local execution on December 5, 2026 using Temurin 11.0.33 and Maven. Baseline: 3 tests passed. After additions: **33 tests, 16 passed, 17 failed, 0 errors, 0 skipped**. The 30 new cases comprise 13 passes and 17 fault-revealing failures. The informational Maven run tolerated the expected assertion failures. `mvn -B checkstyle:check` passes with zero violations. JaCoCo generated coverage during the same run. GitHub Actions independently confirmed **33 executed, 16 passed, 17 failed, 0 errors, and 0 skipped**. The [PR #2 coverage comment](https://github.com/bkarpala/CS4472_group16_a2/pull/2#issuecomment-7445007278) reports whole-project coverage of **112/1,054 lines (10.63%)** and **61/182 branches (33.52%)**, with **364/4,058 instructions (8.97%)**.

| Case | Expected | Actual | Result |
|---|---:|---:|---|
|W01|0|0|Pass|
|W02|0|0|Pass|
|W03|0.2|0.2|Pass|
|W04|0.4|0.4|Pass|
|W05|0.2|0.2|Pass|
|W06|0|0|Pass|
|D01|2|2|Pass|
|D02|1|1|Pass|
|D03|0.5|0.5|Pass|
|D04|0|0.2|Fail|
|D05|6|6|Pass|
|D06|3|3|Pass|
|D07|2.5|2.5|Pass|
|D08|0|0|Pass|
|T01|0.05|0.5|Fail|
|T02|0.025|0.25|Fail|
|T03|0.25|2.5|Fail|
|T04|0.125|1.25|Fail|
|T05|0.1|1.0|Fail|
|T06|0.05|0.5|Fail|
|T07|0.5|5.0|Fail|
|T08|0.25|2.5|Fail|
|T09|0.1|1.0|Fail|
|T10|0.05|0.5|Fail|
|T11|0.5|5.0|Fail|
|T12|0.25|2.5|Fail|
|T13|0.2|2.0|Fail|
|T14|0.1|1.0|Fail|
|T15|1|10.0|Fail|
|T16|0.5|11.0|Fail|

| JaCoCo scope | Covered lines | Covered branches |
|---|---:|---:|
| Withdrawal | 11/11 (100%) | 10/10 (100%) |
| Deposit | 17/17 (100%) | 14/14 (100%) |
| Transfer | 33/33 (100%) | 30/30 (100%) |
| FeesCalculator including constructor | 62/62 (100%) | 54/54 (100%) |

This is target-class coverage, not whole-application coverage. JaCoCo line/branch coverage supports, but does not by itself prove, the slice/DU/basis-path arguments above. The method and class figures in this table come from the local JaCoCo report.


## 4. Fault localization

| Fault | Cases | Class and method | Statement | Justification |
|---|---|---|---|---|
| F-D01 | D04 | bank.utils.FeesCalculator.calculateDepositInterest | line 50: interestPercentage = 0.002 | Student deposits of at most $100 with balance at most $5,000 require zero fee; D04 should return 0, not 0.2. |
| F-T01 | T01–T15 | bank.utils.FeesCalculator.calculateTransferFee | rate assignments at lines 83–133 | Each selected literal is ten times the fraction required by the corresponding specification clause; the path identifies the exact assignment. |
| F-T02 | T16 | bank.utils.FeesCalculator.calculateTransferFee | line 135: feePercentage = 0.055 | Nonstudent, amount at least $100, both balances at least $1,000 requires 0.0025; $200 should cost $0.50, not $11. |

These are fault hypotheses supported by the specification; none is repaired in production.

## 5. Submission audit and remaining work

Already present at baseline: independent repository, main/dev branches, Maven/JUnit/JaCoCo/Checkstyle setup, CI label validation and informational test/report steps, PR template, one starter fee test and ATM tests. CI commit follows starter commits, so the literal first-commit requirement was not met; history is preserved.

Missing at baseline: the three structurally justified test buckets, analysis/report, per-case results, fault table, failure log, and progress-PR CI trigger. This branch adds those artifacts and enables CI for PRs targeting dev.

GitHub connector audit: main is protected with lint/tests required; dev reports protected=false. Exact main review count and stale-review policy are not verified. Configure dev protection and verify both branches require team-size-minus-one reviews and dismiss stale approvals. Team size and Brightspace submission are not inferable from repository contents.

Only PR #1 (“Add CI workflow”) existed at audit time: merged dev → main, no phase label, no report. It is not evidence of a completed Assignment 2 submission. Remaining: review this work with teammates, merge approved progress PR into dev, open/review/merge the graded phase:tests PR into main using the template, and submit links on Brightspace. The supplied deadline was December 4, 2026; this audit is December 5. Confirm the course's handling of submission timing; do not represent a new PR as opened before the deadline.
