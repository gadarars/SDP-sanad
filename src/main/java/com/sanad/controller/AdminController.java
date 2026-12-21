package com.sanad.controller;

import com.sanad.model.admin.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * CONTROLLER: the admin pages. Every call goes through the proxy, which refuses anyone but an admin.
 */
public class AdminController {

    private static final int LATEST = 10;

    private final AdminService service = new AdminServiceProxy(new RealAdminService());
    private final DonationController donations = new DonationController();

    public BigDecimal donatedThisMonth() {
        return donations.total(service.getDonationsSince(LocalDate.now().withDayOfMonth(1)));
    }

    public BigDecimal donatedThisYear() {
        return donations.total(service.getDonationsSince(LocalDate.now().withDayOfYear(1)));
    }

    public DashboardCounts getCounts() {
        return service.getDashboardCounts();
    }

    public List<AuditEntry> getLatestActions() {
        return service.getLatestActions(LATEST);
    }

    /**
     * A null {@code username} or {@code day} means any.
     */
    public List<AuditEntry> getAuditLog(String username, LocalDate day) {
        return service.getAuditLog(username, day);
    }

    public List<String> getAuditUsernames() {
        return service.getAuditUsernames();
    }

    public OrganizationSettings getSettings() {
        return service.getSettings();
    }

    public void updateSettings(String name, String address, String taxNumber) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        service.updateSettings(new OrganizationSettings(checked("Name", name, 255), checked("Address", address, 255),
                checked("Tax registration number", taxNumber, 50)));
    }

    private static String checked(String caption, String value, int max) {
        String text = value == null ? "" : value.strip();
        if (text.length() > max) throw new IllegalArgumentException(caption + " must be at most " + max + " characters");
        return text;
    }
}
