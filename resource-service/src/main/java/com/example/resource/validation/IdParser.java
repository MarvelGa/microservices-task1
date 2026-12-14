package com.example.resource.validation;
import com.example.resource.exception.ApiException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Parses IDs before any database operation, including the complete DELETE list. */
public final class IdParser {
    private static final int MAX_CSV_LENGTH = 200;
    private IdParser() {}

    public static int pathId(String raw) {
        try { return positiveInt(raw); }
        catch (NumberFormatException exception) {
            throw ApiException.badRequest("Invalid value '" + raw + "' for ID. Must be a positive integer");
        }
    }
    public static List<Integer> csvIds(String csv) {
        if (csv.length() > MAX_CSV_LENGTH) {
            throw ApiException.badRequest("CSV string is too long: received " + csv.length() + " characters, maximum allowed is 200");
        }
        Set<Integer> ids = new LinkedHashSet<>();
        for (String token : csv.split(",", -1)) {
            try { ids.add(positiveInt(token)); }
            catch (NumberFormatException exception) {
                throw ApiException.badRequest("Invalid ID format: '" + token + "'. Only positive integers are allowed");
            }
        }
        return List.copyOf(ids);
    }
    private static int positiveInt(String value) {
        if (value == null || !value.matches("[0-9]+")) throw new NumberFormatException();
        int id = Integer.parseInt(value);
        if (id <= 0) throw new NumberFormatException();
        return id;
    }
}
