package controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.RoadmapDAO;
import dao.SubjectDAO;
import dao.SubTopicDAO;
import dao.TopicDAO;

import model.Roadmap;
import model.Subject;
import model.SubTopic;
import model.Topic;

import service.pdf.PDFService;
import service.pdf.RoadmapPDFBuilder;

@WebServlet("/downloadRoadmapPDF")
public class DownloadRoadmapPDFServlet extends HttpServlet {

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		int roadmapId = Integer.parseInt(request.getParameter("roadmapId"));

		// DAOs
		RoadmapDAO roadmapDAO = new RoadmapDAO();
		SubjectDAO subjectDAO = new SubjectDAO();
		TopicDAO topicDAO = new TopicDAO();
		SubTopicDAO subDAO = new SubTopicDAO();

		// Load roadmap
		Roadmap roadmap = roadmapDAO.getRoadmapById(roadmapId);

		if (roadmap == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "Roadmap not found.");
			return;
		}

		List<Subject> subjects = subjectDAO.getSubjectsByRoadmap(roadmapId);

		for (Subject subject : subjects) {

			subject.setProgress(topicDAO.getSubjectProgress(subject.getId()));

			List<Topic> topics = topicDAO.getTopicsBySubject(subject.getId());

			for (Topic topic : topics) {

				topic.setProgress(subDAO.getProgress(topic.getId()));

				List<SubTopic> subTopics = subDAO.getSubTopicsByTopic(topic.getId());

				topic.setSubtopics(subTopics);
			}

			subject.setTopics(topics);
		}

		roadmap.setSubjects(subjects);

		// Build HTML
		RoadmapPDFBuilder builder = new RoadmapPDFBuilder();
		String html = builder.build(roadmap);

		// ---------------- DEBUG ----------------
		try {

			Path debugFile = Path.of(System.getProperty("java.io.tmpdir"), "roadmap-debug.html");

			Files.writeString(
					debugFile,
					html,
					StandardCharsets.UTF_8);

			System.out.println("==========================================");
			System.out.println("Roadmap HTML saved to:");
			System.out.println(debugFile.toAbsolutePath());
			System.out.println("==========================================");

		} catch (Exception ex) {

			System.out.println("Failed to save debug HTML");
			ex.printStackTrace();

		}
		// ---------------------------------------

		// Load CSS
		InputStream cssStream = getServletContext().getResourceAsStream("/css/pdf-theme.css");

		if (cssStream == null) {
			throw new ServletException("Unable to load /css/pdf-theme.css");
		}

		String css = new String(cssStream.readAllBytes(), StandardCharsets.UTF_8);

		// Generate PDF
		PDFService pdfService = new PDFService();

		byte[] pdf;

		try {

			pdf = pdfService.generateLessonPDF(
					html,
					css,
					getServletContext());

		} catch (Exception e) {

			throw new ServletException("Failed to generate roadmap PDF.", e);

		}

		// Download response
		response.setContentType("application/pdf");

		response.setHeader(
				"Content-Disposition",
				"attachment; filename=\"" + sanitizeFileName(roadmap.getTitle()) + ".pdf\"");

		response.setContentLength(pdf.length);

		response.getOutputStream().write(pdf);
		response.getOutputStream().flush();
	}

	private String sanitizeFileName(String fileName) {

		if (fileName == null || fileName.isBlank()) {
			return "Roadmap";
		}

		return fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
	}
}