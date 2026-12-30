import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;

/**
 * SmartBill keeps track of tenants' utility use and monthly bills.
 *
 * Personal parameters: P1 = 6 and P2 = 3.
 */

public class SmartBill {

    // Personal values from the assignment.
    private static final int P1 = 6;
    private static final int P2 = 3;

    // Billing settings. Change these values here to update the rates.
    private static final int MAX_TENANTS = 10;
   
    // Keep the ten-tenant aggregate finite, including the late surcharge.
    private static final double MAX_USAGE = Double.MAX_VALUE / (MAX_TENANTS * 4.0);
    private static final double ELECTRICITY_TIER_LIMIT = 200 + (P1 * 10);
    private static final double ELECTRICITY_RATE_1 = 0.50;
    private static final double ELECTRICITY_RATE_2 = 0.75;
    private static final double WATER_RATE = 1.20;
    private static final double INTERNET_RATE = 89.00;
    private static final double LOW_USAGE_LIMIT = 100;
    private static final double LOW_WATER_USAGE_LIMIT = 10;
    private static final double DISCOUNT_RATE = 0.05;

    /**
     * Each tenant uses the same position in every array. 
     * tenantnames[0] and tenantPhones[0] desribe the same tenant. 
    */
    private static final String[] tenantNames = new String[MAX_TENANTS];
    private static final String[] tenantAddresses = new String[MAX_TENANTS];
    private static final String[] tenantPhones = new String[MAX_TENANTS];
    private static final double[] electricityUsage = new double[MAX_TENANTS];
    private static final double[] waterUsage = new double[MAX_TENANTS];
    private static final boolean[] usageRecorded = new boolean[MAX_TENANTS];
    private static final boolean[] isLate = new boolean[MAX_TENANTS];
    private static final double[] totalBills = new double[MAX_TENANTS];

    private static int tenantCount = 0;
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;

        // Keep showing the menu until the user chooses option 6.
        do {
            displayMenu();
            choice = readMenuChoice();

            switch (choice) {
                case 1:
                    registerTenant();
                    break;
                case 2:
                    recordUsage();
                    break;
                case 3:
                    calculateSelectedTenantBill();
                    break;
                case 4:
                    displaySummary();
                    break;
                case 5:
                    try {
                        generateReports();
                    } catch (IOException exception) {
                        System.out.println("Could not save the billing reports: "
                                + exception.getMessage());
                    }
                    break;
                case 6:
                    System.out.println("Exiting SmartBill...");
                    break;
                default:
                    System.out.println("Invalid menu choice. Enter a number from 1 to 6.");
            }
        } while (choice != 6);

        input.close();
    }

    private static void displayMenu() {
        System.out.println("\n========= SmartBill =========");
        System.out.println("1. Register Tenant");
        System.out.println("2. Record Utility Usage");
        System.out.println("3. Calculate Monthly Bill");
        System.out.println("4. Display Summary");
        System.out.println("5. Generate Billing Reports");
        System.out.println("6. Exit");
        System.out.println("===============================");
    }

    private static void registerTenant() {
        if (tenantCount >= MAX_TENANTS) {
            System.out.println("Tenant limit reached. You can register up to "
                    + MAX_TENANTS + " tenants.");
            return;
        }

        System.out.println("\nRegister Tenant");
        String name = readText("Name: ");
        String address = readText("Address: ");
        String phone = readText("Phone: ");
        if (isDuplicateTenant(name, address, phone)) {
            System.out.println("That tenant is already registered. No record was added.");
            return;
        }

        tenantNames[tenantCount] = name;
        tenantAddresses[tenantCount] = address;
        tenantPhones[tenantCount] = phone;
        System.out.println("Registered tenant #" + (tenantCount + 1) + ": "
                + tenantNames[tenantCount]);
        tenantCount++;
    }

    private static boolean isDuplicateTenant(String name, String address, String phone) {
        for (int i = 0; i < tenantCount; i++) {
            if (tenantNames[i].equalsIgnoreCase(name)
                    && tenantAddresses[i].equalsIgnoreCase(address)
                    && tenantPhones[i].equalsIgnoreCase(phone)) {
                return true;
            }
        }
        return false;
    }

    private static void recordUsage() {
        int tenantIndex = selectTenant();
        if (tenantIndex == -1) {
            return;
        }

        electricityUsage[tenantIndex] = readNonNegativeDouble("Electricity usage (kWh): ");
        waterUsage[tenantIndex] = readNonNegativeDouble("Water usage (m^3): ");
        isLate[tenantIndex] = readYesNo("Late payment? (y/n): ");

        // This flag separates a real zero reading from a tenant with no reading yet.
        usageRecorded[tenantIndex] = true;
        System.out.println("Usage recorded for " + tenantNames[tenantIndex] + ".");
    }

    /**
     * Charges the first 260 kWh at the lower rate and any extra use at the
     * higher rate. With P1 = 6, the limit is 200 + (6 x 10) = 260 kWh.
     */
    public static double calculateElectricity(double kWh) {
        requireNonNegative(kWh, "Electricity usage");
        if (kWh <= ELECTRICITY_TIER_LIMIT) {
            return roundCurrency(kWh * ELECTRICITY_RATE_1);
        }

        // Charge the first tier at its rate, then charge only the extra use.
        double firstTierCharge = ELECTRICITY_TIER_LIMIT * ELECTRICITY_RATE_1;
        double secondTierUsage = kWh - ELECTRICITY_TIER_LIMIT;
        return roundCurrency(firstTierCharge + (secondTierUsage * ELECTRICITY_RATE_2));
    }

    public static double calculateWater(double cubicMetres) {
        requireNonNegative(cubicMetres, "Water usage");
        return roundCurrency(cubicMetres * WATER_RATE);
    }

    /**
     * Adds the utility charges, applies the low-usage discount if eligible,
     * then adds a late fee when needed.
     */
    public static double calculateMonthlyBill(
            double electricityKwh, double waterCubicMetres, boolean late) {
        double electricityCharge = calculateElectricity(electricityKwh);
        double waterCharge = calculateWater(waterCubicMetres);
        double subtotal = electricityCharge + waterCharge + INTERNET_RATE;

        double discount = calculateDiscount(electricityKwh, waterCubicMetres, subtotal);
        subtotal -= discount;

        // Apply the late fee after any discount has been taken off.
        if (late) {
            subtotal += roundCurrency(subtotal * P2 / 100.0);
        }
        return roundCurrency(subtotal);
    }

    // Both usage limits must be met to receive the 5% discount.
    private static double calculateDiscount(
            double electricityKwh, double waterCubicMetres, double subtotal) {
        if (electricityKwh <= LOW_USAGE_LIMIT
                && waterCubicMetres <= LOW_WATER_USAGE_LIMIT) {
            return roundCurrency(subtotal * DISCOUNT_RATE);
        }
        return 0.0;
    }

    // Calculate and save one tenant's bill in the totalBills array.
    private static double calculateTenantBill(int tenantIndex) {
        if (!usageRecorded[tenantIndex]) {
            throw new IllegalStateException("Usage has not been recorded for this tenant.");
        }
        totalBills[tenantIndex] = calculateMonthlyBill(
                electricityUsage[tenantIndex], waterUsage[tenantIndex], isLate[tenantIndex]);
        return totalBills[tenantIndex];
    }

    // Ask which tenant to bill, then show the bill's separate charges.
    private static void calculateSelectedTenantBill() {
        int tenantIndex = selectTenant();
        if (tenantIndex == -1) {
            return;
        }
        if (!usageRecorded[tenantIndex]) {
            System.out.println("Record this tenant's usage before calculating a bill.");
            return;
        }

        double electricityCharge = calculateElectricity(electricityUsage[tenantIndex]);
        double waterCharge = calculateWater(waterUsage[tenantIndex]);
        double subtotal = electricityCharge + waterCharge + INTERNET_RATE;
        double discount = calculateDiscount(
                electricityUsage[tenantIndex], waterUsage[tenantIndex], subtotal);
        double discountedSubtotal = subtotal - discount;
        double surcharge = 0.0;
        if (isLate[tenantIndex]) {
            surcharge = roundCurrency(discountedSubtotal * P2 / 100.0);
        }
        double bill = calculateTenantBill(tenantIndex);

        System.out.println("\nBill for " + tenantNames[tenantIndex]);
        System.out.printf("Electricity: RM%.2f%n", electricityCharge);
        System.out.printf("Water:       RM%.2f%n", waterCharge);
        System.out.printf("Internet:    RM%.2f%n", INTERNET_RATE);
        System.out.printf("Discount:   -RM%.2f%n", discount);
        System.out.printf("Late fee:   +RM%.2f%n", surcharge);
        System.out.printf("Total due:   RM%.2f%n", bill);
    }

    private static void displaySummary() {
        if (tenantCount == 0) {
            System.out.println("No tenants are registered.");
            return;
        }

        double totalElectricity = 0;
        double totalWater = 0;
        double totalRevenue = 0;
        System.out.println("\n===== Building Summary =====");
        System.out.println("Registered tenants: " + tenantCount);
        for (int i = 0; i < tenantCount; i++) {
            System.out.print((i + 1) + ". " + tenantNames[i] + " | ");
            if (usageRecorded[i]) {
                double bill = calculateTenantBill(i);
                totalElectricity += electricityUsage[i];
                totalWater += waterUsage[i];
                totalRevenue += bill;
                System.out.printf("Electricity %.2f kWh | Water %.2f m^3 | Bill RM%.2f%n",
                        electricityUsage[i], waterUsage[i], bill);
            } else {
                System.out.println("Usage not recorded | Bill not calculated");
            }
        }
        System.out.printf("Total electricity usage: %.2f kWh%n", totalElectricity);
        System.out.printf("Total water usage: %.2f m^3%n", totalWater);
        System.out.printf("Total revenue (recorded usage): RM%.2f%n", totalRevenue);
    }

    private static void generateReports() throws IOException {
        if (tenantCount == 0) {
            System.out.println("No tenants are registered; no report files were created.");
            return;
        }

        generateBillingStatements();
        generateBuildingSummary();
        System.out.println("Billing statements saved to SmartBill_Statements.txt.");
        System.out.println("Building summary saved to SmartBill_Summary.txt.");
    }

    private static void generateBillingStatements() throws IOException {
        int statementsWritten = 0;

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("SmartBill_Statements.txt"))) {
            writer.write("SMARTBILL - MONTHLY UTILITY STATEMENTS");
            writer.newLine();
            writer.write("P1: " + P1 + " | P2: " + P2);
            writer.newLine();
            writer.write("Electricity tier limit: " + (int) ELECTRICITY_TIER_LIMIT
                    + " kWh | Late surcharge: " + P2 + "%");
            writer.newLine();
            writer.newLine();

            for (int i = 0; i < tenantCount; i++) {
                if (!usageRecorded[i]) {
                    continue;
                }

                double electricityCharge = calculateElectricity(electricityUsage[i]);
                double waterCharge = calculateWater(waterUsage[i]);
                double subtotal = electricityCharge + waterCharge + INTERNET_RATE;
                double discount = calculateDiscount(
                        electricityUsage[i], waterUsage[i], subtotal);
                double discountedSubtotal = subtotal - discount;
                double surcharge = 0.0;
                if (isLate[i]) {
                    surcharge = roundCurrency(discountedSubtotal * P2 / 100.0);
                }
                double bill = calculateTenantBill(i);

                writer.write("Tenant: " + tenantNames[i]);
                writer.newLine();
                writer.write("Address: " + tenantAddresses[i]);
                writer.newLine();
                writer.write("Phone: " + tenantPhones[i]);
                writer.newLine();
                writer.write(String.format("Electricity: %.2f kWh - RM%.2f%n",
                        electricityUsage[i], electricityCharge));
                writer.write(String.format("Water: %.2f m^3 - RM%.2f%n",
                        waterUsage[i], waterCharge));
                writer.write(String.format("Internet: RM%.2f%n", INTERNET_RATE));
                writer.write(String.format("Discount: -RM%.2f%n", discount));
                writer.write(String.format("Late surcharge: +RM%.2f%n", surcharge));
                writer.write(String.format("TOTAL DUE: RM%.2f%n", bill));
                writer.newLine();
                statementsWritten++;
            }
        }

        System.out.println("Wrote " + statementsWritten + " statement(s).");
    }

    private static void generateBuildingSummary() throws IOException {
        double totalElectricity = 0;
        double totalWater = 0;
        double totalRevenue = 0;

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter("SmartBill_Summary.txt"))) {
            writer.write("SMARTBILL - MONTHLY BUILDING SUMMARY");
            writer.newLine();
            writer.write("P1: " + P1 + " | P2: " + P2);
            writer.newLine();
            writer.write("Electricity tier limit: " + (int) ELECTRICITY_TIER_LIMIT + " kWh");
            writer.newLine();
            writer.write("Registered tenants: " + tenantCount);
            writer.newLine();
            writer.newLine();

            for (int i = 0; i < tenantCount; i++) {
                writer.write((i + 1) + ". " + tenantNames[i] + " | ");
                if (usageRecorded[i]) {
                    double bill = calculateTenantBill(i);
                    totalElectricity += electricityUsage[i];
                    totalWater += waterUsage[i];
                    totalRevenue += bill;
                    writer.write(String.format(
                            "Electricity %.2f kWh | Water %.2f m^3 | Bill RM%.2f",
                            electricityUsage[i], waterUsage[i], bill));
                } else {
                    writer.write("Usage not recorded | Bill not calculated");
                }
                writer.newLine();
            }

            writer.newLine();
            writer.write(String.format("Total electricity usage: %.2f kWh",
                    totalElectricity));
            writer.newLine();
            writer.write(String.format("Total water usage: %.2f m^3", totalWater));
            writer.newLine();
            writer.write(String.format("Total revenue (recorded usage): RM%.2f",
                    totalRevenue));
            writer.newLine();
        }
    }

    private static int selectTenant() {
        if (tenantCount == 0) {
            System.out.println("Register a tenant first.");
            return -1;
        }

        // Show tenant numbers starting at 1; subtract 1 to get the array position.
        System.out.println("\nSelect a tenant:");
        for (int i = 0; i < tenantCount; i++) {
            System.out.println((i + 1) + ". " + tenantNames[i]);
        }
        int selection = readInteger("Tenant number: ");
        while (selection < 1 || selection > tenantCount) {
            System.out.println("Choose a number from 1 to " + tenantCount + ".");
            selection = readInteger("Tenant number: ");
        }
        return selection - 1;
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be blank.");
        }
    }

    private static int readMenuChoice() {
        while (true) {
            int choice = readInteger("Enter your choice: ");
            if (choice >= 1 && choice <= 6) {
                return choice;
            }
            System.out.println("Choose a number from 1 to 6.");
        }
    }

    private static int readInteger(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                // Keep asking until the user enters a whole number.
                System.out.println("Enter a whole number.");
            }
        }
    }

    private static double readNonNegativeDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                double number = Double.parseDouble(value);
                if (Double.isFinite(number) && number >= 0 && number <= MAX_USAGE) {
                    return number;
                }
            } catch (NumberFormatException exception) {
                // Show the same helpful message for text that is not a number.
            }
            System.out.println("Enter a finite, non-negative usage within the supported range.");
        }
    }

    private static boolean readYesNo(String prompt) {
        while (true) {
            String answer = readText(prompt);
            if (answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Enter y or n.");
        }
    }

    private static void requireNonNegative(double value, String label) {
        if (!Double.isFinite(value) || value < 0 || value > MAX_USAGE) {
            throw new IllegalArgumentException(
                    label + " must be within the supported non-negative range.");
        }
    }

    // Round money to two decimal places before displaying or saving it.
    private static double roundCurrency(double amount) {
        return BigDecimal.valueOf(amount)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
