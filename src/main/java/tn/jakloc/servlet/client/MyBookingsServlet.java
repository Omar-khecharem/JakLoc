package tn.jakloc.servlet.client;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.model.User;
import tn.jakloc.service.ReservationService;
import tn.jakloc.util.AppConstants;
import tn.jakloc.util.SessionUtil;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "MyBookingsServlet", urlPatterns = AppConstants.CLIENT_BOOKINGS_PATH)
public class MyBookingsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/client/bookings/list.jsp";

    private ReservationService reservationService;

    @Override
    public void init() throws ServletException {
        Object rs = getServletContext().getAttribute(AppConstants.RESERVATION_SERVICE);
        if (rs instanceof ReservationService) {
            reservationService = (ReservationService) rs;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = SessionUtil.getUser(request);
        if (reservationService != null && user != null) {
            request.setAttribute("bookings", reservationService.getByUser(user.getId()));
        } else {
            request.setAttribute("bookings", List.of());
        }
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
