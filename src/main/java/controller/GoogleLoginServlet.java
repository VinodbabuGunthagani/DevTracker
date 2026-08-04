package controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import service.google.GoogleOAuthService;

@WebServlet("/google-login")
public class GoogleLoginServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		GoogleOAuthService oauth = new GoogleOAuthService();

		String url = oauth.getAuthorizationUrl(request);
		System.out.println("Redirect URI: " + url);
		response.sendRedirect(url);

	}

}