package com.babaluga.dtiplus.cli;

import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.report.ReportPrinter;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;
import com.babaluga.dtiplus.validation.Validator;
import com.babaluga.dtiplus.xml.InstatMapper;
import com.babaluga.dtiplus.xml.SchemaValidator;
import com.babaluga.dtiplus.xml.XmlLoader;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Cli {
    private final XmlLoader xmlLoader = new XmlLoader();
    private final SchemaValidator schemaValidator = new SchemaValidator();
    private final InstatMapper mapper = new InstatMapper();
    private final Validator validator = new Validator();
    private final ReportPrinter reportPrinter = new ReportPrinter();

    public int run(String[] args) {
        if (args == null || args.length != 1) {
            return 2;
        }

        try {
            Path path = Path.of(args[0]);
            if (!Files.isRegularFile(path)) {
                return 2;
            }

            try {
                Document document = xmlLoader.load(path);
                try (InputStream schemaStream = getClass().getResourceAsStream("/instat.xsd")) {
                    if (schemaStream == null) {
                        System.out.println("ERREUR   XML/schema : embedded XSD is missing");
                        return 3;
                    }

                    List<Finding> findings = new ArrayList<>();
                    List<String> structuralErrors = schemaValidator.validate(document, schemaStream);
                    for (String error : structuralErrors) {
                        findings.add(new Finding(Severity.ERROR, "XML/schema", error));
                    }

                    if (!structuralErrors.isEmpty()) {
                        reportPrinter.print(findings);
                        return reportPrinter.exitCode(findings);
                    }

                    Instat model = mapper.map(document);
                    findings.addAll(validator.validate(model));
                    reportPrinter.print(findings);
                    return reportPrinter.exitCode(findings);
                }
            } catch (IOException | ParserConfigurationException | SAXException e) {
                System.out.println("ERREUR   XML : " + e.getMessage());
                return 1;
            }
        } catch (InvalidPathException e) {
            return 2;
        } catch (RuntimeException e) {
            System.out.println("ERREUR   CLI : " + e.getMessage());
            return 3;
        }
    }
}
