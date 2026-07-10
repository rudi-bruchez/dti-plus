package com.babaluga.dtiplus.xml;

import com.babaluga.dtiplus.model.Instat;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlPipelineTest {
    @Test
    void xmlLoaderAndMapperBuildModel() throws Exception {
        Path path = Path.of("src/test/resources/valide.xml");

        XmlLoader xmlLoader = new XmlLoader();
        var document = xmlLoader.load(path);
        assertNotNull(document);

        SchemaValidator schemaValidator = new SchemaValidator();
        List<String> structuralErrors = schemaValidator.validate(document, getClass().getResourceAsStream("/instat.xsd"));
        assertTrue(structuralErrors.isEmpty(), () -> String.join(System.lineSeparator(), structuralErrors));

        Instat model = new InstatMapper().map(document);
        assertNotNull(model);
        assertEquals("ENV1", model.envelope().envelopeId());
        assertEquals("TESTPARTY", model.envelope().party().partyName());
    }
}
