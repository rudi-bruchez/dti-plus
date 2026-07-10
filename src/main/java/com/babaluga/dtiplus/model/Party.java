package com.babaluga.dtiplus.model;

public record Party(
        String partyType,
        String partyRole,
        String partyId,
        String partyName,
        String softwareUsed
) {
}
