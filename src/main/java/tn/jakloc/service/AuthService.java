package tn.jakloc.service;

import tn.jakloc.dao.interfaces.UserRepository;
import tn.jakloc.exception.AvatarException;
import tn.jakloc.exception.DuplicateEmailException;
import tn.jakloc.model.Role;
import tn.jakloc.model.User;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.PasswordUtil;
import tn.jakloc.util.ValidationUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Authentication business logic.
 *
 * <p>Servlets never hash passwords or talk to the repository directly: they
 * call this service. That keeps the HTTP layer small and makes the rules easy
 * to test and reuse.</p>
 */
public class AuthService {

    private final UserRepository userRepository;
    private final Path avatarDir;

    public AuthService(UserRepository userRepository) {
        this(userRepository, Paths.get(System.getProperty("user.home"), "jakloc")
                .resolve(AppConstants.AVATAR_UPLOAD_DIR));
    }

    public AuthService(UserRepository userRepository, Path avatarDir) {
        this.userRepository = userRepository;
        this.avatarDir = avatarDir.toAbsolutePath().normalize();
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

    /** Folder where profile pictures are stored. Shared with the servlet that serves them. */
    public Path getAvatarDir() {
        return avatarDir;
    }

    /**
     * Validates and stores a new profile picture, then removes the previous file.
     *
     * <p>Order matters: the new file is written first, then the database is
     * updated, and the old file is deleted last. If a step fails, the user
     * keeps a working picture and no orphan file is left behind.</p>
     *
     * @return the stored file name
     * @throws AvatarException when the image is missing, too large, not a
     *         JPG/PNG/WebP, or cannot be saved
     */
    public String updateAvatar(User user, InputStream in, String contentType, long size)
            throws AvatarException {

        if (user == null) {
            throw new IllegalArgumentException("User must not be null.");
        }
        if (in == null || size <= 0) {
            throw new AvatarException("Choose an image first.");
        }
        if (size > AppConstants.MAX_AVATAR_BYTES) {
            throw new AvatarException("The image must be 2 MB or smaller.");
        }
        if (contentType == null || !AppConstants.ALLOWED_AVATAR_TYPES.contains(contentType)) {
            throw new AvatarException("Only JPG, PNG or WebP images are allowed.");
        }

        byte[] data;
        try {
            // Read one byte more than the limit so an oversized upload is detected.
            data = in.readNBytes((int) AppConstants.MAX_AVATAR_BYTES + 1);
        } catch (IOException ex) {
            throw new AvatarException("The image could not be read.", ex);
        }
        if (data.length > AppConstants.MAX_AVATAR_BYTES) {
            throw new AvatarException("The image must be 2 MB or smaller.");
        }

        // The declared content type can be faked, so check the real content too.
        String extension = detectExtension(data);
        if (extension == null) {
            throw new AvatarException("That file is not a valid JPG, PNG or WebP image.");
        }

        String newName = user.getId() + "-" + UUID.randomUUID() + extension;
        try {
            Files.createDirectories(avatarDir);
            Files.write(avatarDir.resolve(newName), data);
        } catch (IOException ex) {
            throw new AvatarException("The image could not be saved.", ex);
        }

        String oldName = user.getAvatarFilename();
        try {
            userRepository.updateAvatar(user.getId(), newName);
        } catch (RuntimeException ex) {
            deleteAvatarFile(newName);   // database failed: do not leave an orphan file
            throw ex;
        }

        user.setAvatarFilename(newName); // keep the session copy up to date
        deleteAvatarFile(oldName);       // only after the database points to the new file
        return newName;
    }

    private void deleteAvatarFile(String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        Path file = avatarDir.resolve(name).normalize();
        if (!file.startsWith(avatarDir)) {
            return; // never delete outside the avatar folder
        }
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
            // A leftover file is not worth failing the upload.
        }
    }

    private static String detectExtension(byte[] d) {
        if (d.length > 12) {
            if ((d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) {
                return ".jpg";
            }
            if ((d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') {
                return ".png";
            }
            if (d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
                    && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P') {
                return ".webp";
            }
        }
        return null;
    }
}
