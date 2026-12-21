package com.sanad.model.admin;

import com.sanad.model.donation.Donation;
import com.sanad.model.lookup.Lookup;
import com.sanad.model.user.User;

import java.time.LocalDate;
import java.util.List;

/**
 * PROXY PATTERN (Subject): the admin operations.
 * Implemented by the real service and by the proxy that protects it.
 */
public interface AdminService {

    List<User> listUsers();

    int addUser(User u, String passwordHash);

    User getUser(int id);

    String getPasswordHash(int id);

    void updateUser(User u, String passwordHash);

    void deleteUser(int id);

    /**
     * Inserts a deleted user again under the same id.
     */
    void restoreUser(User u, String passwordHash);

    void setUserActive(int id, boolean active);

    int addLookup(Lookup x);

    Lookup getLookup(int id);

    void updateLookup(Lookup x);

    void deleteLookup(int id);

    /**
     * Inserts a deleted lookup again under the same id.
     */
    void restoreLookup(Lookup x);

    List<Donation> getDonationsSince(LocalDate from);

    DashboardCounts getDashboardCounts();

    /**
     * Writes an audit log entry for the logged-in user, e.g. ("Delete user", "sara (#5)").
     */
    void logAction(String action, String record);

    List<AuditEntry> getLatestActions(int count);

    /**
     * A null {@code username} or {@code day} means any.
     */
    List<AuditEntry> getAuditLog(String username, LocalDate day);

    List<String> getAuditUsernames();

    OrganizationSettings getSettings();

    void updateSettings(OrganizationSettings s);
}
