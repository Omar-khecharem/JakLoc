package tn.jakloc.servlet.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.model.*;
import tn.jakloc.service.VehicleService;
import tn.jakloc.util.AppConstants;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/admin/vehicles")
public class AdminVehicleServlet extends HttpServlet {

    // GET /admin/vehicles          -> vehicle list
    // GET /admin/vehicles?id=X     -> edit form pre-filled
    // GET /admin/vehicles?new=true -> blank add form
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        VehicleService vs = (VehicleService) req.getServletContext()
                .getAttribute(AppConstants.VEHICLE_SERVICE);

        String idParam = req.getParameter("id");
        String isNew   = req.getParameter("new");

        if ("true".equals(isNew)) {
            // blank form
            req.setAttribute("vehicle", new Vehicle());
            req.setAttribute("formMode", "add");
            req.setAttribute("categories",   VehicleCategory.values());
            req.setAttribute("transmissions", Transmission.values());
            req.setAttribute("fuelTypes",     FuelType.values());
            req.setAttribute("statuses",      VehicleStatus.values());
            forward(req, resp, "/WEB-INF/views/admin/vehicles/form.jsp");
            return;
        }

        if (idParam != null) {
            // edit form
            long id = parseLong(idParam);
            Vehicle v = vs.findById(id).orElse(null);
            if (v == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("vehicle", v);
            req.setAttribute("formMode", "edit");
            req.setAttribute("categories",   VehicleCategory.values());
            req.setAttribute("transmissions", Transmission.values());
            req.setAttribute("fuelTypes",     FuelType.values());
            req.setAttribute("statuses",      VehicleStatus.values());
            forward(req, resp, "/WEB-INF/views/admin/vehicles/form.jsp");
            return;
        }

        // list
        req.setAttribute("vehicles", vs.findAll());
        req.setAttribute("statuses", VehicleStatus.values());
        forward(req, resp, "/WEB-INF/views/admin/vehicles/list.jsp");
    }

    // POST /admin/vehicles  action=save|delete|status
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        VehicleService vs = (VehicleService) req.getServletContext()
                .getAttribute(AppConstants.VEHICLE_SERVICE);

        String action = req.getParameter("action");

        switch (action == null ? "" : action) {
            case "delete" -> {
                long id = parseLong(req.getParameter("id"));
                vs.delete(id);
                resp.sendRedirect(req.getContextPath() + AppConstants.ADMIN_VEHICLES_PATH
                        + "?deleted=true");
            }
            case "status" -> {
                long id     = parseLong(req.getParameter("id"));
                String stat = req.getParameter("status");
                vs.findById(id).ifPresent(v -> {
                    try {
                        v.setStatus(VehicleStatus.valueOf(stat));
                        vs.save(v);
                    } catch (IllegalArgumentException ignored) {}
                });
                resp.sendRedirect(req.getContextPath() + AppConstants.ADMIN_VEHICLES_PATH);
            }
            case "save" -> {
                String idParam = req.getParameter("id");
                boolean isNew  = idParam == null || idParam.isBlank() || "0".equals(idParam);

                Vehicle v;
                if (isNew) {
                    v = new Vehicle();
                } else {
                    v = vs.findById(parseLong(idParam)).orElse(null);
                    if (v == null) {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                }

                bindForm(req, v);

                String error = validate(v);
                if (error != null) {
                    req.setAttribute("vehicle", v);
                    req.setAttribute("formMode", isNew ? "add" : "edit");
                    req.setAttribute("error", error);
                    req.setAttribute("categories",   VehicleCategory.values());
                    req.setAttribute("transmissions", Transmission.values());
                    req.setAttribute("fuelTypes",     FuelType.values());
                    req.setAttribute("statuses",      VehicleStatus.values());
                    forward(req, resp, "/WEB-INF/views/admin/vehicles/form.jsp");
                    return;
                }

                vs.save(v);

                resp.sendRedirect(req.getContextPath() + AppConstants.ADMIN_VEHICLES_PATH
                        + "?saved=true");
            }
            default -> resp.sendRedirect(req.getContextPath() + AppConstants.ADMIN_VEHICLES_PATH);
        }
    }

    // Populate a Vehicle from form params
    private void bindForm(HttpServletRequest req, Vehicle v) {
        v.setBrand(trim(req.getParameter("brand")));
        v.setModel(trim(req.getParameter("model")));
        v.setLocation(trim(req.getParameter("location")));
        v.setImageUrl(normalizeImageUrl(req.getParameter("imageUrl")));
        v.setDescription(trim(req.getParameter("description")));

        try { v.setCategory(VehicleCategory.valueOf(req.getParameter("category"))); }
        catch (Exception ignored) {}
        try { v.setTransmission(Transmission.valueOf(req.getParameter("transmission"))); }
        catch (Exception ignored) {}
        try { v.setFuelType(FuelType.valueOf(req.getParameter("fuelType"))); }
        catch (Exception ignored) {}
        try { v.setStatus(VehicleStatus.valueOf(req.getParameter("status"))); }
        catch (Exception ignored) { v.setStatus(VehicleStatus.AVAILABLE); }

        try { v.setYear(Integer.parseInt(req.getParameter("year"))); }
        catch (Exception ignored) {}
        try { v.setSeats(Integer.parseInt(req.getParameter("seats"))); }
        catch (Exception ignored) {}
        try { v.setDoors(Integer.parseInt(req.getParameter("doors"))); }
        catch (Exception ignored) {}
        try { v.setMileage(Integer.parseInt(req.getParameter("mileage"))); }
        catch (Exception ignored) {}
        try { v.setDailyRate(new BigDecimal(req.getParameter("dailyRate"))); }
        catch (Exception ignored) {}
    }

    // Returns an error message or null if valid
    private String validate(Vehicle v) {
        if (v.getBrand() == null || v.getBrand().isBlank())  return "Brand is required.";
        if (v.getModel() == null || v.getModel().isBlank())  return "Model is required.";
        if (v.getCategory() == null)                         return "Category is required.";
        if (v.getTransmission() == null)                     return "Transmission is required.";
        if (v.getFuelType() == null)                         return "Fuel type is required.";
        if (v.getYear() < 1900)                              return "Valid year is required.";
        if (v.getSeats() < 1)                                return "Seats must be at least 1.";
        if (v.getDoors() < 1)                                return "Doors must be at least 1.";
        if (v.getDailyRate() == null || v.getDailyRate().compareTo(BigDecimal.ZERO) <= 0)
            return "Daily rate must be greater than 0.";
        return null;
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String path)
            throws ServletException, IOException {
        req.getRequestDispatcher(path).forward(req, resp);
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s); } catch (Exception e) { return 0L; }
    }

    private String trim(String s) {
        return s == null ? null : s.trim();
    }

    private String normalizeImageUrl(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty()) {
            return null;
        }
        String unwrapped = extractWrappedImageUrl(value);
        if (unwrapped != null) {
            value = unwrapped;
        }
        if (value.startsWith("//")) {
            return "https:" + value;
        }
        if (value.startsWith("http://") || value.startsWith("https://")
                || value.startsWith("data:image/") || value.startsWith("/")) {
            return value;
        }
        int slash = value.indexOf('/');
        String firstSegment = slash > 0 ? value.substring(0, slash) : value;
        if (firstSegment.contains(".") && !value.startsWith("assets/")) {
            return "https://" + value;
        }
        return "/" + value;
    }

    private String extractWrappedImageUrl(String value) {
        try {
            URI uri = URI.create(value);
            String query = uri.getRawQuery();
            if (query == null) {
                return null;
            }
            for (String pair : query.split("&")) {
                int eq = pair.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
                if ("imgurl".equalsIgnoreCase(key) || "mediaurl".equalsIgnoreCase(key)) {
                    String decoded = URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8).trim();
                    if (!decoded.isEmpty()) {
                        return decoded;
                    }
                }
            }
        } catch (IllegalArgumentException ignored) {
        }
        return null;
    }
}
