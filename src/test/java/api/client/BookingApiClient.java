package api.client;

import api.constants.Endpoints;
import api.models.booking.Booking;
import api.models.booking.PartialBookingUpdateRequest;
import io.restassured.response.Response;

import java.util.Map;

public class BookingApiClient extends GenericApiClient {

    public Response getBookingIds() {
        return get(Endpoints.BOOKING);
    }

    public Response getBookingIds(Map<String, ?> queryParams) {
        return get(Endpoints.BOOKING, queryParams);
    }

    public Response createBooking(Booking booking) {
        return post(Endpoints.BOOKING, booking);
    }

    public Response createBookingWithRawJson(String rawJson) {
        return postRawJson(Endpoints.BOOKING, rawJson);
    }

    public Response getBookingById(int bookingId) {
        return get(Endpoints.bookingById(bookingId));
    }

    public Response getBookingById(String bookingId) {
        return get(Endpoints.bookingById(bookingId));
    }

    public Response updateBooking(int bookingId, Booking booking) {
        return putAuthenticated(Endpoints.bookingById(bookingId), booking);
    }

    public Response updateBookingWithRawJson(int bookingId, String rawJson) {
        return putAuthenticatedRawJson(Endpoints.bookingById(bookingId), rawJson);
    }

    public Response updateBookingWithInvalidToken(int bookingId,
                                                  Booking booking,
                                                  String invalidToken) {
        return putWithInvalidToken(Endpoints.bookingById(bookingId), booking, invalidToken);
    }

    public Response partialUpdateBooking(int bookingId,
                                         PartialBookingUpdateRequest request) {
        return patchAuthenticated(Endpoints.bookingById(bookingId), request);
    }

    public Response partialUpdateBookingWithRawJson(int bookingId, String rawJson) {
        return patchAuthenticatedRawJson(Endpoints.bookingById(bookingId), rawJson);
    }

    public Response partialUpdateBookingWithInvalidToken(int bookingId,
                                                        PartialBookingUpdateRequest request,
                                                        String invalidToken) {
        return patchWithInvalidToken(Endpoints.bookingById(bookingId), request, invalidToken);
    }

    public Response deleteBooking(int bookingId) {
        return deleteAuthenticated(Endpoints.bookingById(bookingId));
    }

    public Response deleteBookingWithInvalidToken(int bookingId, String invalidToken) {
        return deleteWithInvalidToken(Endpoints.bookingById(bookingId), invalidToken);
    }
}
