package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.model.Party;
import com.babaluga.dtiplus.reference.VatKey;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Rule;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class PartyRule implements Rule {
    private static final List<String> PARTY_TYPES = List.of("PSI", "TDP");
    private static final List<String> PARTY_ROLES = List.of("sender", "PSI");

    @Override
    public List<Finding> validate(Object model) {
        if (!(model instanceof Instat instat) || instat.envelope() == null || instat.envelope().party() == null) {
            return List.of();
        }

        List<Finding> findings = new ArrayList<>();
        Party party = instat.envelope().party();

        if (party.partyType() != null && !PARTY_TYPES.contains(party.partyType())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/party/partyType", "must be PSI or TDP"));
        }
        if (party.partyRole() != null && !PARTY_ROLES.contains(party.partyRole())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/party/partyRole", "must be sender or PSI"));
        }
        if (party.partyId() != null && !party.partyId().startsWith("FR") && !party.partyId().isBlank()) {
            findings.add(new Finding(Severity.ERROR, "Envelope/party/partyId", "must start with FR"));
        }
        if (party.partyId() != null && !party.partyId().isBlank() && !VatKey.isValid(party.partyId())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/party/partyId", "must contain a valid French VAT key"));
        }

        return findings;
    }
}
