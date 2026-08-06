package controller;

import java.io.IOException;
import dao.RememberTokenDAO;
import model.User;
import util.RememberMeUtil;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		HttpSession session = request.getSession(false);

		if (session != null) {

			User user = (User) session.getAttribute("user");

			if (user != null) {

				RememberTokenDAO rememberDAO = new RememberTokenDAO();

				rememberDAO.deleteUserTokens(user.getId());

			}

			session.invalidate();

		}

		RememberMeUtil.deleteCookie(response);

		response.sendRedirect("login.jsp");

	}

}