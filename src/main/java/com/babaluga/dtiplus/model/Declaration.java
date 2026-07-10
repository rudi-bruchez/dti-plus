package com.babaluga.dtiplus.model;

public record Declaration(
        String declarationId,
        String referencePeriod,
        String psiId,
        String functionCode,
        String declarationTypeCode,
        String flowCode,
        String currencyCode,
        String invoicedNumber,
        String statisticalProcedureCode,
        String partnerId,
        String invoicedAmount,
        String modeOfTransportCode,
        String regionCode,
        String countryOfOriginCode,
        String msConsDestCode,
        String netMass,
        String quantityInSU,
        String itemNumber,
        Cn8 cn8,
        NatureOfTransaction natureOfTransaction
) {
}
