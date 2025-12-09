import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Appointment implements Comparable<Appointment> {
    private String clientName;
    private LocalDate date;
    private LocalTime time;
    private Service service;
    private Barber barber;
    private String details;
    private double price;
    private double tip;
    private int durationMinutes; // derived from service

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public Appointment(String clientName, LocalDate date, LocalTime time,
                       Service service, Barber barber, String details,
                       double price, double tip, int durationMinutes) {
        this.clientName = clientName;
        this.date = date;
        this.time = time;
        this.service = service;
        this.barber = barber;
        this.details = details;
        this.price = price;
        this.tip = tip;
        this.durationMinutes = durationMinutes;
    }

    public String getClientName() { return clientName; }
    public LocalDate getDate() { return date; }
    public LocalTime getTime() { return time; }
    public Service getService() { return service; }
    public Barber getBarber() { return barber; }
    public String getDetails() { return details; }
    public double getPrice() { return price; }
    public double getTip() { return tip; }
    public int getDurationMinutes() { return durationMinutes; }

    public void setClientName(String n) { clientName = n; }
    public void setDate(LocalDate d) { date = d; }
    public void setTime(LocalTime t) { time = t; }
    public void setService(Service s) { service = s; }
    public void setBarber(Barber b) { barber = b; }
    public void setDetails(String d) { details = d; }
    public void setPrice(double p) { price = p; }
    public void setTip(double t) { tip = t; }
    public void setDurationMinutes(int m) { durationMinutes = m; }

    public String toString() {
        String tipInfo = tip > 0 ? " | Tip: \u20B1" + String.format("%.2f", tip) : "";
        return String.format("%s - %s %s | Barber: %s | Service: %s | \u20B1%.2f%s | %s",
                clientName,
                date.format(DATE_FMT),
                time.format(TIME_FMT),
                barber.getDisplayName(),
                service.getDisplayName(),
                price,
                tipInfo,
                details == null || details.isEmpty() ? "No notes" : details.replace("PHP", "\u20B1"));
    }
    // CSV (safe-quoted) representation: clientName,date,time,service,barber,details,price,tip,duration
    public String toCsvLine() {
        return String.join(",",
                escapeCsv(clientName),
                escapeCsv(date.format(DATE_FMT)),
                escapeCsv(time.format(TIME_FMT)),
                escapeCsv(service.getDisplayName()),
                escapeCsv(barber.getDisplayName()),
                escapeCsv(details),
                escapeCsv(String.valueOf(price)),
                escapeCsv(String.valueOf(tip)),
                escapeCsv(String.valueOf(durationMinutes))
        );
    }

    private static String escapeCsv(String s) {
        if (s == null) s = "";
        String out = s.replace("\"", "\"\"");
        return "\"" + out + "\"";
    }

    public static Appointment fromCsvLine(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        // simple CSV split that handles quoted values by parsing
        String[] cols = parseCsvLine(line);
        if (cols.length < 9) return null;
        try {
            String client = cols[0];
            LocalDate date = LocalDate.parse(cols[1], DATE_FMT);
            LocalTime time = LocalTime.parse(cols[2], TIME_FMT);
            Service service = Service.fromString(cols[3]);
            Barber barber = Barber.fromString(cols[4]);
            String details = cols[5];
            double price = Double.parseDouble(cols[6]);
            double tip = Double.parseDouble(cols[7]);
            int duration = Integer.parseInt(cols[8]);
            return new Appointment(client, date, time, service, barber, details, price, tip, duration);
        } catch (Exception e) {
            System.out.println("Warning: Failed to parse appointment CSV line: " + e.getMessage());
            return null;
        }
    }

    // Basic CSV parser for lines that use double-quote quoting and commas as separator
    private static String[] parseCsvLine(String line) {
        java.util.List<String> cols = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i=0; i<line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i+1 < line.length() && line.charAt(i+1) == '"') {
                    cur.append('"'); // escaped quote
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                cols.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        cols.add(cur.toString());
        return cols.toArray(new String[0]);
    }

    @Override
    public int compareTo(Appointment o) {
        int cmp = this.date.compareTo(o.date);
        if (cmp != 0) return cmp;
        return this.time.compareTo(o.time);
    }
}