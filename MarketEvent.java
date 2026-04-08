import java.util.ArrayList;
import java.util.Random;

/**
 * MarketEvent.java
 * Represents a random market news event that impacts stock prices.
 * Demonstrates: ArrayList, Random, encapsulation.
 *
 * Virtual Stock Market Simulator
 */
public class MarketEvent {

    public enum EventSeverity { MINOR, MODERATE, MAJOR }

    // ── Attributes ───────────────────────────────────────────────────────────
    private String        eventType;
    private String        headline;
    private String        affectedSector;   // or "ALL" for market-wide
    private double        impactMultiplier; // positive = price up, negative = price down
    private EventSeverity severity;

    // ── Static Event Templates ────────────────────────────────────────────────
    private static final ArrayList<MarketEvent> EVENT_POOL = new ArrayList<>();
    private static final Random random = new Random();

    static {
        buildEventPool();
    }

    // ── Constructor ──────────────────────────────────────────────────────────
    public MarketEvent(String eventType, String headline, String affectedSector,
                       double impactMultiplier, EventSeverity severity) {
        this.eventType        = eventType;
        this.headline         = headline;
        this.affectedSector   = affectedSector;
        this.impactMultiplier = impactMultiplier;
        this.severity         = severity;
    }

    // ── Event Pool Builder ────────────────────────────────────────────────────
    /**
     * Pre-defines a rich pool of realistic market events.
     * Impact multipliers represent percentage price change (0.12 = +12%).
     */
    private static void buildEventPool() {
        // ── Positive Events ──────────────────────────────────────────────────
        EVENT_POOL.add(new MarketEvent("TECH BREAKTHROUGH",
                "🚀 TechNova unveils revolutionary quantum processor — shares surge!",
                "Technology", +0.14, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("EARNINGS SURPRISE",
                "📈 FinSecure Bank reports 40% profit growth — analysts stunned!",
                "Finance", +0.11, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("GOVERNMENT GRANT",
                "🌿 Government announces ₹50,000 Cr green energy subsidy package!",
                "Energy", +0.10, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("FDA APPROVAL",
                "💊 NanoMed Sciences receives fast-track approval for cancer drug!",
                "Healthcare", +0.18, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("MEGA CONTRACT",
                "🏗️ BuildRight Infra wins ₹20,000 Cr smart city contract!",
                "Infrastructure", +0.12, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("INVESTOR HYPE",
                "🔥 CryptoChain goes viral — retail investors pile in!",
                "Technology", +0.20, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("EXPORT DEAL",
                "🌾 AgroFresh signs landmark export deal with EU markets!",
                "Agriculture", +0.09, EventSeverity.MODERATE));

        EVENT_POOL.add(new MarketEvent("EV EXPANSION",
                "🚗 AutoDrive Motors launches 3 new EV models — record pre-orders!",
                "Automotive", +0.13, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("SPACE CONTRACT",
                "🌌 SpaceMining Corp. signs deal with ISRO for lunar mission!",
                "Aerospace", +0.16, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("POSITIVE MACRO",
                "📊 RBI cuts interest rates by 50bps — markets rally broadly!",
                "ALL", +0.05, EventSeverity.MODERATE));

        EVENT_POOL.add(new MarketEvent("STRONG GDP",
                "🇮🇳 India GDP growth hits 8.5% — fastest in 5 years!",
                "ALL", +0.04, EventSeverity.MODERATE));

        // ── Negative Events ──────────────────────────────────────────────────
        EVENT_POOL.add(new MarketEvent("MARKET CRASH",
                "⚠️ Global sell-off triggered by US recession fears — panic selling!",
                "ALL", -0.08, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("REGULATORY CRACKDOWN",
                "🔒 Government announces stringent crypto regulations — sector falls!",
                "Technology", -0.12, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("OIL PRICE SPIKE",
                "🛢️ Crude oil surges 30% — energy costs hit aviation and auto sectors!",
                "Automotive", -0.09, EventSeverity.MODERATE));

        EVENT_POOL.add(new MarketEvent("DRUG TRIAL FAILURE",
                "❌ HealthPlus major drug trial fails Phase 3 — stock crashes!",
                "Healthcare", -0.15, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("FRAUD ALLEGATIONS",
                "🚨 FinSecure Bank under RBI investigation for accounting irregularities!",
                "Finance", -0.13, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("SUPPLY CHAIN CRISIS",
                "🚢 Global chip shortage worsens — tech manufacturers warn of delays!",
                "Technology", -0.10, EventSeverity.MODERATE));

        EVENT_POOL.add(new MarketEvent("NATURAL DISASTER",
                "🌊 Floods damage 30% of AgroFresh production facilities!",
                "Agriculture", -0.11, EventSeverity.MAJOR));

        EVENT_POOL.add(new MarketEvent("RATE HIKE",
                "📉 RBI surprises market with 75bps rate hike — banks struggle!",
                "Finance", -0.07, EventSeverity.MODERATE));

        // ── Minor Events ─────────────────────────────────────────────────────
        EVENT_POOL.add(new MarketEvent("ANALYST UPGRADE",
                "⭐ Leading analyst upgrades TechNova to STRONG BUY!",
                "Technology", +0.06, EventSeverity.MINOR));

        EVENT_POOL.add(new MarketEvent("ANALYST DOWNGRADE",
                "⬇️ Goldman downgrades SpaceMining — valuation concerns raised.",
                "Aerospace", -0.05, EventSeverity.MINOR));

        EVENT_POOL.add(new MarketEvent("DIVIDEND DECLARED",
                "💰 FinSecure Bank declares ₹12 per share interim dividend!",
                "Finance", +0.04, EventSeverity.MINOR));

        EVENT_POOL.add(new MarketEvent("PROFIT TAKING",
                "📉 Investors book profits in tech sector after recent rally.",
                "Technology", -0.04, EventSeverity.MINOR));
    }

    // ── Factory Method ────────────────────────────────────────────────────────
    /**
     * Picks a random event from the pool and returns it.
     * @return a randomly selected MarketEvent
     */
    public static MarketEvent generateRandomEvent() {
        return EVENT_POOL.get(random.nextInt(EVENT_POOL.size()));
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String        getEventType()        { return eventType; }
    public String        getHeadline()         { return headline; }
    public String        getAffectedSector()   { return affectedSector; }
    public double        getImpactMultiplier() { return impactMultiplier; }
    public EventSeverity getSeverity()         { return severity; }
    public boolean       isPositive()          { return impactMultiplier >= 0; }

    @Override
    public String toString() {
        return String.format("[%s | %s | Impact: %+.1f%%] %s",
                eventType, affectedSector, impactMultiplier * 100, headline);
    }
}
