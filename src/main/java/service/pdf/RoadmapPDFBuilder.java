package service.pdf;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import model.Roadmap;
import model.SubTopic;

public class RoadmapPDFBuilder {

	public String build(Roadmap roadmap, List<SubTopic> lessons) {

		// ================= pre-compute stats =================

		Set<String> subjects = new LinkedHashSet<>();
		Set<String> topicKeys = new LinkedHashSet<>(); // "subject::topic"

		Map<String, Integer> lessonsPerSubject = new LinkedHashMap<>();
		Map<String, Integer> topicsPerSubject = new LinkedHashMap<>();
		Map<String, Integer> lessonsPerTopic = new LinkedHashMap<>();
		Map<String, Integer> minutesPerTopic = new LinkedHashMap<>();

		int totalMinutes = 0;

		for (SubTopic lesson : lessons) {

			String subject = safe(lesson.getSubjectName());
			String topic = safe(lesson.getTopicName());
			String topicKey = subject + "::" + topic;

			subjects.add(subject);

			if (topicKeys.add(topicKey)) {
				topicsPerSubject.merge(subject, 1, Integer::sum);
			}

			lessonsPerSubject.merge(subject, 1, Integer::sum);
			lessonsPerTopic.merge(topicKey, 1, Integer::sum);

			int minutes = lesson.getEstimatedMinutes();
			totalMinutes += minutes;
			minutesPerTopic.merge(topicKey, minutes, Integer::sum);
		}

		int totalSubjects = subjects.size();
		int totalTopics = topicKeys.size();
		int totalLessons = lessons.size();
		double totalHours = Math.round((totalMinutes / 60.0) * 10) / 10.0;

		String generatedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy"));

		// ================= build HTML =================

		StringBuilder html = new StringBuilder();

		html.append(buildHead());
		html.append(buildCover(roadmap, totalLessons, totalHours, generatedDate));
		html.append(buildStatsPage(totalSubjects, totalTopics, totalLessons, totalHours));
		html.append(buildTOC(lessons));

		String currentSubject = "";
		String currentTopic = "";
		int chapterNumber = 0;
		int topicNoInSubject = 0;
		int lessonNoInTopic = 0;

		for (SubTopic lesson : lessons) {

			String subject = safe(lesson.getSubjectName());
			String topic = safe(lesson.getTopicName());
			String topicKey = subject + "::" + topic;

			if (!subject.equals(currentSubject)) {

				currentSubject = subject;
				currentTopic = "";
				chapterNumber++;
				topicNoInSubject = 0;

				html.append(buildChapterDivider(
						chapterNumber,
						subject,
						topicsPerSubject.getOrDefault(subject, 0),
						lessonsPerSubject.getOrDefault(subject, 0)));
			}

			if (!topic.equals(currentTopic)) {

				currentTopic = topic;
				lessonNoInTopic = 0;
				topicNoInSubject++;

				html.append(buildTopicDivider(
						subject,
						topic,
						topicNoInSubject,
						lessonsPerTopic.getOrDefault(topicKey, 0),
						minutesPerTopic.getOrDefault(topicKey, 0)));

							}

			lessonNoInTopic++;

			html.append("<div class=\"lesson\">");
			html.append(buildLessonHeader(lessonNoInTopic, lesson));

			if (lesson.getAiLearning() != null && !lesson.getAiLearning().isBlank()) {

				html.append(PDFHtmlCleaner.clean(lesson.getAiLearning()));

			} else {

				html.append("<p><i>Lesson not generated yet.</i></p>");
			}

			html.append("</div>");
			html.append("<div class=\"page-break\"></div>");
		}

		html.append(buildSummaryPage(totalSubjects, totalTopics, totalLessons, totalHours, generatedDate));
		html.append("</body></html>");

		return html.toString();
	}

	// ================= sections =================

	private String buildHead() {

		return """
				<!DOCTYPE html>
				<html>
				<head>
				<meta charset="UTF-8">
				<style>

				/* ==========================================================
				   THEME  (matches learning.jsp / syllabus.css "coffee" theme)
				   ========================================================== */

				:root {
				    --bg:            #f7f6f3;
				    --surface:       #ffffff;
				    --surface-2:     #fbfaf7;
				    --border:        #e8e6e0;
				    --text:          #22201c;
				    --mute:          #79756c;
				    --faint:         #a8a399;

				    --accent:        #b8741f;
				    --accent-fill:   #f0a84e;
				    --accent-soft:   #fcefdc;

				    --success:       #3f8f62;
				    --success-soft:  #e7f3ec;

				    --signal:        #3b5fce;
				    --signal-soft:   #eaeffd;

				    --danger:        #c24a3f;
				    --danger-soft:   #fbeae7;
				}

				* { box-sizing: border-box; }

				body {
				    font-family: "Noto Sans JP", Arial, sans-serif;
				    color: var(--text);
				    background: var(--bg);
				    font-size: 10pt;
				    line-height: 1.55;
				    text-align: justify;
				    margin: 0;
				}

				/* fixed-position watermark repeats on every printed page */
				.watermark {
				    position: fixed;
				    top: 45%;
				    left: 0;
				    right: 0;
				    text-align: center;
				    font-size: 60pt;
				    font-weight: 800;
				    color: rgba(184, 116, 31, 0.06);
				    transform: rotate(-30deg);
				    z-index: -1;
				    pointer-events: none;
				}

				/* ==========================================================
				   HEADINGS
				   ========================================================== */

				h1 {
				    color: var(--text);
				    font-size: 22pt;
				    border-bottom: 3px solid var(--accent);
				    padding-bottom: 10px;
				    margin: 0 0 24px 0;
				    page-break-after: avoid;
				}

				h2 {
				    color: var(--accent);
				    font-size: 16pt;
				    margin: 30px 0 12px 0;
				    page-break-after: avoid;
				}

				h3 {
				    color: var(--text);
				    font-size: 13pt;
				    margin: 22px 0 10px 0;
				    page-break-after: avoid;
				}

				h4 {
				    color: var(--mute);
				    font-size: 11pt;
				    margin: 18px 0 8px 0;
				    page-break-after: avoid;
				}

				p { margin-bottom: 6px; orphans: 3; widows: 3; }

				a { color: var(--accent); text-decoration: none; }

				/* ==========================================================
				   CODE
				   ========================================================== */

				code {
				    font-weight: bold;
				    color: #9a5f16;
				    background: var(--accent-soft);
				    padding: 2px 5px;
				    border-radius: 3px;
				    font-family: Consolas, monospace;
				    font-size: 95%;
				}

				pre {
				    padding: 20px;
				    margin: 22px 0;
				    border-radius: 10px;
				    background: #2b2620;
				    color: #f3ede2;
				    border-left: 5px solid var(--accent);
				    font-family: Consolas, monospace;
				    font-size: 5pt !important;
				    line-height: 1.6;
				    white-space: pre-wrap;
				    overflow-wrap: anywhere;
				    word-break: break-word;
				    page-break-inside: auto;
				    break-inside: auto;
				}

				pre code { padding: 0; background: none; color: #000000; font-size: inherit; font-family: inherit; }

				/* ==========================================================
				   TABLES
				   ========================================================== */

				table {
				    width: auto;
				    max-width: 100%;
				    margin: 20px auto;
				    border-collapse: collapse;
				    font-size: 9pt;
				    page-break-inside: auto;
				}

				thead { display: table-header-group; }

				th {
				    background: var(--accent);
				    color: white;
				    padding: 9px;
				    text-align: left;
				    font-size: 10pt;
				}

				td {
				    border: 1px solid var(--border);
				    padding: 7px;
				    vertical-align: top;
				    word-break: break-word;
				}

				tr { page-break-inside: avoid; }

				tbody tr:nth-child(even) { background: var(--surface-2); }

				/* ==========================================================
				   LISTS / BLOCKQUOTE / HR / IMG
				   ========================================================== */

				ul, ol { margin: 12px 0; padding-left: 24px; }
				li { margin-bottom: 8px; line-height: 1.6; page-break-inside: avoid; }

				blockquote {
				    border-left: 4px solid var(--accent);
				    background: var(--accent-soft);
				    padding: 12px 18px;
				    margin: 20px 0;
				    color: var(--mute);
				    font-style: italic;
				    page-break-inside: avoid;
				}

				hr { border: none; border-top: 1px solid var(--border); margin: 26px 0; }

				img {
				    display: block;
				    max-width: 100%;
				    margin: 20px auto;
				    border: 1px solid var(--border);
				    border-radius: 4px;
				    page-break-inside: avoid;
				}

				strong { color: var(--text); }

				/* ==========================================================
				   CALLOUTS  (matched by the lesson prompt's semantic classes)
				   ========================================================== */

				.callout, .note, .warning, .success, .practice-block, .quick-revision,
				.pro-tip, .interview-tip, .remember, .important, .goal {
				    border-radius: 6px;
				    padding: 14px 18px;
				    margin: 18px 0;
				    page-break-inside: avoid;
				}

				.callout, .note   { background: var(--signal-soft); border-left: 5px solid var(--signal); }
				.warning          { background: var(--accent-soft); border-left: 5px solid var(--accent); }
				.success          { background: var(--success-soft); border-left: 5px solid var(--success); }
				.practice-block   { background: var(--success-soft); border: 1px solid var(--success); border-left: 5px solid var(--success); }
				.quick-revision   { background: var(--accent-soft); border: 2px solid var(--accent); padding: 18px; }
				.quick-revision h2 { margin-top: 0; }
				.pro-tip          { background: #f4effc; border-left: 5px solid #7c5cbf; }
				.interview-tip    { background: var(--accent-soft); border-left: 5px solid #8a5a12; }
				.remember         { background: #eaf6f4; border-left: 5px solid #2f8f80; }
				.important        { background: var(--danger-soft); border-left: 5px solid var(--danger); }
				.goal             { background: var(--signal-soft); border-left: 5px solid #4c4fc9; }

				/* ==========================================================
				   PAGE BREAK UTILITIES
				   ========================================================== */

				.page-break { page-break-before: always; }
				.no-break   { page-break-inside: avoid; }

				section { page-break-inside: avoid; break-inside: avoid; margin-bottom: 24px; }

				h1 + *, h2 + *, h3 + *, h4 + * { page-break-before: avoid; break-before: avoid; }

				/* ==========================================================
				   COVER PAGE  (redesigned — deep charcoal/espresso base,
				   single warm accent doing the work instead of a brown wash,
				   real type hierarchy, quiet corner ornament instead of
				   nothing-in-particular whitespace)
				   ========================================================== */

				.cover {
				    position: relative;
				    height: 247mm;
				    display: flex;
				    flex-direction: column;
				    justify-content: center;
				    align-items: flex-start;
				    text-align: left;
				    color: #f4ede2;
				    background: radial-gradient(circle at 85% 12%, rgba(240,168,78,0.16), transparent 55%),
				                linear-gradient(160deg, #17130f 0%, #241c14 55%, #2f2318 100%);
				    overflow: hidden;
				    padding: 56px 60px;
				}

				.cover::before {
				    content: "";
				    position: absolute;
				    top: -120px;
				    right: -120px;
				    width: 360px;
				    height: 360px;
				    border-radius: 50%;
				    border: 1px solid rgba(240,168,78,0.25);
				}

				.cover::after {
				    content: "";
				    position: absolute;
				    top: -60px;
				    right: -60px;
				    width: 220px;
				    height: 220px;
				    border-radius: 50%;
				    border: 1px solid rgba(240,168,78,0.35);
				}

				.cover .eyebrow-row {
				    display: flex;
				    align-items: center;
				    gap: 12px;
				    margin-bottom: 60px;
				}

				.cover .eyebrow-row .dot {
				    width: 8px;
				    height: 8px;
				    border-radius: 50%;
				    background: var(--accent-fill);
				}

				.cover .brand {
				    font-size: 11pt;
				    letter-spacing: 6px;
				    font-weight: 700;
				    color: #e7c78f;
				    text-transform: uppercase;
				}

				.cover .kicker {
				    font-size: 9.5pt;
				    letter-spacing: 2px;
				    text-transform: uppercase;
				    color: rgba(244,237,226,0.55);
				    margin-bottom: 14px;
				}

				.cover h1 {
				    color: #fffaf3;
				    border: none;
				    font-size: 34pt;
				    line-height: 1.15;
				    font-weight: 800;
				    margin: 0 0 20px 0;
				    padding: 0;
				    max-width: 520px;
				}

				.cover .accent-rule {
				    width: 64px;
				    height: 4px;
				    background: var(--accent-fill);
				    border-radius: 2px;
				    margin: 4px 0 22px 0;
				}

				.cover .description {
				    font-size: 11.5pt;
				    line-height: 1.6;
				    color: rgba(244,237,226,0.78);
				    max-width: 440px;
				    text-align: left;
				}

				.cover .badges {
				    display: flex;
				    gap: 14px;
				    margin-top: 46px;
				}

				.cover .badge {
				    background: rgba(255,255,255,0.06);
				    border: 1px solid rgba(240,168,78,0.3);
				    border-radius: 10px;
				    padding: 14px 26px;
				    text-align: left;
				    min-width: 110px;
				}

				.cover .badge strong {
				    display: block;
				    font-size: 20pt;
				    font-weight: 800;
				    color: var(--accent-fill);
				    line-height: 1.2;
				}

				.cover .badge span {
				    font-size: 8pt;
				    letter-spacing: 1px;
				    text-transform: uppercase;
				    color: rgba(244,237,226,0.6);
				}

				.cover .generated {
				    position: absolute;
				    bottom: 50px;
				    left: 60px;
				    font-size: 8.5pt;
				    letter-spacing: 1px;
				    color: rgba(244,237,226,0.45);
				}

				/* ==========================================================
				   STATS PAGE
				   ========================================================== */

				.stats-grid { display: flex; flex-wrap: wrap; gap: 16px; margin-top: 24px; }

				.stat-card {
				    flex: 1 1 40%;
				    background: var(--surface-2);
				    border: 1px solid var(--border);
				    border-left: 5px solid var(--accent);
				    border-radius: 8px;
				    padding: 22px;
				    text-align: center;
				}

				.stat-card .stat-value { font-size: 26pt; font-weight: 700; color: var(--text); }

				.stat-card .stat-label {
				    font-size: 9pt;
				    color: var(--mute);
				    text-transform: uppercase;
				    letter-spacing: 1px;
				    margin-top: 4px;
				}

				/* ==========================================================
				   TABLE OF CONTENTS  (dotted leaders)
				   ========================================================== */

				.toc-subject { font-weight: 700; font-size: 12pt; color: var(--text); margin-top: 18px; }

				.toc-topic-row {
				    display: flex;
				    align-items: baseline;
				    margin: 6px 0 6px 20px;
				}

				.toc-topic-row .label { white-space: nowrap; font-size: 10pt; color: var(--mute); }

				.toc-topic-row .dots {
				    flex: 1;
				    border-bottom: 1px dotted var(--faint);
				    margin: 0 6px;
				    position: relative;
				    top: -4px;
				}

				/* ==========================================================
				   CHAPTER DIVIDER
				   ========================================================== */

				.chapter-divider {
				    height: 250mm;
				    display: flex;
				    flex-direction: column;
				    justify-content: center;
				    align-items: center;
				    text-align: center;
				}

				.chapter-divider .chapter-label {
				    font-size: 11pt;
				    letter-spacing: 3px;
				    color: var(--accent);
				    text-transform: uppercase;
				    margin-bottom: 14px;
				}

				.chapter-divider h1 { border: none; font-size: 28pt; color: var(--text); margin: 0; }

				.chapter-divider .divider-line {
				    width: 80px;
				    border: none;
				    border-top: 3px solid var(--accent);
				    margin: 24px 0;
				}

				.chapter-divider .chapter-meta { font-size: 10pt; color: var(--mute); }

				/* ==========================================================
				   TOPIC DIVIDER  (secondary partition page, same idea as
				   the chapter divider but lighter-weight to signal it's
				   one level down in the hierarchy)
				   ========================================================== */

				.topic-divider {
				    height: 250mm;
				    display: flex;
				    flex-direction: column;
				    justify-content: center;
				    align-items: center;
				    text-align: center;
				}

				.topic-divider .topic-breadcrumb {
				    font-size: 9pt;
				    letter-spacing: 2px;
				    text-transform: uppercase;
				    color: var(--mute);
				    margin-bottom: 10px;
				}

				.topic-divider .topic-label {
				    font-size: 10pt;
				    letter-spacing: 3px;
				    color: var(--accent);
				    text-transform: uppercase;
				    margin-bottom: 14px;
				}

				.topic-divider h2 {
				    border: none;
				    font-size: 24pt;
				    color: var(--text);
				    margin: 0;
				}

				.topic-divider .divider-line-sm {
				    width: 60px;
				    border: none;
				    border-top: 2px solid var(--accent);
				    margin: 20px 0;
				}

				.topic-divider .topic-divider-meta {
				    font-size: 10pt;
				    color: var(--mute);
				}

				/* ==========================================================
				   TOPIC CARD  (dark banner, matches cover's palette so a
				   chapter's topic reads like a section title, not a box)
				   ========================================================== */

				.topic-card {
				    position: relative;
				    display: flex;
				    align-items: center;
				    gap: 16px;
				    background: linear-gradient(120deg, #241c14 0%, #2f2318 100%);
				    border-radius: 10px;
				    padding: 18px 22px;
				    margin: 22px 0 26px 0;
				    page-break-inside: avoid;
				    overflow: hidden;
				}

				.topic-card::after {
				    content: "";
				    position: absolute;
				    top: 0; bottom: 0; right: -20px;
				    width: 90px;
				    background: radial-gradient(circle, rgba(240,168,78,0.18), transparent 70%);
				}

				.topic-card .topic-index {
				    flex: 0 0 auto;
				    width: 38px;
				    height: 38px;
				    border-radius: 50%;
				    border: 1px solid rgba(240,168,78,0.4);
				    display: flex;
				    align-items: center;
				    justify-content: center;
				    color: var(--accent-fill);
				    font-size: 10pt;
				    font-weight: 700;
				}

				.topic-card .topic-body { flex: 1 1 auto; z-index: 1; }

				.topic-card .breadcrumb {
				    font-size: 8pt;
				    color: rgba(244,237,226,0.55);
				    text-transform: uppercase;
				    letter-spacing: 1.5px;
				    margin-bottom: 3px;
				}

				.topic-card h3 { margin: 0; color: #fffaf3; font-size: 13pt; }

				.topic-card .topic-meta {
				    flex: 0 0 auto;
				    display: flex;
				    flex-direction: column;
				    align-items: flex-end;
				    gap: 3px;
				    font-size: 8.5pt;
				    color: rgba(244,237,226,0.65);
				    z-index: 1;
				    white-space: nowrap;
				}

				/* ==========================================================
				   LESSON HEADER  (replaces the plain <h4> lesson title)
				   ========================================================== */

				.lesson-header {
				    display: flex;
				    align-items: flex-start;
				    gap: 14px;
				    background: var(--surface);
				    border: 1px solid var(--border);
				    border-radius: 8px;
				    padding: 16px 20px;
				    margin: 0 0 20px 0;
				    box-shadow: 0 1px 0 var(--border);
				    page-break-inside: avoid;
				    page-break-after: avoid;
				}

				.lesson-header .lesson-index {
				    flex: 0 0 auto;
				    width: 30px;
				    height: 30px;
				    border-radius: 8px;
				    background: var(--accent-soft);
				    color: var(--accent);
				    font-size: 10pt;
				    font-weight: 800;
				    display: flex;
				    align-items: center;
				    justify-content: center;
				}

				.lesson-header .lesson-body { flex: 1 1 auto; }

				.lesson-header .eyebrow {
				    font-size: 8pt;
				    font-weight: 700;
				    color: var(--mute);
				    text-transform: uppercase;
				    letter-spacing: 1.5px;
				    margin-bottom: 4px;
				}

				.lesson-header h4 {
				    margin: 0 0 10px 0;
				    color: var(--text);
				    font-size: 14pt;
				    font-weight: 700;
				}

				.lesson-header .lesson-meta { display: flex; gap: 10px; }

				.lesson-header .pill {
				    display: inline-block;
				    font-size: 8pt;
				    font-weight: 600;
				    padding: 3px 10px;
				    border-radius: 20px;
				}

				.pill.difficulty-easy   { background: var(--success-soft); color: var(--success); }
				.pill.difficulty-medium { background: var(--accent-soft);  color: var(--accent);  }
				.pill.difficulty-hard   { background: var(--danger-soft);  color: var(--danger);  }
				.pill.time              { background: var(--surface-2); color: var(--mute); border: 1px solid var(--border); }

				/* ==========================================================
				   SUMMARY / PROGRESS PAGE
				   ========================================================== */

				.summary-page {
				    height: 250mm;
				    display: flex;
				    flex-direction: column;
				    justify-content: center;
				    align-items: center;
				    text-align: center;
				}

				.summary-page .footer-brand {
				    margin-top: 40px;
				    font-size: 10pt;
				    color: var(--faint);
				    letter-spacing: 2px;
				    text-transform: uppercase;
				}

				</style>
				</head>
				<body>
				<div class="watermark">DEVTRACKER</div>
				""";
	}

	private String buildCover(Roadmap roadmap, int totalLessons, double totalHours, String generatedDate) {

		StringBuilder sb = new StringBuilder();

		sb.append("<div class=\"cover\">");

		sb.append("<div class=\"eyebrow-row\"><div class=\"dot\"></div><div class=\"brand\">DEVTRACKER</div></div>");

		sb.append("<div class=\"kicker\">Learning Roadmap</div>");
		sb.append("<h1>").append(escape(roadmap.getTitle())).append("</h1>");
		sb.append("<div class=\"accent-rule\"></div>");

		if (roadmap.getDescription() != null && !roadmap.getDescription().isBlank()) {
			sb.append("<p class=\"description\">").append(escape(roadmap.getDescription())).append("</p>");
		}

		sb.append("<div class=\"badges\">");
		sb.append("<div class=\"badge\"><strong>").append(totalLessons).append("</strong><span>Lessons</span></div>");
		sb.append("<div class=\"badge\"><strong>").append(formatHours(totalHours)).append("</strong><span>Estimated</span></div>");
		sb.append("</div>");

		sb.append("<div class=\"generated\">GENERATED ON ").append(generatedDate.toUpperCase()).append("</div>");
		sb.append("</div>");
		sb.append("<div class=\"page-break\"></div>");

		return sb.toString();
	}

	private String buildStatsPage(int subjects, int topics, int lessons, double hours) {

		StringBuilder sb = new StringBuilder();

		sb.append("<h2>Roadmap Statistics</h2>");
		sb.append("<div class=\"stats-grid\">");
		sb.append(statCard(subjects, "Subjects"));
		sb.append(statCard(topics, "Topics"));
		sb.append(statCard(lessons, "Lessons"));
		sb.append(statCard(formatHours(hours), "Estimated Time"));
		sb.append("</div>");
		sb.append("<div class=\"page-break\"></div>");

		return sb.toString();
	}

	private String statCard(Object value, String label) {
		return "<div class=\"stat-card\"><div class=\"stat-value\">" + value
				+ "</div><div class=\"stat-label\">" + label + "</div></div>";
	}

	private String buildTOC(List<SubTopic> lessons) {

		StringBuilder sb = new StringBuilder();

		sb.append("<h2>Table of Contents</h2>");

		String currentSubject = "";
		String currentTopic = "";
		int subjectNo = 0;
		int topicNo = 0;

		for (SubTopic lesson : lessons) {

			String subject = safe(lesson.getSubjectName());
			String topic = safe(lesson.getTopicName());

			if (!subject.equals(currentSubject)) {

				currentSubject = subject;
				subjectNo++;
				topicNo = 0;

				sb.append("<div class=\"toc-subject\">").append(subjectNo).append(". ")
						.append(escape(subject)).append("</div>");

				currentTopic = "";
			}

			if (!topic.equals(currentTopic)) {

				currentTopic = topic;
				topicNo++;

				sb.append("<div class=\"toc-topic-row\">")
						.append("<span class=\"label\">").append(subjectNo).append(".").append(topicNo)
						.append("&nbsp; ").append(escape(topic)).append("</span>")
						.append("<span class=\"dots\"></span>")
						.append("</div>");
			}
		}

		sb.append("<div class=\"page-break\"></div>");

		return sb.toString();
	}

	private String buildChapterDivider(int chapterNumber, String subject, int topicCount, int lessonCount) {

		StringBuilder sb = new StringBuilder();

		sb.append("<div class=\"chapter-divider\">");
		sb.append("<div class=\"chapter-label\">Chapter ").append(chapterNumber).append("</div>");
		sb.append("<h1>").append(escape(subject)).append("</h1>");
		sb.append("<hr class=\"divider-line\">");
		sb.append("<div class=\"chapter-meta\">").append(topicCount).append(" Topics &nbsp;&bull;&nbsp; ")
				.append(lessonCount).append(" Lessons</div>");
		sb.append("</div>");
		sb.append("<div class=\"page-break\"></div>");

		return sb.toString();
	}

	private String buildTopicDivider(String subject, String topic, int topicNoInSubject, int lessonCount, int minutes) {

		StringBuilder sb = new StringBuilder();
		sb.append("<div class=\"page-break\"></div>");
		sb.append("<div class=\"topic-divider\">");
		sb.append("<div class=\"topic-breadcrumb\">").append(escape(subject)).append("</div>");
		sb.append("<div class=\"topic-label\">Topic ").append(topicNoInSubject).append("</div>");
		sb.append("<h2>").append(escape(topic)).append("</h2>");
		sb.append("<hr class=\"divider-line-sm\">");
		sb.append("<div class=\"topic-divider-meta\">").append(lessonCount).append(" Lessons &nbsp;&bull;&nbsp; ~")
				.append(formatHours(Math.round((minutes / 60.0) * 10) / 10.0)).append("</div>");
		sb.append("</div>");
		sb.append("<div class=\"page-break\"></div>");

		return sb.toString();
	}

	

	private String buildLessonHeader(int lessonNoInTopic, SubTopic lesson) {

		StringBuilder sb = new StringBuilder();

		String difficulty = lesson.getDifficulty() == null ? "Medium" : lesson.getDifficulty();
		String difficultyClass = switch (difficulty.toLowerCase()) {
			case "easy" -> "difficulty-easy";
			case "hard" -> "difficulty-hard";
			default -> "difficulty-medium";
		};

		sb.append("<div class=\"lesson-header\">");
		sb.append("<div class=\"lesson-index\">").append(lessonNoInTopic).append("</div>");
		sb.append("<div class=\"lesson-body\">");
		sb.append("<h4>").append(escape(lesson.getName())).append("</h4>");
		sb.append("<div class=\"lesson-meta\">");
		sb.append("</div>");
		sb.append("</div>");
		sb.append("</div>");

		return sb.toString();
	}

	private String buildSummaryPage(int subjects, int topics, int lessons, double hours, String generatedDate) {

		StringBuilder sb = new StringBuilder();

		sb.append("<div class=\"page-break\"></div>");
		sb.append("<div class=\"summary-page\">");
		sb.append("<h1 style=\"border:none;\">Roadmap Summary</h1>");
		sb.append("<div class=\"stats-grid\" style=\"margin-top:30px; max-width:420px;\">");
		sb.append(statCard(subjects, "Subjects"));
		sb.append(statCard(topics, "Topics"));
		sb.append(statCard(lessons, "Lessons"));
		sb.append(statCard(formatHours(hours), "Estimated Time"));
		sb.append("</div>");
		sb.append("<div class=\"generated\">Generated on ").append(generatedDate).append("</div>");
		sb.append("<div class=\"footer-brand\">Generated by DevTracker</div>");
		sb.append("</div>");

		return sb.toString();
	}

	// ================= helpers =================

	private String formatHours(double hours) {
		return (hours == Math.floor(hours) ? String.valueOf((int) hours) : String.valueOf(hours)) + "h";
	}

	private String safe(String s) {
		return (s == null || s.isBlank()) ? "General" : s;
	}

	private String escape(String text) {
		if (text == null) return "";
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}