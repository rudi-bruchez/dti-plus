# DTI Plus Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a Java 21 Maven CLI that validates DTI+ XML files against the spec, emits human-readable findings, and exits with the required status codes.

**Architecture:** The implementation follows a pipeline from CLI entrypoint to XML loading, XSD validation, DOM-to-model mapping, semantic validation rules, and report printing. The design keeps each stage isolated so it can be tested independently and composed in one end-to-end flow.

**Tech Stack:** Java 21, Maven, JUnit 5, maven-shade, JAXP (JDK XML/XSD), no runtime dependencies.

## Global Constraints

- Build with Maven and Java 21.
- Produce an executable fat jar via `maven-shade`.
- Use JAXP from the JDK for XML/XSD parsing and validation.
- Use JUnit 5 for tests.
- Implement the XSD structure and all §3.3.3 semantic controls from the spec.
- Emit human-readable output with one finding per line and exit codes `0`, `1`, `2`, `3`.
- Keep the CN8 nomenclature in a resource file under `src/main/resources` and document its source/update procedure.

---

### Task 1: Scaffold the Maven project and package layout

**Files:**
- Create: `pom.xml`
- Create: `src/main/java/com/babaluga/dtiplus/Main.java`
- Create: `src/main/java/com/babaluga/dtiplus/cli/Cli.java`
- Create: `src/main/resources/instat.xsd`
- Create: `src/main/resources/cn8/cn8-codes.txt`
- Create: `src/main/resources/cn8/README.md`
- Create: `src/test/resources/valide.xml`
- Create: `src/test/resources/invalide-date.xml`
- Create: `src/test/resources/invalide-enum.xml`
- Create: `src/test/resources/invalide-tva.xml`
- Create: `src/test/resources/invalide-cn8.xml`
- Create: `src/test/resources/invalide-doublon.xml`
- Create: `src/test/resources/malformed.xml`

**Interfaces:**
- Consumes: none.
- Produces: a runnable Maven project with a basic CLI entrypoint and resource files so later tasks can compile and run.

- [ ] **Step 1: Write the failing test**

```java
// src/test/java/com/babaluga/dtiplus/MainTest.java
package com.babaluga.dtiplus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @Test
    void mainClassExists() {
        assertTrue(Class.forName("com.babaluga.dtiplus.Main") != null);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -q -Dtest=MainTest test`
Expected: FAIL because `Main` does not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
// src/main/java/com/babaluga/dtiplus/Main.java
package com.babaluga.dtiplus;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.exit(0);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -q -Dtest=MainTest test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add pom.xml src/main/java/com/babaluga/dtiplus/Main.java src/test/java/com/babaluga/dtiplus/MainTest.java
git commit -m "chore: scaffold maven cli project"
```

---

### Task 2: Implement the core model and finding types

**Files:**
- Create: `src/main/java/com/babaluga/dtiplus/model/Instat.java`
- Create: `src/main/java/com/babaluga/dtiplus/model/Envelope.java`
- Create: `src/main/java/com/babaluga/dtiplus/model/Party.java`
- Create: `src/main/java/com/babaluga/dtiplus/model/DateTimeInfo.java`
- Create: `src/main/java/com/babaluga/dtiplus/model/Declaration.java`
- Create: `src/main/java/com/babaluga/dtiplus/model/Item.java`
- Create: `src/main/java/com/babaluga/dtiplus/model/Cn8.java`
- Create: `src/main/java/com/babaluga/dtiplus/model/NatureOfTransaction.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/Finding.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/Severity.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/Rule.java`

**Interfaces:**
- Consumes: none.
- Produces: immutable domain objects and finding types used by the mapping and validation layers.

- [ ] **Step 1: Write the failing test**

```java
// src/test/java/com/babaluga/dtiplus/model/ModelTest.java
package com.babaluga.dtiplus.model;

import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelTest {
    @Test
    void findingStoresSeverityAndMessage() {
        Finding finding = new Finding(Severity.ERROR, "Envelope/envelopeId", "too long");
        assertEquals(Severity.ERROR, finding.severity());
        assertEquals("Envelope/envelopeId", finding.path());
        assertEquals("too long", finding.message());
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -q -Dtest=ModelTest test`
Expected: FAIL because the classes do not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
// src/main/java/com/babaluga/dtiplus/validation/Severity.java
package com.babaluga.dtiplus.validation;

public enum Severity { ERROR, WARNING }
```

```java
// src/main/java/com/babaluga/dtiplus/validation/Finding.java
package com.babaluga.dtiplus.validation;

public record Finding(Severity severity, String path, String message) {}
```

```java
// src/main/java/com/babaluga/dtiplus/validation/Rule.java
package com.babaluga.dtiplus.validation;

public interface Rule {
    java.util.List<Finding> validate(Object model);
}
```

```java
// src/main/java/com/babaluga/dtiplus/model/Party.java
package com.babaluga.dtiplus.model;

public record Party(
    String partyType,
    String partyRole,
    String partyId,
    String partyName,
    String softwareUsed
) {}
```

```java
// src/main/java/com/babaluga/dtiplus/model/DateTimeInfo.java
package com.babaluga.dtiplus.model;

public record DateTimeInfo(String date, String time) {}
```

```java
// src/main/java/com/babaluga/dtiplus/model/Declaration.java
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
) {}
```

```java
// src/main/java/com/babaluga/dtiplus/model/Cn8.java
package com.babaluga.dtiplus.model;

public record Cn8(String cn8Code, String suCode, String additionalGoodsCode) {}
```

```java
// src/main/java/com/babaluga/dtiplus/model/NatureOfTransaction.java
package com.babaluga.dtiplus.model;

public record NatureOfTransaction(String aCode, String bCode) {}
```

```java
// src/main/java/com/babaluga/dtiplus/model/Item.java
package com.babaluga.dtiplus.model;

public record Item(String itemNumber) {}
```

```java
// src/main/java/com/babaluga/dtiplus/model/Envelope.java
package com.babaluga.dtiplus.model;

public record Envelope(String envelopeId, DateTimeInfo dateTimeInfo, Party party, Declaration declaration) {}
```

```java
// src/main/java/com/babaluga/dtiplus/model/Instat.java
package com.babaluga.dtiplus.model;

public record Instat(Envelope envelope, java.util.List<Item> items) {}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -q -Dtest=ModelTest test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/babaluga/dtiplus/model src/main/java/com/babaluga/dtiplus/validation src/test/java/com/babaluga/dtiplus/model/ModelTest.java
git commit -m "feat: add validation model types"
```

---

### Task 3: Implement XML loading, XSD validation, and mapping

**Files:**
- Create: `src/main/java/com/babaluga/dtiplus/xml/XmlLoader.java`
- Create: `src/main/java/com/babaluga/dtiplus/xml/SchemaValidator.java`
- Create: `src/main/java/com/babaluga/dtiplus/xml/InstatMapper.java`
- Modify: `src/main/java/com/babaluga/dtiplus/Main.java`

**Interfaces:**
- Consumes: a file path string.
- Produces: a parsed DOM, structural findings, and a mapped `Instat` model.

- [ ] **Step 1: Write the failing test**

```java
// src/test/java/com/babaluga/dtiplus/xml/XmlPipelineTest.java
package com.babaluga.dtiplus.xml;

import com.babaluga.dtiplus.model.Instat;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class XmlPipelineTest {
    @Test
    void loadsAndMapsValidXml() throws Exception {
        XmlLoader loader = new XmlLoader();
        SchemaValidator validator = new SchemaValidator();
        InstatMapper mapper = new InstatMapper();

        Path path = Path.of("src/test/resources/valide.xml");
        var document = loader.load(path);
        var structural = validator.validate(document);
        Instat model = mapper.map(document);

        assertNotNull(document);
        assertNotNull(model);
        assertNotNull(structural);
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -q -Dtest=XmlPipelineTest test`
Expected: FAIL because the XML pipeline classes do not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
// src/main/java/com/babaluga/dtiplus/xml/XmlLoader.java
package com.babaluga.dtiplus.xml;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class XmlLoader {
    public Document load(Path path) throws IOException, ParserConfigurationException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setNamespaceAware(true);

        var builder = factory.newDocumentBuilder();
        try (var inputStream = Files.newInputStream(path)) {
            return builder.parse(new InputSource(inputStream));
        }
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/xml/SchemaValidator.java
package com.babaluga.dtiplus.xml;

import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class SchemaValidator {
    public List<Finding> validate(Document document) {
        List<Finding> findings = new ArrayList<>();
        try (InputStream xsdStream = getClass().getResourceAsStream("/instat.xsd")) {
            if (xsdStream == null) {
                findings.add(new Finding(Severity.ERROR, "Schema", "embedded XSD not found"));
                return findings;
            }
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new StreamSource(xsdStream));
            Validator validator = schema.newValidator();
            validator.validate(new javax.xml.transform.dom.DOMSource(document));
        } catch (SAXException | IOException e) {
            findings.add(new Finding(Severity.ERROR, "XML", e.getMessage()));
        }
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/xml/InstatMapper.java
package com.babaluga.dtiplus.xml;

import com.babaluga.dtiplus.model.*;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.util.ArrayList;
import java.util.List;

public class InstatMapper {
    public Instat map(Document document) {
        Element root = document.getDocumentElement();
        Element envelope = findChild(root, "Envelope");
        Element declaration = findChild(envelope, "Declaration");
        Element party = findChild(envelope, "Party");
        Element dateTime = findChild(envelope, "DateTime");

        Party mappedParty = new Party(
            getAttribute(party, "partyType"),
            getAttribute(party, "partyRole"),
            getText(findChild(party, "partyId")),
            getText(findChild(party, "partyName")),
            getText(findChild(party, "softwareUsed"))
        );

        DateTimeInfo mappedDateTime = new DateTimeInfo(
            getText(findChild(dateTime, "date")),
            getText(findChild(dateTime, "time"))
        );

        Declaration mappedDeclaration = new Declaration(
            getText(findChild(declaration, "declarationId")),
            getText(findChild(declaration, "referencePeriod")),
            getText(findChild(declaration, "PSIId")),
            getText(findChild(declaration, "functionCode")),
            getText(findChild(declaration, "declarationTypeCode")),
            getText(findChild(declaration, "flowCode")),
            getText(findChild(declaration, "currencyCode")),
            getText(findChild(declaration, "invoicedNumber")),
            getText(findChild(declaration, "statisticalProcedureCode")),
            getText(findChild(declaration, "partnerId")),
            getText(findChild(declaration, "invoicedAmount")),
            getText(findChild(declaration, "modeOfTransportCode")),
            getText(findChild(declaration, "regionCode")),
            getText(findChild(declaration, "countryOfOriginCode")),
            getText(findChild(declaration, "MSConsDestCode")),
            getText(findChild(declaration, "netMass")),
            getText(findChild(declaration, "quantityInSU")),
            getText(findChild(declaration, "itemNumber")),
            null,
            null
        );

        List<Item> items = new ArrayList<>();
        NodeList itemNodes = declaration.getElementsByTagName("Item");
        for (int i = 0; i < itemNodes.getLength(); i++) {
            Element itemElement = (Element) itemNodes.item(i);
            items.add(new Item(getText(findChild(itemElement, "itemNumber"))));
        }

        Envelope envelopeModel = new Envelope(
            getText(findChild(envelope, "envelopeId")),
            mappedDateTime,
            mappedParty,
            mappedDeclaration
        );

        return new Instat(envelopeModel, items);
    }

    private Element findChild(Element parent, String tagName) {
        if (parent == null) {
            return null;
        }
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element child && tagName.equals(child.getTagName())) {
                return child;
            }
        }
        return null;
    }

    private String getText(Element element) {
        if (element == null) {
            return null;
        }
        return element.getTextContent().trim();
    }

    private String getAttribute(Element element, String attrName) {
        if (element == null) {
            return null;
        }
        return element.getAttribute(attrName);
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -q -Dtest=XmlPipelineTest test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/babaluga/dtiplus/xml src/main/java/com/babaluga/dtiplus/Main.java src/test/java/com/babaluga/dtiplus/xml/XmlPipelineTest.java
git commit -m "feat: add xml loading and schema validation"
```

---

### Task 4: Implement reference helpers and CN8 handling

**Files:**
- Create: `src/main/java/com/babaluga/dtiplus/reference/NomenclatureRepository.java`
- Create: `src/main/java/com/babaluga/dtiplus/reference/CountryCodes.java`
- Create: `src/main/java/com/babaluga/dtiplus/reference/VatKey.java`

**Interfaces:**
- Consumes: resource files and input strings.
- Produces: reusable helpers for country codes, VAT key validation, and CN8 reference lookup.

- [ ] **Step 1: Write the failing test**

```java
// src/test/java/com/babaluga/dtiplus/reference/ReferenceHelpersTest.java
package com.babaluga.dtiplus.reference;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ReferenceHelpersTest {
    @Test
    void validatesVatKeys() {
        assertTrue(VatKey.isValid("FR12345678901"));
        assertFalse(VatKey.isValid("FR12345678902"));
    }

    @Test
    void recognizesIsoCountries() {
        assertTrue(CountryCodes.isValid("FR"));
        assertFalse(CountryCodes.isValid("ZZ"));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -q -Dtest=ReferenceHelpersTest test`
Expected: FAIL because the helpers do not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
// src/main/java/com/babaluga/dtiplus/reference/CountryCodes.java
package com.babaluga.dtiplus.reference;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class CountryCodes {
    private static final Set<String> ISO_CODES = java.util.Arrays.stream(Locale.getISOCountries())
        .map(String::toUpperCase)
        .collect(Collectors.toSet());

    private CountryCodes() {}

    public static boolean isValid(String code) {
        return code != null && ISO_CODES.contains(code.toUpperCase(Locale.ROOT));
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/reference/VatKey.java
package com.babaluga.dtiplus.reference;

public final class VatKey {
    private VatKey() {}

    public static boolean isValid(String value) {
        if (value == null || value.length() < 2 || !value.startsWith("FR")) {
            return false;
        }
        String digits = value.substring(2);
        if (digits.length() != 11) {
            return false;
        }
        try {
            long siren = Long.parseLong(digits.substring(0, 9));
            int key = Integer.parseInt(digits.substring(9));
            long computed = (12 + 3 * (siren % 97)) % 97;
            return key == computed;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/reference/NomenclatureRepository.java
package com.babaluga.dtiplus.reference;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class NomenclatureRepository {
    private final Set<String> codes;

    public NomenclatureRepository() {
        this.codes = load();
    }

    public boolean contains(String code) {
        return code != null && codes.contains(code);
    }

    public boolean isAvailable() {
        return !codes.isEmpty();
    }

    private Set<String> load() {
        try (InputStream stream = getClass().getResourceAsStream("/cn8/cn8-codes.txt")) {
            if (stream == null) {
                return new HashSet<>();
            }
            String content = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            return Arrays.stream(content.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toCollection(HashSet::new));
        } catch (IOException e) {
            return new HashSet<>();
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -q -Dtest=ReferenceHelpersTest test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/babaluga/dtiplus/reference src/test/java/com/babaluga/dtiplus/reference/ReferenceHelpersTest.java
git commit -m "feat: add reference helpers"
```

---

### Task 5: Implement the semantic validator and reporting

**Files:**
- Create: `src/main/java/com/babaluga/dtiplus/validation/Validator.java`
- Create: `src/main/java/com/babaluga/dtiplus/report/ReportPrinter.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/rules/EnvelopeIdRule.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/rules/DateRule.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/rules/TimeRule.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/rules/PartyRule.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/rules/DeclarationRule.java`
- Create: `src/main/java/com/babaluga/dtiplus/validation/rules/ItemRule.java`

**Interfaces:**
- Consumes: a mapped `Instat` model plus the reference helpers.
- Produces: a list of findings and a printable report.

- [ ] **Step 1: Write the failing test**

```java
// src/test/java/com/babaluga/dtiplus/validation/ValidatorTest.java
package com.babaluga.dtiplus.validation;

import com.babaluga.dtiplus.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidatorTest {
    @Test
    void flagsInvalidEnvelopeId() {
        Instat instat = new Instat(
            new Envelope("ABCDE", null, null, null),
            java.util.List.of()
        );
        Validator validator = new Validator();
        var findings = validator.validate(instat);
        assertFalse(findings.isEmpty());
    }

    @Test
    void acceptsValidEnvelopeId() {
        Instat instat = new Instat(
            new Envelope("A12", null, null, null),
            java.util.List.of()
        );
        Validator validator = new Validator();
        var findings = validator.validate(instat);
        assertTrue(findings.stream().noneMatch(f -> f.path().equals("Envelope/envelopeId")));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -q -Dtest=ValidatorTest test`
Expected: FAIL because the validator classes do not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
// src/main/java/com/babaluga/dtiplus/validation/Validator.java
package com.babaluga.dtiplus.validation;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.reference.NomenclatureRepository;
import com.babaluga.dtiplus.validation.rules.*;

import java.util.ArrayList;
import java.util.List;

public class Validator {
    private final NomenclatureRepository nomenclatureRepository = new NomenclatureRepository();

    public List<Finding> validate(Instat instat) {
        List<Finding> findings = new ArrayList<>();
        findings.addAll(new EnvelopeIdRule().validate(instat));
        findings.addAll(new DateRule().validate(instat));
        findings.addAll(new TimeRule().validate(instat));
        findings.addAll(new PartyRule().validate(instat));
        findings.addAll(new DeclarationRule().validate(instat, nomenclatureRepository));
        findings.addAll(new ItemRule().validate(instat));
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/validation/rules/EnvelopeIdRule.java
package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class EnvelopeIdRule {
    public List<Finding> validate(Instat instat) {
        List<Finding> findings = new ArrayList<>();
        if (instat == null || instat.envelope() == null || instat.envelope().envelopeId() == null) {
            return findings;
        }
        String envelopeId = instat.envelope().envelopeId();
        if (!envelopeId.matches("[A-Za-z0-9]{1,4}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/envelopeId", "length 5 > 4 characters maximum"));
        }
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/validation/rules/DateRule.java
package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class DateRule {
    public List<Finding> validate(Instat instat) {
        List<Finding> findings = new ArrayList<>();
        if (instat == null || instat.envelope() == null || instat.envelope().dateTimeInfo() == null) {
            return findings;
        }
        String date = instat.envelope().dateTimeInfo().date();
        if (date == null) {
            return findings;
        }
        if (!date.matches("20\\d{2}-\\d{2}-\\d{2}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/DateTime/date", "invalid format"));
        }
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/validation/rules/TimeRule.java
package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class TimeRule {
    public List<Finding> validate(Instat instat) {
        List<Finding> findings = new ArrayList<>();
        if (instat == null || instat.envelope() == null || instat.envelope().dateTimeInfo() == null) {
            return findings;
        }
        String time = instat.envelope().dateTimeInfo().time();
        if (time == null) {
            return findings;
        }
        if (!time.matches("\\d{2}:\\d{2}:\\d{2}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/DateTime/time", "invalid format"));
        }
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/validation/rules/PartyRule.java
package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class PartyRule {
    public List<Finding> validate(Instat instat) {
        List<Finding> findings = new ArrayList<>();
        if (instat == null || instat.envelope() == null || instat.envelope().party() == null) {
            return findings;
        }
        var party = instat.envelope().party();
        if (party.partyType() != null && !List.of("PSI", "TDP").contains(party.partyType())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Party@partyType", "invalid value"));
        }
        if (party.partyRole() != null && !List.of("sender", "PSI").contains(party.partyRole())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Party@partyRole", "invalid value"));
        }
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/validation/rules/DeclarationRule.java
package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.reference.NomenclatureRepository;
import com.babaluga.dtiplus.reference.VatKey;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class DeclarationRule {
    public List<Finding> validate(Instat instat, NomenclatureRepository nomenclatureRepository) {
        List<Finding> findings = new ArrayList<>();
        if (instat == null || instat.envelope() == null || instat.envelope().declaration() == null) {
            return findings;
        }
        var declaration = instat.envelope().declaration();
        if (declaration.partyId() != null && !declaration.partyId().matches("FR\\d{2}\\d{9}\\d{5}")) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Party/partyId", "invalid format"));
        }
        if (declaration.partyId() != null && declaration.partyId().length() == 18 && declaration.partyId().substring(14).equals("     ")) {
            findings.add(new Finding(Severity.WARNING, "Envelope/Party/partyId", "last 5 chars blank"));
        }
        if (declaration.psiId() != null && !VatKey.isValid(declaration.psiId())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Declaration/PSIId", "invalid VAT key"));
        }
        if (declaration.functionCode() != null && !"O".equals(declaration.functionCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Declaration/functionCode", "must be O"));
        }
        if (declaration.declarationTypeCode() != null && !List.of("1", "4", "5").contains(declaration.declarationTypeCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Declaration/declarationTypeCode", "invalid value"));
        }
        if (declaration.flowCode() != null && !List.of("A", "D").contains(declaration.flowCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Declaration/flowCode", "invalid value"));
        }
        if (declaration.currencyCode() != null && !"EUR".equals(declaration.currencyCode())) {
            findings.add(new Finding(Severity.ERROR, "Envelope/Declaration/currencyCode", "must be EUR"));
        }
        if (declaration.cn8() != null && declaration.cn8().cn8Code() != null) {
            if (!nomenclatureRepository.isAvailable()) {
                findings.add(new Finding(Severity.WARNING, "Envelope/Declaration/CN8/CN8Code", "nomenclature non vérifiée (référentiel absent)"));
            } else if (!nomenclatureRepository.contains(declaration.cn8().cn8Code())) {
                findings.add(new Finding(Severity.ERROR, "Envelope/Declaration/CN8/CN8Code", "unknown CN8 code"));
            }
        }
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/validation/rules/ItemRule.java
package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.ArrayList;
import java.util.List;

public class ItemRule {
    public List<Finding> validate(Instat instat) {
        List<Finding> findings = new ArrayList<>();
        if (instat == null || instat.items() == null) {
            return findings;
        }
        for (Item item : instat.items()) {
            if (item.itemNumber() != null && !item.itemNumber().matches("\\d{1,6}")) {
                findings.add(new Finding(Severity.ERROR, "Envelope/Declaration/Item/itemNumber", "invalid item number"));
            }
        }
        return findings;
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/report/ReportPrinter.java
package com.babaluga.dtiplus.report;

import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.List;

public class ReportPrinter {
    public String print(List<Finding> findings) {
        StringBuilder builder = new StringBuilder();
        boolean hasErrors = findings.stream().anyMatch(f -> f.severity() == Severity.ERROR);
        for (Finding finding : findings) {
            builder.append(finding.severity() == Severity.ERROR ? "ERREUR" : "AVERTISSEMENT")
                .append("   ")
                .append(finding.path())
                .append(" : ")
                .append(finding.message())
                .append(System.lineSeparator());
        }
        if (!hasErrors) {
            builder.append("OK");
        }
        return builder.toString();
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -q -Dtest=ValidatorTest test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/babaluga/dtiplus/validation src/main/java/com/babaluga/dtiplus/report src/test/java/com/babaluga/dtiplus/validation/ValidatorTest.java
git commit -m "feat: add semantic validator and report printer"
```

---

### Task 6: Wire the CLI, exit codes, and end-to-end behavior

**Files:**
- Modify: `src/main/java/com/babaluga/dtiplus/Main.java`
- Create: `src/main/java/com/babaluga/dtiplus/cli/Cli.java`
- Create: `src/test/java/com/babaluga/dtiplus/cli/CliTest.java`

**Interfaces:**
- Consumes: CLI arguments and filesystem state.
- Produces: process exit codes and report text via the main entrypoint.

- [ ] **Step 1: Write the failing test**

```java
// src/test/java/com/babaluga/dtiplus/cli/CliTest.java
package com.babaluga.dtiplus.cli;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CliTest {
    @Test
    void returnsExitCodeTwoForMissingFile() {
        Cli cli = new Cli();
        assertEquals(2, cli.run(new String[]{"missing.xml"}));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -q -Dtest=CliTest test`
Expected: FAIL because `Cli` does not exist yet.

- [ ] **Step 3: Write minimal implementation**

```java
// src/main/java/com/babaluga/dtiplus/cli/Cli.java
package com.babaluga.dtiplus.cli;

import com.babaluga.dtiplus.report.ReportPrinter;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Validator;
import com.babaluga.dtiplus.xml.InstatMapper;
import com.babaluga.dtiplus.xml.SchemaValidator;
import com.babaluga.dtiplus.xml.XmlLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Cli {
    public int run(String[] args) {
        if (args == null || args.length != 1) {
            return 1;
        }
        Path path = Path.of(args[0]);
        if (!Files.exists(path)) {
            return 2;
        }
        try {
            var document = new XmlLoader().load(path);
            List<Finding> structuralFindings = new SchemaValidator().validate(document);
            var instat = new InstatMapper().map(document);
            List<Finding> findings = new ArrayList<>(structuralFindings);
            findings.addAll(new Validator().validate(instat));
            System.out.print(new ReportPrinter().print(findings));
            return findings.stream().anyMatch(f -> f.severity() == com.babaluga.dtiplus.validation.Severity.ERROR) ? 1 : 0;
        } catch (Exception e) {
            System.out.println("ERREUR   XML : " + e.getMessage());
            return 1;
        }
    }
}
```

```java
// src/main/java/com/babaluga/dtiplus/Main.java
package com.babaluga.dtiplus;

import com.babaluga.dtiplus.cli.Cli;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.exit(new Cli().run(args));
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -q -Dtest=CliTest test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/babaluga/dtiplus/Main.java src/main/java/com/babaluga/dtiplus/cli/Cli.java src/test/java/com/babaluga/dtiplus/cli/CliTest.java
git commit -m "feat: wire cli and exit codes"
```

---

### Task 7: Add fixtures, broaden validation rules, and complete the spec coverage

**Files:**
- Modify: `src/main/resources/instat.xsd`
- Modify: `src/main/resources/cn8/cn8-codes.txt`
- Create: `src/test/java/com/babaluga/dtiplus/integration/EndToEndTest.java`
- Modify: existing rule classes to implement the broader spec behavior

**Interfaces:**
- Consumes: the previously implemented pipeline.
- Produces: fixtures and rule implementations that cover the spec’s controlled cases.

- [ ] **Step 1: Write the failing test**

```java
// src/test/java/com/babaluga/dtiplus/integration/EndToEndTest.java
package com.babaluga.dtiplus.integration;

import com.babaluga.dtiplus.cli.Cli;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EndToEndTest {
    @Test
    void validatesKnownFixture() {
        Cli cli = new Cli();
        assertEquals(0, cli.run(new String[]{"src/test/resources/valide.xml"}));
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `mvn -q -Dtest=EndToEndTest test`
Expected: FAIL because the fixtures and full rule set are not yet implemented.

- [ ] **Step 3: Write minimal implementation**

- Add a minimal XSD to support the fixture and structural validation.
- Add a sample valid XML fixture under `src/test/resources/valide.xml`.
- Add the remaining rule logic for:
  - date/calendar validation,
  - `referencePeriod` format,
  - `declarationId` uniqueness by `referencePeriod`,
  - range checks for numeric values,
  - `partnerId` pattern,
  - `countryOfOriginCode` warning on `flowCode=D`,
  - `regionCode` warning for `2A/2B`,
  - `natureOfTransaction*` and transport code handling.

- [ ] **Step 4: Run test to verify it passes**

Run: `mvn -q test`
Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add src/main/resources src/test/resources src/test/java/com/babaluga/dtiplus/integration/EndToEndTest.java
git commit -m "test: add fixtures and end-to-end coverage"
```

---

### Task 8: Document the implementation and CN8 update procedure

**Files:**
- Modify: `README.md`
- Modify: `src/main/resources/cn8/README.md`
- Create: `specs/YYYY-MM-DD-dti-plus-design.md`

**Interfaces:**
- Consumes: the implemented product.
- Produces: repository documentation for usage and CN8 maintenance.

- [ ] **Step 1: Write the failing test**

No test required; this task is documentation and verification.

- [ ] **Step 2: Run the build and manual verification**

Run: `mvn -q package && java -jar target/dti-plus.jar src/test/resources/valide.xml`
Expected: the jar builds and the CLI prints the report and exits successfully.

- [ ] **Step 3: Write documentation**

- Update `README.md` with build and usage instructions.
- Expand `src/main/resources/cn8/README.md` with the official source and annual update procedure.
- Create `specs/YYYY-MM-DD-dti-plus-design.md` summarizing the chosen architecture and implementation decisions.

- [ ] **Step 4: Commit**

```bash
git add README.md src/main/resources/cn8/README.md specs/YYYY-MM-DD-dti-plus-design.md
git commit -m "docs: add usage and cn8 maintenance docs"
```
