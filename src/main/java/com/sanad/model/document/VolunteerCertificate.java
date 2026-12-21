package com.sanad.model.document;

import com.sanad.model.volunteer.Assignment;
import com.sanad.model.volunteer.Volunteer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * TEMPLATE METHOD PATTERN (Concrete Class): a signed certificate of a volunteer's hours, event by event and task by task.
 */
public class VolunteerCertificate extends GeneratedDocument {
    private final Volunteer volunteer;
    private final List<Assignment> assignments;

    public VolunteerCertificate(Volunteer volunteer, List<Assignment> assignments) {
        this.volunteer = volunteer;
        this.assignments = List.copyOf(assignments);
    }

    @Override
    public String getTitle() {
        return "Certificate of volunteer service";
    }

    @Override
    protected String body() {
        StringBuilder text = new StringBuilder()
                .append(organization.getName()).append(" gratefully certifies that\n\n")
                .append("    ").append(volunteer.getName()).append("\n\n")
                .append("has given ").append(plain(volunteer.getTotalHours())).append(" hours of volunteer service:\n\n");
        for (Assignment a : assignments) {
            if (a.getHours().signum() > 0)
                text.append(String.format("    %-10s  %-30s  %6s h%n", Objects.toString(a.getDate(), ""), a.getActivity(),
                        plain(a.getHours())));
        }
        return text.append("\nIssued on ").append(LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy")))
                .append('\n').toString();
    }

    @Override
    protected boolean needsSignature() {
        return true;
    }

    private static String plain(BigDecimal hours) {
        return hours.stripTrailingZeros().toPlainString();
    }
}
