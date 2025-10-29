package com.example.gis.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DistanceResponse {
    private Long fromId;
    private Long toId;
    private Double distanceKm;
}
