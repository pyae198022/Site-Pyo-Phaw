package com.agripredict.farmer.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Editable farm fields accepted by the Farm API. Owner, id, status, and
 * timestamps are intentionally absent: they are assigned server-side and can
 * never be supplied by the client.
 *
 * <p>Numeric limits mirror the V4 column definitions: {@code area_acres}
 * is {@code NUMERIC(12,3)}; {@code latitude}/{@code longitude} are
 * {@code NUMERIC(10,7)}.</p>
 */
public record FarmRequest(

        @NotBlank(message = "Farm name is required")
        @Size(max = 150, message = "Farm name must be at most 150 characters")
        String name,

        @NotNull(message = "Township is required")
        UUID townshipId,

        @NotNull(message = "Area is required")
        @DecimalMin(value = "0.0", inclusive = false, message = "Area must be greater than zero")
        @Digits(integer = 9, fraction = 3, message = "Area must have at most 9 integer and 3 decimal digits")
        BigDecimal areaAcres,

        @DecimalMin(value = "-90.0", message = "Latitude must be at least -90")
        @DecimalMax(value = "90.0", message = "Latitude must be at most 90")
        @Digits(integer = 3, fraction = 7, message = "Latitude must have at most 3 integer and 7 decimal digits")
        BigDecimal latitude,

        @DecimalMin(value = "-180.0", message = "Longitude must be at least -180")
        @DecimalMax(value = "180.0", message = "Longitude must be at most 180")
        @Digits(integer = 3, fraction = 7, message = "Longitude must have at most 3 integer and 7 decimal digits")
        BigDecimal longitude
) {

    @AssertTrue(message = "Latitude and longitude must both be provided or both be omitted")
    public boolean isGpsPairValid() {
        return (latitude == null) == (longitude == null);
    }
}
