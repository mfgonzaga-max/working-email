package controller;

import util.DBConnection;
import util.EmailUtil;

import java.io.IOException;
import java.sql.*;
import java.util.Random;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String roleParam = request.getParameter("role");
        String schoolId = request.getParameter("school_id");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        
        // 🔐 Hash password before saving
        String hashed = BCrypt.hashpw(password, BCrypt.gensalt());

        int roleId = 1; // default student

        if(roleParam.equalsIgnoreCase("manager"))
            roleId = 2;
        else if(roleParam.equalsIgnoreCase("admin"))
            roleId = 3;

        try(Connection conn = DBConnection.getConnection()){

            // 1️⃣ Check enrollment record
            String checkSql =
                "SELECT * FROM enrollment_records WHERE school_id=? AND email=? AND role_id=?";
            PreparedStatement ps = conn.prepareStatement(checkSql);
            ps.setString(1, schoolId);
            ps.setString(2, email);
            ps.setInt(3, roleId);

            ResultSet rs = ps.executeQuery();

            if(!rs.next()){
                response.sendRedirect("enrollment_not_found.jsp");
                return;
            }

            // 2️⃣ Check if already registered
            String userCheck = "SELECT user_id FROM users WHERE email=?";
            PreparedStatement ps2 = conn.prepareStatement(userCheck);
            ps2.setString(1, email);
            ResultSet rs2 = ps2.executeQuery();

            if(rs2.next()){
                response.sendRedirect("login.jsp?error=already_registered");
                return;
            }

            // 3️⃣ Generate OTP
            String otp = String.valueOf(100000 + new Random().nextInt(900000));

            HttpSession session = request.getSession();
            session.setAttribute("otp", otp);
            session.setAttribute("otpEmail", email);
            session.setAttribute("otpRoleId", roleId);
            session.setAttribute("otpSchoolId", schoolId);
            session.setAttribute("otpExpiry", System.currentTimeMillis() + (10 * 60 * 1000));
            session.setAttribute("otpVerified", false);

            EmailUtil.sendOTPEmailHTML(email, otp);

            response.sendRedirect("otp_verification.jsp");

        } catch(Exception e){
            e.printStackTrace();
        }
    }
}