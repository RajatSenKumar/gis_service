package com.example.gis.repository;

import com.example.gis.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlaceRepository extends JpaRepository<Place, Long> {

    // Returns Object[] rows (id, name, type, latitude, longitude, distance_km)
    @Query(value =
            "SELECT p.id AS id, p.name AS name, p.type AS type, " +
                    "p.latitude AS latitude, p.longitude AS longitude, " +
                    "(6371 * acos( " +
                    "   cos(radians(:lat)) * cos(radians(p.latitude)) * " +
                    "   cos(radians(p.longitude) - radians(:lon)) + " +
                    "   sin(radians(:lat)) * sin(radians(p.latitude)) " +
                    ")) AS distance_km " +
                    "FROM place p " +
                    "HAVING distance_km <= :radius_km " +
                    "ORDER BY distance_km",
            nativeQuery = true)
    List<Object[]> findNearbyWithDistance(@Param("lat") double latitude, @Param("lon") double longitude, @Param("radius_km") double radiusKm);

    @Query(value =
            "SELECT p.id AS id, p.name AS name, p.type AS type, " +
                    "p.latitude AS latitude, p.longitude AS longitude, " +
                    "(6371 * acos( " +
                    "   cos(radians(:lat)) * cos(radians(p.latitude)) * " +
                    "   cos(radians(p.longitude) - radians(:lon)) + " +
                    "   sin(radians(:lat)) * sin(radians(p.latitude)) " +
                    ")) AS distance_km " +
                    "FROM place p " +
                    "ORDER BY distance_km " +
                    "LIMIT 1",
            nativeQuery = true)
    List<Object[]> findNearestWithDistance(@Param("lat") double latitude, @Param("lon") double longitude);
}