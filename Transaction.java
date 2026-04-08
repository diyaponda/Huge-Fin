import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Transaction.java
 * Immutable record of a single buy or sell trade.
 * Demonstrates: Encapsulation, Data Modeling
 *
 * Virtual Stock Market Simulator
 */
public class Transaction {

    public enum Type { BUY, SELL }

    // ── Attributes ───────────────────────────────────────────────────────────
    private final Type   type;
    private final String stockName;
    private final String tickerSymbol;
    private final int    quantity;
    private final double priceAtTransaction;
    private final double totalAmount;
    private final String timestamp;

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    // ── Constructor ──────────────────────────────────────────────────────────
    public Transaction(Type type, String stockName, String tickerSymbol,
                       int quantity, double priceAtTransaction) {
        this.type                 = type;
        this.stockName            = stockName;
        this.tickerSymbol         = tickerSymbol;
        this.quantity             = quantity;
        this.priceAtTransaction   = priceAtTransaction;
        this.totalAmount          = quantity * priceAtTransaction;
        this.timestamp            = LocalDateTime.now().format(FMT);
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public Type   getType()                 { return type; }
    public String getStockName()            { return stockName; }
    public String getTickerSymbol()         { return tickerSymbol; }
    public int    getQuantity()             { return quantity; }
    public double getPriceAtTransaction()   { return priceAtTransaction; }
    public double getTotalAmount()          { return totalAmount; }
    public String getTimestamp()            { return timestamp; }

    public String getTypeString()           { return type == Type.BUY ? "BUY" : "SELL"; }

    @Override
    public String toString() {
        return String.format("[%s] %s %s | Qty: %d @ ₹%.2f | Total: ₹%.2f | %s",
                getTypeString(), tickerSymbol, stockName,
                quantity, priceAtTransaction, totalAmount, timestamp);
    }
}
