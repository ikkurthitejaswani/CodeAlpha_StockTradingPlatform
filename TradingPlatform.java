import java.io.*;
import java.util.*;

public class TradingPlatform {
    private static Map<String, Stock> market = new HashMap<>();
    private static User currentUser;
    private static final String DATA_FILE = "portfolio_data.txt";

    public static void main(String[] args) {
        initializeMarket();
        loadPortfolioData();
        
        Scanner scanner = new Scanner(System.in);
        clearScreen();
        System.out.println("📈 ==================================================== 📉");
        System.out.println("     WELCOME TO THE SIMULATION STOCK TRADING PLATFORM     ");
        System.out.println("📈 ==================================================== 📉");
        
        if (currentUser == null) {
            System.out.print("\nEnter your username to create a new profile: ");
            String name = scanner.nextLine();
            currentUser = new User(name, 10000.00); 
        } else {
            System.out.println("\nWelcome back, " + currentUser.getUsername() + "!");
            System.out.println("Press Enter to open your dashboard...");
            scanner.nextLine();
        }

        boolean running = true;
        while (running) {
            clearScreen();
            simulateMarketPriceFluctuations();
            
            System.out.println("=======================================================");
            System.out.println("  TRADING INTERFACE DASHBOARD | User: " + currentUser.getUsername());
            System.out.println("=======================================================");
            System.out.println("  1. View Live Market Data");
            System.out.println("  2. Purchase Stock Shares (BUY)");
            System.out.println("  3. Liquidate Stock Shares (SELL)");
            System.out.println("  4. View Portfolio Metrics & Performance");
            System.out.println("  5. View Complete Transaction History");
            System.out.println("  6. Save Progress & Safe Exit");
            System.out.println("=======================================================");
            System.out.print("Select dashboard operational option [1-6]: ");
            
            int choice = scanner.nextInt();
            switch (choice) {
                case 1 -> {
                    clearScreen();
                    displayMarket();
                    waitForUser(scanner);
                }
                case 2 -> {
                    clearScreen();
                    displayMarket();
                    handleBuy(scanner);
                    waitForUser(scanner);
                }
                case 3 -> {
                    clearScreen();
                    currentUser.getPortfolio().displayPerformance(market);
                    handleSell(scanner);
                    waitForUser(scanner);
                }
                case 4 -> {
                    clearScreen();
                    currentUser.getPortfolio().displayPerformance(market);
                    waitForUser(scanner);
                }
                case 5 -> {
                    clearScreen();
                    showHistory();
                    waitForUser(scanner);
                }
                case 6 -> {
                    savePortfolioData();
                    running = false;
                    clearScreen();
                    System.out.println("\n💾 System database synced. Portfolio data successfully saved.");
                    System.out.println("🚀 Thank you for using the Trading Platform simulation. Goodbye!\n");
                }
                default -> {
                    System.out.println("❌ Invalid structural selection choice. Try again.");
                    waitForUser(scanner);
                }
            }
        }
        scanner.close();
    }

    private static void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) System.out.println();
        }
    }

    private static void waitForUser(Scanner scanner) {
        System.out.print("\nPress Enter key to return to Main Dashboard Menu...");
        scanner.nextLine(); 
        scanner.nextLine(); 
    }

    private static void initializeMarket() {
        market.put("AAPL", new Stock("AAPL", "Apple Inc.", 175.00));
        market.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.", 150.00));
        market.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 178.00));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.", 180.00));
    }

    private static void simulateMarketPriceFluctuations() {
        Random r = new Random();
        for (Stock stock : market.values()) {
            double percentChange = (r.nextDouble() * 4) - 2; 
            double newPrice = stock.getCurrentPrice() * (1 + percentChange / 100);
            stock.setCurrentPrice(newPrice);
        }
    }

    private static void displayMarket() {
        System.out.println("================== Current Market Data ==================");
        System.out.printf("%-6s | %-20s | %-12s\n", "Ticker", "Company Name", "Market Price");
        System.out.println("---------------------------------------------------------");
        for (Stock s : market.values()) {
            System.out.println(s);
        }
        System.out.println("=========================================================");
    }

    private static void handleBuy(Scanner scanner) {
        System.out.println("\n--- Initiating Buy Transaction Order ---");
        System.out.print("Enter Stock Ticker Symbol: ");
        String ticker = scanner.next().toUpperCase();
        if (!market.containsKey(ticker)) {
            System.out.println("❌ Error: Stock security ticker symbol not found in active market.");
            return;
        }
        System.out.print("Enter total number of shares to purchase: ");
        int shares = scanner.nextInt();
        if (shares <= 0) {
            System.out.println("❌ Error: Share purchase allocation volume must be positive.");
            return;
        }
        if (currentUser.getPortfolio().buyStock(market.get(ticker), shares)) {
            System.out.println("\n✅ Order Executed: Successfully purchased " + shares + " shares of " + ticker);
        }
    }

    private static void handleSell(Scanner scanner) {
        System.out.println("\n--- Initiating Sell Transaction Order ---");
        System.out.print("Enter Stock Ticker Symbol: ");
        String ticker = scanner.next().toUpperCase();
        if (!market.containsKey(ticker)) {
            System.out.println("❌ Error: Stock security ticker symbol not found in active market.");
            return;
        }
        System.out.print("Enter total number of shares to liquidate: ");
        int shares = scanner.nextInt();
        if (shares <= 0) {
            System.out.println("❌ Error: Share liquidation volume must be positive.");
            return;
        }
        if (currentUser.getPortfolio().sellStock(market.get(ticker), shares)) {
            System.out.println("\n✅ Order Executed: Successfully liquidated " + shares + " shares of " + ticker);
        }
    }

    private static void showHistory() {
        System.out.println("================== Full System Transaction History ==================");
        List<Transaction> history = currentUser.getPortfolio().getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println(" No historical transaction records found inside user logs.");
        } else {
            for (Transaction t : history) {
                System.out.println(" " + t);
            }
        }
        System.out.println("=====================================================================");
    }

    private static void savePortfolioData() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            writer.println(currentUser.getUsername());
            writer.println(currentUser.getPortfolio().getCashBalance());
            for (Map.Entry<String, Integer> entry : currentUser.getPortfolio().getHoldings().entrySet()) {
                writer.println(entry.getKey() + "," + entry.getValue());
            }
        } catch (IOException e) {
            System.out.println("⚠️ Warning: File database synchronization layer failure.");
        }
    }

    private static void loadPortfolioData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String username = reader.readLine();
            double cash = Double.parseDouble(reader.readLine());
            currentUser = new User(username, cash);
            
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if(parts.length == 2) {
                    currentUser.getPortfolio().getHoldings().put(parts[0], Integer.parseInt(parts[1]));
                }
            }
        } catch (Exception e) {
            System.out.println("⚠️ Warning: Data persistence parsing breakdown. Initiating blank clean-slate.");
            currentUser = null;
        }
    }
}
