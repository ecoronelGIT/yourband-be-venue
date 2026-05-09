package com.yourband.venue.controller;

import com.yourband.venue.request.VenueReviewRequest;
import com.yourband.venue.response.VenueReviewResponse;
import com.yourband.venue.service.VenueReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/venues/{venueId}/reviews")
@RequiredArgsConstructor
public class VenueReviewController {

    private final VenueReviewService reviewService;

    @PostMapping
    public ResponseEntity<VenueReviewResponse> addOrUpdate(
            @PathVariable UUID venueId,
            @Valid @RequestBody VenueReviewRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addOrUpdate(venueId, request, userId));
    }

    @GetMapping
    public ResponseEntity<List<VenueReviewResponse>> getByVenue(@PathVariable UUID venueId) {
        return ResponseEntity.ok(reviewService.getByVenue(venueId));
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID venueId,
            @PathVariable UUID reviewId,
            @RequestHeader("X-User-Id") UUID requesterId) {
        reviewService.delete(reviewId, requesterId);
        return ResponseEntity.noContent().build();
    }
}
