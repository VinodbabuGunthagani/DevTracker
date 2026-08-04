package util;

import javax.servlet.http.HttpServletRequest;

public class UrlUtil {

	private UrlUtil() {
	}

	public static String getBaseUrl(HttpServletRequest request) {

		String scheme = request.getScheme();
		String server = request.getServerName();
		int port = request.getServerPort();

		StringBuilder url = new StringBuilder();

		url.append(scheme).append("://").append(server);

		// Don't append default ports
		if ((scheme.equals("http") && port != 80) || (scheme.equals("https") && port != 443)) {

			url.append(":").append(port);

		}

		url.append(request.getContextPath());

		return url.toString();
	}

}