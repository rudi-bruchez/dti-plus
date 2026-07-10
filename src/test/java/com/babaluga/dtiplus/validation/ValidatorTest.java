package com.babaluga.dtiplus.validation;

import com.babaluga.dtiplus.model.Cn8;
import com.babaluga.dtiplus.model.DateTimeInfo;
import com.babaluga.dtiplus.model.Declaration;
import com.babaluga.dtiplus.model.Envelope;
import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.model.Item;
import com.babaluga.dtiplus.model.Party;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {
    @Test
    void detectsFormatAndEnumErrors() {
        Instat model = new Instat(
                new Envelope(
                        "ABCDE",
                        new DateTimeInfo("2024-99-99", "25:00:00"),
                        new Party("INVALID", "unknown", "FR12345678901", "TESTPARTY", "DTI_PLUS"),
                        new Declaration(
                                "12345",
                                "2024-99",
                                "FR12345678901",
                                "X",
                                "9",
                                "Z",
                                "USD",
                                "INV-001",
                                "abc",
                                "FR12345678901",
                                "0",
                                "9",
                                "99",
                                "ZZ",
                                "FR",
                                "ZZ",
                                "-1",
                                "0",
                                new Cn8("00000000", "SU", "9"),
                                null
                        )
                ),
                List.of(new Item("0"))
        );

        List<Finding> findings = new Validator().validate(model);

        assertTrue(findings.stream().anyMatch(f -> f.path().equals("Envelope/envelopeId") && f.severity() == Severity.ERROR));
        assertTrue(findings.stream().anyMatch(f -> f.path().equals("Envelope/dateTimeInfo/date") && f.severity() == Severity.ERROR));
        assertTrue(findings.stream().anyMatch(f -> f.path().equals("Envelope/party/partyType") && f.severity() == Severity.ERROR));
    }
}
