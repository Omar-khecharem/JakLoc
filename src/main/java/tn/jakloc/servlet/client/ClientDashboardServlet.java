package tn.jakloc.servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.model.User;
import tn.jakloc.service.FavoriteService;
import tn.jakloc.service.VehicleService;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.SessionUtil;

import java.io.IOException;
import java.util.Set;

@WebServlet(name = "ClientDashboardServlet", urlPatterns = AppConstants.CLIENT_DASHBOARD_PATH)
public class ClientDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String VIEW = "/WEB-INF/views/client/dashboard.jsp";

    private VehicleService vehicleService;
    private FavoriteService favoriteService;

    @Override
    public void init() throws ServletException {
        Object service = getServletContext().getAttribute(AppConstants.VEHICLE_SERVICE);
        Object favorites = getServletContext().getAttribute(AppConstants.FAVORITE_SERVICE);
        if (!(service instanceof VehicleService) || !(favorites instanceof FavoriteService)) {
            throw new ServletException("Vehicle or favorite service is not available.");
        }
        vehicleService = (VehicleService) service;
        favoriteService = (FavoriteService) favorites;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("availableVehicleCount", vehicleService.getAvailableCount());
        request.setAttribute("fleetCategoryCount", vehicleService.getAvailableCategoryCount());
        request.setAttribute("lowestAvailableRate", vehicleService.getLowestAvailableRate());
        request.setAttribute("featuredVehicles", vehicleService.getFeaturedVehicles(3));

        User user = SessionUtil.getUser(request);
        Set<Long> favoriteIds = user == null
                ? Set.of() : favoriteService.vehicleIdsForUser(user.getId());
        request.setAttribute("favoriteVehicleIds", favoriteIds);
        request.setAttribute("favoriteReturnTo", AppConstants.CLIENT_DASHBOARD_PATH);

        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
