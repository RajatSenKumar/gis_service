package com.example.gis.service.ServiceImpl;

import com.example.gis.dto.DistanceResponse;
import com.example.gis.dto.PlaceRequest;
import com.example.gis.dto.PlaceResponse;
import com.example.gis.entity.Place;
import com.example.gis.exception.NoPlacesFoundException;
import com.example.gis.exception.PlaceNotFoundException;
import com.example.gis.repository.PlaceRepository;
import com.example.gis.service.PlaceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class PlaceServiceImpl implements PlaceService {

    @Autowired
    private PlaceRepository placeRepository;

    @Override
    public PlaceResponse createPlace(PlaceRequest request) {
        log.info("Creating new place: {}", request.getName());
        try {
            Place p = Place.builder().name(request.getName()).type(request.getType()).latitude(request.getLatitude()).longitude(request.getLongitude()).build();
            Place saved = placeRepository.save(p);
            log.debug("Place saved successfully with ID: {}", saved.getId());
            return mapToResponse(saved, null);
        } catch (Exception e) {
            log.error("Error saving place '{}': {}", request.getName(), e.getMessage(), e);
            throw new RuntimeException("Failed to save place: " + request.getName(), e);
        } finally {
            log.debug("createPlace() executed for: {}", request.getName());
        }
    }

    private static PlaceResponse mapToResponse(Place p, Double distanceKm) {
        log.trace("Mapping entity to response: {}", p.getName());
        return PlaceResponse.builder().id(p.getId()).name(p.getName()).type(p.getType()).latitude(p.getLatitude()).longitude(p.getLongitude()).distanceKm(distanceKm).build();
    }

    @Override
    public PlaceResponse getPlaceById(Long id) {
        log.info("Fetching place by ID: {}", id);
        try {
            return placeRepository.findById(id).map(p -> mapToResponse(p, null)).orElseThrow(() -> new PlaceNotFoundException("Place not found with ID: " + id));
        } catch (PlaceNotFoundException e) {
            log.warn("Place not found with ID: {}", id);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error fetching place ID {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch place by ID: " + id, e);
        } finally {
            log.debug("getPlaceById() completed for ID: {}", id);
        }
    }

    @Override
    public List<PlaceResponse> findNearby(double lat, double lon, double radiusKm) {
        log.info("Finding nearby places for ({}, {}) within {} km", lat, lon, radiusKm);
        try {
            List<Object[]> rows = placeRepository.findNearbyWithDistance(lat, lon, radiusKm);
            if (rows.isEmpty()) {
                log.warn("No nearby places found for ({}, {})", lat, lon);
                throw new NoPlacesFoundException("No places found within " + radiusKm + " km");
            }
            return rows.stream().map(this::mapRowToPlaceResponse).collect(Collectors.toList());
        } catch (NoPlacesFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error while fetching nearby places: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch nearby places", e);
        } finally {
            log.debug("findNearby() completed for coordinates ({}, {})", lat, lon);
        }
    }

    private PlaceResponse mapRowToPlaceResponse(Object[] row) {
        log.trace("Mapping query result row to PlaceResponse");
        Long id = ((Number) row[0]).longValue();
        String name = (String) row[1];
        String type = (String) row[2];
        Double latitude = ((Number) row[3]).doubleValue();
        Double longitude = ((Number) row[4]).doubleValue();
        Double distanceKm = ((Number) row[5]).doubleValue();
        return PlaceResponse.builder().id(id).name(name).type(type).latitude(latitude).longitude(longitude).distanceKm(distanceKm).build();
    }

    @Override
    public PlaceResponse findNearest(double lat, double lon) {
        log.info("Finding nearest place to coordinates ({}, {})", lat, lon);
        try {
            List<Object[]> rows = placeRepository.findNearestWithDistance(lat, lon);
            if (rows == null || rows.isEmpty()) {
                log.warn("No places found in database for nearest search");
                throw new NoPlacesFoundException("No places found in the database.");
            }
            Object[] row = rows.get(0); 
            return mapRowToPlaceResponse(row);
        } catch (NoPlacesFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error while finding nearest place: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to find nearest place", e);
        } finally {
            log.debug("findNearest() executed for coordinates ({}, {})", lat, lon);
        }
    }

    @Override
    public DistanceResponse distanceBetweenPlaces(Long fromId, Long toId) {
        log.info("Calculating distance between {} and {}", fromId, toId);
        try {
            Place p1 = placeRepository.findById(fromId).orElseThrow(() -> new PlaceNotFoundException("Place not found with ID: " + fromId));
            Place p2 = placeRepository.findById(toId).orElseThrow(() -> new PlaceNotFoundException("Place not found with ID: " + toId));
            double d = haversine(p1.getLatitude(), p1.getLongitude(), p2.getLatitude(), p2.getLongitude());
            log.debug("Calculated distance between {} and {} is {} km", fromId, toId, d);
            return DistanceResponse.builder().fromId(fromId).toId(toId).distanceKm(d).build();
        } catch (PlaceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error calculating distance: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to calculate distance between places", e);
        } finally {
            log.debug("distanceBetweenPlaces() completed for {} and {}", fromId, toId);
        }
    }

    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        log.trace("Computing haversine distance between ({}, {}) and ({}, {})", lat1, lon1, lat2, lon2);
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}