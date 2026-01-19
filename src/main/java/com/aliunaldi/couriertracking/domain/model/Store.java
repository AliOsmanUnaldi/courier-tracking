package com.aliunaldi.couriertracking.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Getter
@Setter
public class Store {
    private final Long id;
    private final String name;
    private final GeoPoint location;
}
