package service.pdf.builder;

public class RoadmapPDFBuilder {

    public String build() {

        String html = """
                <!DOCTYPE html>
                <html>

                <head>
                    <meta charset="UTF-8">
                    <title>DevTracker PDF</title>

                    <style>

                    body{
                        font-family:Arial;
                        padding:40px;
                    }

                    h1{
                        color:#2c3e50;
                    }

                    .chapter{
                        margin-top:40px;
                    }

                    </style>

                </head>

                <body>

                    <h1>DevTracker PDF</h1>

                    <p>This HTML comes from RoadmapPDFBuilder.</p>

                    <div class="chapter">

                        <h2>Chapter 1</h2>

                        <p>Hello from DevTracker.</p>

                    </div>

                </body>

                </html>
                """;

        return html;
    }

}