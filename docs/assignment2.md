# Assignment 2 · White-box testing

| Target | Required technique | Cases | Passed | Failed |
|---|---|---:|---:|---:|
| Withdrawal fees | Statement coverage on FinalUse(fee) slice | ?? | ?? | ?? |
| Deposit fees | Statement coverage of DU-paths on variable interestPercentage | ?? | ?? | ?? |
| Transfer fees | Basis path testing | 16 | ?? | ?? |
| **Assignment total** | | **??** | **??** | **??** |

**Jump to exact inputs and results** · [Withdrawal fees](#withdrawal) · [Deposit fees](#deposit) · [Transfer fees](#transfer) · [Fault localization](#3-fault-localization)

## 1. Process, traceability, and assumptions

The oracle is the supplied Assignment 2 business specification. The fixed CSV
fixtures under `src/test/assignment2` contain the expected results;
JUnit does not calculate its expectations by calling the implementation.
`tools/generate_assignment2_cases.py` records how the specification produced
those fixtures. Monetary comparisons use an absolute tolerance of \$0.000000001;
fees are not rounded to cents because the specification gives no rounding rule.
Leading zeros in PINs are retained. Cases use fresh objects/accounts and do not
depend on the a real database.

#### Withdrawal amount

The first seven amounts are each paired with all five valid PIN representatives. The 14 supplemental amounts use PIN `50000`.

| Cases | Amount (dollars) | Boundary or condition | Expected |
|---|---|---|---|
| S01, S08, S15, S22, S29 | 19 | Just below the smallest dispensable amount | Reject |
| S02, S09, S16, S23, S30 | 20 | Smallest dispensable amount | Accept |
| S03, S10, S17, S24, S31 | 21 | Just above the minimum, denomination gap | Reject |
| S04, S11, S18, S25, S32 | 500 | Nominal dispensable amount | Accept |
| S05, S12, S19, S26, S33 | 999 | One below the daily limit, denomination gap | Reject |
| S06, S13, S20, S27, S34 | 1000 | Exactly at the daily limit | Accept |
| S07, S14, S21, S28, S35 | 1001 | One above the daily limit, denomination gap | Reject |
| S36 | -50 | Negative multiple of 50 | Reject |
| S37 | -1 | Just below zero | Reject |
| S38 | 0 | Zero, fails positivity | Reject |
| S39 | 30 | Positive denomination gap | Reject |
| S40 | 40 | Two 20-dollar bills | Accept |
| S41 | 50 | One 50-dollar bill | Accept |
| S42 | 60 | Three 20-dollar bills | Accept |
| S43 | 70 | One 50-dollar and one 20-dollar bill | Accept |
| S44 | 80 | Four 20-dollar bills | Accept |
| S45 | 90 | One 50-dollar and two 20-dollar bills | Accept |
| S46 | 110 | One 50-dollar and three 20-dollar bills | Accept |
| S47 | 990 | Nearest dispensable amount below the limit | Accept |
| S48 | 1010 | Nearest dispensable amount above the limit (one 50-dollar bill and 48 20-dollar bills) | Reject |
| S49 | 1020 | Above the limit and dispensable using 51 20-dollar bills | Reject |

**Single-fault example.** The PIN and amount are varied separately when testing invalid inputs. One amount can still violate two rules. For example, 1,001 dollars is both above the limit and non-dispensable, so its rejection cannot isolate the limit check. S49 uses a valid PIN and a dispensable amount of 1,020 dollars to isolate that rule.

**Why S48 passes and S49 fails.** Both amounts are dispensable under the specification and should be rejected for exceeding the daily limit. The current cash validator rejects 1,010 because it checks the remainder after taking as many 50-dollar bills as possible. S48 therefore gets the expected exception for the wrong reason. The validator accepts 1,020, and S49 exposes the missing limit check.

The oracle checks whether a positive amount at or below \$1,000 can be expressed as `20*x + 50*y` for nonnegative integers `x` and `y`. Invalid amounts are expected to throw `InvalidAmountException`. See [S01–S49](#session) for every PIN and amount pairing.

> [!IMPORTANT]
> **Session scope.** The starter provides a Swing UI and no console entry point or configurable daily limit. The tests select the public withdrawal transaction corresponding to console choice 1. Each amount case starts with a fresh account double holding 5,000 dollars. The expected result applies the specified 1,000-dollar limit to that withdrawal. Console parsing and cumulative daily withdrawals are outside this setup.

PIN validation is exposed by `ATM.checkPin`, which delegates valid input to the
Session; `Session.addPin` itself does not validate format. PIN tests therefore
enter through the real ATM facade and real FormatChecker, mocking only external
credentials/UI. Amount tests enter Session directly to prevent the known PIN
fault from masking amount validation. They execute the real session states,
ATMWithdrawal, JavaDispatcher, BankFacade, and BankWithdrawal, with an account
double and a zero-fee calculator double. Fee behavior is independently tested in
the three calculator suites. No target method or cash validator is mocked.

### Withdrawal fees: robust worst-case boundary analysis

Every value below is crossed with every value for the other inputs. This gives **7 × 12 × 2 × 9 = 1,512 cases**. The fee suite includes combinations with multiple invalid inputs.

<table>
<thead>
<tr><th scope="col">Input</th><th scope="col">Value</th><th scope="col">Boundary or class exercised</th></tr>
</thead>
<tbody>
<tr><th scope="rowgroup" rowspan="7"><strong>Amount</strong></th><td>−0.01</td><td>Just below the assumed valid minimum</td></tr>
<tr><td>0</td><td>Minimum under the fee-test assumptions</td></tr>
<tr><td>0.01</td><td>Just above the minimum</td></tr>
<tr><td>500</td><td>Nominal value</td></tr>
<tr><td>999.99</td><td>Just below the chosen sampling edge</td></tr>
<tr><td><strong>1,000</strong></td><td>Chosen sampling edge</td></tr>
<tr><td>1,000.01</td><td>Just above the sampling edge</td></tr>
</tbody>
<tbody>
<tr><th scope="rowgroup" rowspan="12"><strong>Balance</strong></th><td>−0.01</td><td>Just below the assumed valid minimum</td></tr>
<tr><td>0</td><td>Minimum under the fee-test assumptions</td></tr>
<tr><td>0.01</td><td>Just above the minimum</td></tr>
<tr><td>999.99</td><td>Last cent in the low fee tier</td></tr>
<tr><td><strong>1,000</strong></td><td>First cent in the middle fee tier</td></tr>
<tr><td>1,000.01</td><td>Just inside the middle tier</td></tr>
<tr><td>4,999.99</td><td>Last cent in the middle tier</td></tr>
<tr><td><strong>5,000</strong></td><td>First cent in the no-fee tier</td></tr>
<tr><td>5,000.01</td><td>Just inside the no-fee tier</td></tr>
<tr><td>9,999.99</td><td>Just below the chosen sampling edge</td></tr>
<tr><td>10,000</td><td>Chosen sampling edge</td></tr>
<tr><td>10,000.01</td><td>Just above the sampling edge</td></tr>
</tbody>
<tbody>
<tr><th scope="rowgroup" rowspan="2"><strong>Client</strong></th><td>Student</td><td>Day determines the rate</td></tr>
<tr><td>Non-student</td><td>Balance determines the rate</td></tr>
</tbody>
<tbody>
<tr><th scope="rowgroup" rowspan="9"><strong>Day code</strong></th><td>0</td><td>Invalid code below Sunday</td></tr>
<tr><td>1</td><td>Sunday, weekend</td></tr>
<tr><td>2</td><td>Monday, first weekday</td></tr>
<tr><td>3</td><td>Tuesday, weekday</td></tr>
<tr><td>4</td><td>Wednesday, weekday</td></tr>
<tr><td>5</td><td>Thursday, weekday</td></tr>
<tr><td>6</td><td>Friday, last weekday</td></tr>
<tr><td>7</td><td>Saturday, weekend</td></tr>
<tr><td>8</td><td>Invalid code above Saturday</td></tr>
</tbody>
</table>

**Combination example.** Pair a 500-dollar amount with a non-student on day 2. A balance of 999.99 dollars gives a fee of 1.50 dollars. At 1,000 dollars the fee drops to 0.50 dollars. Both combinations are present because worst-case analysis crosses the selected values across inputs.

The real decision boundaries are \$1,000/\$5,000 balances and weekday/weekend.
The calculator specification gives no maximum amount or balance. \$1,000 and
\$10,000 are finite sampling-envelope edges, not assumed API rejection limits;
their just-above probes remain valid. Other than these chosen envelope probes,
the unbounded positive domain cannot have a finite upper boundary.

For students, the specified rate is 0 on weekdays and 0.001 on weekends.
For nonstudents it is 0.003 below \$1,000, 0.001 from \$1,000 inclusive through
less than \$5,000, and 0 from \$5,000 inclusive. Expected fee = amount x rate.

**Unspecified invalid-input contract:** negative monetary arguments and invalid
day codes are assumed to require `IllegalArgumentException`. The assignment does
not mandate this exception for FeesCalculator. These robust probes are marked
`REJECT` and localized separately as **assumption-dependent findings**, not
confirmed business-rule faults. Zero amount/balance is allowed for pure fee
calculation, independent of whether an ATM can dispense a zero-dollar withdrawal.
NaN/infinities, nulls, and fractional cents are outside the finite monetary model.

### Deposit fees: weak robust equivalence class analysis

<table>
<thead>
<tr><th scope="col">Client</th><th scope="col">Input</th><th scope="col">Equivalence class (dollars)</th><th scope="col">Representative</th></tr>
</thead>
<tbody>
<tr><th scope="rowgroup" rowspan="5"><strong>Student</strong></th><td>Amount</td><td>0 through 50</td><td>25</td></tr>
<tr><td>Amount</td><td>Above 50</td><td>75</td></tr>
<tr><td>Balance</td><td>0 through 500</td><td>250</td></tr>
<tr><td>Balance</td><td>Above 500 through 5,000</td><td>1,000</td></tr>
<tr><td>Balance</td><td>Above 5,000</td><td>6,000</td></tr>
</tbody>
<tbody>
<tr><th scope="rowgroup" rowspan="5"><strong>Non-student</strong></th><td>Amount</td><td>0 through 250</td><td>125</td></tr>
<tr><td>Amount</td><td>Above 250</td><td>375</td></tr>
<tr><td>Balance</td><td>0 through 2,500</td><td>1,000</td></tr>
<tr><td>Balance</td><td>Above 2,500 through 10,000</td><td>5,000</td></tr>
<tr><td>Balance</td><td>Above 10,000</td><td>15,000</td></tr>
</tbody>
<tbody>
<tr><th scope="rowgroup" rowspan="2"><strong>Both</strong></th><td>Amount</td><td>Negative, assumed invalid</td><td>−0.01</td></tr>
<tr><td>Balance</td><td>Negative, assumed invalid</td><td>−0.01</td></tr>
</tbody>
</table>

**Weak robust example.** D21 varies the amount into its invalid class while keeping the balance valid. D22 varies the balance into its invalid class while keeping the amount valid. The valid cases also cross representatives within each client type to cover all fee rules.

| Cases | Selection | Purpose |
|---|---|---|
| D01–D12 | Cross the two amount and three balance representatives for each client type | Cover every valid class and all eight fee outcomes. |
| D13–D18 | Use exact amount or balance thresholds | Verify which rule applies at equality. |
| D19–D20 | Amount and balance both zero | Check the lower end of the valid domain for both clients. |
| D21–D24 | Amount or balance of −\$0.01, with the other value valid | Exercise one invalid class at a time, using the documented rejection assumption. |

<table>
<thead>
<tr><th scope="col">Client</th><th scope="col">Amount class</th><th scope="col">Balance class</th><th scope="col">Specified fractional rate</th></tr>
</thead>
<tbody>
<tr><th scope="rowgroup" rowspan="4"><strong>Student</strong></th><td>&gt;50</td><td>&gt;500</td><td>0.005</td></tr>
<tr><td>&gt;50</td><td>&lt;=500</td><td>0.0025</td></tr>
<tr><td>&lt;=50</td><td>&gt;5000</td><td>0.005</td></tr>
<tr><td>&lt;=50</td><td>&lt;=5000</td><td>0</td></tr>
</tbody>
<tbody>
<tr><th scope="rowgroup" rowspan="4"><strong>Nonstudent</strong></th><td>&gt;250</td><td>&gt;2500</td><td>0.008</td></tr>
<tr><td>&gt;250</td><td>&lt;=2500</td><td>0.004</td></tr>
<tr><td>&lt;=250</td><td>&gt;10000</td><td>0</td></tr>
<tr><td>&lt;=250</td><td>&lt;=10000</td><td>0.001</td></tr>
</tbody>
</table>

The repository calls this method `calculateDepositInterest`; we test its returned
value against the assignment's deposit-fee specification without changing its name.

### Transfer fees: basis-path testing

The set of basis paths contains 16 paths that must be tested. Each path depends on
whether the client is a student, the amount transferred, the balance of the account
the money is coming from, and the balance of the account the money is going to. For
amount transferred. Values $50 and $200 are used for amount < 100 and amount >= 100
conditions, respectively. Values $500 and $2,000 are used for source balance < 1000
and source balance >= 1000, respectively. Values $500 and $2,000 are used for
destination balance < 1000 and destination balance >= 1000, respectively.

| Case | Client | Amount | Source balance | Destination balance | Expected rate |
|---|---|---|---|---|---|
| T01 | Student | 50 | 500 | 500 | 0.001 |
| T02 | Student | 50 | 500 | 2000 | 0.0005 |
| T03 | Student | 50 | 2000 | 500 | 0.0005 |
| T04 | Student | 50 | 2000 | 2000 | 0.00025 |
| T05 | Student | 200 | 500 | 500 | 0.0005 |
| T06 | Student | 200 | 500 | 2000 | 0.00025 |
| T07 | Student | 200 | 2000 | 500 | 0.0025 |
| T08 | Student | 200 | 2000 | 2000 | 0.00125 |
| T09 | Non-student | 50 | 500 | 500 | 0.002 |
| T10 | Non-student | 50 | 500 | 2000 | 0.001 |
| T11 | Non-student | 50 | 2000 | 500 | 0.01 |
| T12 | Non-student | 50 | 2000 | 2000 | 0.005 |
| T13 | Non-student | 200 | 500 | 500 | 0.002 |
| T14 | Non-student | 200 | 500 | 2000 | 0.001 |
| T15 | Non-student | 200 | 2000 | 500 | 0.005 |
| T16 | Non-student | 200 | 2000 | 2000 | 0.0025 |

Each row is one basis path. See [T01–T16](#transfer) for the expected fee and observed result of each combination.

### Reproduce the test run

With Java 11, run these commands from the repository root.

```bash
mvn -B checkstyle:check
mvn -B -Dmaven.test.failure.ignore=true test
```

The second command records assertion failures while allowing the build to complete in the assignment's test phase. To refresh the tables from the resulting Surefire XML, run `python3 tools/record_assignment1_results.py`. See the [failure log](failure-log.md) for discovery and diagnosis records.

GenAI assisted test design, implementation, execution, and documentation.

<!-- GENERATED RESULTS: tools/record_assignment1_results.py -->

## 2. Test-case tables and observed results

Generated from real Java 11 Surefire XML at 2026-11-06T01:18:11+00:00. All 1646 assignment cases executed.
**395 passed, 1251 failed, 0 errors, 0 skipped.**
Of the failures, 592 depend on the explicit invalid-input assumption; 659 expose specified behavior disagreements.

The three unchanged starter example tests also passed, bringing the full suite to 1,649 tests.

`REJECT` means assumed IllegalArgumentException for fee APIs. Session valid=false means the specified
InvalidPinFormatException or InvalidAmountException. A fault ID links each failure to section 3.

### Withdrawal

| id | amount | balance | student | day | expected | Observed | Fault |
|---|---|---|---|---|---|---|---|
|  |  |  |  |  |  |  |  |

### Deposit

| id | amount | balance | student | expected | Observed | Fault |
|---|---|---|---|---|---|---|
|  |  |  |  |  |  |  |

### Transfer

| id | amount | from | to | student | rate | expected | Observed | Fault |
|---|---|---|---|---|---|---|---|---|
| T01 | 50 | 500 | 500 | true | 0.001 | 0.05 | **FAIL** | T-RULES |
| T02 | 50 | 500 | 2000 | true | 0.0005 | 0.025 | **FAIL** | T-RULES |
| T03 | 50 | 2000 | 500 | true | 0.005 | 0.25 | **FAIL** | T-RULES |
| T04 | 50 | 2000 | 2000 | true | 0.0025 | 0.125 | **FAIL** | T-RULES |
| T05 | 200 | 500 | 500 | true | 0.0005 | 0.1 | **FAIL** | T-RULES |
| T06 | 200 | 500 | 2000 | true | 0.00025 | 0.05 | **FAIL** | T-RULES |
| T07 | 200 | 2000 | 500 | true | 0.0025 | 0.5 | **FAIL** | T-RULES |
| T08 | 200 | 2000 | 2000 | true | 0.00125 | 0.25 | **FAIL** | T-RULES |
| T09 | 50 | 500 | 500 | false | 0.002 | 0.1 | **FAIL** | T-RULES |
| T10 | 50 | 500 | 2000 | false | 0.001 | 0.05 | **FAIL** | T-RULES |
| T11 | 50 | 2000 | 500 | false | 0.01 | 0.05 | **FAIL** | T-RULES |
| T12 | 50 | 2000 | 2000 | false | 0.005 | 0.25 | **FAIL** | T-RULES |
| T13 | 200 | 500 | 500 | false | 0.001 | 0.2 | **FAIL** | T-RULES |
| T14 | 200 | 500 | 2000 | false | 0.0005 | 0.1 | **FAIL** | T-RULES |
| T15 | 200 | 2000 | 500 | false | 0.005 | 1 | **FAIL** | T-RULES |
| T16 | 200 | 2000 | 2000 | false | 0.0025 | 0.5 | **FAIL** | T-RULES |

## 3. Fault localization

Every failed case is assigned exactly one primary localization below. Some cases may exercise
multiple wrong constants; these are grouped by the affected business-rule branch.

| Fault ID | Failing cases | Suspected fault | Justification |
|---|---|---|---|
| P-LENGTH | 26; e.g. P01, P02, P03 | atm.utils.FormatChecker.checkPinFormat, lines 33–40 | The pin.length == 4 check rejects specified five-digit PINs and accepts a four-digit PIN. |
| S-POSITIVE | 2; e.g. S36, S38 | atm.session.Session.setAmount, lines 87–91; CashValidator.validateWithdrawal, lines 20–31 | There is no positive-amount guard, so zero and negative multiples of 50 pass validation. |
| S-BILLS | 3; e.g. S42, S44, S46 | atm.utils.CashValidator.validateWithdrawal, lines 23–27 | Taking amount % 50 before % 20 rejects valid 60, 80, and 110; e.g. 110 = 50 + 3*20. |
| S-LIMIT | 1; e.g. S49 | atm.session.Session.setAmount, lines 87–96 | There is no daily-limit check or account limit field, so the dispensable \$1,020 withdrawal is accepted. |
| W-INVALID | 588; e.g. W0001, W0002, W0003 | bank.utils.FeesCalculator.calculateWithdrawalFee, lines 6–30 | ASSUMPTION-DEPENDENT: no guard rejects negative money/day codes outside 1..7 with IllegalArgumentException. |
| W-STUDENT | 385; e.g. W0452, W0453, W0454 | bank.utils.FeesCalculator.calculateWithdrawalFee, lines 12–15 | The weekend and weekday rates are reversed, charging weekdays and waiving weekend fees. |
| W-LOW | 105; e.g. W0461, W0462, W0463 | bank.utils.FeesCalculator.calculateWithdrawalFee, lines 18–19 | Balances below \$1,000 use 0.002 instead of the specified 0.003. |
| W-HIGH | 105; e.g. W0569, W0570, W0571 | bank.utils.FeesCalculator.calculateWithdrawalFee, lines 20–21 | The middle tier extends to \$10,000 instead of \$5,000 and therefore charges a specified free withdrawal. |
| D-STUDENT-LOW | 4; e.g. D01, D02, D13 | bank.utils.FeesCalculator.calculateDepositInterest, lines 46–50 | Student deposits <=\$50 with balance <=\$5,000 receive rate 0.002 instead of zero. |
| D-STUDENT-HIGH | 3; e.g. D04, D05, D15 | bank.utils.FeesCalculator.calculateDepositInterest, lines 39–50 | Student deposits >\$50 are split at \$100 rather than \$50, with further incorrect balance thresholds/rates. |
| D-NONSTUDENT-LOW | 5; e.g. D07, D08, D09 | bank.utils.FeesCalculator.calculateDepositInterest, lines 61–64 | Nonstudent deposits <=\$250 use 0.005/0 instead of zero/0.001 above/at-below \$10,000. |
| D-NONSTUDENT-HIGH | 4; e.g. D10, D11, D12 | bank.utils.FeesCalculator.calculateDepositInterest, lines 54–64 | Nonstudent deposits >\$250 are split at \$500 with a \$5,000 balance threshold and wrong rates. |
| D-INVALID | 4; e.g. D21, D22, D23 | bank.utils.FeesCalculator.calculateDepositInterest, lines 33–72 | ASSUMPTION-DEPENDENT: negative amounts/balances are calculated rather than rejected with IllegalArgumentException. |
| T-RULES | 16; e.g. T01, T02, T03 | bank.utils.FeesCalculator.calculateTransferFee, lines 80–149 | Every decision-table row disagrees: student amount split is \$100 instead of \$200, source/destination splits and fractional rates are also incorrect (e.g. T01 uses 0.025 instead of 0.001). |

The per-case mapping above and the full observed assertion messages in
[assignment1-results.csv](assignment1-results.csv) give the exhaustive failure list.

FormatChecker also excludes digit 9 via `pin[i] >= '9'` (line 35). Valid five-digit cases
containing 9 currently fail at the length check first, so the digit defect is masked and
is not claimed as an independently isolated failure. Fixes belong in the later fix phase.
