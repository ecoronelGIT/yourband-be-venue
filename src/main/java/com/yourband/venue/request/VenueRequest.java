package com.yourband.venue.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class VenueRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    private String description;

    private String address;

    private String city;

    private Double latitude;

    private Double longitude;

    private BigDecimal pricePerHour;

    private String amenities;

    private String photoUrl;
}
