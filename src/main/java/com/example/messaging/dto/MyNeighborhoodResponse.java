package com.example.messaging.dto;

public record MyNeighborhoodResponse(
        NeighborhoodResponse neighborhood,
        NeighborhoodMembershipResponse membership
) {
}
