package api.data;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class TestDataManager {

    private static final Set<Integer> BOOKING_IDS =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private TestDataManager() {
    }

    public static void registerBookingId(int bookingId) {
        if (bookingId > 0) {
            BOOKING_IDS.add(bookingId);
        }
    }

    public static Set<Integer> getBookingIds() {
        return new HashSet<>(BOOKING_IDS);
    }

    public static void removeBookingId(int bookingId) {
        BOOKING_IDS.remove(bookingId);
    }

    public static void clear() {
        BOOKING_IDS.clear();
    }
}
