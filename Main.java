import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Stock class
class Stock {
    private String symbol;
    private String name;
    private double price;

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void displayStock() {
        System.out.printf("%-10s %-20s Rs. %.2f%n",
                symbol, name, price);
    }
}

// Holding class
class Holding {
    private Stock stock;
    private int quantity;
    private double totalCost;

    public Holding(Stock stock) {
        this.stock = stock;
        this.quantity = 0;
        this.totalCost = 0;
    }

    public Stock getStock() {
        return stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public double getAveragePrice() {
        return quantity == 0 ? 0 : totalCost / quantity;
    }

    public void buy(int qty, double price) {
        quantity += qty;
        totalCost += qty * price;
    }

    public void sell(int qty) {
        if (qty > quantity) {
            throw new IllegalArgumentException("Not enough shares.");
        }

        totalCost -= qty * getAveragePrice();
        quantity -= qty;

        if (quantity == 0) {
            totalCost = 0;
        }
    }

    public double getCurrentValue() {
        return quantity * stock.getPrice();
    }

    public double getProfitLoss() {
        return getCurrentValue() - totalCost;
    }
}

// Transaction class
class Transaction {
    private String type;
    private String symbol;
    private int quantity;
    private double price;
    private LocalDateTime date;

    public Transaction(String type, String symbol,
                       int quantity, double price) {
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.date = LocalDateTime.now();
    }

    public void display() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.printf("%-8s %-10s %-10d Rs. %-12.2f %s%n",
                type, symbol, quantity, price,
                date.format(formatter));
    }
}

// Trading platform class
class TradingPlatform {

    private Map<String, Stock> market = new LinkedHashMap<>();
    private Map<String, Holding> portfolio = new LinkedHashMap<>();
    private List<Transaction> transactions = new ArrayList<>();

    private double balance = 100000.0;
    private final double initialBalance = 100000.0;

    public TradingPlatform() {
        addStock(new Stock("TCS", "Tata Consultancy", 3500));
        addStock(new Stock("INFY", "Infosys", 1800));
        addStock(new Stock("RELIANCE", "Reliance", 2900));
        addStock(new Stock("HDFCBANK", "HDFC Bank", 1700));
        addStock(new Stock("ITC", "ITC Limited", 450));
        addStock(new Stock("WIPRO", "Wipro", 550));
    }

    private void addStock(Stock stock) {
        market.put(stock.getSymbol(), stock);
    }

    // Display market
    public void displayMarket() {
        System.out.println("\n========== STOCK MARKET ==========");
        System.out.printf("%-10s %-20s %s%n",
                "Symbol", "Company", "Price");

        for (Stock stock : market.values()) {
            stock.displayStock();
        }
        System.out.println("==================================");
    }

    // Buy stocks
    public void buyStock(String symbol, int quantity) {

        Stock stock = market.get(symbol.toUpperCase());

        if (stock == null) {
            System.out.println("Stock not found!");
            return;
        }

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        double total = stock.getPrice() * quantity;

        if (total > balance) {
            System.out.println("Insufficient balance!");
            return;
        }

        balance -= total;

        Holding holding = portfolio.get(symbol.toUpperCase());

        if (holding == null) {
            holding = new Holding(stock);
            portfolio.put(symbol.toUpperCase(), holding);
        }

        holding.buy(quantity, stock.getPrice());

        transactions.add(new Transaction(
                "BUY", symbol.toUpperCase(),
                quantity, stock.getPrice()));

        System.out.println("\nStock purchased successfully!");
        System.out.printf("Total amount: Rs. %.2f%n", total);
    }

    // Sell stocks
    public void sellStock(String symbol, int quantity) {

        symbol = symbol.toUpperCase();

        Holding holding = portfolio.get(symbol);

        if (holding == null) {
            System.out.println("You do not own this stock!");
            return;
        }

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        if (quantity > holding.getQuantity()) {
            System.out.println("Insufficient shares!");
            return;
        }

        double price = holding.getStock().getPrice();
        double total = price * quantity;

        holding.sell(quantity);
        balance += total;

        transactions.add(new Transaction(
                "SELL", symbol, quantity, price));

        if (holding.getQuantity() == 0) {
            portfolio.remove(symbol);
        }

        System.out.println("\nStock sold successfully!");
        System.out.printf("Amount received: Rs. %.2f%n", total);
    }

    // Display portfolio
    public void displayPortfolio() {

        System.out.println("\n========== MY PORTFOLIO ==========");

        if (portfolio.isEmpty()) {
            System.out.println("Your portfolio is empty.");
        } else {

            System.out.printf("%-10s %-10s %-15s %-15s %-15s%n",
                    "Symbol", "Quantity", "Avg Price",
                    "Market Value", "Profit/Loss");

            for (Holding holding : portfolio.values()) {

                System.out.printf("%-10s %-10d Rs. %-12.2f Rs. %-12.2f Rs. %.2f%n",
                        holding.getStock().getSymbol(),
                        holding.getQuantity(),
                        holding.getAveragePrice(),
                        holding.getCurrentValue(),
                        holding.getProfitLoss());
            }
        }

        System.out.println("==================================");
        System.out.printf("Available Balance: Rs. %.2f%n", balance);
        System.out.printf("Total Investment: Rs. %.2f%n",
                getTotalInvestment());
        System.out.printf("Current Portfolio Value: Rs. %.2f%n",
                getPortfolioValue());
        System.out.printf("Total Account Value: Rs. %.2f%n",
                getAccountValue());
        System.out.printf("Overall Profit/Loss: Rs. %.2f%n",
                getOverallProfitLoss());
    }

    private double getTotalInvestment() {
        double total = 0;

        for (Holding holding : portfolio.values()) {
            total += holding.getTotalCost();
        }

        return total;
    }

    private double getPortfolioValue() {
        double total = 0;

        for (Holding holding : portfolio.values()) {
            total += holding.getCurrentValue();
        }

        return total;
    }

    private double getAccountValue() {
        return balance + getPortfolioValue();
    }

    private double getOverallProfitLoss() {
        return getAccountValue() - initialBalance;
    }

    // Display transactions
    public void displayTransactions() {

        System.out.println("\n========== TRANSACTION HISTORY ==========");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }

        System.out.printf("%-8s %-10s %-10s %-15s %s%n",
                "Type", "Symbol", "Quantity", "Price", "Date & Time");

        for (Transaction transaction : transactions) {
            transaction.display();
        }
    }

    // Update simulated market prices
    public void updateMarketPrices(Scanner scanner) {

        displayMarket();

        System.out.print("\nEnter stock symbol: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.get(symbol);

        if (stock == null) {
            System.out.println("Stock not found!");
            return;
        }

        System.out.print("Enter new simulated price: ");
        double newPrice = readDouble(scanner);

        if (newPrice <= 0) {
            System.out.println("Price must be greater than zero.");
            return;
        }

        stock.setPrice(newPrice);

        System.out.println("Market price updated successfully!");
    }

    // Display account balance
    public void displayBalance() {
        System.out.println("\n========== ACCOUNT BALANCE ==========");
        System.out.printf("Available Balance: Rs. %.2f%n", balance);
        System.out.println("=====================================");
    }

    // Read valid integer
    private int readInt(Scanner scanner) {
        while (true) {
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid whole number: ");
            }
        }
    }

    // Read valid decimal
    private double readDouble(Scanner scanner) {
        while (true) {
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());

                if (!Double.isFinite(value)) {
                    throw new NumberFormatException();
                }

                return value;
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    // Main menu
    public void start() {

        Scanner scanner = new Scanner(System.in);

        System.out.println("==================================");
        System.out.println("     STOCK TRADING PLATFORM");
        System.out.println("==================================");
        System.out.println("Welcome to your virtual trading account!");

        while (true) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. View Stock Market");
            System.out.println("2. Buy Stocks");
            System.out.println("3. Sell Stocks");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Check Account Balance");
            System.out.println("7. Update Simulated Stock Price");
            System.out.println("8. Exit");
            System.out.println("===============================");

            System.out.print("Enter your choice: ");

            int choice = readInt(scanner);

            switch (choice) {

                case 1:
                    displayMarket();
                    break;

                case 2:
                    displayMarket();

                    System.out.print("Enter stock symbol: ");
                    String buySymbol = scanner.nextLine().trim();

                    System.out.print("Enter quantity: ");
                    int buyQuantity = readInt(scanner);

                    buyStock(buySymbol, buyQuantity);
                    break;

                case 3:
                    displayPortfolio();

                    System.out.print("Enter stock symbol: ");
                    String sellSymbol = scanner.nextLine().trim();

                    System.out.print("Enter quantity: ");
                    int sellQuantity = readInt(scanner);

                    sellStock(sellSymbol, sellQuantity);
                    break;

                case 4:
                    displayPortfolio();
                    break;

                case 5:
                    displayTransactions();
                    break;

                case 6:
                    displayBalance();
                    break;

                case 7:
                    updateMarketPrices(scanner);
                    break;

                case 8:
                    System.out.println("\nThank you for using Stock Trading Platform!");
                    System.out.println("Goodbye!");
                    scanner.close();
                    return;

                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
}

// Main class
public class Main {

    public static void main(String[] args) {

        TradingPlatform platform = new TradingPlatform();

        platform.start();
    }
}