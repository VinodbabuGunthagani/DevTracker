package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dao.UserDAO;
import model.GoogleUser;
import model.User;
import service.google.GoogleOAuthService;

@WebServlet("/google-callback")
public class GoogleCallbackServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String code = request.getParameter("code");

        if (code == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        GoogleOAuthService oauth = new GoogleOAuthService();

        GoogleUser googleUser = oauth.exchangeCodeForUser(code, request);

        UserDAO dao = new UserDAO();

        // Check if user already exists
        User user = dao.getUserByEmail(googleUser.getEmail());

        // Create Google account if first login
        if (user == null) {

            user = dao.createGoogleUser(googleUser);

        }

        // Login
        HttpSession oldSession = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = request.getSession(true);

        session.setAttribute("user", user);

        session.setMaxInactiveInterval(30 * 60);

        response.sendRedirect("dashboard.jsp");

    }

}