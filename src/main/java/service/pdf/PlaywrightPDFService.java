package service.pdf;

import java.nio.charset.StandardCharsets;

import com.microsoft.playwright.*;

public class PlaywrightPDFService {

    public byte[] generatePdf(String html) {

        try (Playwright playwright = Playwright.create()) {

            Browser browser = playwright.chromium().launch(
                    new BrowserType.LaunchOptions()
                            .setHeadless(true));

            Page page = browser.newPage();

            page.setContent(html);

            byte[] pdf = page.pdf(
                    new Page.PdfOptions()
                            .setFormat("A4")
                            .setPrintBackground(true));

            browser.close();

            return pdf;

        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to generate PDF".getBytes(StandardCharsets.UTF_8);
        }
    }
}