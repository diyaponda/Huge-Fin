import java.util.ArrayList;

/**
 * Market.java
 * The virtual stock exchange — holds all stocks and drives price updates.
 * Demonstrates: ArrayList, OOP aggregation.
 *
 * Virtual Stock Market Simulator
 */
public class Market {

    // ── Attributes ───────────────────────────────────────────────────────────
    private ArrayList<Stock> stockList;
    private boolean          marketOpen;
    private int              updateCount;    // how many price updates have occurred
    private String           marketStatus;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Market() {
        this.stockList   = new ArrayList<>();
        this.marketOpen  = false;
        this.updateCount = 0;
        this.marketStatus = "CLOSED";
        initializeStocks();
    }

    // ── Stock Initialization ─────────────────────────────────────────────────
    /**
     * Populates the market with 10 pre-defined virtual stocks across sectors.
     * Each stock has a name, ticker, sector, starting price, and volatility.
     *
     * Volatility guide:
     *   0.008 = very stable (blue-chip)
     *   0.015 = moderate
     *   0.030 = high volatility (growth/speculative)
     */
    private void initializeStocks() {
        stockList.clear();
        // Format: name, ticker, sector, price, volatility, totalShares, emoji
        stockList.add(new Stock("TechNova Ltd.",      "TCNV", "Technology",  340.00, 0.022, 500000,  "💻"));
        stockList.add(new Stock("GreenEnergy Co.",    "GREN", "Energy",       98.50, 0.018, 800000,  "🌿"));
        stockList.add(new Stock("SpaceMining Corp.",  "SPCM", "Aerospace",   215.00, 0.030, 300000,  "🚀"));
        stockList.add(new Stock("HealthPlus Inc.",    "HLTP", "Healthcare",  175.00, 0.012, 600000,  "🏥"));
        stockList.add(new Stock("FinSecure Bank",     "FNSB", "Finance",     430.00, 0.010, 900000,  "🏦"));
        stockList.add(new Stock("AutoDrive Motors",   "ADMT", "Automotive",  265.00, 0.020, 400000,  "🚗"));
        stockList.add(new Stock("CryptoChain Ltd.",   "CCHN", "Technology",   55.00, 0.035, 1200000, "⛓️"));
        stockList.add(new Stock("AgroFresh Foods",    "AGRF", "Agriculture",  120.00, 0.014, 700000,  "🌾"));
        stockList.add(new Stock("NanoMed Sciences",   "NMED", "Healthcare",   88.00, 0.025, 450000,  "🔬"));
        stockList.add(new Stock("BuildRight Infra.",  "BLDR", "Infrastructure",310.00,0.008, 350000,  "🏗️"));
    }

    // ── Market Operations ────────────────────────────────────────────────────
    public void openMarket() {
        marketOpen  = true;
        marketStatus = "OPEN";
    }

    public void closeMarket() {
        marketOpen  = false;
        marketStatus = "CLOSED";
    }

    /**
     * Calls updatePrice() on every stock in the market.
     * Called periodically by the Swing Timer in TradingEngine.
     */
    public void updateAllPrices() {
        if (!marketOpen) return;
        for (Stock stock : stockList) {
            stock.updatePrice();
        }
        updateCount++;
    }

    /**
     * Applies a sector-based or market-wide event impact.
     * @param affectedSector the sector to impact, or "ALL" for market-wide
     * @param impactMultiplier e.g., 0.12 for +12%, -0.08 for -8%
     */
    public void applyEventImpact(String affectedSector, double impactMultiplier) {
        for (Stock stock : stockList) {
            if (affectedSector.equals("ALL") || stock.getSector().equals(affectedSector)) {
                stock.applyEventImpact(impactMultiplier);
            }
        }
    }

    // ── Lookup Methods ────────────────────────────────────────────────────────
    /** Finds a stock by its ticker symbol. Returns null if not found. */
    public Stock findStock(String ticker) {
        for (Stock stock : stockList) {
            if (stock.getTickerSymbol().equalsIgnoreCase(ticker)) {
                return stock;
            }
        }
        return null;
    }

    /** Returns a stock at a specific index */
    public Stock getStock(int index) {
        if (index >= 0 && index < stockList.size()) return stockList.get(index);
        return null;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public ArrayList<Stock> getStockList()   { return stockList; }
    public boolean isMarketOpen()            { return marketOpen; }
    public String  getMarketStatus()         { return marketStatus; }
    public int     getUpdateCount()          { return updateCount; }
    public int     getStockCount()           { return stockList.size(); }

    /** Returns the best performing stock by % gain today */
    public Stock getTopGainer() {
        Stock top = null;
        for (Stock s : stockList) {
            if (top == null || s.getDayChangePercent() > top.getDayChangePercent()) top = s;
        }
        return top;
    }

    /** Returns the worst performing stock by % loss today */
    public Stock getTopLoser() {
        Stock worst = null;
        for (Stock s : stockList) {
            if (worst == null || s.getDayChangePercent() < worst.getDayChangePercent()) worst = s;
        }
        return worst;
    }
}
