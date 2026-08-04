package util;

import javax.servlet.http.HttpServletRequest;

public class UrlUtil {

	private UrlUtil() {
	}

	public static String getBaseUrl(HttpServletRequest request) {

		String scheme = request.getScheme();

		// Force HTTPS on Render
		if (request.getServerName().contains("onrender.com")) {
			scheme = "https";
		}

		String server = request.getServerName();
		int port = request.getServerPort();

		StringBuilder url = new StringBuilder();
		url.append(scheme).append("://").append(server);

		if (!server.contains("onrender.com")
				&& ((scheme.equals("http") && port != 80) || (scheme.equals("https") && port != 443))) {
			url.append(":").append(port);
		}

		url.append(request.getContextPath());

		return url.toString();
	}

}