package controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.SQLException;

/**
 * @author Yahm3
 */
@WebServlet(name = "TourServlet", urlPatterns = {"/tour"})
public class TourServlet extends HttpServlet {

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {

    String idParam = request.getParameter("id");
    int locationId = (idParam != null) ? Integer.parseInt(idParam) : 1;

    String locationName = "Unknown Location";
    String imagePath = "";

    String dbUrl = "jdbc:derby://localhost:1527/CampusTourDB";
    String dbUser = "app";
    String dbPass = "123";

    try {
      Class.forName("org.apache.derby.jdbc.ClientDriver");
      try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass); PreparedStatement stmt = conn.prepareStatement("SELECT * FROM Location WHERE id = ?")) {

        stmt.setInt(1, locationId);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
          locationName = rs.getString("name");
          imagePath = rs.getString("image_path");
        }
      }
    } catch (ClassNotFoundException | SQLException e) {
      System.out.println("DATABASE ERROR: " + e.getMessage());
    }

    int nextId = (locationId >= 13) ? 1 : locationId + 1;//:NOTE: So far I have hardcoded the value of locationIds, so if you are going to add some data then you should update this value

    String acceptHeader = request.getHeader("Accept");
    if (acceptHeader != null && acceptHeader.contains("application/json")) {
      response.setContentType("application/json");
      response.setCharacterEncoding("UTF-8");

      StringBuilder locationsJson = new StringBuilder("[");
      try {
        Class.forName("org.apache.derby.jdbc.ClientDriver");
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
            PreparedStatement allStmt = conn.prepareStatement("SELECT * FROM Location ORDER BY id")) {
          ResultSet allRs = allStmt.executeQuery();
          boolean first = true;
          while (allRs.next()) {
            if (!first) locationsJson.append(",");
            locationsJson.append("{")
              .append("\"id\":").append(allRs.getInt("id")).append(",")
              .append("\"name\":\"").append(allRs.getString("name")).append("\",")
              .append("\"imagePath\":\"").append(allRs.getString("image_path")).append("\"")
              .append("}");
            first = false;
          }
            }
      } catch (ClassNotFoundException | SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
      }
      locationsJson.append("]");

      response.getWriter().write(
          "{\"locationName\":\"" + locationName + "\"," +
          "\"imagePath\":\"" + imagePath + "\"," +
          "\"nextId\":" + nextId + "," +
          "\"locations\":" + locationsJson + "}"
          );
      return;
    }

    request.setAttribute("locationName", locationName);
    request.setAttribute("imagePath", imagePath);
    request.setAttribute("nextId", nextId);
    request.getRequestDispatcher("viewer.jsp").forward(request, response);
  }
}
