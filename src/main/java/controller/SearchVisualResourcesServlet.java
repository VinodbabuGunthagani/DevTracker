
package controller;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.google.gson.Gson;

import dao.SubTopicDAO;
import model.SubTopic;
import model.User;
import model.VisualResource;
import service.visual.VisualSearchService;

@WebServlet("/searchVisualResources")
public class SearchVisualResourcesServlet extends HttpServlet {

	private final Gson gson = new Gson();

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		try {
			// 1. Check login session
			HttpSession session = request.getSession(false);

			if (session == null) {
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.getWriter().write("{\"error\":\"Please log in.\"}");
				return;
			}

			User user = (User) session.getAttribute("user");

			if (user == null) {
				response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
				response.getWriter().write("{\"error\":\"Please log in.\"}");
				return;
			}

			// 2. Validate subtopic ID
			int subtopicId;

			try {
				subtopicId = Integer.parseInt(request.getParameter("subtopicId"));
			} catch (Exception e) {
				response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				response.getWriter().write("{\"error\":\"Invalid subtopic ID.\"}");
				return;
			}

			// 3. Check subtopic ownership
			SubTopicDAO subDAO = new SubTopicDAO();

			if (!subDAO.belongsToUser(subtopicId, user.getId())) {
				response.setStatus(HttpServletResponse.SC_FORBIDDEN);
				response.getWriter().write("{\"error\":\"Access denied.\"}");
				return;
			}

			// 4. Load subtopic
			SubTopic subtopic = subDAO.getSubTopicById(subtopicId);

			if (subtopic == null) {
				response.setStatus(HttpServletResponse.SC_NOT_FOUND);
				response.getWriter().write("{\"error\":\"Subtopic not found.\"}");
				return;
			}

			// 5. Search images and cache results
			VisualSearchService visualService = new VisualSearchService();

			List<VisualResource> resources = visualService.searchAndCache(subtopic);

			// 6. Return JSON
			response.getWriter().write(gson.toJson(resources));

		} catch (Exception e) {
			e.printStackTrace();

			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

			response.getWriter().write("{\"error\":\"Unable to load visual resources.\"}");
		}
	}
}
