package com.example.gis.controller;

import com.example.gis.dto.DistanceResponse;
import com.example.gis.dto.PlaceRequest;
import com.example.gis.dto.PlaceResponse;
import com.example.gis.service.PlaceService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/places")
public class PlaceController {

    @Autowired
    private PlaceService placeService;

    @PostMapping("/add") //http://localhost:8080/api/places/add
    public ResponseEntity<PlaceResponse> addPlace(@Valid @RequestBody PlaceRequest request) {
        log.info("Received request to add new place: {}", request.getName());
        try {
            PlaceResponse response = placeService.createPlace(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error while adding place '{}': {}", request.getName(), e.getMessage(), e);
            throw e;
        } finally {
            log.info("Add place request completed for: {}", request.getName());
        }
    }

    @GetMapping("/{id}") //http://localhost:8080/api/places/1
    public ResponseEntity<PlaceResponse> getPlaceById(@PathVariable Long id) {
        log.info("Fetching place with ID: {}", id);
        try {
            PlaceResponse response = placeService.getPlaceById(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching place by ID {}: {}", id, e.getMessage(), e);
            throw e;
        } finally {
            log.debug("Fetch request completed for place ID: {}", id);
        }
    }

    @GetMapping("/nearby") //http://localhost:8080/api/places/nearby?lat=12.9716&lon=77.5946&radiusKm=5
    public ResponseEntity<List<PlaceResponse>> getNearby(@RequestParam double lat, @RequestParam double lon, @RequestParam(defaultValue = "5") double radiusKm) {
        log.info("Finding nearby places for lat={}, lon={}, radius={} km", lat, lon, radiusKm);
        try {
            List<PlaceResponse> nearby = placeService.findNearby(lat, lon, radiusKm);
            return ResponseEntity.ok(nearby);
        } catch (Exception e) {
            log.error("Error finding nearby places: {}", e.getMessage(), e);
            throw e;
        } finally {
            log.debug("Nearby places search completed for ({}, {})", lat, lon);
        }
    }

    @GetMapping("/nearest") //http://localhost:8080/api/places/nearest?lat=12.9716&lon=77.5946
    public ResponseEntity<PlaceResponse> getNearest(@RequestParam double lat, @RequestParam double lon) {
        log.info("Finding nearest place for coordinates ({}, {})", lat, lon);
        try {
            PlaceResponse nearest = placeService.findNearest(lat, lon);
            return ResponseEntity.ok(nearest);
        } catch (Exception e) {
            log.error("Error finding nearest place for ({}, {}): {}", lat, lon, e.getMessage(), e);
            throw e;
        } finally {
            log.debug("Nearest place lookup completed for ({}, {})", lat, lon);
        }
    }

    @GetMapping("/distance") //http://localhost:8080/api/places/distance?fromId=1&toId=2
    public ResponseEntity<DistanceResponse> getDistanceBetweenPlaces(@RequestParam Long fromId, @RequestParam Long toId) {
        log.info("Calculating distance between {} and {}", fromId, toId);
        try {
            DistanceResponse distance = placeService.distanceBetweenPlaces(fromId, toId);
            return ResponseEntity.ok(distance);
        } catch (Exception e) {
            log.error("Error calculating distance between {} and {}: {}", fromId, toId, e.getMessage(), e);
            throw e;
        } finally {
            log.debug("Distance calculation completed between {} and {}", fromId, toId);
        }
    }
}