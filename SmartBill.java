import java.util.Scanner;

public class SmartBill {

    public static void main(String[] args) {
        
        // Personal parameters
        static final int P1 = 6;
        static final int P2 = 3;

        // System settings 
        static final int MAX_TENANTS = 10;
        static final double ELECTRICITY_TIER_LIMIT = 200 + (P1 * 10);

        // Proposed rates 
        static final double ELECTRICITY_RATE_1 = 0.50;
        static final double ELECTRICITY_RATE_2 = 0.75;
        static final double WATER_RATE = 1.20;
        static final double INTERNET_RATE = 89.00;

        // Parallel arrays: index i represents one tenant 
        static String[] tenantNames = new String[MAX_TENANTS];
        static String[] tenantAddresses = new String[MAX_TENANTS];
        static String[] tenantPhones = new String[MAX_TENANTS];

        static double[] electricityUsage = new Double[MAX_TENANTS];
        static double[] waterUsage = new Double[MAX_TENANTS];
        static boolean[] isLate = new boolean[MAX_TENANTS];
        static double[] totalBills = new Double[MAX_TENANTS];

        static int tenantCount = 0;

        static Scanner input = new Scanner(System.in);

        public static void main(String[] args) {
            int choice;

            do {
                displayMenu();
                System.out.println("Enter your choice: ");
                choice = input.nextInt();
                input.nextLine(); // consume newLine

                switch (choice) {
                    case 1:
                        registerTenant();
                        break;
                    
                    case 2:
                        recordUsage();
                        break;
                    
                    case 3:
                        // TODO: select tenant and calculate their bills 
                        break;
                    
                    case 4:
                        displaySummary();
                        break;
                    
                    case 5:
                        System.out.println("Existing SmartBill...");
                        break;
                    
                    default:
                        System.out.println("Invalid menu choice.");
                }
            } while (choice != 5);
            input.close();
        }

        public static void displayMenu() {
            System.out.println("\n===== SmartBill =====");
            System.out.println("1. Register Tenant");
            System.out.println("2. Record Utility Usage");
            System.out.println("3. Calculate monthly bill");
            System.out.println("4. Display Summary");
            System.out.println("5. Exit");
        }
    }
}