package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Envelope;
import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnvelopeIdRuleTest {
    @Test
    void rejectsEnvelopeIdLongerThanFourAlphanumericCharacters() {
        Instat model = new Instat(new Envelope("ENV-01", null, null, null), List.of());

        List<Finding> findings = new EnvelopeIdRule().validate(model);

        assertEquals(1, findings.size());
        assertEquals("Envelope/envelopeId", findings.get(0).path());
        assertTrue(findings.get(0).message().contains("4"));
    }
}
