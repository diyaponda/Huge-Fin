import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * Portfolio.java
 * Manages a trader's stock holdings, cash balance, and P&L calculations.
 * Demonstrates: Encapsulation, HashMap, ArrayList usage.
 *
 * Virtual Stock Market Simulator
 */
public class Portfolio {

    // ── Attributes ───────────────────────────────────────────────────────────
    private double                    cashBalance;
    private final double              initialCapital;
    private HashMap<String, Integer>  holdings;        // tickerSymbol -> quantity
    private HashMap<String, Double>   avgCostBasis;    // tickerSymbol -> avg buy price
    private double                    totalRealizedPnL;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Portfolio(double startingCapital) {
        this.cashBalance      = startingCapital;
        this.initialCapital   = startingCapital;
        this.holdings         = new HashMap<>();
        this.avgCostBasis     = new HashMap<>();
        this.totalRealizedPnL = 0.0;
    }

    // ── Buy Logic ─────────────────────────────────────────────────────────────
    /**
     * Adds shares to the portfolio and deducts cost from cash balance.
     * Calculates weighted average cost basis for the position.
     * @return true if transaction succeeded, false if insufficient funds
     */
    public boolean addHolding(String ticker, String stockName, int quantity, double price) {
        double cost = quantity * price;
        if (cost > cashBalance) return false;  // Insufficient funds

        cashBalance -= cost;

        // Update average cost basis
        if (holdings.containsKey(ticker)) {
            int    existingQty  = holdings.get(ticker);
            double existingCost = avgCostBasis.get(ticker);
            // Weighted average: (oldQty * oldPrice + newQty * newPrice) / (oldQty + newQty)
            double newAvg = ((existingQty * existingCost) + (quantity * price)) / (existingQty + quantity);
            avgCostBasis.put(ticker, newAvg);
            holdings.put(ticker, existingQty + quantity);
        } else {
            holdings.put(ticker, quantity);
            avgCostBasis.put(ticker, price);
        }
        return true;
    }

    // ── Sell Logic ────────────────────────────────────────────────────────────
    /**
     * Removes shares from portfolio and credits cash balance.
     * Calculates and records realized P&L.
     * @return true if transaction succeeded, false if insufficient holdings
     */
    public boolean removeHolding(String ticker, int quantity, double currentPrice) {
        if (!holdings.containsKey(ticker)) return false;
        int ownedQty = holdings.get(ticker);
        if (quantity > ownedQty) return false;  // Cannot sell more than owned

        double saleProceeds = quantity * currentPrice;
        cashBalance += saleProceeds;

        // Calculate realized P&L for this sale
        double costBasis = avgCostBasis.get(ticker);
        double realizedPnL = (currentPrice - costBasis) * quantity;
        totalRealizedPnL += realizedPnL;

        // Update or remove holding
        if (quantity == ownedQty) {
            holdings.remove(ticker);
            avgCostBasis.remove(ticker);
        } else {
            holdings.put(ticker, ownedQty - quantity);
            // Average cost basis stays the same when partially selling
        }
        return true;
    }

    // ── P&L Calculations ─────────────────────────────────────────────────────
    /**
     * Calculates total current market value of all holdings.
     * Requires current prices from the Market.
     */
    public double getCurrentHoldingsValue(Market market) {
        double totalValue = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock stock = market.findStock(entry.getKey());
            if (stock != null) {
                totalValue += entry.getValue() * stock.getCurrentPrice();
            }
        }
        return totalValue;
    }

    /** Total net worth = cash + market value of holdings */
    public double getNetWorth(Market market) {
        return cashBalance + getCurrentHoldingsValue(market);
    }

    /** Unrealized P&L = current holdings value - total cost basis of holdings */
    public double getUnrealizedPnL(Market market) {
        double totalCostBasis  = 0.0;
        double totalMarketValue = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock stock = market.findStock(entry.getKey());
            if (stock != null) {
                int qty = entry.getValue();
                totalCostBasis   += qty * avgCostBasis.get(entry.getKey());
                totalMarketValue += qty * stock.getCurrentPrice();
            }
        }
        return totalMarketValue - totalCostBasis;
    }

    /** Overall return vs initial capital in ₹ */
    public double getTotalReturn(Market market) {
        return getNetWorth(market) - initialCapital;
    }

    /** Overall return percentage vs initial capital */
    public double getTotalReturnPercent(Market market) {
        return (getTotalReturn(market) / initialCapital) * 100.0;
    }

    /** Unrealized P&L for a specific ticker */
    public double getPositionPnL(String ticker, Market market) {
        if (!holdings.containsKey(ticker)) return 0.0;
        Stock stock = market.findStock(ticker);
        if (stock == null) return 0.0;
        int qty = holdings.get(ticker);
        double costBasis = avgCostBasis.get(ticker);
        return qty * (stock.getCurrentPrice() - costBasis);
    }

    /** Current market value of a specific position */
    public double getPositionValue(String ticker, Market market) {
        if (!holdings.containsKey(ticker)) return 0.0;
        Stock stock = market.findStock(ticker);
        if (stock == null) return 0.0;
        return holdings.get(ticker) * stock.getCurrentPrice();
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public double                   getCashBalance()       { return cashBalance; }
    public double                   getInitialCapital()    { return initialCapital; }
    public double                   getRealizedPnL()       { return totalRealizedPnL; }
    public HashMap<String, Integer> getHoldings()          { return holdings; }
    public HashMap<String, Double>  getAvgCostBasis()      { return avgCostBasis; }

    public int    getQuantityOwned(String ticker)   { return holdings.getOrDefault(ticker, 0); }
    public double getAvgCost(String ticker)         { return avgCostBasis.getOrDefault(ticker, 0.0); }
    public boolean hasHolding(String ticker)        { return holdings.containsKey(ticker) && holdings.get(ticker) > 0; }
    public boolean isEmpty()                        { return holdings.isEmpty(); }
}
