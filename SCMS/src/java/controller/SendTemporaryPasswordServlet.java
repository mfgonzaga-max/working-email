package controller;

import util.DBConnection;
import util.EmailUtil;

import java.io.IOException;
import java.sql.*;
import java.util.UUID;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SendTemporaryPasswordServlet")
public class SendTemporaryPasswordServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession();

        Boolean verified =
            (Boolean) session.getAttribute("otpVerified");

        if(!Boolean.TRUE.equals(verified)){
            response.sendRedirect("register.jsp");
            return;
        }

        String email = (String) session.getAttribute("otpEmail");
        String schoolId = (String) session.getAttribute("otpSchoolId");
        Integer roleId = (Integer) session.getAttribute("otpRoleId");

        String tempPassword = UUID.randomUUID().toString().substring(0,8);

        try(Connection conn = DBConnection.getConnection()){

            String sql =
                "INSERT INTO users (school_id,email,password,role_id,is_verified,access_status,force_change,created_at) "
              + "VALUES (?,?,?,?, 'Y','Active','Y', SYSDATE)";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, schoolId);
            ps.setString(2, email);
            ps.setString(3, tempPassword); // hash later
            ps.setInt(4, roleId);
            ps.executeUpdate();

        } catch(Exception e){
            e.printStackTrace();
        }

        EmailUtil.sendHtmlEmail(
            email,
            "Temporary Password - SCMS",
            "<h2>Your Temporary Password</h2><p><b>" + tempPassword + "</b></p>"
        );

        session.invalidate();

        response.sendRedirect("force_change_password.jsp?email=" + email);
    }
}