package tn.jakloc.servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.model.User;
import tn.jakloc.service.FavoriteService;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.SessionUtil;
import tn.jakloc.util.ValidationUtil;

import java.io.IOException;

/**
 * Client favorites route.
 *
 * <p>{@code GET} lists the signed-in client's saved vehicles. {@code POST}
 * adds or removes a favorite and redirects to the page the request came from,
 * so the catalogue, details and dashboard stay in sync.</p>
 */
@WebServlet(name = "FavoritesServlet", urlPatterns = AppConstants.CLIENT_FAVORITES_PATH)
public class FavoritesServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VIEW = "/WEB-INF/views/client/favorites/list.jsp";

    private static final String ACTION_ADD = "add";
    private static final String ACTION_REMOVE = "remove";

    private FavoriteService favoriteService;

    @Override
    public void init() throws ServletException {
        Object service = getServletContext().getAttribute(AppConstants.FAVORITE_SERVICE);
        if (!(service instanceof FavoriteService)) {
            throw new ServletException("Favorite service is not available.");
        }
        favoriteService = (FavoriteService) service;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath()
                    + AppConstants.LOGIN_PATH + "?authRequired=1");
            return;
        }

        request.setAttribute("favorites", favoriteService.listForUser(user.getId()));
        request.setAttribute("favoriteVehicleIds",
                favoriteService.vehicleIdsForUser(user.getId()));
        request.setAttribute("favoriteReturnTo", AppConstants.CLIENT_FAVORITES_PATH);

        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath()
                    + AppConstants.LOGIN_PATH + "?authRequired=1");
            return;
        }

        String action = ValidationUtil.trimToEmpty(request.getParameter("action"));
        long vehicleId = parseId(request.getParameter("vehicleId"));
        String returnTo = safeReturnTo(request.getParameter("returnTo"));

        try {
            if (ACTION_REMOVE.equals(action)) {
                if (favoriteService.remove(user.getId(), vehicleId)
                        && AppConstants.CLIENT_FAVORITES_PATH.equals(returnTo)) {
                    returnTo = AppConstants.CLIENT_FAVORITES_PATH + "?removed=1";
                }
            } else if (ACTION_ADD.equals(action)) {
                favoriteService.add(user.getId(), vehicleId);
            }
        } catch (RuntimeException ex) {
            getServletContext().log("Could not update favorites.", ex);
        }

        response.sendRedirect(request.getContextPath() + returnTo);
    }

    /**
     * Accepts only context-relative client paths to avoid an open redirect.
     */
    private String safeReturnTo(String value) {
        String target = ValidationUtil.trimToEmpty(value);
        boolean valid = !target.isEmpty()
                && target.startsWith("/client/")
                && !target.contains("//")
                && !target.contains("\\")
                && target.indexOf(':') < 0;
        return valid ? target : AppConstants.CLIENT_FAVORITES_PATH;
    }

    private long parseId(String value) {
        String cleaned = ValidationUtil.trimToEmpty(value);
        if (cleaned.isEmpty()) {
            return -1L;
        }
        try {
            long id = Long.parseLong(cleaned);
            return id > 0L ? id : -1L;
        } catch (NumberFormatException ex) {
            return -1L;
        }
    }
}
