package tn.jakloc.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.dao.interfaces.UserRepository;
import tn.jakloc.exception.DuplicateEmailException;
import tn.jakloc.model.Role;
import tn.jakloc.model.User;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.PasswordUtil;
import tn.jakloc.util.SessionUtil;
import tn.jakloc.util.ValidationUtil;

import java.io.IOException;
import java.time.LocalDateTime;

@WebServlet(name = "AdminUserServlet", urlPatterns = AppConstants.ADMIN_USERS_PATH)
public class AdminUserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "/WEB-INF/views/admin/users/list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/admin/users/form.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        UserRepository repo = (UserRepository) req.getServletContext()
                .getAttribute(AppConstants.USER_REPOSITORY);

        if ("true".equals(req.getParameter("new"))) {
            req.setAttribute("user", new User());
            req.setAttribute("formMode", "add");
            req.setAttribute("roles", Role.values());
            req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
            return;
        }

        String idParam = req.getParameter("id");
        if (idParam != null) {
            User u = repo.findById(parseLong(idParam)).orElse(null);
            if (u == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("user", u);
            req.setAttribute("formMode", "edit");
            req.setAttribute("roles", Role.values());
            req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
            return;
        }

        req.setAttribute("users", repo.findAll());
        req.getRequestDispatcher(LIST_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        UserRepository repo = (UserRepository) req.getServletContext()
                .getAttribute(AppConstants.USER_REPOSITORY);
        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            long id = parseLong(req.getParameter("id"));
            User current = SessionUtil.getUser(req);
            if (current == null || current.getId() != id) {
                repo.delete(id);
            }
            resp.sendRedirect(req.getContextPath() + AppConstants.ADMIN_USERS_PATH + "?deleted=true");
            return;
        }

        if ("save".equals(action)) {
            String idParam = req.getParameter("id");
            boolean isNew = idParam == null || idParam.isBlank() || "0".equals(idParam);
            User u = isNew ? new User() : repo.findById(parseLong(idParam)).orElse(null);
            if (u == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            if (isNew) {
                u.setCreatedAt(LocalDateTime.now());
            }

            u.setFullName(ValidationUtil.trimToEmpty(req.getParameter("fullName")));
            u.setEmail(ValidationUtil.normalizeEmail(req.getParameter("email")));
            u.setPhone(ValidationUtil.trimToEmpty(req.getParameter("phone")));
            try {
                u.setRole(Role.valueOf(req.getParameter("role")));
            } catch (Exception ignored) {
                u.setRole(Role.CLIENT);
            }

            String password = req.getParameter("password");
            String error = validate(u, password, isNew);
            if (error == null && password != null && !password.isEmpty()) {
                u.setPasswordHash(PasswordUtil.hash(password));
            }
            if (error == null) {
                try {
                    repo.save(u);
                    resp.sendRedirect(req.getContextPath() + AppConstants.ADMIN_USERS_PATH + "?saved=true");
                    return;
                } catch (DuplicateEmailException ex) {
                    error = ex.getMessage();
                }
            }

            req.setAttribute("user", u);
            req.setAttribute("formMode", isNew ? "add" : "edit");
            req.setAttribute("error", error);
            req.setAttribute("roles", Role.values());
            req.getRequestDispatcher(FORM_VIEW).forward(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + AppConstants.ADMIN_USERS_PATH);
    }

    private String validate(User u, String password, boolean isNew) {
        if (!ValidationUtil.isValidFullName(u.getFullName())) {
            return "Full name must be 3 to 80 characters.";
        }
        if (!ValidationUtil.isValidEmail(u.getEmail())) {
            return "Valid email is required.";
        }
        if (!ValidationUtil.isValidPhone(u.getPhone())) {
            return "Phone must be 8 to 15 digits.";
        }
        if (isNew && (password == null || password.isEmpty())) {
            return "Password is required.";
        }
        if (password != null && !password.isEmpty() && !ValidationUtil.isValidPassword(password)) {
            return "Password must be 8 to 64 chars with a letter and a digit.";
        }
        return null;
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return 0L; }
    }
}
