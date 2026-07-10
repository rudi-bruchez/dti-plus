package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Cn8;
import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.reference.NomenclatureRepository;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Rule;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class Cn8Rule implements Rule {
    @Override
    public List<Finding> validate(Object model) {
        if (!(model instanceof Instat instat) || instat.envelope() == null || instat.envelope().declaration() == null) {
            return List.of();
        }

        List<Finding> findings = new ArrayList<>();
        Cn8 cn8 = instat.envelope().declaration().cn8();
        if (cn8 == null || cn8.cn8Code() == null || cn8.cn8Code().isBlank()) {
            return findings;
        }

        NomenclatureRepository repository = new NomenclatureRepository();
        if (repository.isPlaceholder()) {
            findings.add(new Finding(Severity.WARNING, "Envelope/declaration/cn8/cn8Code", "CN8 resource is placeholder; validation skipped"));
            return findings;
        }

        if (!repository.contains(cn8.cn8Code())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/cn8/cn8Code", "must be present in the embedded CN8 nomenclature"));
        }
        return findings;
    }
}
