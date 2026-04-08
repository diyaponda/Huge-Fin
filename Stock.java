import java.util.Random;

/**
 * Stock.java
 * Represents a single tradable stock in the virtual market.
 * Demonstrates: Encapsulation, OOP principles.
 *
 * Virtual Stock Market Simulator
 * Core Java + Java Swing Project
 */
public class Stock {

    // ── Private Attributes (Encapsulation) ───────────────────────────────────
    private String  stockName;       // e.g., "TechNova Ltd."
    private String  tickerSymbol;    // e.g., "TCNV"
    private String  sector;          // e.g., "Technology"
    private double  currentPrice;    // current market price in ₹
    private double  previousPrice;   // price before last update
    private double  openPrice;       // price at market open
    private double  volatility;      // 0.01 = low, 0.05 = high volatility
    private int     totalShares;     // total shares available in market
    private String  emoji;           // icon for display

    private static final Random random = new Random();

    // ── Constructor ──────────────────────────────────────────────────────────
    public Stock(String stockName, String tickerSymbol, String sector,
                 double startingPrice, double volatility, int totalShares, String emoji) {
        this.stockName     = stockName;
        this.tickerSymbol  = tickerSymbol;
        this.sector        = sector;
        this.currentPrice  = startingPrice;
        this.previousPrice = startingPrice;
        this.openPrice     = startingPrice;
        this.volatility    = volatility;
        this.totalShares   = totalShares;
        this.emoji         = emoji;
    }

    // ── Core Algorithm: Volatility-Based Gaussian Price Update ───────────────
    /**
     * Updates the stock price using a Gaussian random walk algorithm.
     * Simulates realistic market price behavior with:
     *   - Gaussian random noise scaled by volatility
     *   - A slight upward drift (bull market bias)
     *   - Price floor to prevent going below ₹1
     *   - Mean reversion force to prevent unrealistic drift
     */
    public void updatePrice() {
        previousPrice = currentPrice;

        // Step 1: Gaussian random component (most moves are small)
        double gaussianNoise  = random.nextGaussian();

        // Step 2: Scale noise by volatility
        double priceChange = gaussianNoise * volatility * currentPrice;

        // Step 3: Slight upward drift (simulates long-term bull market)
        double drift = currentPrice * 0.0002;

        // Step 4: Mean reversion — pull toward open price to prevent extreme drift
        double meanReversionForce = (openPrice - currentPrice) * 0.005;

        // Step 5: Apply all components
        double newPrice = currentPrice + priceChange + drift + meanReversionForce;

        // Step 6: Price floor — stocks can't go below ₹1
        currentPrice = Math.max(1.0, newPrice);

        // Step 7: Round to 2 decimal places
        currentPrice = Math.round(currentPrice * 100.0) / 100.0;
    }

    /**
     * Applies a market event shock — a directional price multiplier.
     * @param impactMultiplier e.g., +0.15 for +15%, -0.10 for -10%
     */
    public void applyEventImpact(double impactMultiplier) {
        previousPrice = currentPrice;
        currentPrice = currentPrice * (1.0 + impactMultiplier);
        currentPrice = Math.max(1.0, currentPrice);
        currentPrice = Math.round(currentPrice * 100.0) / 100.0;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getStockName()     { return stockName; }
    public String getTickerSymbol()  { return tickerSymbol; }
    public String getSector()        { return sector; }
    public double getCurrentPrice()  { return currentPrice; }
    public double getPreviousPrice() { return previousPrice; }
    public double getOpenPrice()     { return openPrice; }
    public double getVolatility()    { return volatility; }
    public int    getTotalShares()   { return totalShares; }
    public String getEmoji()         { return emoji; }

    /** Returns the percentage change from previous price */
    public double getPercentageChange() {
        if (previousPrice == 0) return 0.0;
        return ((currentPrice - previousPrice) / previousPrice) * 100.0;
    }

    /** Returns the percentage change from the open price */
    public double getDayChangePercent() {
        if (openPrice == 0) return 0.0;
        return ((currentPrice - openPrice) / openPrice) * 100.0;
    }

    /** Returns true if price went up from previous tick */
    public boolean isGaining() {
        return currentPrice >= previousPrice;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | ₹%.2f (%.2f%%)", tickerSymbol, stockName, currentPrice, getPercentageChange());
    }
}
