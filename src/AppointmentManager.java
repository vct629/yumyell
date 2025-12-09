import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * AppointmentManager: now persists to appointments.json using Gson with adapters
 * for LocalDate and LocalTime. Thread-safe via synchronized methods.
 */
public class AppointmentManager {
    private List<Appointment> appointments;
    private final Path filePath = Paths.get("appointments.json");

    private final Gson gson;

    public AppointmentManager() {
        appointments = new ArrayList<>();
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .registerTypeAdapter(LocalTime.class, new LocalTimeAdapter())
                .setPrettyPrinting()
                .create();
        loadAppointments();
    }

    public synchronized void addAppointment(Appointment appt) {
        appointments.add(appt);
    }

    public synchronized void removeAppointment(Appointment appt) {
        appointments.remove(appt);
    }

    public synchronized List<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    // Check overlap: newStart < existingEnd && existingStart < newEnd
    public synchronized boolean hasIntervalConflict(LocalDate date, LocalTime startTime, int durationMinutes, Barber barber, Appointment ignore) {
        LocalTime newStart = startTime;
        LocalTime newEnd = startTime.plusMinutes(durationMinutes);
        for (Appointment a : appointments) {
            if (a == ignore) continue; // allow checking while editing same appt
            if (!a.getDate().equals(date)) continue;
            if (!a.getBarber().equals(barber)) continue;
            LocalTime s = a.getTime();
            LocalTime e = s.plusMinutes(a.getDurationMinutes());
            if (newStart.isBefore(e) && s.isBefore(newEnd)) {
                return true;
            }
        }
        return false;
    }

    public synchronized void saveAppointments() {
        try (BufferedWriter bw = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            Type listType = new TypeToken<List<Appointment>>() {}.getType();
            gson.toJson(appointments, listType, bw);
        } catch (IOException e) {
            System.out.println("Error saving appointments.json: " + e.getMessage());
        }
    }

    public final synchronized void loadAppointments() {
        appointments.clear();
        if (!Files.exists(filePath)) return;
        try (BufferedReader br = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<Appointment>>() {}.getType();
            List<Appointment> list = gson.fromJson(br, listType);
            if (list != null) appointments.addAll(list);
        } catch (IOException e) {
            System.out.println("Error loading appointments.json: " + e.getMessage());
        } catch (JsonSyntaxException jse) {
            System.out.println("Malformed JSON in appointments.json: " + jse.getMessage());
        }
    }

    // LocalDate adapter
    private static class LocalDateAdapter implements JsonSerializer<LocalDate>, JsonDeserializer<LocalDate> {
        private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE;
        @Override
        public JsonElement serialize(LocalDate src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.format(F));
        }
        @Override
        public LocalDate deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            try {
                return LocalDate.parse(json.getAsString(), F);
            } catch (Exception e) {
                throw new JsonParseException(e);
            }
        }
    }

    // LocalTime adapter
    private static class LocalTimeAdapter implements JsonSerializer<LocalTime>, JsonDeserializer<LocalTime> {
        private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("HH:mm");
        @Override
        public JsonElement serialize(LocalTime src, Type typeOfSrc, JsonSerializationContext context) {
            return new JsonPrimitive(src.format(F));
        }
        @Override
        public LocalTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            try {
                return LocalTime.parse(json.getAsString(), F);
            } catch (Exception e) {
                throw new JsonParseException(e);
            }
        }
    }
}