package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.model.Item;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Rule;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class ItemRule implements Rule {
    @Override
    public List<Finding> validate(Object model) {
        if (!(model instanceof Instat instat)) {
            return List.of();
        }

        List<Finding> findings = new ArrayList<>();
        if (instat.items() == null) {
            return findings;
        }

        for (Item item : instat.items()) {
            if (item != null && item.itemNumber() != null && !item.itemNumber().matches("\\d{1,6}")) {
                findings.add(new Finding(Severity.ERROR, "Envelope/items/itemNumber", "must be between 1 and 6 digits"));
            }
        }
        return findings;
    }
}
