package filter;

import java.io.IOException;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

import dao.RememberTokenDAO;
import model.User;
import util.RememberMeUtil;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request,
			ServletResponse response,
			FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse res = (HttpServletResponse) response;

		String path = req.getRequestURI().substring(req.getContextPath().length());

		HttpSession session = req.getSession(false);

		User user = null;

		if (session != null) {
			user = (User) session.getAttribute("user");
		}

		System.out.println(
				"Path: " + path +
				" | Session: " + (session != null) +
				" | User: " + (user != null ? user.getName() : "NULL"));

		// =====================================
		// Existing Session
		// =====================================
		if (user != null) {

			// Don't show login page if already logged in
			if (path.equals("/login.jsp")) {

				res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
				return;

			}

			chain.doFilter(request, response);
			return;

		}

		// =====================================
		// Remember Me
		// =====================================
		Cookie[] cookies = req.getCookies();

		if (cookies != null) {

			RememberTokenDAO rememberDAO = new RememberTokenDAO();

			for (Cookie cookie : cookies) {

				if ("remember_me".equals(cookie.getName())) {

					String tokenHash = RememberMeUtil.hashToken(cookie.getValue());

					User rememberedUser = rememberDAO.findUserByToken(tokenHash);

					if (rememberedUser != null) {

						HttpSession newSession = req.getSession(true);

						newSession.setAttribute("user", rememberedUser);

						newSession.setMaxInactiveInterval(30 * 60);

						// Don't show login page after automatic login
						if (path.equals("/login.jsp")) {

							res.sendRedirect(req.getContextPath() + "/dashboard.jsp");
							return;

						}

						chain.doFilter(request, response);
						return;

					} else {

						RememberMeUtil.deleteCookie(res);

					}

				}

			}

		}

		// =====================================
		// Public Resources
		// =====================================
		if (path.equals("/login")
				|| path.equals("/register")
				|| path.equals("/logout")
				|| path.equals("/login.jsp")
				|| path.equals("/register.jsp")
				|| path.equals("/google-login")
				|| path.equals("/google-callback")
				|| path.startsWith("/css/")
				|| path.startsWith("/js/")
				|| path.startsWith("/images/")
				|| path.startsWith("/includes/")) {

			chain.doFilter(request, response);
			return;

		}

		// =====================================
		// Not Authenticated
		// =====================================
		res.sendRedirect(req.getContextPath() + "/login.jsp");

	}

}