package edu.vitap.lostfound;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/api/admin")
public class AdminServlet extends HttpServlet {
    private static final Gson JSON = new Gson();
    private final Map<String, List<Long>> attempts = new HashMap<>();

    // Small, single-server lab deployment. Limit repeated attempts across sessions.
    private synchronized boolean allowAttempt(String ip) {
        long now = System.currentTimeMillis();
        attempts.values().forEach(times -> times.removeIf(t -> now - t >= 60_000));
        attempts.values().removeIf(List::isEmpty);
        var times = attempts.computeIfAbsent(ip, key -> new ArrayList<>());
        if (times.size() >= 6) return false;
        times.add(now);
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setHeader("Cache-Control", "no-store");
        res.setContentType("application/json;charset=UTF-8");
        HttpSession session = req.getSession();
        if (session.getAttribute("csrf") == null) {
            session.setAttribute("csrf", UUID.randomUUID().toString());
        }
        Object admin = session.getAttribute("admin");
        res.getWriter().write(JSON.toJson(Map.of("email", admin == null ? "" : admin,
                                                  "csrf", session.getAttribute("csrf"))));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setHeader("Cache-Control", "no-store");
        HttpSession session = req.getSession(false);
        String csrf = req.getHeader("X-CSRF-Token");
        if (session == null || csrf == null || !csrf.equals(session.getAttribute("csrf"))) {
            res.setStatus(403);
            return;
        }
        if ("logout".equals(req.getParameter("action"))) {
            session.invalidate();
            res.setStatus(204);
            return;
        }

        String email = Objects.toString(req.getParameter("email"), "").trim().toLowerCase(Locale.ROOT);
        String password = req.getParameter("password");
        if (email.isBlank() || email.length() > 254 || password == null || password.isEmpty()
                || password.length() > 128) {
            res.setStatus(400);
            return;
        }
        if (!allowAttempt(req.getRemoteAddr())) {
            res.setStatus(429);
            return;
        }
        char[] secret = password.toCharArray();
        try {
            if (!Database.authenticate(email, secret)) {
                res.setStatus(401);
                return;
            }
            req.changeSessionId();
            session.setAttribute("admin", email);
            session.setAttribute("csrf", UUID.randomUUID().toString());
            doGet(req, res);
        } catch (SQLException e) {
            log("Admin database unavailable", e);
            res.setStatus(503);
        } finally {
            Arrays.fill(secret, ' ');
        }
    }
}
