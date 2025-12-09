import java.util.HashMap;
import java.util.Map;

public enum Service {
    PREMIUM_CUT("Premium Cut", 400, 60),
    LINE_UP("Line up", 300, 30),
    REGULAR_CUT("Regular Cut", 200, 30),
    SHAPE_UP("Shape up", 150, 20);

    private final String displayName;
    private final double price;
    private final int durationMinutes;

    Service(String displayName, double price, int durationMinutes) {
        this.displayName = displayName;
        this.price = price;
        this.durationMinutes = durationMinutes;
    }

    public String getDisplayName() { return displayName; }
    public double getPrice() { return price; }
    public int getDurationMinutes() { return durationMinutes; }

    @Override
    public String toString() { return displayName; }

    private static final Map<String, Service> lookup = new HashMap<>();
    static {
        for (Service s : Service.values()) lookup.put(s.name(), s);
        for (Service s : Service.values()) lookup.put(s.getDisplayName(), s);
    }

    public static Service fromString(String s) {
        if (s == null) return null;
        Service v = lookup.get(s);
        if (v != null) return v;
        try { return Service.valueOf(s); } catch (Exception e) { return null; }
    }
}