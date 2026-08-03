package service.pdf;

import java.util.List;

import model.Roadmap;
import model.SubTopic;

public class RoadmapPDFBuilder {

	public String build(Roadmap roadmap, List<SubTopic> lessons) {

		StringBuilder html = new StringBuilder();

		html.append("""
				<!DOCTYPE html>
				<html>
				<head>
				    <meta charset="UTF-8">
				                   <style>

<link rel="stylesheet"
                      href="http://localhost:8080/DevTracker/css/learning.css">
/* ==========================================================
   DevTracker PDF Theme
   Optimized for OpenHTMLToPDF
   ========================================================== */


/* ==========================================================
   PAGE
   ========================================================== */

@page {
    size: A4;
    margin: 15mm 10mm 15mm 10mm;

    @bottom-right {
        content: counter(page);
        font-size: 10pt;
        color: #777777;
        font-family: "Noto Sans JP", Arial, sans-serif;
    }
}

/* ==========================================================
   BODY
   ========================================================== */

body {
    font-family: "Noto Sans JP", Arial, sans-serif;
    color: #222;
    font-size: 10pt;
    line-height: 1.55;
    text-align: justify;
}


/* ==========================================================
   HEADINGS
   ========================================================== */

h1 {
    color: #1E3A8A;
    font-family: "Noto Sans JP", Arial, sans-serif;
    font-size: 22pt;
    border-bottom: 3px solid #2563EB;
    padding-bottom: 10px;
    margin-top: 0;
    margin-bottom: 24px;
    page-break-after: avoid;
}

h2 {
    color: #2563EB;
    font-family: "Noto Sans JP", Arial, sans-serif;
    font-size: 16pt;
    margin-top: 30px;
    margin-bottom: 12px;
    page-break-after: avoid;
}

h3 {
    color: #374151;
    font-family: "Noto Sans JP", Arial, sans-serif;
    font-size: 13pt;
    margin-top: 22px;
    margin-bottom: 10px;
    page-break-after: avoid;
}

h4 {
    color: #4B5563;
    font-family: "Noto Sans JP", Arial, sans-serif;
    font-size: 11pt;
    margin-top: 18px;
    margin-bottom: 8px;
    page-break-after: avoid;
}


/* ==========================================================
   PARAGRAPHS
   ========================================================== */

p {
    margin-bottom: 6px;
    orphans: 3;
    widows: 3;
}


/* ==========================================================
   LINKS
   ========================================================== */

a {
    color: #2563EB;
    text-decoration: none;
}


/* ==========================================================
   INLINE CODE
   ========================================================== */

code {
	font-weight:bold;
    color: #7aa4ff;
     padding: 2px 5px;
    border-radius: 3px;
    font-family: Consolas, monospace;
    font-size: 95%;
}


/* ==========================================================
   CODE BLOCKS
   ========================================================== */

pre {
    padding: 20px;
    margin: 22px 0;
    border-radius: 10px;
    font-family: Consolas, monospace;
    font-size: 8pt;
    line-height: 1.6;
    white-space: pre-wrap;
    overflow-wrap: anywhere;

    /* Prevent page breaks */
    page-break-inside: avoid;
    break-inside: avoid;

    /* Keep with surrounding content */
    page-break-before: auto;
    page-break-after: avoid;
}
pre code {
    padding: 0;
    background: none;
    font-size: inherit;
    font-family: inherit;
}

/* ==========================================================
   TABLES
   ========================================================== */

table {
    width: auto;
    max-width: 100%;
    margin: 20px auto;
    table-layout: auto;
    border-collapse: collapse;
    page-break-inside: avoid;
    font-size: 9pt;
}

thead {
    display: table-header-group;
}

th {
   background: #8291c1;
       color: white;
    padding: 9px;
    text-align: left;
    font-family: "Noto Sans JP", Arial, sans-serif;
    font-size: 10pt;
    word-break: break-word;
    overflow-wrap: break-word;
}

td {
    border: 1px solid #D9D9D9;
    padding: 7px;
    vertical-align: top;
    word-break: break-word;
    overflow-wrap: break-word;
}

tr {
    page-break-inside: avoid;
}

tbody tr:nth-child(even) {
    background: #F8FAFC;
}


/* ==========================================================
   LISTS
   ========================================================== */

ul,
ol {
    margin: 12px 0;
    padding-left: 24px;
}

li {
    margin-bottom: 8px;
    line-height: 1.6;
    page-break-inside: avoid;
}


/* ==========================================================
   BLOCKQUOTE
   ========================================================== */

blockquote {
    border-left: 4px solid #2563EB;
    background: #F8FAFF;
    padding: 12px 18px;
    margin: 20px 0;
    color: #555;
    font-style: italic;
    page-break-inside: avoid;
}


/* ==========================================================
   HORIZONTAL RULE
   ========================================================== */

hr {
    border: none;
    border-top: 1px solid #DDDDDD;
    margin: 26px 0;
}


/* ==========================================================
   IMAGES
   ========================================================== */

img {
    display: block;
    max-width: 100%;
    margin: 20px auto;
    border: 1px solid #DDDDDD;
    border-radius: 4px;
}


/* ==========================================================
   GENERIC CALLOUT
   ========================================================== */

.callout {
    background: #F8FAFC;
    border-left: 5px solid #2563EB;
    border-radius: 6px;
    padding: 14px 18px;
    margin: 18px 0;
    page-break-inside: avoid;
}


/* ==========================================================
   NOTE
   ========================================================== */

.note {
    background: #EFF6FF;
    border-left: 5px solid #2563EB;
    padding: 14px 18px;
    margin: 18px 0;
    border-radius: 6px;
    page-break-inside: avoid;
}


/* ==========================================================
   WARNING
   ========================================================== */

.warning {
    background: #FFF7ED;
    border-left: 5px solid #F59E0B;
    padding: 14px 18px;
    margin: 18px 0;
    border-radius: 6px;
    page-break-inside: avoid;
}


/* ==========================================================
   SUCCESS
   ========================================================== */

.success {
    background: #ECFDF5;
    border-left: 5px solid #10B981;
    padding: 14px 18px;
    margin: 18px 0;
    border-radius: 6px;
    page-break-inside: avoid;
}


/* ==========================================================
   PRACTICE
   ========================================================== */

.practice-block {
    background: #F8FFF9;
    border-left: 5px solid #16A34A;
    border: 1px solid #D7F3DD;
    border-radius: 6px;
    padding: 16px 18px;
    margin: 22px 0;
    page-break-inside: avoid;
}


/* ==========================================================
   QUICK REVISION
   ========================================================== */

.quick-revision {
    background: #F3F8FF;
    border: 2px solid #2563EB;
    border-radius: 8px;
    padding: 18px;
    margin: 30px 0;
    page-break-inside: avoid;
}

.quick-revision h2 {
    margin-top: 0;
}


/* ==========================================================
   STRONG
   ========================================================== */

strong {
    color: #111827;
}


/* ==========================================================
   PAGE BREAK UTILITY
   ========================================================== */

.page-break {
    page-break-before: always;
}


/* ==========================================================
   AVOID PAGE BREAK
   ========================================================== */

.no-break {
    page-break-inside: avoid;
}/* ==========================================================
   PDF PAGE BREAK CONTROL
   ========================================================== */

/* Entire lesson sections should stay together when possible */
section{
    page-break-inside: avoid !important;
    break-inside: avoid !important;

    margin-bottom: 24px;
}

/* Generic containers generated by AI */
div{
    page-break-inside: auto;
    break-inside: auto;
}

/* Headings should stay with the next paragraph */
h1,h2,h3,h4,h5,h6{
    page-break-after: avoid !important;
    break-after: avoid !important;
}

h1 + *,
h2 + *,
h3 + *,
h4 + *,
h5 + *,
h6 + *{
    page-break-before: avoid !important;
    break-before: avoid !important;
}

/* Paragraphs */
p{
    orphans:3;
    widows:3;
}

/* Lists */
ul,
ol{
    page-break-inside: avoid;
}

li{
    page-break-inside: avoid;
}

/* Code blocks may span pages */
pre{
    page-break-inside:auto !important;
    break-inside:auto !important;

    white-space:pre-wrap !important;
    overflow-wrap:break-word !important;
    word-break:break-word !important;
    background:#f5f7fa;
    border-left:5px solid #2563EB;
}

/* Tables may span pages */
table{
    page-break-inside:auto !important;
    break-inside:auto !important;
}

tr{
    page-break-inside:avoid;
}

/* Images */
img{
    page-break-inside:avoid;
    break-inside:avoid;

    max-width:100%;
    height:auto;
}

/* Existing semantic classes */
.note,
.warning,
.tip,
.summary,
.important,
.success,
.callout,
.practice-block,
.quick-revision{
    page-break-inside:avoid !important;
    break-inside:avoid !important;
}

/* Generic AI containers */
section > div{
    page-break-inside:auto;
    break-inside:avoid;
     margin:30px 0;
    padding:20px;
}
</style>
				</head>
				<body>
				""");

		// ============================
		// Cover Page
		// ============================

		html.append("""
				<div class="cover">
				""");

		html.append("<h1>").append(escape(roadmap.getTitle())).append("</h1>");

		if (roadmap.getDescription() != null && !roadmap.getDescription().isBlank()) {

			html.append("<p>").append(escape(roadmap.getDescription())).append("</p>");
		}

		html.append("""
				</div>

				<div class="page-break"></div>
				""");

		// ============================
		// Table of Contents
		// ============================

		html.append("""
				<div class="toc">

				<h2>Table of Contents</h2>

				<ul>
				""");

		String currentSubject = "";
		String currentTopic = "";

		for (SubTopic lesson : lessons) {

			if (!lesson.getSubjectName().equals(currentSubject)) {

				currentSubject = lesson.getSubjectName();

				html.append("<li><strong>").append(escape(currentSubject)).append("</strong></li>");

				currentTopic = "";
			}

			if (!lesson.getTopicName().equals(currentTopic)) {

				currentTopic = lesson.getTopicName();

				html.append("<ul><li>").append(escape(currentTopic)).append("</li></ul>");
			}
		}

		html.append("""
				</ul>

				</div>

				<div class="page-break"></div>
				""");

		// ============================
		// Lessons
		// ============================

		currentSubject = "";
		currentTopic = "";

		for (SubTopic lesson : lessons) {

			if (!lesson.getSubjectName().equals(currentSubject)) {

				currentSubject = lesson.getSubjectName();

				html.append("<h2>").append(escape(currentSubject)).append("</h2>");
			}

			if (!lesson.getTopicName().equals(currentTopic)) {

				currentTopic = lesson.getTopicName();

				html.append("<h3>").append(escape(currentTopic)).append("</h3>");
			}

			html.append("<h4>").append(escape(lesson.getName())).append("</h4>");

			if (lesson.getAiLearning() != null && !lesson.getAiLearning().isBlank()) {

				html.append(PDFHtmlCleaner.clean(lesson.getAiLearning()));

			} else {

				html.append("""
						<p><i>Lesson not generated.</i></p>
						""");
			}

			html.append("""
					<div class="page-break"></div>
					""");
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

		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}