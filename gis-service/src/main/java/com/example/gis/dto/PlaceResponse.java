package com.example.gis.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaceResponse {
    private Long id;
    private String name;
    private String type;
    private Double latitude;
    private Double longitude;
    private Double distanceKm; // nullable - present for nearby/nearest results
}
