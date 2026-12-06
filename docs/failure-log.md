# Failure log for Assignment 3

Observed December 5, 2026 in the first local run of the new suite. Production remains unchanged.

| ID | Cases | Observation | Testing time before discovery | Diagnosis time |
|---|---|---|---|---|
| F-D01 | D04 | Expected 0, got 0.2; deposit line 50 | First new-suite run, about 4 seconds for entire suite; per-fault time not separately tracked | Not separately tracked; identified during source/spec comparison |
| F-T01 | T01–T15 | Each fee is 10× expected; transfer rate assignments | Same run; per-fault time not separately tracked | Not separately tracked; identified during source/spec comparison |
| F-T02 | T16 | Expected 0.5, got 11; transfer line 135 | Same run; per-fault time not separately tracked | Not separately tracked; identified during source/spec comparison |

These are agent-assisted observations, not a record of teammates' individual time. Add actual human testing/diagnosis time as work proceeds; no retrospective time estimates are invented. See assignment2.md for paths and per-case results.
