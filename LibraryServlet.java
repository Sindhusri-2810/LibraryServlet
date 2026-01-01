package com.library;

import java.io.*;
import java.sql.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@SuppressWarnings({ "unused", "serial" })
@WebServlet("/LibraryServlet")
public class LibraryServlet extends HttpServlet {

    Connection con;

    // init() → DB connection
    public void init() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/librarydb",
                "root",
                "root"  // your MySQL password
            );
            System.out.println("DB Connected");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // service() → add/view logic
    protected void service(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String action = req.getParameter("action");

        try {
            if ("add".equals(action)) {
                String title = req.getParameter("title");
                String author = req.getParameter("author");
                double price = Double.parseDouble(req.getParameter("price"));

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO books(title, author, price) VALUES (?,?,?)");

                ps.setString(1, title);
                ps.setString(2, author);
                ps.setDouble(3, price);

                ps.executeUpdate();
                out.println("<h3>Book added successfully</h3>");
                out.println("<a href='index.html'>Back to Home</a>");

            } else if ("view".equals(action)) {

                PreparedStatement ps = con.prepareStatement("SELECT * FROM books");
                ResultSet rs = ps.executeQuery();

                out.println("<h2>Available Books</h2>");
                out.println("<table border='1'>");
                out.println("<tr><th>ID</th><th>Title</th><th>Author</th><th>Price</th></tr>");

                while (rs.next()) {
                    out.println("<tr>");
                    out.println("<td>" + rs.getInt("id") + "</td>");
                    out.println("<td>" + rs.getString("title") + "</td>");
                    out.println("<td>" + rs.getString("author") + "</td>");
                    out.println("<td>" + rs.getDouble("price") + "</td>");
                    out.println("</tr>");
                }

                out.println("</table>");
                out.println("<br><a href='index.html'>Back to Home</a>");
            } else {
                out.println("Action not recognized");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("Error occurred");
        }
    }

    // destroy() → close DB
    public void destroy() {
        try {
            if (con != null) con.close();
            System.out.println("DB Closed");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}