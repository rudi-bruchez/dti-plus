package com.babaluga.dtiplus.report;

import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Severity;

import java.util.List;

public class ReportPrinter {
    public void print(List<Finding> findings) {
        if (findings == null || findings.isEmpty()) {
            System.out.println("OK");
            return;
        }

        for (Finding finding : findings) {
            String label = finding.severity() == Severity.ERROR ? "ERREUR" : "AVERTISSEMENT";
            System.out.println(label + "   " + finding.path() + " : " + finding.message());
        }
    }

    public int exitCode(List<Finding> findings) {
        if (findings == null) {
            return 0;
        }
        return findings.stream().anyMatch(finding -> finding.severity() == Severity.ERROR) ? 1 : 0;
    }
}
