package com.yourband.venue.mapper;

import com.yourband.venue.model.Venue;
import com.yourband.venue.model.VenueReview;
import com.yourband.venue.response.VenueResponse;
import com.yourband.venue.response.VenueReviewResponse;
import org.springframework.stereotype.Component;

@Component
public class VenueMapper {

    public VenueResponse toResponse(Venue venue, Double averageRating, long reviewCount) {
        return VenueResponse.builder()
                .id(venue.getId())
                .name(venue.getName())
                .description(venue.getDescription())
                .address(venue.getAddress())
                .city(venue.getCity())
                .latitude(venue.getLatitude())
                .longitude(venue.getLongitude())
                .pricePerHour(venue.getPricePerHour())
                .amenities(venue.getAmenities())
                .photoUrl(venue.getPhotoUrl())
                .ownerId(venue.getOwnerId())
                .averageRating(averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : null)
                .reviewCount(reviewCount)
                .createdAt(venue.getCreatedAt())
                .updatedAt(venue.getUpdatedAt())
                .build();
    }

    public VenueReviewResponse toReviewResponse(VenueReview review) {
        return VenueReviewResponse.builder()
                .id(review.getId())
                .venueId(review.getVenueId())
                .userId(review.getUserId())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
