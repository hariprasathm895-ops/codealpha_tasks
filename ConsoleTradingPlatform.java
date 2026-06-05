/**
 * CodeAlpha Internship - Task 2: Stock Trading Platform (Console-based)
 * Filename: ConsoleTradingPlatform.java
 *
 * Requirements Met:
 * - Full OOP structure (Stock, Transaction, User/Portfolio, Market managers).
 * - Live buy/sell execution logic with proper funds checking.
 * - Dynamic price simulation ticker.
 * - Complete portfolio net-worth calculation and live audit log reports.
 */

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Random;

public class ConsoleTradingPlatform {

    // 1. Stock Model (OOP)
    static class Stock {
        private String symbol;
        private String name;
        private double price;

        public Stock(String symbol, String name, double initialPrice) {
            this.symbol = symbol.toUpperCase();
            this.name = name;
            this.price = initialPrice;
        }

        public String getSymbol() { return symbol; }
        public String getName() { return name; }
        public double getPrice() { return price; }

        public void simulatePriceMovement() {
            Random rand = new Random();
            // Simulates up to 3% move up or down around current rate
            double changePercent = (rand.nextDouble() - 0.49) * 0.05; // slight positive market bias
            this.price = Math.max(0.1, this.price * (1 + changePercent));
        }
    }

    // 2. Transaction Audit Record (OOP)
    static class Transaction {
        private String txId;
        private String type; // BUY or SELL
        private String symbol;
        private int quantity;
        private double executionPrice;

        public Transaction(String type, String symbol, int quantity, double price) {
            this.txId = "TX-" + (100000 + new Random().nextInt(900000));
            this.type = type;
            this.symbol = symbol;
            this.quantity = quantity;
            this.executionPrice = price;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s %d %s @ $%.2f", txId, type, quantity, symbol, executionPrice);
        }
    }

    // 3. Asset Holding record (OOP)
    static class Holding {
        private String symbol;
        private int qty;
        private double avgCost;

        public Holding(String symbol, int qty, double cost) {
            this.symbol = symbol;
            this.qty = qty;
            this.avgCost = cost;
        }

        public void addShares(int shares, double price) {
            double totalCost = (this.qty * this.avgCost) + (shares * price);
            this.qty += shares;
            this.avgCost = totalCost / this.qty;
        }

        public void sellShares(int shares) {
            this.qty -= shares;
        }
    }

    // 4. Portfolio Manager (OOP)
    static class Portfolio {
        private double cashBalance;
        private Map<String, Holding> holdings;
        private ArrayList<Transaction> ledger;

        public Portfolio(double initialFunds) {
            this.cashBalance = initialFunds;
            this.holdings = new HashMap<>();
            this.ledger = new ArrayList<>();
        }

        public double getCash() { return cashBalance; }
        public Map<String, Holding> getHoldings() { return holdings; }
        public ArrayList<Transaction> getLedger() { return ledger; }

        public double getHoldingsValuation(Map<String, Stock> market) {
            double value = 0;
            for (Holding h : holdings.values()) {
                Stock s = market.get(h.symbol);
                double currentPrice = (s != null) ? s.getPrice() : h.avgCost;
                value += h.qty * currentPrice;
            }
            return value;
        }

        public boolean executeBuy(Stock stock, int qty) {
            if (qty <= 0) return false;
            double cost = stock.getPrice() * qty;
            if (cashBalance < cost) return false;

            cashBalance -= cost;
            if (holdings.containsKey(stock.getSymbol())) {
                holdings.get(stock.getSymbol()).addShares(qty, stock.getPrice());
            } else {
                holdings.put(stock.getSymbol(), new Holding(stock.getSymbol(), qty, stock.getPrice()));
            }

            ledger.add(new Transaction("BUY", stock.getSymbol(), qty, stock.getPrice()));
            return true;
        }

        public boolean executeSell(Stock stock, int qty) {
            String sym = stock.getSymbol();
            if (!holdings.containsKey(sym) || qty <= 0) return false;
            Holding h = holdings.get(sym);
            if (h.qty < qty) return false;

            double revenue = stock.getPrice() * qty;
            cashBalance += revenue;
            h.sellShares(qty);

            if (h.qty <= 0) {
                holdings.remove(sym);
            }

            ledger.add(new Transaction("SELL", sym, qty, stock.getPrice()));
            return true;
        }

        private double getSymbolPrice(Stock stock) {
            return stock.getPrice();
        }
    }

    // 5. Market coordinator
    static class Market {
        private Map<String, Stock> stocks;

        public Market() {
            stocks = new HashMap<>();
            stocks.put("AAPL", new Stock("AAPL", "Apple Inc.", 175.40));
            stocks.put("MSFT", new Stock("MSFT", "Microsoft Corp.", 415.20));
            stocks.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.", 152.80));
            stocks.put("NVDA", new Stock("NVDA", "NVIDIA Corp.", 910.45));
            stocks.put("TSLA", new Stock("TSLA", "Tesla Inc.", 170.30));
        }

        public Map<String, Stock> getStocks() { return stocks; }

        public void tick() {
            for (Stock s : stocks.values()) {
                s.simulatePriceMovement();
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Market market = new Market();
        Portfolio portfolio = new Portfolio(10000.00); // Starter balance

        System.out.println("===========================================");
        System.out.println("  CODEALPHA - STOCK TRADING PLATFORM CLI   ");
        System.out.println("===========================================");

        boolean active = true;
        while (active) {
            System.out.println("\n1. View Realtime Stock Tickers");
            System.out.println("2. Buy Shares");
            System.out.println("3. Sell Shares");
            System.out.println("4. View Live Portfolio Summary");
            System.out.println("5. Advance Market Clock (Simulate price updates)");
            System.out.println("6. Quit Brokerage");
            System.out.print("Select an option (1-6): ");

            int selection = -1;
            if (scanner.hasNextInt()) {
                selection = scanner.nextInt();
                scanner.nextLine();
            } else {
                scanner.nextLine();
                System.out.println("Invalid selection. Enter 1-6.");
                continue;
            }

            switch (selection) {
                case 1:
                    System.out.println("\n================ LIVE TICKERS ================");
                    for (Stock s : market.getStocks().values()) {
                        System.out.printf("%-6s | %-18s | Price: $%-8.2f\n", s.getSymbol(), s.getName(), s.getPrice());
                    }
                    break;

                case 2:
                    System.out.print("\nEnter ticker symbol (e.g. AAPL): ");
                    String buySym = scanner.nextLine().toUpperCase().trim();
                    if (!market.getStocks().containsKey(buySym)) {
                        System.out.println("Symbol not found.");
                        break;
                    }
                    System.out.print("Enter quantity to buy: ");
                    int buyQty = scanner.nextInt();
                    scanner.nextLine();

                    if (portfolio.executeBuy(market.getStocks().get(buySym), buyQty)) {
                        System.out.println("Match filled! Order executed cleanly.");
                    } else {
                        System.out.println("Match rejected: Insufficient funds or invalid stock quantity.");
                    }
                    break;

                case 3:
                    System.out.print("\nEnter ticker symbol to sell: ");
                    String sellSym = scanner.nextLine().toUpperCase().trim();
                    if (!portfolio.getHoldings().containsKey(sellSym)) {
                        System.out.println("You do not hold this stock asset.");
                        break;
                    }
                    System.out.print("Enter quantity to sell: ");
                    int sellQty = scanner.nextInt();
                    scanner.nextLine();

                    if (portfolio.executeSell(market.getStocks().get(sellSym), sellQty)) {
                        System.out.println("Match filled! Liquidation completed.");
                    } else {
                        System.out.println("Match rejected: You do not own enough shares of " + sellSym);
                    }
                    break;

                case 4:
                    double holdsVal = portfolio.getHoldingsValuation(market.getStocks());
                    double netWorth = portfolio.getCash() + holdsVal;
                    System.out.println("\n================= PORTFOLIO SUMMARY =================");
                    System.out.printf("Cash Available:     $%,.2f\n", portfolio.getCash());
                    System.out.printf("Positions Value:    $%,.2f\n", holdsVal);
                    System.out.printf("Estimated Net Worth:$%,.2f\n", netWorth);
                    System.out.println("\n--- Owned Positions ---");
                    if (portfolio.getHoldings().isEmpty()) {
                        System.out.println("Holds no active stock positions.");
                    } else {
                        for (Holding h : portfolio.getHoldings().values()) {
                            double curPrice = market.getStocks().get(h.symbol).getPrice();
                            System.out.printf("%s : %d shares | Avg Cost: $%.2f | Live Price: $%.2f\n",
                                    h.symbol, h.qty, h.avgCost, curPrice);
                        }
                    }
                    System.out.println("\n--- Brokerage ledger trails ---");
                    for (Transaction tx : portfolio.getLedger()) {
                        System.out.println(tx);
                    }
                    break;

                case 5:
                    market.tick();
                    System.out.println("\nAdvancing market timer... Simulated stock volatility updated!");
                    break;

                case 6:
                    active = false;
                    System.out.println("Thank you for using CodeAlpha Brokerage. Happy trading!");
                    break;

                default:
                    System.out.println("Selection out of bounds. Select 1 to 6.");
            }
        }
        scanner.close();
    }
}