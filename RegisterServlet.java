import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String firstName = request.getParameter("first_name");
        String lastName = request.getParameter("last_name");
        String userData = request.getParameter("user_data");
        String password = request.getParameter("password");

        // Assuming OTP generation and validation process is done here
        boolean otpValid = validateOTP(request.getParameter("otp"));

        if (otpValid) {
            storeUserData(firstName, lastName, userData, password);

            // Storing user data in session attributes
            HttpSession session = request.getSession();
            session.setAttribute("first_name", firstName);
            session.setAttribute("last_name", lastName);

            response.sendRedirect("/success");
        } else {
            response.sendRedirect("/error");
        }
    }

    private boolean validateOTP(String otp) {
        // Implement OTP validation logic
        return true; // Placeholder
    }

    private void storeUserData(String firstName, String lastName, String userData, String password) {
        // Implement data storage logic here (use database connection, etc.)
    }
}
