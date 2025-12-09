import java.util.HashMap;
import java.util.Map;

public enum Barber {
    AWGE("Awge", false),
    PAOLO("Paolo", false),
    YUMYELL("Yumyell (Premium)", true),
    DON_OPAW("Don Opaw", false);

    private final String displayName;
    private final boolean premium;

    Barber(String displayName, boolean premium) {
        this.displayName = displayName;
        this.premium = premium;
    }

    public String getDisplayName() { return displayName; }
    public boolean isPremium() { return premium; }

    @Override
    public String toString() { return displayName; }

    private static final Map<String, Barber> lookup = new HashMap<>();
    static {
        for (Barber b : Barber.values()) lookup.put(b.name(), b);
        for (Barber b : Barber.values()) lookup.put(b.getDisplayName(), b);
    }

    public static Barber fromString(String s) {
        if (s == null) return null;
        Barber v = lookup.get(s);
        if (v != null) return v;
        try { return Barber.valueOf(s); } catch (Exception e) { return null; }
    }
}