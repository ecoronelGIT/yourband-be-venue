package com.yourband.venue.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class VenueResponse {
    private UUID id;
    private String name;
    private String description;
    private String address;
    private String city;
    private Double latitude;
    private Double longitude;
    private BigDecimal pricePerHour;
    private String amenities;
    private String photoUrl;
    private UUID ownerId;
    private Double averageRating;
    private long reviewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
