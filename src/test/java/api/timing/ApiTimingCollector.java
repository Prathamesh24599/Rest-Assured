package api.timing;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ApiTimingCollector {

    private static final List<ApiTimingEntry> ENTRIES =
            new CopyOnWriteArrayList<>();

    private ApiTimingCollector() {
    }

    public static void record(ApiTimingEntry entry) {
        if (entry != null) {
            ENTRIES.add(entry);
        }
    }

    public static List<ApiTimingEntry> getEntries() {
        return new ArrayList<>(ENTRIES);
    }

    public static List<ApiTimingEntry> getSlowEntries() {
        return ENTRIES.stream()
                .filter(ApiTimingEntry::isSlow)
                .toList();
    }

    public static void clear() {
        ENTRIES.clear();
    }
}
