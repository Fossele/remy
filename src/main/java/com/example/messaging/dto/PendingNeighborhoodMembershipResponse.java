package com.example.messaging.dto;

import com.example.messaging.entity.NeighborhoodMembership;

import java.time.Instant;
import java.util.UUID;

public record PendingNeighborhoodMembershipResponse(
        UUID id,
        UUID neighborhoodId,
        UUID userId,
        String username,
        String status,
        String role,
        Instant verifiedAt
) {
    public static PendingNeighborhoodMembershipResponse fromEntity(
            NeighborhoodMembership membership, String username) {
        return new PendingNeighborhoodMembershipResponse(
                membership.getId(),
                membership.getNeighborhoodId(),
                membership.getUserId(),
                username,
                membership.getStatus().name(),
                membership.getRole().name(),
                membership.getVerifiedAt()
        );
    }
}
