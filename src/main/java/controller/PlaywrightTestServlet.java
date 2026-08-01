package controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import dao.SubTopicDAO;
import model.SubTopic;
import service.pdf.PlaywrightPDFService;
import service.pdf.builder.LessonPDFBuilder;

@WebServlet("/playwrightTest")
public class PlaywrightTestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int subtopicId = Integer.parseInt(request.getParameter("subtopicId"));

        SubTopicDAO dao = new SubTopicDAO();
        SubTopic subTopic = dao.getSubTopicById(subtopicId);

        if (subTopic == null || subTopic.getAiLearning() == null) {
            response.getWriter().println("Lesson not found.");
            return;
        }

        LessonPDFBuilder builder = new LessonPDFBuilder();

        String html = builder.build(subTopic);

        PlaywrightPDFService pdfService = new PlaywrightPDFService();

        byte[] pdf = pdfService.generatePdf(html);

        String fileName = URLEncoder.encode(
                subTopic.getName(),
                StandardCharsets.UTF_8)
                .replace("+", "%20");

        response.setContentType("application/pdf");
        response.setHeader(
            "Content-Disposition",
            "attachment; filename*=UTF-8''" + fileName + ".pdf");

        response.getOutputStream().write(pdf);
    }
}