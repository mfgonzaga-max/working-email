package controller;

import util.DBConnection;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try (Connection conn = DBConnection.getConnection()) {

            // ⚠️ DO NOT compare password in SQL anymore
            String sql = "SELECT * FROM users WHERE email = ? AND access_status = 'Active'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String storedHashedPassword = rs.getString("password");

                // ✅ BCrypt comparison
                if (!BCrypt.checkpw(password, storedHashedPassword)) {
                    response.sendRedirect("login.jsp?error=1");
                    return;
                }

                // OTP not verified
                if ("N".equals(rs.getString("is_verified"))) {
                    response.sendRedirect("otp_verification.jsp?email=" + email);
                    return;
                }

                // Force password change
                if ("Y".equals(rs.getString("force_change"))) {
                    response.sendRedirect("force_change_password.jsp?email=" + email);
                    return;
                }

                // ✅ Correct role_id fix
                int role_id = rs.getInt("role_id");

                HttpSession session = request.getSession();
                session.setAttribute("user_id", rs.getInt("user_id"));
                session.setAttribute("role_id", role_id);
                session.setAttribute("email", email);
                session.setAttribute("fullName", rs.getString("full_name"));

                if (role_id == 1)
                    response.sendRedirect("student_dashboard.jsp");
                else if (role_id == 2)
                    response.sendRedirect("manager_dashboard.jsp");
                else
                    response.sendRedirect("admin_dashboard.jsp");

            } else {
                response.sendRedirect("login.jsp?error=1");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}