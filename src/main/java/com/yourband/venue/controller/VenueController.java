package com.yourband.venue.controller;

import com.yourband.venue.request.VenueRequest;
import com.yourband.venue.response.VenueResponse;
import com.yourband.venue.service.VenueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/venues")
@RequiredArgsConstructor
public class VenueController {

    private final VenueService venueService;

    @PostMapping
    public ResponseEntity<VenueResponse> create(
            @Valid @RequestBody VenueRequest request,
            @RequestHeader("X-User-Id") UUID ownerId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(venueService.create(request, ownerId));
    }

    @GetMapping
    public ResponseEntity<List<VenueResponse>> getAll() {
        return ResponseEntity.ok(venueService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VenueResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(venueService.getById(id));
    }

    @GetMapping("/city/{city}")
    public ResponseEntity<List<VenueResponse>> getByCity(@PathVariable String city) {
        return ResponseEntity.ok(venueService.getByCity(city));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<VenueResponse>> getNearby(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "50") double radiusKm) {
        return ResponseEntity.ok(venueService.getNearby(lat, lng, radiusKm));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VenueResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody VenueRequest request,
            @RequestHeader("X-User-Id") UUID requesterId) {
        return ResponseEntity.ok(venueService.update(id, request, requesterId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID requesterId) {
        venueService.delete(id, requesterId);
        return ResponseEntity.noContent().build();
    }
}
