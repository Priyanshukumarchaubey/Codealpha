import java.time.LocalDateTime;
import java.util.*;
class Stock {
    private String symbol;
    private String name;
    private double price;
    private double volatility; 

    public Stock(String symbol, String name, double price, double volatility) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.price = price;
        this.volatility = volatility;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    public void simulatePrice(Random random) {
        double changeFactor = 1 + random.nextGaussian() * volatility;
        price *= Math.max(0.01, changeFactor);
    }
}

class Market {
    private Map<String, Stock> stocks = new HashMap<>();

    public void addStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol.toUpperCase());
    }

    public Collection<Stock> getAllStocks() {
        return stocks.values();
    }

 
    public void simulateDays(int days) {
        Random random = new Random();
        for (int i = 0; i < days; i++) {
            for (Stock stock : stocks.values()) {
                stock.simulatePrice(random);
            }
        }
    }
}

class Portfolio {
    private double cash;
    private Map<String, Integer> holdings = new HashMap<>();

    public Portfolio(double initialCash) {
        this.cash = initialCash;
    }

    public double getCash() { return cash; }
    public Map<String, Integer> getHoldings() { return holdings; }

    public boolean buy(String symbol, int quantity, double price) {
        double totalCost = quantity * price;
        if (quantity <= 0 || totalCost > cash) return false;

        cash -= totalCost;
        holdings.put(symbol, holdings.getOrDefault(symbol, 0) + quantity);
        return true;
    }

    public boolean sell(String symbol, int quantity, double price) {
        int currentShares = holdings.getOrDefault(symbol, 0);
        if (quantity <= 0 || quantity > currentShares) return false;

        cash += quantity * price;
        if (currentShares - quantity == 0) holdings.remove(symbol);
        else holdings.put(symbol, currentShares - quantity);
        return true;
    }

    public double totalValue(Market market) {
        double total = cash;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock stock = market.getStock(entry.getKey());
            if (stock != null) {
                total += entry.getValue() * stock.getPrice();
            }
        }
        return total;
    }
}

class User {
    private String name;
    private Portfolio portfolio;
    private List<String> transactions = new ArrayList<>();

    public User(String name, double initialCash) {
        this.name = name;
        this.portfolio = new Portfolio(initialCash);
    }

    public String getName() { return name; }
    public Portfolio getPortfolio() { return portfolio; }
    public List<String> getTransactions() { return transactions; }

    public void recordTransaction(String action, String symbol, int quantity, double price) {
        String record = LocalDateTime.now() + ": " + action.toUpperCase() + " " + quantity +
                        " " + symbol + " @ " + String.format("%.2f", price);
        transactions.add(record);
    }
}

public class StockTradingSimulator {

    private static void showMarket(Market market) {
        System.out.println("\n=== Market Stocks ===");
        for (Stock stock : market.getAllStocks()) {
            System.out.printf("%s | %s | Price: %.2f\n", stock.getSymbol(), stock.getName(), stock.getPrice());
        }
    }

    private static void showPortfolio(User user, Market market) {
        Portfolio p = user.getPortfolio();
        System.out.println("\n=== Portfolio for " + user.getName() + " ===");
        System.out.printf("Cash available: %.2f\n", p.getCash());
        for (Map.Entry<String, Integer> entry : p.getHoldings().entrySet()) {
            Stock stock = market.getStock(entry.getKey());
            if (stock != null) {
                double value = entry.getValue() * stock.getPrice();
                System.out.printf("%s: %d shares @ %.2f each, Total Value: %.2f\n",
                                  entry.getKey(), entry.getValue(), stock.getPrice(), value);
            }
        }
        System.out.printf("Total Portfolio Value: %.2f\n", p.totalValue(market));
    }

    private static void showTransactions(User user) {
        System.out.println("\n=== Transaction History ===");
        for (String tx : user.getTransactions()) {
            System.out.println(tx);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Market market = new Market();
        market.addStock(new Stock("INF", "InfoTech Ltd", 150.0, 0.03));
        market.addStock(new Stock("REX", "Rex Industries", 45.5, 0.04));
        market.addStock(new Stock("ABL", "Ablaze Energy", 78.2, 0.05));
        market.addStock(new Stock("HGT", "Hightower PLC", 220.0, 0.02));
        market.addStock(new Stock("MNC", "Monarch Corp", 12.5, 0.08));

       
        System.out.print("Enter your trader name: ");
        String name = sc.nextLine();
        User user = new User(name, 10000.0);

        while (true) {
            System.out.println("\nAvailable commands: market, buy <symbol> <qty>, sell <symbol> <qty>, portfolio, txs, simulate <days>, exit");
            System.out.print("> ");
            String[] parts = sc.nextLine().trim().split("\\s+");
            if (parts.length == 0) continue;

            String command = parts[0].toLowerCase();

            switch (command) {
                case "market":
                    showMarket(market);
                    break;

                case "buy":
                    if (parts.length < 3) {
                        System.out.println("Usage: buy <symbol> <quantity>");
                        break;
                    }
                    String buySymbol = parts[1];
                    int buyQty = Integer.parseInt(parts[2]);
                    Stock buyStock = market.getStock(buySymbol);
                    if (buyStock != null && user.getPortfolio().buy(buyStock.getSymbol(), buyQty, buyStock.getPrice())) {
                        user.recordTransaction("buy", buyStock.getSymbol(), buyQty, buyStock.getPrice());
                        System.out.println("Purchase successful.");
                    } else {
                        System.out.println("Buy failed. Check cash or quantity.");
                    }
                    break;

                case "sell":
                    if (parts.length < 3) {
                        System.out.println("Usage: sell <symbol> <quantity>");
                        break;
                    }
                    String sellSymbol = parts[1];
                    int sellQty = Integer.parseInt(parts[2]);
                    Stock sellStock = market.getStock(sellSymbol);
                    if (sellStock != null && user.getPortfolio().sell(sellStock.getSymbol(), sellQty, sellStock.getPrice())) {
                        user.recordTransaction("sell", sellStock.getSymbol(), sellQty, sellStock.getPrice());
                        System.out.println("Sale successful.");
                    } else {
                        System.out.println("Sell failed. Check holdings or quantity.");
                    }
                    break;

                case "portfolio":
                    showPortfolio(user, market);
                    break;

                case "txs":
                    showTransactions(user);
                    break;

                case "simulate":
                    int days = (parts.length >= 2) ? Integer.parseInt(parts[1]) : 1;
                    market.simulateDays(days);
                    System.out.println("Simulated " + days + " day(s) of market activity.");
                    break;

                case "exit":
                    System.out.println("Exiting simulator. Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Unknown command.");
            }
        }
    }
}
