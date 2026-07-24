package service.pdf;

import model.Roadmap;
import model.Subject;
import model.Topic;
import model.SubTopic;

public class RoadmapPDFBuilder {

	public String build(Roadmap roadmap) {

		StringBuilder html = new StringBuilder();

		html.append("""
				<!DOCTYPE html>
				<html>
				<head>
				<meta charset="UTF-8"/>
				</head>
				<body>
				""");

		// Cover
		html.append("<h1>").append(escape(roadmap.getTitle())).append("</h1>");

		if (roadmap.getDescription() != null && !roadmap.getDescription().isBlank()) {
			html.append("<p>")
			    .append(escape(roadmap.getDescription()))
			    .append("</p>");
		}

		html.append("<hr/>");

		for (Subject subject : roadmap.getSubjects()) {

			html.append("<h2>")
			    .append(escape(subject.getName()))
			    .append("</h2>");

			for (Topic topic : subject.getTopics()) {

				html.append("<h3>")
				    .append(escape(topic.getName()))
				    .append("</h3>");

				for (SubTopic sub : topic.getSubtopics()) {

					html.append("<h4>")
					    .append(escape(sub.getName()))
					    .append("</h4>");

					if (sub.getAiLearning() != null &&
					    !sub.getAiLearning().isBlank()) {

						String lesson =
								PDFHtmlCleaner.clean(sub.getAiLearning());

						html.append(lesson);

					} else {

						html.append("<p><i>Lesson not generated.</i></p>");
					}

					html.append("""
							<div style="page-break-after:always;"></div>
							""");
				}
			}
		}

		html.append("""
				</body>
				</html>
				""");

		return html.toString();
	}

	private String escape(String text) {

		if (text == null)
			return "";

		return text.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;");
	}
}