package tn.jakloc.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.dao.AdminAnalyticsDao;
import tn.jakloc.util.AppConstants;

import java.io.IOException;

@WebServlet(name = "AdminAnalyticsServlet", urlPatterns = AppConstants.ADMIN_ANALYTICS_PATH)
public class AdminAnalyticsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/admin/analytics.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("analytics", new AdminAnalyticsDao().loadDashboardAnalytics());
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
