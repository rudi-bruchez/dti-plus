package com.babaluga.dtiplus.xml;

import com.babaluga.dtiplus.model.DateTimeInfo;
import com.babaluga.dtiplus.model.Declaration;
import com.babaluga.dtiplus.model.Envelope;
import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.model.Item;
import com.babaluga.dtiplus.model.Party;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;

public class InstatMapper {
    public Instat map(Document document) {
        Element root = document.getDocumentElement();
        Element envelopeElement = firstChild(root, "Envelope");
        if (envelopeElement == null) {
            return new Instat(null, List.of());
        }

        Envelope envelope = mapEnvelope(envelopeElement);
        return new Instat(envelope, List.of());
    }

    private Envelope mapEnvelope(Element envelopeElement) {
        String envelopeId = textOf(envelopeElement, "EnvelopeId");
        DateTimeInfo dateTimeInfo = mapDateTimeInfo(envelopeElement);
        Party party = mapParty(envelopeElement);
        Declaration declaration = mapDeclaration(envelopeElement);
        return new Envelope(envelopeId, dateTimeInfo, party, declaration);
    }

    private DateTimeInfo mapDateTimeInfo(Element envelopeElement) {
        Element dateTimeElement = firstChild(envelopeElement, "DateTimeInfo");
        if (dateTimeElement == null) {
            return null;
        }
        return new DateTimeInfo(textOf(dateTimeElement, "Date"), textOf(dateTimeElement, "Time"));
    }

    private Party mapParty(Element envelopeElement) {
        Element partyElement = firstChild(envelopeElement, "Party");
        if (partyElement == null) {
            return null;
        }
        return new Party(
                textOf(partyElement, "PartyType"),
                textOf(partyElement, "PartyRole"),
                textOf(partyElement, "PartyId"),
                textOf(partyElement, "PartyName"),
                textOf(partyElement, "SoftwareUsed")
        );
    }

    private Declaration mapDeclaration(Element envelopeElement) {
        Element declarationElement = firstChild(envelopeElement, "Declaration");
        if (declarationElement == null) {
            return null;
        }
        return new Declaration(
                textOf(declarationElement, "DeclarationId"),
                textOf(declarationElement, "ReferencePeriod"),
                textOf(declarationElement, "PSIId"),
                textOf(declarationElement, "FunctionCode"),
                textOf(declarationElement, "DeclarationTypeCode"),
                textOf(declarationElement, "FlowCode"),
                textOf(declarationElement, "CurrencyCode"),
                textOf(declarationElement, "InvoicedNumber"),
                textOf(declarationElement, "StatisticalProcedureCode"),
                textOf(declarationElement, "PartnerId"),
                textOf(declarationElement, "InvoicedAmount"),
                textOf(declarationElement, "ModeOfTransportCode"),
                textOf(declarationElement, "RegionCode"),
                textOf(declarationElement, "CountryOfOriginCode"),
                textOf(declarationElement, "MSConsDestCode"),
                textOf(declarationElement, "NetMass"),
                textOf(declarationElement, "QuantityInSU"),
                textOf(declarationElement, "ItemNumber"),
                null,
                null
        );
    }

    private String textOf(Element parent, String tagName) {
        Element child = firstChild(parent, tagName);
        return child == null ? null : child.getTextContent().trim();
    }

    private Element firstChild(Element parent, String tagName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element element && tagName.equals(element.getTagName())) {
                return element;
            }
        }
        return null;
    }
}
