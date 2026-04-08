import java.util.ArrayList;

/**
 * Trader.java
 * Represents the user/player with a portfolio and transaction history.
 * Acts as the domain model for all trading operations.
 * Demonstrates: Composition, ArrayList, encapsulation.
 *
 * Virtual Stock Market Simulator
 */
public class Trader {

    // ── Attributes ───────────────────────────────────────────────────────────
    private String                  traderName;
    private Portfolio               portfolio;
    private ArrayList<Transaction>  transactionHistory;
    private int                     totalTradeCount;
    private int                     winCount;     // trades closed in profit
    private int                     lossCount;    // trades closed in loss

    // ── Constructor ──────────────────────────────────────────────────────────
    public Trader(String traderName, double startingCapital) {
        this.traderName          = traderName;
        this.portfolio           = new Portfolio(startingCapital);
        this.transactionHistory  = new ArrayList<>();
        this.totalTradeCount     = 0;
        this.winCount            = 0;
        this.lossCount           = 0;
    }

    // ── Trading Operations ────────────────────────────────────────────────────
    /**
     * Executes a BUY order for the given stock.
     * Validates balance, updates portfolio, records transaction.
     *
     * @param stock    the stock to buy
     * @param quantity number of shares
     * @return result message (success or error)
     */
    public String buyStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            return "ERROR: Quantity must be greater than zero.";
        }

        double totalCost = quantity * stock.getCurrentPrice();
        if (totalCost > portfolio.getCashBalance()) {
            return String.format("ERROR: Insufficient balance. Need ₹%.2f, have ₹%.2f.",
                    totalCost, portfolio.getCashBalance());
        }

        boolean success = portfolio.addHolding(
                stock.getTickerSymbol(),
                stock.getStockName(),
                quantity,
                stock.getCurrentPrice()
        );

        if (success) {
            Transaction tx = new Transaction(
                    Transaction.Type.BUY,
                    stock.getStockName(),
                    stock.getTickerSymbol(),
                    quantity,
                    stock.getCurrentPrice()
            );
            transactionHistory.add(tx);
            totalTradeCount++;
            return String.format("✅ Bought %d shares of %s [%s] @ ₹%.2f | Total: ₹%.2f",
                    quantity, stock.getStockName(), stock.getTickerSymbol(),
                    stock.getCurrentPrice(), totalCost);
        }
        return "ERROR: Transaction failed.";
    }

    /**
     * Executes a SELL order for the given stock.
     * Validates holdings, updates portfolio, records transaction.
     *
     * @param stock    the stock to sell
     * @param quantity number of shares to sell
     * @return result message (success or error)
     */
    public String sellStock(Stock stock, int quantity) {
        if (quantity <= 0) {
            return "ERROR: Quantity must be greater than zero.";
        }

        int owned = portfolio.getQuantityOwned(stock.getTickerSymbol());
        if (owned == 0) {
            return "ERROR: You do not own any shares of " + stock.getStockName() + ".";
        }
        if (quantity > owned) {
            return String.format("ERROR: Cannot sell %d shares. You only own %d.", quantity, owned);
        }

        // Calculate P&L before selling (for win/loss tracking)
        double avgCost   = portfolio.getAvgCost(stock.getTickerSymbol());
        double pnlPerShare = stock.getCurrentPrice() - avgCost;
        if (pnlPerShare >= 0) winCount++;
        else lossCount++;

        boolean success = portfolio.removeHolding(
                stock.getTickerSymbol(),
                quantity,
                stock.getCurrentPrice()
        );

        if (success) {
            Transaction tx = new Transaction(
                    Transaction.Type.SELL,
                    stock.getStockName(),
                    stock.getTickerSymbol(),
                    quantity,
                    stock.getCurrentPrice()
            );
            transactionHistory.add(tx);
            totalTradeCount++;

            double proceeds = quantity * stock.getCurrentPrice();
            double realizedPnL = pnlPerShare * quantity;
            return String.format("✅ Sold %d shares of %s [%s] @ ₹%.2f | Proceeds: ₹%.2f | P&L: %s₹%.2f",
                    quantity, stock.getStockName(), stock.getTickerSymbol(),
                    stock.getCurrentPrice(), proceeds,
                    realizedPnL >= 0 ? "+" : "", realizedPnL);
        }
        return "ERROR: Sell transaction failed.";
    }

    // ── Stats ─────────────────────────────────────────────────────────────────
    public double getWinRate() {
        int closedTrades = winCount + lossCount;
        return closedTrades == 0 ? 0.0 : ((double) winCount / closedTrades) * 100.0;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String                  getTraderName()       { return traderName; }
    public Portfolio               getPortfolio()        { return portfolio; }
    public ArrayList<Transaction>  getTransactionHistory() { return transactionHistory; }
    public int                     getTotalTradeCount()  { return totalTradeCount; }
    public int                     getWinCount()         { return winCount; }
    public int                     getLossCount()        { return lossCount; }
}
