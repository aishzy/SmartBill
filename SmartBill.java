/**
 * 
 * SmartBill - Utility Billin & Usage Monitor 
 * 
 * Personal parameters: P1 = 6, P2 = 3
 * 
 */

import java.util.Scanner;


public class SmartBill {

    private static final int P1 = 6;
    private static final int P2 = 3;
    private static final int MAX_TENANTS = 10;

    private static final double ELECTRICITY_TIER_LIMIT = 200 + (P1 * 10);
    private static final double ELECTRICITY_RATE_1 = 0.50;
    private static final double ELECTRICITY_RATE_2 = 0.75;
    private static final double WATER_RATE = 1.20;
    private static final double INTERNET_RATE = 89.00;

    // The same index in each array belongs to the same tenant.
    private static final String[] tenantNames = new String[MAX_TENANTS];
    private static final String[] tenantAddresses = new String[MAX_TENANTS];
    private static final String[] tenantPhones = new String[MAX_TENANTS];
    private static final double[] electricityUsage = new double[MAX_TENANTS];
    private static final double[] waterUsage = new double[MAX_TENANTS];
    private static final boolean[] isLate = new boolean[MAX_TENANTS];
    private static final double[] totalBills = new double[MAX_TENANTS];

    private static int tenantCount = 0;
    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        int choice;

        do {
            displayMenu();
            System.out.print("Enter your choice: ");
            choice = input.nextInt();
            input.nextLine(); // Consume the newline after the number.

            switch (choice) {
                case 1:
                    registerTenant();
                    break;
                case 2:
                    recordUsage();
                    break;
                case 3:
                    // TODO: Select tenant and calculate their bills
                    calculateBill();
                    break;
                case 4:
                    displaySummary();
                    break;
                case 5:
                    generateBillingStatement();
                    break;
                case 6:
                    System.out.println("Exiting SmartBill...");

                default:
                    System.out.println("Invalid menu choice.");
            }
        } while (choice != 5);

        input.close();
    }

    
    private static void displayMenu() {
        System.out.println("\n===== SmartBill =====");
        System.out.println("1. Register Tenant");
        System.out.println("2. Record Utility Usage");
        System.out.println("3. Calculate Monthly Bill");
        System.out.println("4. Display Summary");
        System.out.println("5. Generate Billing Statement");
        System.out.println("6. Exit")
    }

    private static void registerTenant() {
        // TODO:
        // 1. Check Whether tenantCount has reached MAX_TENANTS.
        // 2. Ask for tenant's name, address, and phone.
        // 3. Store the values at index tenantCount.
        // 4. Increase tenantCount by 1.
    }

    private static void recordUsage() {
        // TODO:
        // 1. Display registered tenants.
        // 2. Ask which tenant's usage to record.
        // 3. Store the electricity and water usage at tenant's array index.
        // 4. Ask whether the tenant is late for payment.
    }

    /**
     * Calculates electricity charges progressively: only usage above the
     * personalized tier limit is charged at the higher rate.
     */
    public static double calculateElectricity(double kWh) {
        if (kWh < 0) {
            throw new IllegalArgumentException("Electricity usage cannot be negative.");
        }

        if (kWh <= ELECTRICITY_TIER_LIMIT) {
            return kWh * ELECTRICITY_RATE_1;
        }

        double firstTierCharge = ELECTRICITY_TIER_LIMIT * ELECTRICITY_RATE_1;
        double secondTierUsage = kWh - ELECTRICITY_TIER_LIMIT;
        return firstTierCharge + (secondTierUsage * ELECTRICITY_RATE_2);
    }

    public static double calculateWater(double cubicMetres) {
        // TODO: Calculate water charge.
        // Return the calculated amount.
        return 0.0;
    }

    private static double calculateBill(int tenantIndex) {
        // TODO:
        // 1. Calculate electricity and water charges.
        // 2. Add internet charge.
        // 3. Apply the proposed discount, if eligible.
        // 4. Apply the P2% late surcharge if isLate[tenantIndex] is true.
        // 5. Store and return the final bill.
        return 0.0;
    }

    private static void displaySummary() {
       // TODO:
       // Display each tenant's recorded usage and bill.
       // Calculate total electricity, water, and revenue.
    }

    private static void generateBillingStatement() {
        // TODO: 
        // Generate each tenant's billing statements
    }
}
