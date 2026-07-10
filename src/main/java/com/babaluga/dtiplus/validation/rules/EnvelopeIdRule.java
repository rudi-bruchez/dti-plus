package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Rule;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class EnvelopeIdRule implements Rule {
    @Override
    public List<Finding> validate(Object model) {
        if (!(model instanceof Instat instat) || instat.envelope() == null || instat.envelope().envelopeId() == null) {
            return List.of();
        }

        List<Finding> findings = new ArrayList<>();
        String envelopeId = instat.envelope().envelopeId();
        if (!envelopeId.matches("[A-Za-z0-9]{1,4}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/envelopeId", "must be 1 to 4 alphanumeric characters"));
        }
        return findings;
    }
}
