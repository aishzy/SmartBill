# SmartBill Phase 2: test and progress record

## Test results

The expected bill amounts below follow the submitted proposal. End-to-end results
are marked **Not run** where the corresponding tenant/billing feature is still a
placeholder. The focused electricity-method tests were run separately.

| ID | Type | Input and expected working | Actual result | Status |
|---|---|---|---|---|
| T1 | Normal | 150 kWh: RM75.00; water 12 m³: RM14.40; internet: RM89.00. Total = **RM178.40**. | Full bill flow is not implemented, so this output was not produced. | Not run |
| T2 | Boundary | 260 kWh × RM0.50 = RM130.00; water 10 m³ = RM12.00; internet RM89.00. Total = **RM231.00**. | Electricity method returned RM130.00; full bill not run. | Partial |
| T3 | Boundary + 1 | (260 × RM0.50) + (1 × RM0.75) = RM130.75; water RM12.00; internet RM89.00. Total = **RM231.75**. | Electricity method returned RM130.75; full bill not run. | Partial |
| T4 | Discount + late | Subtotal = (90 × RM0.50) + (8 × RM1.20) + RM89.00 = RM143.60. Discount = 5% × RM143.60 = RM7.18. Net = RM136.42; 3% late fee = RM4.09. Total = **RM140.51**. | Discount and late-fee methods are not implemented. | Not run |
| T5 | Invalid | Electricity usage = -50 kWh. Expected: reject the reading with a clear error. | `calculateElectricity(-50)` throws `IllegalArgumentException`. | Pass (method only) |

Focused executable checks:

```text
PASS: zero usage -> RM0.00
PASS: at the 260 kWh tier limit -> RM130.00
PASS: one kWh above the tier limit -> RM130.75
PASS: negative usage is rejected.
All electricity calculation tests passed.
```

## Initial debugging log

| No. | Phase | Symptom | Cause | Fix |
|---|---|---|---|---|
| 1 | Phase 2 | `javac` reported “illegal start of expression” at `P1`; it also reported an invalid declaration at the class closing brace. | Static settings and arrays were declared inside `main`, and a second `main` plus other methods were nested inside the first method. Java methods and class-level static fields must be declared directly in the class body. | Moved settings, arrays, and the scanner to class scope; kept one `main` method and moved each menu/helper method to class scope. Recompiled successfully. |

## Progress note

The project has moved from a non-compiling draft to a Java program that compiles
and presents the original menu. The main structural problem was that class-level
settings and helper methods had accidentally been placed inside `main`; moving
them to the class body made the program easier to read and let the compiler
check each method independently. I also changed the electricity calculator to
the usual lower-camel-case method name and implemented it as a small example of
the proposal's tiered pricing rule. It uses P1 = 6 to set the first-tier limit
at 260 kWh, charges only the excess at RM0.75, and clearly rejects negative
readings. The boundary, just-above-boundary, zero, and negative-input checks
now pass.

This is still a learning scaffold, not a finished Phase 2 submission. Tenant
registration, utility recording, full bill calculation (including the 5%
discount and P2 = 3% late surcharge), and the building summary remain
unimplemented. As a result, the full-bill proposal cases are recorded as not
run rather than presented as successful tests. The program currently declares
the parallel arrays but does not yet store five tenant records in them. The
next step is to implement and personally trace registration and usage recording,
then finish the bill calculation and summary and rerun every case through the
menu. I have kept the Phase 2 scope: file generation and broad input validation
remain for Phase 3. No change was made to the proposal's chosen rates or
discount rules.
