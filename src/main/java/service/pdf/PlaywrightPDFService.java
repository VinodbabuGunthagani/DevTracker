package service.pdf;

import java.nio.charset.StandardCharsets;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Margin;

public class PlaywrightPDFService {

	public byte[] generatePdf(String html) {
		return generatePdf(html, "DevTracker");
	}

	public byte[] generatePdf(String html, String docTitle) {

		try (Playwright playwright = Playwright.create()) {

			Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));

			Page page = browser.newPage();

			page.setContent(html);

			String footerTemplate = "<div style='width:100%; font-size:8px; color:#9CA3AF; "
					+ "font-family:Arial, sans-serif; text-align:center; padding:4px 10mm 0 10mm;'>"
					+ escapeHtml(docTitle)
					+ " &nbsp;&bull;&nbsp; Page <span class='pageNumber'></span> of <span class='totalPages'></span>"
					+ "</div>";

			byte[] pdf = page.pdf(new Page.PdfOptions()
					.setFormat("A4")
					.setPrintBackground(true)
					.setDisplayHeaderFooter(true)
					.setHeaderTemplate("<div></div>") // empty header, required when footer is enabled
					.setFooterTemplate(footerTemplate)
					.setMargin(new Margin()
							.setTop("15mm")
							.setBottom("18mm") // extra room so the footer doesn't overlap content
							.setLeft("10mm")
							.setRight("10mm")));

			browser.close();

			return pdf;

		} catch (Exception e) {
			e.printStackTrace();
			return "Failed to generate PDF".getBytes(StandardCharsets.UTF_8);
		}
	}

	private String escapeHtml(String text) {
		if (text == null) return "";
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}