# Bonus DU table

`T1`–`T2` are the minimum all-defs tests. `T4` onward are targeted all-DU-pairs tests. Source line numbers refer to `DataFlowTargets.java`; a predicate pair is listed separately for its true and false edge.

| Variable | Definition | Use | Kind | Def-clear path (source lines) | Test IDs |
|---|---|---|---|---|---|
| attendance | 31 | 32 | p-use T/F | 31→32(T/F) | T4,T5,T6,T7 |
| attendance | 31 | 38 | p-use T/F | 31→32(F)→35→36→37→38(T/F) | T6,T7 |
| threshold | 31 | 32 | p-use T/F | 31→32(T/F), with non-null attendance | T5,T6,T7 |
| threshold | 31 | 50 | p-use T/F | 31→32(F)→35→36→37→38(F)→49→50(T/F) | T13,T14 |
| present | 35 | 40 | c-use | def-clear: 35→36→37→38(T)→39(T)→40 | T1,T2,T10 |
| present | 35 | 50 | p-use T/F | 35→36→37→38(F)→49→50(T/F) | T6 |
| present | 40 | 40 | c-use | 40→41→42(T)→43→38(T)→39(T)→40 | T10 |
| present | 40 | 50 | p-use T/F | 40→41→42(T)→43→38(F)→49→50(T/F) | T11,T12 |
| streak | 36 | 41 | c-use | def-clear: 36→37→38(T)→39(T)→40→41 | T1,T2,T22 |
| streak | 41 | 41 | c-use | 41→42(T)→43→38(T)→39(T)→40→41 | T1,T2,T22 |
| streak | 41 | 42 | p-use T/F | 41→42(T/F) | T23,T24 |
| streak | 41 | 43 | c-use | 41→42(T)→43 | T1,T2,T16 |
| streak | 46 | 41 | c-use | 46→38(T)→39(T)→40→41 | T8,T9,T26 |
| best | 37 | 42 | p-use T | 37→38(T)→39(T)→40→41→42(T) | T1,T2,T26 |
| best | 37 | 53 | p-use F | 37→38(T)→39(F)→46→38(F)→49→50(T)→51→53(F) | T15 |
| best | 43 | 42 | p-use T/F | 43→38(T)→39(T)→40→41→42(T/F) | T16,T24 |
| best | 43 | 53 | p-use T/F | 43→38(F)→49→50(F)→53(T/F) | T8,T17 |
| a | 38 | 39 | p-use T/F | 38(T)→39(T/F) | T18,T19 |
| score | 49 | 54 | c-use | 49→50(F)→53(T)→54 | T2,T17 |
| score | 49 | 56 | c-use | 49→50(F)→53(F)→56 | T21 |
| score | 51 | 54 | c-use | 51→53(T)→54 | T20 |
| score | 51 | 56 | c-use | 51→53(F)→56 | T25 |
| score | 54 | 56 | c-use | 54→56 | T1,T2,T17,T20 |

## Minimum all-defs argument

Two executions are necessary because `score@49` reaches a later use only when the base-score predicate at line 50 is false, while `score@51` exists only when that predicate is true. These mutually exclusive paths cannot be covered in one execution.

- **T1**: `[1,0,1,1,1,1,1]`, threshold `5`. It reaches the initial and loop-carried definitions, reset/recovery, best update, base score, and streak bonus.
- **T2**: `[1,1,1,1,1]`, threshold `6`. It leaves `score@49` alive until line 54 and then uses `score@54` at return.

## Infeasible pairs and interpretation

- `best@37 -> use@42 FALSE` is infeasible: the first positive day sets streak to 1, which is always greater than the initial best 0; without a positive day, line 42 is not reached.
- `best@37 -> use@53 TRUE` is infeasible: if best remains at its initial value 0, the predicate is false; if it becomes at least 5, line 43 has redefined it first.
- `streak@36 -> use@42` is infeasible because line 41 redefines streak before line 42 is reached.
- `streak@46 -> use@42` is infeasible because line 41 reads the reset value and redefines streak before line 42.
- Validation throws at line 32 terminate execution, so parameter definitions on invalid paths cannot reach loop/body uses.
- A definition cannot be paired with a later use if another definition of the same variable occurs first.
