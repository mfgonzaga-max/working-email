package controller;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/VerifyOTPServlet")
public class VerifyOTPServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        if("status".equals(request.getParameter("action"))){

            Boolean verified =
                (Boolean) request.getSession().getAttribute("otpVerified");

            if(Boolean.TRUE.equals(verified)){
                response.getWriter().write("VERIFIED");
            } else {
                response.getWriter().write("PENDING");
            }
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String enteredOtp = request.getParameter("otp");
        HttpSession session = request.getSession();

        String realOtp = (String) session.getAttribute("otp");
        Long expiry = (Long) session.getAttribute("otpExpiry");

        if(realOtp == null || expiry == null){
            response.sendRedirect("register.jsp");
            return;
        }

        if(System.currentTimeMillis() > expiry){
            response.sendRedirect("otp_verification.jsp?error=expired");
            return;
        }

        if(realOtp.equals(enteredOtp)){
            session.setAttribute("otpVerified", true);
        }

        response.sendRedirect("otp_verification.jsp");
    }
}