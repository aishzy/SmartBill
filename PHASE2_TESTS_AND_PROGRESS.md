# SmartBill Phase 2: Test Results and Progress Record

## Test Case Table

The tests use P1 = 6 (first electricity tier ends at 260 kWh) and P2 = 3
(late surcharge is 3%). Rates are RM0.50/kWh up to the tier limit, RM0.75/kWh
above it, RM1.20/m^3 for water, and RM89.00 for internet. The proposal's 5%
discount applies only when electricity is at most 100 kWh **and** water is at
most 10 m^3. The late fee is calculated after any discount.

| ID | Type | Input | Expected output (hand-calculated, with working) | Actual output | Pass/Fail |
|---|---|---|---|---|---|
| T1 | Normal | 150 kWh, 12 m^3 water, not late | Electricity = 150 x 0.50 = RM75.00; water = 12 x 1.20 = RM14.40; internet = RM89.00; no discount or late fee. Total = **RM178.40**. | `calculateMonthlyBill` returned **RM178.40**. | Pass |
| T2 | Boundary | 260 kWh, 10 m^3 water, not late | Electricity = 260 x 0.50 = RM130.00; water = RM12.00; internet = RM89.00. Total = **RM231.00**. | `calculateMonthlyBill` returned **RM231.00**. | Pass |
| T3 | Boundary + 1 | 261 kWh, 10 m^3 water, not late | Electricity = (260 x 0.50) + (1 x 0.75) = RM130.75; water = RM12.00; internet = RM89.00. Total = **RM231.75**. | `calculateMonthlyBill` returned **RM231.75**. | Pass |
| T4 | Discount + late | 90 kWh, 8 m^3 water, late | Both discount limits are met. Subtotal = RM45.00 + RM9.60 + RM89.00 = RM143.60; discount = 5% x RM143.60 = RM7.18; discounted subtotal = RM136.42; late fee = 3% x RM136.42 = RM4.09 (rounded). Total = **RM140.51**. | `calculateMonthlyBill` returned **RM140.51**. | Pass |
| T5 | Invalid | Electricity usage = -50 kWh, followed by a valid reading | Reject the negative reading and ask for a valid value before continuing. | The program displayed `Enter a valid non-negative number.` and asked for the electricity reading again. The direct calculation test also confirmed that negative usage throws `IllegalArgumentException`. | Pass |

Additional discount checks: 100 kWh with 10 m^3 water returned **RM143.45**
(discount applies at both limits); 90 kWh with 11 m^3 water returned
**RM147.20** (no discount because the water limit is exceeded).

Calculation test run (`javac -Xlint:all`, then `SmartBillTest`):

```text
PASS: zero usage -> RM0.00
PASS: at the 260 kWh tier limit -> RM130.00
PASS: one kWh above the tier limit -> RM130.75
PASS: T1 normal bill -> RM178.40
PASS: T2 tier boundary bill -> RM231.00
PASS: T3 one kWh above tier bill -> RM231.75
PASS: T4 discount and late surcharge -> RM140.51
PASS: discount at both usage limits -> RM143.45
PASS: no discount when water is over 10 m^3 -> RM147.20
PASS: T5 negative electricity usage is rejected.
All SmartBill calculation tests passed.
```

The console workflow was also exercised with five registered tenants and
recorded readings. It displayed total usage of 761.00 kWh and 40.00 m^3,
revenue of RM866.21, wrote five statements to `SmartBill_Statements.txt`, and
exited from menu option 6.

## Debugging Log

| No. | Phase | Symptom | Cause | Fix |
|---|---|---|---|---|
| 1 | Compile | The menu's `System.out.println("6. Exit")` line caused a compile error. | The statement was missing its terminating semicolon. | Added the semicolon and compiled with `javac -Xlint:all`. |
| 2 | Menu flow | Choosing Exit printed the invalid-choice message and did not terminate; choosing option 5 ended the menu loop. | The loop tested for option 5 instead of 6, and the Exit case had no `break`. | Made option 6 the loop's exit condition and ended that switch case with `break`. |
| 3 | Calculation and records | Menu options for recording usage, calculating bills, summaries, and statements did not perform their advertised work. | Those methods were placeholders and usage was not tracked separately from default zero values. | Implemented the array-backed workflows, a usage-recorded flag, the shared bill calculation, building totals, and statement-file output. Verified the calculations and a five-tenant menu run. |
| 4 | Proposal check | A tenant with low electricity use but water use above 10 m^3 could still receive the discount. | The first discount check used only the electricity limit and missed the proposal's water limit. | Required both limits to be met and added tests at the limits and just over the water limit. |

## Progress Note

For Phase 2, I have a working menu-driven version of SmartBill. A user can
register a tenant, enter that tenant's electricity and water usage, mark a
payment as late, calculate a bill, view the building summary, or create a
statement file. Tenant details and usage are kept in parallel arrays, where
the same array position belongs to the same tenant. The arrays can hold up to
10 tenants, and I tested the registration and billing process with five
tenants. The summary added their recorded usage and bills correctly, and the
statement option wrote a file for all five.

The calculations follow the rates and personal parameters in my proposal.
P1 = 6 sets the first electricity tier to 260 kWh, and P2 = 3 sets the late
fee to 3%. Water is charged at RM1.20 per m^3 and internet is a fixed RM89.00.
The 5% conservation discount is given only when electricity use is no more
than 100 kWh and water use is no more than 10 m^3. I corrected the program to
check both conditions after comparing it with the proposal. The late fee is
then calculated after the discount. The Phase 1 test cases, extra discount
boundary checks, and a five-tenant menu run passed.

Some work is still limited. The program checks that numeric readings are
non-negative and that late-payment answers are y or n, but it does not check
for duplicate tenants or blank contact details. Tenant records stay in memory
and are lost when the program closes. The proposal describes separate files
for individual statements and the monthly building summary; this phase writes
one combined statement file instead. I kept that file handling simple because
it is not required for the Phase 2 prototype, and it can be expanded in a
later phase.
