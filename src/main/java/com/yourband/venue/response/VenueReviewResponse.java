package com.yourband.venue.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class VenueReviewResponse {
    private UUID id;
    private UUID venueId;
    private UUID userId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
