package api.data;

import api.models.booking.Booking;
import api.models.booking.BookingDates;
import api.models.booking.PartialBookingUpdateRequest;
import api.utils.DateUtility;
import api.utils.RandomDataGenerator;

import java.util.Map;

public final class BookingTestDataFactory {

    private BookingTestDataFactory() {
    }

    public static Booking validBooking() {
        return Booking.builder()
                .firstname(RandomDataGenerator.firstName())
                .lastname(RandomDataGenerator.lastName())
                .totalprice(RandomDataGenerator.positiveInt(50, 1_000))
                .depositpaid(RandomDataGenerator.randomBoolean())
                .bookingDates(validFutureBookingDates())
                .additionalneeds("Breakfast")
                .build();
    }

    public static Booking validBookingWithName(String firstname, String lastname) {
        return validBooking()
                .toBuilder()
                .firstname(firstname)
                .lastname(lastname)
                .build();
    }

    public static Booking validBookingFromCsvRow(Map<String, String> row) {
        return Booking.builder()
                .firstname(row.get("firstname"))
                .lastname(row.get("lastname"))
                .totalprice(Integer.parseInt(row.get("totalprice")))
                .depositpaid(Boolean.parseBoolean(row.get("depositpaid")))
                .bookingDates(
                        BookingDates.builder()
                                .checkin(row.get("checkin"))
                                .checkout(row.get("checkout"))
                                .build()
                )
                .additionalneeds(row.get("additionalneeds"))
                .build();
    }

    public static Booking bookingWithSpecialCharacters() {
        return validBooking()
                .toBuilder()
                .firstname("Zoë")
                .lastname("O'Connor-" + RandomDataGenerator.specialCharacters())
                .additionalneeds("特殊字符 🚀")
                .build();
    }

    public static Booking bookingWithSqlInjectionData() {
        return validBooking()
                .toBuilder()
                .firstname(RandomDataGenerator.sqlInjectionString())
                .lastname(RandomDataGenerator.sqlInjectionString())
                .additionalneeds(RandomDataGenerator.sqlInjectionString())
                .build();
    }

    public static Booking bookingWithXssData() {
        return validBooking()
                .toBuilder()
                .firstname(RandomDataGenerator.xssString())
                .lastname(RandomDataGenerator.xssString())
                .additionalneeds(RandomDataGenerator.xssString())
                .build();
    }

    public static Booking bookingWithLargeFields() {
        return validBooking()
                .toBuilder()
                .firstname(RandomDataGenerator.longString(500))
                .lastname(RandomDataGenerator.longString(500))
                .additionalneeds(RandomDataGenerator.longString(1_000))
                .build();
    }

    public static Booking bookingWithNullRequiredFields() {
        return Booking.builder()
                .firstname(null)
                .lastname(null)
                .totalprice(null)
                .depositpaid(null)
                .bookingDates(null)
                .additionalneeds(null)
                .build();
    }

    public static Booking bookingWithEmptyRequiredFields() {
        return Booking.builder()
                .firstname("")
                .lastname("")
                .totalprice(0)
                .depositpaid(false)
                .bookingDates(
                        BookingDates.builder()
                                .checkin("")
                                .checkout("")
                                .build()
                )
                .additionalneeds("")
                .build();
    }

    public static Booking updatedBooking() {
        return Booking.builder()
                .firstname(RandomDataGenerator.firstName())
                .lastname(RandomDataGenerator.lastName())
                .totalprice(RandomDataGenerator.positiveInt(1_001, 2_000))
                .depositpaid(true)
                .bookingDates(
                        BookingDates.builder()
                                .checkin(DateUtility.daysFromToday(30))
                                .checkout(DateUtility.daysFromToday(35))
                                .build()
                )
                .additionalneeds("Dinner")
                .build();
    }

    public static PartialBookingUpdateRequest partialFirstnameUpdate() {
        return PartialBookingUpdateRequest.builder()
                .firstname("Updated-" + RandomDataGenerator.firstName())
                .build();
    }

    public static PartialBookingUpdateRequest partialAdditionalNeedsUpdate() {
        return PartialBookingUpdateRequest.builder()
                .additionalneeds("Updated needs " + RandomDataGenerator.alphaNumeric(6))
                .build();
    }

    public static BookingDates validFutureBookingDates() {
        return BookingDates.builder()
                .checkin(DateUtility.daysFromToday(10))
                .checkout(DateUtility.daysFromToday(15))
                .build();
    }
}
