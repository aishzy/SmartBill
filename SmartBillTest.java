public class SmartBillTest {

    public static void main(String[] args) {
        checkAmount("zero usage", 0.00, SmartBill.calculateElectricity(0));
        checkAmount("at the 260 kWh tier limit", 130.00,
                SmartBill.calculateElectricity(260));
        checkAmount("one kWh above the tier limit", 130.75,
                SmartBill.calculateElectricity(261));
        checkNegativeUsageIsRejected();
        System.out.println("All electricity calculation tests passed.");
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
            System.out.println("PASS: negative usage is rejected.");
        }
    }
}
