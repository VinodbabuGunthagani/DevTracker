package controller;

import java.io.IOException;
import java.net.URLEncoder;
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
import dao.SubTopicDAO;

import model.Roadmap;
import model.SubTopic;

import service.pdf.PlaywrightPDFService;
import service.pdf.RoadmapPDFBuilder;

@WebServlet("/downloadRoadmapPDF")
public class DownloadRoadmapPDFServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int roadmapId = Integer.parseInt(request.getParameter("roadmapId"));

        RoadmapDAO roadmapDAO = new RoadmapDAO();
        SubTopicDAO subTopicDAO = new SubTopicDAO();

        // Load roadmap
        Roadmap roadmap = roadmapDAO.getRoadmapById(roadmapId);

        if (roadmap == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Roadmap not found.");
            return;
        }

        // Load every lesson in the roadmap
        List<SubTopic> lessons = subTopicDAO.getRoadmapLessons(roadmapId);

        // Build HTML
        RoadmapPDFBuilder builder = new RoadmapPDFBuilder();
        String html = builder.build(roadmap, lessons);

        // ---------- DEBUG ----------
        try {

            Path debugFile = Path.of(
                    System.getProperty("java.io.tmpdir"),
                    "roadmap-debug.html");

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
        // ---------------------------

        // Generate PDF using Playwright
        PlaywrightPDFService pdfService = new PlaywrightPDFService();

        byte[] pdf = pdfService.generatePdf(html);

        // Download file name
        String fileName = URLEncoder.encode(
                roadmap.getTitle(),
                StandardCharsets.UTF_8)
                .replace("+", "%20");

        response.setContentType("application/pdf");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename*=UTF-8''" + fileName + ".pdf");

        response.setContentLength(pdf.length);

        response.getOutputStream().write(pdf);
        response.getOutputStream().flush();
    }
}