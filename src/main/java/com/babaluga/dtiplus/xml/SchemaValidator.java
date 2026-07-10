package com.babaluga.dtiplus.xml;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class SchemaValidator {
    public List<String> validate(Document document, InputStream schemaStream) throws IOException {
        if (schemaStream == null) {
            return List.of("Schema resource is not available");
        }

        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        try {
            Schema schema = factory.newSchema(new javax.xml.transform.stream.StreamSource(schemaStream));
            Validator validator = schema.newValidator();
            validator.validate(new DOMSource(document));
            return List.of();
        } catch (SAXException e) {
            return List.of(e.getMessage());
        } finally {
            schemaStream.close();
        }
    }
}
