package com.babaluga.dtiplus.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliTest {
    @Test
    void missingFileReturnsExitCodeTwo() {
        Cli cli = new Cli();
        assertEquals(2, cli.run(new String[]{"missing.xml"}));
    }

    @Test
    void invalidPathReturnsExitCodeTwo() {
        Cli cli = new Cli();
        assertEquals(2, cli.run(new String[]{"\0bad"}));
    }

    @Test
    void validFileReturnsExitCodeZero() {
        Cli cli = new Cli();
        assertEquals(0, cli.run(new String[]{"src/test/resources/valide.xml"}));
    }

    @Test
    void invalidStructureReportsSchemaErrorsOnly() {
        Cli cli = new Cli();
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            assertEquals(1, cli.run(new String[]{"src/test/resources/invalid-structure.xml"}));
        } finally {
            System.setOut(originalOut);
        }

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("ERREUR"));
        assertFalse(text.contains("Envelope/envelopeId"));
    }
}
