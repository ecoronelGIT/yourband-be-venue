package com.yourband.venue.repository;

import com.yourband.venue.model.VenueReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VenueReviewRepository extends JpaRepository<VenueReview, UUID> {

    List<VenueReview> findByVenueIdOrderByCreatedAtDesc(UUID venueId);

    Optional<VenueReview> findByVenueIdAndUserId(UUID venueId, UUID userId);

    boolean existsByVenueIdAndUserId(UUID venueId, UUID userId);

    @Query("SELECT AVG(r.rating) FROM VenueReview r WHERE r.venueId = :venueId")
    Double findAverageRatingByVenueId(@Param("venueId") UUID venueId);

    long countByVenueId(UUID venueId);
}
