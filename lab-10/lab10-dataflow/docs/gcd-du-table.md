# GCD DU table

Source: `src/main/java/mn/edu/must/sqat/DataFlowTargets.java`.

For a use at a statement, only variables read on the right-hand side or in the predicate are uses. An assignment target is a definition, not a use.

| Variable | Def line | Use line | Kind | Test method | Def-clear path |
|---|---:|---:|---|---|---|
| x | 13 | 16 | c-use | G2, G6 | 13→15(T)→16 |
| x | 13 | 20 | c-use | G1 | 13→15(F)→20 |
| x | 17 | 16 | c-use | G3, G5 | 17→18→15(T)→16 |
| x | 17 | 20 | c-use | G4 | 17→18→15(F)→20 |
| y | 13 | 15 | p-use T | G2 | 13→15(T) |
| y | 13 | 15 | p-use F | G1 | 13→15(F) |
| y | 13 | 16 | c-use | G2 | 13→15(T)→16 |
| y | 13 | 17 | c-use | G2 | 13→15(T)→16→17 |
| y | 18 | 15 | p-use T | G3 | 18→15(T) |
| y | 18 | 15 | p-use F | G4 | 18→15(F) |
| y | 18 | 16 | c-use | G3 | 18→15(T)→16 |
| y | 18 | 17 | c-use | G3 | 18→15(T)→16→17 |
| tmp | 16 | 18 | c-use | G2, G3 | 16→17→18 |

G1-G6 are the IDs in `GcdTest.java`'s `@DisplayName` annotations; the method names are descriptive implementation names.

There is no `x@13 → use@17`: line 17 reads `y`, not `x`. There is no `y → use@18`: line 18 reads `tmp` and defines `y`; its left-hand side is not a use. Similarly, `x@17 → use@17` is not a DU pair because line 17 does not read x. All listed pairs are feasible and def-clear.
