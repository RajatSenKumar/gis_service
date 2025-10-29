package com.example.gis.service;

import com.example.gis.dto.DistanceResponse;
import com.example.gis.dto.PlaceRequest;
import com.example.gis.dto.PlaceResponse;
import java.util.List;

public interface PlaceService {
    PlaceResponse createPlace(PlaceRequest request);
    PlaceResponse getPlaceById(Long id);
    List<PlaceResponse> findNearby(double lat, double lon, double radiusKm);
    PlaceResponse findNearest(double lat, double lon);
    DistanceResponse distanceBetweenPlaces(Long fromId, Long toId);
}
