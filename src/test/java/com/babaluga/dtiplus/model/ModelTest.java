package com.babaluga.dtiplus.model;

import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelTest {
    @Test
    void findingStoresSeverityAndMessage() {
        Finding finding = new Finding(Severity.ERROR, "Envelope/envelopeId", "too long");
        assertEquals(Severity.ERROR, finding.severity());
        assertEquals("Envelope/envelopeId", finding.path());
        assertEquals("too long", finding.message());
    }
}
