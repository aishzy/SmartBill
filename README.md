# SmartBill - Utility Billing and Usage Monitor

SmartBill is a Java console application for registering up to 10 tenants,
recording monthly electricity and water usage, calculating bills, and producing
building reports.

## Run

Use Java 8 or later:

```sh
javac -Xlint:all SmartBill.java SmartBillTest.java
java SmartBillTest
java SmartBill
```

The program keeps tenant records in parallel arrays for the current run.
Choose menu option 5 to generate:

- `SmartBill_Statements.txt` - billing breakdowns for tenants with recorded
  usage.
- `SmartBill_Summary.txt` - registered tenants, usage totals, and revenue.

Both files are written to the current working directory. P1 = 6 and P2 = 3;
the first electricity tier is 260 kWh, and the late-payment surcharge is 3%.
The 5% conservation discount applies only when electricity is at most 100 kWh
and water is at most 10 m^3.

Phase 3 deliverables are in `Phase 3 CSF 3034 - S87136/`.
