package api.models.booking;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PartialBookingUpdateRequest {

    private String firstname;
    private String lastname;
    private Integer totalprice;
    private Boolean depositpaid;

    @JsonProperty("bookingdates")
    private BookingDates bookingDates;

    private String additionalneeds;
}
