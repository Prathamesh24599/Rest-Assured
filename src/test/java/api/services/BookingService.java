package api.services;

import api.client.BookingApiClient;
import api.models.booking.Booking;
import api.models.booking.PartialBookingUpdateRequest;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.Map;

public final class BookingService {

    private static final BookingApiClient BOOKING_API_CLIENT = new BookingApiClient();

    private BookingService() {
    }

    @Step("Get all booking IDs")
    public static Response getBookingIds() {
        return BOOKING_API_CLIENT.getBookingIds();
    }

    @Step("Get booking IDs with filters")
    public static Response getBookingIds(Map<String, ?> queryParams) {
        return BOOKING_API_CLIENT.getBookingIds(queryParams);
    }

    @Step("Create booking")
    public static Response createBooking(Booking booking) {
        return BOOKING_API_CLIENT.createBooking(booking);
    }

    @Step("Create booking using raw JSON")
    public static Response createBookingWithRawJson(String rawJson) {
        return BOOKING_API_CLIENT.createBookingWithRawJson(rawJson);
    }

    @Step("Get booking by id: {bookingId}")
    public static Response getBookingById(int bookingId) {
        return BOOKING_API_CLIENT.getBookingById(bookingId);
    }

    @Step("Get booking by string id: {bookingId}")
    public static Response getBookingById(String bookingId) {
        return BOOKING_API_CLIENT.getBookingById(bookingId);
    }

    @Step("Update booking by id: {bookingId}")
    public static Response updateBooking(int bookingId, Booking booking) {
        return BOOKING_API_CLIENT.updateBooking(bookingId, booking);
    }

    @Step("Update booking by id using raw JSON: {bookingId}")
    public static Response updateBookingWithRawJson(int bookingId, String rawJson) {
        return BOOKING_API_CLIENT.updateBookingWithRawJson(bookingId, rawJson);
    }

    @Step("Update booking by id using invalid token: {bookingId}")
    public static Response updateBookingWithInvalidToken(int bookingId,
                                                         Booking booking,
                                                         String invalidToken) {
        return BOOKING_API_CLIENT.updateBookingWithInvalidToken(
                bookingId,
                booking,
                invalidToken
        );
    }

    @Step("Partially update booking by id: {bookingId}")
    public static Response partialUpdateBooking(int bookingId,
                                                PartialBookingUpdateRequest request) {
        return BOOKING_API_CLIENT.partialUpdateBooking(bookingId, request);
    }

    @Step("Partially update booking by id using raw JSON: {bookingId}")
    public static Response partialUpdateBookingWithRawJson(int bookingId,
                                                           String rawJson) {
        return BOOKING_API_CLIENT.partialUpdateBookingWithRawJson(bookingId, rawJson);
    }

    @Step("Partially update booking by id using invalid token: {bookingId}")
    public static Response partialUpdateBookingWithInvalidToken(
            int bookingId,
            PartialBookingUpdateRequest request,
            String invalidToken) {
        return BOOKING_API_CLIENT.partialUpdateBookingWithInvalidToken(
                bookingId,
                request,
                invalidToken
        );
    }

    @Step("Delete booking by id: {bookingId}")
    public static Response deleteBooking(int bookingId) {
        return BOOKING_API_CLIENT.deleteBooking(bookingId);
    }

    @Step("Delete booking by id using invalid token: {bookingId}")
    public static Response deleteBookingWithInvalidToken(int bookingId,
                                                         String invalidToken) {
        return BOOKING_API_CLIENT.deleteBookingWithInvalidToken(bookingId, invalidToken);
    }
}
