package tn.jakloc.servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.exception.DuplicateEmailException;
import tn.jakloc.model.User;
import tn.jakloc.service.AuthService;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.SessionUtil;
import tn.jakloc.util.ValidationUtil;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client profile route.
 *
 * <p>GET renders the signed-in user's details. POST updates either the
 * personal information form or the password form, depending on the hidden
 * {@code action} field. Validation happens here; persistence and password
 * rules live in {@link AuthService}.</p>
 */
@WebServlet(name = "ClientProfileServlet", urlPatterns = AppConstants.CLIENT_PROFILE_PATH)
public class ClientProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VIEW = "/WEB-INF/views/client/profile.jsp";

    private AuthService authService;

    @Override
    public void init() {
        authService = (AuthService) getServletContext().getAttribute(AppConstants.AUTH_SERVICE);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = SessionUtil.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + AppConstants.LOGIN_PATH);
            return;
        }

        String action = ValidationUtil.trimToEmpty(request.getParameter("action"));
        if ("password".equals(action)) {
            handlePasswordChange(request, response, user);
        } else {
            handleProfileUpdate(request, response, user);
        }
    }

    private void handleProfileUpdate(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        String fullName = ValidationUtil.trimToEmpty(request.getParameter("fullName"));
        String email = ValidationUtil.trimToEmpty(request.getParameter("email"));
        String phone = ValidationUtil.trimToEmpty(request.getParameter("phone"));

        Map<String, String> errors = new LinkedHashMap<>();

        if (fullName.isEmpty()) {
            errors.put("fullName", "Full name is required.");
        } else if (!ValidationUtil.isValidFullName(fullName)) {
            errors.put("fullName", "Full name must be between 3 and 80 characters.");
        }

        if (email.isEmpty()) {
            errors.put("email", "Email is required.");
        } else if (!ValidationUtil.isValidEmail(email)) {
            errors.put("email", "Enter a valid email address.");
        }

        if (phone.isEmpty()) {
            errors.put("phone", "Phone number is required.");
        } else if (!ValidationUtil.isValidPhone(phone)) {
            errors.put("phone", "Enter a valid phone number (8 to 15 digits).");
        }

        if (!errors.isEmpty()) {
            showProfileForm(request, response, errors, fullName, email, phone);
            return;
        }

        try {
            authService.updateProfile(user, fullName, email, phone);
            response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_PROFILE_PATH + "?updated=1");
        } catch (DuplicateEmailException ex) {
            errors.put("email", ex.getMessage());
            showProfileForm(request, response, errors, fullName, email, phone);
        }
    }

    private void handlePasswordChange(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        Map<String, String> errors = new LinkedHashMap<>();

        if (currentPassword == null || currentPassword.isEmpty()) {
            errors.put("currentPassword", "Enter your current password.");
        }

        if (newPassword == null || newPassword.isEmpty()) {
            errors.put("newPassword", "New password is required.");
        } else if (!ValidationUtil.isValidPassword(newPassword)) {
            errors.put("newPassword", "Password must be 8 to 64 characters and include a letter and a number.");
        }

        if (confirmPassword == null || confirmPassword.isEmpty()) {
            errors.put("confirmPassword", "Please confirm the new password.");
        } else if (newPassword != null && !newPassword.equals(confirmPassword)) {
            errors.put("confirmPassword", "Passwords do not match.");
        }

        if (!errors.isEmpty()) {
            showPasswordForm(request, response, errors);
            return;
        }

        if (!authService.changePassword(user, currentPassword, newPassword)) {
            errors.put("currentPassword", "Current password is incorrect.");
            showPasswordForm(request, response, errors);
            return;
        }

        response.sendRedirect(request.getContextPath() + AppConstants.CLIENT_PROFILE_PATH + "?passwordUpdated=1");
    }

    private void showProfileForm(HttpServletRequest request, HttpServletResponse response,
                                 Map<String, String> errors, String fullName, String email, String phone)
            throws ServletException, IOException {
        request.setAttribute("profileErrors", errors);
        request.setAttribute("profileFullName", fullName);
        request.setAttribute("profileEmail", email);
        request.setAttribute("profilePhone", phone);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private void showPasswordForm(HttpServletRequest request, HttpServletResponse response,
                                  Map<String, String> errors)
            throws ServletException, IOException {
        request.setAttribute("passwordErrors", errors);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
