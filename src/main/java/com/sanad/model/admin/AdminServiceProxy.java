package com.sanad.model.admin;

import com.sanad.auth.Session;
import com.sanad.model.donation.Donation;
import com.sanad.model.lookup.Lookup;
import com.sanad.model.user.User;
import com.sanad.model.user.UserType;

import java.time.LocalDate;
import java.util.List;

/**
 * PROXY PATTERN (Protection Proxy).
 * Creates the real service, checks the type of the logged-in user, then passes the call to it.
 */
public class AdminServiceProxy implements AdminService {
    private final AdminService realService;

    public AdminServiceProxy() {
        this.realService = new RealAdminService();
    }

    /**
     * Admins see every user; anyone else sees only their own account.
     */
    @Override
    public List<User> listUsers() {
        return isAdmin() ? realService.listUsers() : List.of(realService.getUser(me().getId()));
    }

    @Override
    public int addUser(User u, String passwordHash) {
        requireAdmin();
        return realService.addUser(u, passwordHash);
    }

    @Override
    public User getUser(int id) {
        requireOwnAccount(id);
        return realService.getUser(id);
    }

    @Override
    public String getPasswordHash(int id) {
        requireOwnAccount(id);
        return realService.getPasswordHash(id);
    }

    @Override
    public void updateUser(User u, String passwordHash) {
        requireOwnAccount(u.getId());
        if (!isAdmin() && u.getType() != me().getType())
            throw new IllegalArgumentException("You can't change your own role");
        realService.updateUser(u, passwordHash);
    }

    @Override
    public void deleteUser(int id) {
        requireAdmin();
        realService.deleteUser(id);
    }

    @Override
    public void restoreUser(User u, String passwordHash) {
        requireAdmin();
        realService.restoreUser(u, passwordHash);
    }

    @Override
    public void setUserActive(int id, boolean active) {
        requireAdmin();
        realService.setUserActive(id, active);
    }

    @Override
    public int addLookup(Lookup x) {
        requireStaff();
        return realService.addLookup(x);
    }

    @Override
    public Lookup getLookup(int id) {
        requireStaff();
        return realService.getLookup(id);
    }

    @Override
    public void updateLookup(Lookup x) {
        requireStaff();
        realService.updateLookup(x);
    }

    @Override
    public void deleteLookup(int id) {
        requireStaff();
        realService.deleteLookup(id);
    }

    @Override
    public void restoreLookup(Lookup x) {
        requireStaff();
        realService.restoreLookup(x);
    }

    @Override
    public List<Donation> getDonationsSince(LocalDate from) {
        requireAdmin();
        return realService.getDonationsSince(from);
    }

    @Override
    public DashboardCounts getDashboardCounts() {
        requireAdmin();
        return realService.getDashboardCounts();
    }

    @Override
    public void logAction(String action, String record) {
        requireLoggedIn();
        realService.logAction(action, record);
    }

    @Override
    public List<AuditEntry> getLatestActions(int count) {
        requireAdmin();
        return realService.getLatestActions(count);
    }

    @Override
    public List<AuditEntry> getAuditLog(String username, LocalDate day) {
        requireAdmin();
        return realService.getAuditLog(username, day);
    }

    @Override
    public List<String> getAuditUsernames() {
        requireAdmin();
        return realService.getAuditUsernames();
    }

    @Override
    public OrganizationSettings getSettings() {
        requireAdmin();
        return realService.getSettings();
    }

    @Override
    public void updateSettings(OrganizationSettings s) {
        requireAdmin();
        realService.updateSettings(s);
    }

    private static User me() {
        return Session.getInstance().getCurrentUser();
    }

    private static boolean isAdmin() {
        return me().getType() == UserType.ADMIN;
    }

    private static void requireLoggedIn() {
        if (me() == null) throw new IllegalArgumentException("Log in first");
    }

    private static void requireAdmin() {
        if (!isAdmin()) throw new IllegalArgumentException("Only an admin can do this");
    }

    private static void requireStaff() {
        if (!me().managesAllRecords()) throw new IllegalArgumentException("Only staff can do this");
    }

    /**
     * Admins may open every account, anyone else only their own.
     */
    private static void requireOwnAccount(int id) {
        if (!isAdmin() && id != me().getId()) throw new IllegalArgumentException("Only an admin can change other accounts");
    }
}
