package edu.vitap.lostfound;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/api/items")
public class CampusServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        try {
            response.getWriter().write(new Gson().toJson(Database.sampleItems()));
        } catch (SQLException e) {
            log("Cannot load the sample board", e);
            response.setStatus(503);
            response.getWriter().write("[]");
        }
    }
}
