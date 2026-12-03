package tn.jakloc.service;

import tn.jakloc.dao.interfaces.UserRepository;
import tn.jakloc.exception.DuplicateEmailException;
import tn.jakloc.model.Role;
import tn.jakloc.model.User;
import tn.jakloc.util.PasswordUtil;
import tn.jakloc.util.ValidationUtil;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Authentication business logic.
 *
 * <p>Servlets never hash passwords or talk to the repository directly: they
 * call this service. That keeps the HTTP layer small and makes the rules easy
 * to test and reuse.</p>
 */
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Creates a new CLIENT account.
     *
     * <p>Field format validation is done by the servlet so it can display
     * field-level messages. This method enforces the business rules:
     * normalized unique email, hashed password, CLIENT role, creation date.</p>
     *
     * @throws DuplicateEmailException when the email is already registered
     */
    public User register(String fullName, String email, String phone, String rawPassword)
            throws DuplicateEmailException {

        String normalizedEmail = ValidationUtil.normalizeEmail(email);

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists.");
        }

        User user = new User();
        user.setFullName(ValidationUtil.trimToEmpty(fullName));
        user.setEmail(normalizedEmail);
        user.setPhone(ValidationUtil.trimToEmpty(phone));
        user.setPasswordHash(PasswordUtil.hash(rawPassword));
        user.setRole(Role.CLIENT);
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    /**
     * Verifies credentials.
     *
     * @return the matching user, or an empty Optional when the email is
     *         unknown or the password is wrong. The caller shows one generic
     *         message for both cases so it does not reveal which emails exist.
     */
    public Optional<User> authenticate(String email, String rawPassword) {
        if (email == null || rawPassword == null) {
            return Optional.empty();
        }

        return userRepository.findByEmail(email)
                .filter(user -> PasswordUtil.matches(rawPassword, user.getPasswordHash()));
    }

    /**
     * Updates the editable details of an existing account.
     *
     * <p>The session user instance is updated in place so the header and other
     * pages immediately reflect the new values. The previous values are
     * restored if persistence fails.</p>
     *
     * @throws DuplicateEmailException when the new email belongs to another account
     */
    public User updateProfile(User user, String fullName, String email, String phone)
            throws DuplicateEmailException {

        if (user == null) {
            throw new IllegalArgumentException("User must not be null.");
        }

        String normalizedEmail = ValidationUtil.normalizeEmail(email);
        String currentEmail = ValidationUtil.normalizeEmail(user.getEmail());

        if (normalizedEmail == null || normalizedEmail.isEmpty()) {
            throw new IllegalArgumentException("Email must not be empty.");
        }

        if (!normalizedEmail.equals(currentEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException("An account with this email already exists.");
        }

        String previousFullName = user.getFullName();
        String previousEmail = user.getEmail();
        String previousPhone = user.getPhone();

        user.setFullName(ValidationUtil.trimToEmpty(fullName));
        user.setEmail(normalizedEmail);
        user.setPhone(ValidationUtil.trimToEmpty(phone));

        try {
            return userRepository.save(user);
        } catch (DuplicateEmailException ex) {
            restore(user, previousFullName, previousEmail, previousPhone);
            throw ex;
        } catch (RuntimeException ex) {
            restore(user, previousFullName, previousEmail, previousPhone);
            throw ex;
        }
    }

    private void restore(User user, String fullName, String email, String phone) {
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
    }

    /**
     * Replaces the password after checking the current one.
     *
     * @return {@code false} when the current password does not match, so the
     *         caller can show a field-level error
     */
    public boolean changePassword(User user, String currentPassword, String newPassword) {
        if (user == null || !PasswordUtil.matches(currentPassword, user.getPasswordHash())) {
            return false;
        }

        String previousHash = user.getPasswordHash();
        user.setPasswordHash(PasswordUtil.hash(newPassword));
        try {
            userRepository.save(user);
        } catch (DuplicateEmailException ex) {
            // The email is unchanged, so this can only happen on inconsistent data.
            user.setPasswordHash(previousHash);
            throw new IllegalStateException("Could not update the password.", ex);
        } catch (RuntimeException ex) {
            user.setPasswordHash(previousHash);
            throw ex;
        }
        return true;
    }
}
