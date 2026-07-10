package com.babaluga.dtiplus.validation;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.rules.Cn8Rule;
import com.babaluga.dtiplus.validation.rules.DateTimeRule;
import com.babaluga.dtiplus.validation.rules.DeclarationRule;
import com.babaluga.dtiplus.validation.rules.EnvelopeIdRule;
import com.babaluga.dtiplus.validation.rules.ItemRule;
import com.babaluga.dtiplus.validation.rules.PartyRule;

import java.util.ArrayList;
import java.util.List;

public class Validator {
    private final List<Rule> rules;

    public Validator() {
        this(List.of(
                new EnvelopeIdRule(),
                new DateTimeRule(),
                new PartyRule(),
                new DeclarationRule(),
                new ItemRule(),
                new Cn8Rule()
        ));
    }

    public Validator(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public List<Finding> validate(Instat model) {
        List<Finding> findings = new ArrayList<>();
        for (Rule rule : rules) {
            findings.addAll(rule.validate(model));
        }
        return findings;
    }
}
