package com.yourband.venue.service;

import com.yourband.venue.mapper.VenueMapper;
import com.yourband.venue.model.Venue;
import com.yourband.venue.repository.VenueRepository;
import com.yourband.venue.repository.VenueReviewRepository;
import com.yourband.venue.request.VenueRequest;
import com.yourband.venue.response.VenueResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VenueService {

    private final VenueRepository venueRepository;
    private final VenueReviewRepository reviewRepository;
    private final VenueMapper venueMapper;

    @Transactional
    public VenueResponse create(VenueRequest request, UUID ownerId) {
        Venue venue = Venue.builder()
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .city(request.getCity())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .pricePerHour(request.getPricePerHour())
                .amenities(request.getAmenities())
                .photoUrl(request.getPhotoUrl())
                .ownerId(ownerId)
                .build();

        return toResponse(venueRepository.save(venue));
    }

    public VenueResponse getById(UUID id) {
        return toResponse(findById(id));
    }

    public List<VenueResponse> getAll() {
        return venueRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VenueResponse> getByCity(String city) {
        return venueRepository.findByCityIgnoreCase(city).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<VenueResponse> getNearby(double lat, double lng, double radiusKm) {
        return venueRepository.findNearby(lat, lng, radiusKm).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public VenueResponse update(UUID id, VenueRequest request, UUID requesterId) {
        Venue venue = findById(id);

        if (!venue.getOwnerId().equals(requesterId)) {
            throw new IllegalStateException("Solo el dueño puede modificar el espacio");
        }

        venue.setName(request.getName());
        venue.setDescription(request.getDescription());
        venue.setAddress(request.getAddress());
        venue.setCity(request.getCity());
        venue.setLatitude(request.getLatitude());
        venue.setLongitude(request.getLongitude());
        venue.setPricePerHour(request.getPricePerHour());
        venue.setAmenities(request.getAmenities());
        venue.setPhotoUrl(request.getPhotoUrl());

        return toResponse(venueRepository.save(venue));
    }

    @Transactional
    public void delete(UUID id, UUID requesterId) {
        Venue venue = findById(id);
        if (!venue.getOwnerId().equals(requesterId)) {
            throw new IllegalStateException("Solo el dueño puede eliminar el espacio");
        }
        venueRepository.delete(venue);
    }

    private Venue findById(UUID id) {
        return venueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Espacio no encontrado: " + id));
    }

    private VenueResponse toResponse(Venue venue) {
        Double avg = reviewRepository.findAverageRatingByVenueId(venue.getId());
        long count = reviewRepository.countByVenueId(venue.getId());
        return venueMapper.toResponse(venue, avg, count);
    }
}
