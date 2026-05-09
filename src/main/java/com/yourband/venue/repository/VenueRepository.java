package com.yourband.venue.repository;

import com.yourband.venue.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface VenueRepository extends JpaRepository<Venue, UUID> {

    List<Venue> findByCityIgnoreCase(String city);

    List<Venue> findByOwnerId(UUID ownerId);

    @Query(value = """
            SELECT * FROM venues v
            WHERE (
                6371 * acos(
                    cos(radians(:lat)) * cos(radians(v.latitude)) *
                    cos(radians(v.longitude) - radians(:lng)) +
                    sin(radians(:lat)) * sin(radians(v.latitude))
                )
            ) <= :radiusKm
            ORDER BY (
                6371 * acos(
                    cos(radians(:lat)) * cos(radians(v.latitude)) *
                    cos(radians(v.longitude) - radians(:lng)) +
                    sin(radians(:lat)) * sin(radians(v.latitude))
                )
            ) ASC
            """, nativeQuery = true)
    List<Venue> findNearby(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm
    );
}
