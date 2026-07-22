package api.constants;

public final class Endpoints {

    public static final String PING = "/ping";
    public static final String AUTH = "/auth";
    public static final String BOOKING = "/booking";
    public static final String BOOKING_BY_ID = "/booking/{id}";

    private Endpoints() {
    }

    public static String bookingById(int bookingId) {
        return BOOKING + "/" + bookingId;
    }

    public static String bookingById(String bookingId) {
        return BOOKING + "/" + bookingId;
    }
}
