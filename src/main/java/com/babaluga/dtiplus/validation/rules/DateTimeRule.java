package com.babaluga.dtiplus.validation.rules;

import com.babaluga.dtiplus.model.DateTimeInfo;
import com.babaluga.dtiplus.model.Instat;
import com.babaluga.dtiplus.validation.Finding;
import com.babaluga.dtiplus.validation.Rule;
import com.babaluga.dtiplus.validation.Severity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class DateTimeRule implements Rule {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public List<Finding> validate(Object model) {
        if (!(model instanceof Instat instat) || instat.envelope() == null || instat.envelope().dateTimeInfo() == null) {
            return List.of();
        }

        List<Finding> findings = new ArrayList<>();
        DateTimeInfo info = instat.envelope().dateTimeInfo();

        if (info.date() != null) {
            try {
                LocalDate.parse(info.date(), DATE_FORMATTER);
            } catch (DateTimeParseException ex) {
                findings.add(new Finding(Severity.ERROR, "Envelope/dateTimeInfo/date", "must be a valid yyyy-MM-dd date"));
            }
        }

        if (info.time() != null) {
            try {
                TIME_FORMATTER.parse(info.time());
            } catch (DateTimeParseException ex) {
                findings.add(new Finding(Severity.ERROR, "Envelope/dateTimeInfo/time", "must be a valid HH:mm:ss time"));
            }
        }

        return findings;
    }
}
