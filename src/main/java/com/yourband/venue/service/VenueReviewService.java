package com.yourband.venue.service;

import com.yourband.venue.mapper.VenueMapper;
import com.yourband.venue.model.VenueReview;
import com.yourband.venue.repository.VenueRepository;
import com.yourband.venue.repository.VenueReviewRepository;
import com.yourband.venue.request.VenueReviewRequest;
import com.yourband.venue.response.VenueReviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VenueReviewService {

    private final VenueReviewRepository reviewRepository;
    private final VenueRepository venueRepository;
    private final VenueMapper venueMapper;

    @Transactional
    public VenueReviewResponse addOrUpdate(UUID venueId, VenueReviewRequest request, UUID userId) {
        venueRepository.findById(venueId)
                .orElseThrow(() -> new IllegalArgumentException("Espacio no encontrado: " + venueId));

        // Si ya existe una review del mismo usuario, la actualiza
        VenueReview review = reviewRepository.findByVenueIdAndUserId(venueId, userId)
                .map(existing -> {
                    existing.setRating(request.getRating());
                    existing.setComment(request.getComment());
                    return existing;
                })
                .orElse(VenueReview.builder()
                        .venueId(venueId)
                        .userId(userId)
                        .rating(request.getRating())
                        .comment(request.getComment())
                        .build());

        return venueMapper.toReviewResponse(reviewRepository.save(review));
    }

    public List<VenueReviewResponse> getByVenue(UUID venueId) {
        return reviewRepository.findByVenueIdOrderByCreatedAtDesc(venueId).stream()
                .map(venueMapper::toReviewResponse)
                .toList();
    }

    @Transactional
    public void delete(UUID reviewId, UUID requesterId) {
        VenueReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new IllegalArgumentException("Review no encontrada: " + reviewId));

        if (!review.getUserId().equals(requesterId)) {
            throw new IllegalStateException("Solo el autor puede eliminar su review");
        }
        reviewRepository.delete(review);
    }
}
