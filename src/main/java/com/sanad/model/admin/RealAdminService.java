package com.sanad.model.admin;

import com.sanad.auth.Session;
import com.sanad.db.DatabaseConnection;
import com.sanad.model.donation.Donation;
import com.sanad.model.donation.DonationRepository;
import com.sanad.model.lookup.Lookup;
import com.sanad.model.lookup.LookupRepository;
import com.sanad.model.user.User;
import com.sanad.model.user.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * PROXY PATTERN (Real Subject): does the admin work in the database.
 * It has no access checks, so only AdminServiceProxy creates and uses it.
 */
class RealAdminService implements AdminService {

    @Override
    public List<User> listUsers() {
        return users().findAll();
    }

    @Override
    public int addUser(User u, String passwordHash) {
        return users().add(u, passwordHash);
    }

    @Override
    public User getUser(int id) {
        return users().findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Override
    public String getPasswordHash(int id) {
        return users().findPasswordHashById(id).orElse(null);
    }

    @Override
    public void updateUser(User u, String passwordHash) {
        users().update(u, passwordHash);
    }

    @Override
    public void deleteUser(int id) {
        users().delete(id);
    }

    @Override
    public void restoreUser(User u, String passwordHash) {
        users().restore(u, passwordHash);
    }

    @Override
    public void setUserActive(int id, boolean active) {
        users().setActive(id, active);
    }

    @Override
    public int addLookup(Lookup x) {
        return lookups().add(x);
    }

    @Override
    public Lookup getLookup(int id) {
        return lookups().findById(id).orElseThrow(() -> new IllegalArgumentException("Lookup value not found"));
    }

    @Override
    public void updateLookup(Lookup x) {
        lookups().update(x);
    }

    @Override
    public void deleteLookup(int id) {
        lookups().delete(id);
    }

    @Override
    public void restoreLookup(Lookup x) {
        lookups().restore(x);
    }

    @Override
    public List<Donation> getDonationsSince(LocalDate from) {
        return open(DonationRepository.class).findSince(from);
    }

    @Override
    public DashboardCounts getDashboardCounts() {
        LocalDate today = LocalDate.now();
        return open(DashboardRepository.class).count(today, today.withDayOfMonth(1));
    }

    @Override
    public void logAction(String action, String record) {
        String who = Session.getInstance().getCurrentUser().getUsername();
        open(AuditRepository.class).add(new AuditEntry(0, who, action, record, LocalDateTime.now()));
    }

    @Override
    public List<AuditEntry> getLatestActions(int count) {
        return open(AuditRepository.class).findLatest(count);
    }

    @Override
    public List<AuditEntry> getAuditLog(String username, LocalDate day) {
        return open(AuditRepository.class).find(username, day);
    }

    @Override
    public List<String> getAuditUsernames() {
        return open(AuditRepository.class).findUsernames();
    }

    @Override
    public OrganizationSettings getSettings() {
        return open(SettingsRepository.class).get();
    }

    @Override
    public void updateSettings(OrganizationSettings s) {
        open(SettingsRepository.class).update(s);
    }

    private static UserRepository users() {
        return open(UserRepository.class);
    }

    private static LookupRepository lookups() {
        return open(LookupRepository.class);
    }

    private static <T> T open(Class<T> repository) {
        return DatabaseConnection.getInstance().getJdbi().onDemand(repository);
    }
}
