package api.tests;

import api.data.BookingTestDataFactory;
import api.models.booking.Booking;
import api.utils.CsvUtility;
import api.utils.JsonUtils;
import org.testng.annotations.DataProvider;

import java.util.List;
import java.util.Map;

public final class TestDataProviders {

    private static final String BOOKING_CSV_PATH = "testdata/booking-test-data.csv";
    private static final String INVALID_BOOKING_PAYLOADS_PATH =
            "testdata/invalid-booking-payloads.json";
    private static final String SECURITY_PAYLOADS_PATH =
            "testdata/security-payloads.json";

    private TestDataProviders() {
    }

    @DataProvider(name = "bookingCsvData", parallel = false)
    public static Object[][] bookingCsvData() {
        List<Map<String, String>> rows = CsvUtility.readCsvFromClasspath(BOOKING_CSV_PATH);

        Object[][] data = new Object[rows.size()][1];

        for (int index = 0; index < rows.size(); index++) {
            Booking booking = BookingTestDataFactory.validBookingFromCsvRow(rows.get(index));
            data[index][0] = booking;
        }

        return data;
    }

    @DataProvider(name = "invalidBookingPayloads", parallel = false)
    public static Object[][] invalidBookingPayloads() {
        List<Map<String, Object>> rows =
                JsonUtils.readListOfMapsFromClasspath(INVALID_BOOKING_PAYLOADS_PATH);

        Object[][] data = new Object[rows.size()][2];

        for (int index = 0; index < rows.size(); index++) {
            Map<String, Object> row = rows.get(index);
            data[index][0] = row.get("scenario");
            data[index][1] = JsonUtils.toJson(row.get("payload"));
        }

        return data;
    }

    @DataProvider(name = "securityPayloads", parallel = false)
    public static Object[][] securityPayloads() {
        List<Map<String, Object>> rows =
                JsonUtils.readListOfMapsFromClasspath(SECURITY_PAYLOADS_PATH);

        Object[][] data = new Object[rows.size()][2];

        for (int index = 0; index < rows.size(); index++) {
            Map<String, Object> row = rows.get(index);
            data[index][0] = row.get("name");
            data[index][1] = row.get("value");
        }

        return data;
    }
}
