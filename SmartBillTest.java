public class SmartBillTest {

    public static void main(String[] args) {
        checkAmount("zero usage", 0.00, SmartBill.calculateElectricity(0));
        checkAmount("at the 260 kWh tier limit", 130.00,
                SmartBill.calculateElectricity(260));
        checkAmount("one kWh above the tier limit", 130.75,
                SmartBill.calculateElectricity(261));
        checkAmount("T1 normal bill", 178.40,
                SmartBill.calculateMonthlyBill(150, 12, false));
        checkAmount("T2 tier boundary bill", 231.00,
                SmartBill.calculateMonthlyBill(260, 10, false));
        checkAmount("T3 one kWh above tier bill", 231.75,
                SmartBill.calculateMonthlyBill(261, 10, false));
        checkAmount("T4 discount and late surcharge", 140.51,
                SmartBill.calculateMonthlyBill(90, 8, true));
        checkAmount("discount at both usage limits", 143.45,
                SmartBill.calculateMonthlyBill(100, 10, false));
        checkAmount("no discount when water is over 10 m^3", 147.20,
                SmartBill.calculateMonthlyBill(90, 11, false));
        checkNegativeUsageIsRejected();
        System.out.println("All SmartBill calculation tests passed.");
    }

    private static void checkAmount(String testName, double expected, double actual) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(
                    testName + ": expected RM" + expected + ", got RM" + actual);
        }
        System.out.println("PASS: " + testName + " -> RM" + String.format("%.2f", actual));
    }

    private static void checkNegativeUsageIsRejected() {
        try {
            SmartBill.calculateElectricity(-50);
            throw new AssertionError("Negative electricity usage should be rejected.");
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: T5 negative electricity usage is rejected.");
        }
    }
}
