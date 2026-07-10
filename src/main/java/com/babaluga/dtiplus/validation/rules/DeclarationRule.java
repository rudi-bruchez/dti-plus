package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Declaration;
import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.reference.CountryCodes;
import com.babaluga.dtiplus.reference.VatKey;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Rule;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class DeclarationRule implements Rule {
    private static final List<String> DECLARATION_TYPES = List.of("1", "4", "5");
    private static final List<String> FLOW_CODES = List.of("A", "D");

    @Override
    public List<Finding> validate(Object model) {
        if (!(model instanceof Instat instat) || instat.envelope() == null || instat.envelope().declaration() == null) {
            return List.of();
        }

        List<Finding> findings = new ArrayList<>();
        Declaration declaration = instat.envelope().declaration();

        if (declaration.declarationId() != null && !declaration.declarationId().matches("\\d{6}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/declarationId", "must be 6 digits"));
        }
        if (declaration.referencePeriod() != null && !declaration.referencePeriod().matches("20\\d{2}-\\d{2}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/referencePeriod", "must match yyyy-MM"));
        }
        if (declaration.psiId() != null && !declaration.psiId().isBlank() && !VatKey.isValid(declaration.psiId())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/psiId", "must contain a valid French VAT key"));
        }
        if (declaration.functionCode() != null && !"O".equals(declaration.functionCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/functionCode", "must be O"));
        }
        if (declaration.declarationTypeCode() != null && !DECLARATION_TYPES.contains(declaration.declarationTypeCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/declarationTypeCode", "must be 1, 4, or 5"));
        }
        if (declaration.flowCode() != null && !FLOW_CODES.contains(declaration.flowCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/flowCode", "must be A or D"));
        }
        if (declaration.currencyCode() != null && !"EUR".equals(declaration.currencyCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/currencyCode", "must be EUR"));
        }
        if (declaration.itemNumber() != null && !declaration.itemNumber().matches("\\d{1,6}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/itemNumber", "must be between 1 and 6 digits"));
        }
        if (declaration.partnerId() != null && !declaration.partnerId().isBlank() && !declaration.partnerId().matches("^[A-Z]{2}[A-Za-z0-9]+$")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/partnerId", "must be ISO code + VAT identifier"));
        }
        if (declaration.countryOfOriginCode() != null && !declaration.countryOfOriginCode().isBlank() && !CountryCodes.isValid(declaration.countryOfOriginCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/countryOfOriginCode", "must be a valid ISO country code"));
        }
        if (declaration.msConsDestCode() != null && !declaration.msConsDestCode().isBlank() && !CountryCodes.isValid(declaration.msConsDestCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/msConsDestCode", "must be a valid ISO country code"));
        }
        if (declaration.invoicedAmount() != null && !declaration.invoicedAmount().matches("\\d{1,11}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/invoicedAmount", "must be between 1 and 11 digits"));
        }
        if (declaration.netMass() != null && !declaration.netMass().matches("\\d{1,10}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/netMass", "must be between 0 and 10 digits"));
        }
        if (declaration.quantityInSU() != null && !declaration.quantityInSU().matches("\\d{1,10}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/quantityInSU", "must be between 1 and 10 digits"));
        }
        if (declaration.modeOfTransportCode() != null && !declaration.modeOfTransportCode().matches("[1-589]")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/modeOfTransportCode", "must be one of 1,2,3,4,5,7,8,9"));
        }
        if (declaration.regionCode() != null && !declaration.regionCode().matches("(0[1-9]|[1-9][0-9]|2[AB])")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/declaration/regionCode", "must be a valid region code"));
        }

        return findings;
    }
}
