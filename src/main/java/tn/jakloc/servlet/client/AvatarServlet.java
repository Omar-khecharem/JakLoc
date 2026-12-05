package tn.jakloc.servlet.client;


import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.jakloc.service.AuthService;
import tn.jakloc.util.AppConstants;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Streams uploaded user avatars from the external upload directory.
 */
@WebServlet(name = "AvatarServlet", urlPatterns = "/uploads/avatars/*")
public class AvatarServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private Path avatarDir;

    @Override
    public void init() {
        AuthService authService = (AuthService) getServletContext().getAttribute(AppConstants.AUTH_SERVICE);
        this.avatarDir = authService.getAvatarDir();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pathInfo = request.getPathInfo(); // e.g. "/2-uuid.jpg"
        if (pathInfo == null || pathInfo.length() <= 1) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String filename = pathInfo.substring(1);
        Path file = avatarDir.resolve(filename).normalize();

        // Block path traversal attempts (e.g. /uploads/avatars/../../secret)
        if (!file.startsWith(avatarDir) || !Files.isRegularFile(file)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(resolveContentType(filename));
        response.setContentLengthLong(Files.size(file));
        response.setHeader("Cache-Control", "public, max-age=86400");
        Files.copy(file, response.getOutputStream());
    }

    private String resolveContentType(String filename) {
        String mime = getServletContext().getMimeType(filename);
        if (mime != null) {
            return mime;
        }
        String lower = filename.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }
}
