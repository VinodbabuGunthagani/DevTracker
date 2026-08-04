package service.google;

import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import model.GoogleUser;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import javax.servlet.http.HttpServletRequest;

import util.UrlUtil;

public class GoogleOAuthService {
	private static final String CLIENT_ID = System.getenv("GOOGLE_CLIENT_ID");

	private static final String CLIENT_SECRET = System.getenv("GOOGLE_CLIENT_SECRET");

	public String getAuthorizationUrl(HttpServletRequest request) {

		String redirectUri = UrlUtil.getBaseUrl(request) + "/google-callback";
		try {

			return "https://accounts.google.com/o/oauth2/v2/auth" + "?client_id=" + encode(CLIENT_ID) + "&redirect_uri="
					+ encode(redirectUri) + "&response_type=code" + "&scope=" + encode("openid email profile")
					+ "&access_type=offline" + "&prompt=select_account";
			

		} catch (Exception e) {

			throw new RuntimeException("Failed to build Google OAuth URL", e);

		}

	}

	private String encode(String value) throws UnsupportedEncodingException {

		return URLEncoder.encode(value, StandardCharsets.UTF_8);

	}

	public GoogleUser exchangeCodeForUser(String code, HttpServletRequest request) {

		try {

			String redirectUri = UrlUtil.getBaseUrl(request) + "/google-callback";

			// Exchange code for access token
			URL tokenUrl = new URL("https://oauth2.googleapis.com/token");

			HttpURLConnection conn = (HttpURLConnection) tokenUrl.openConnection();

			conn.setRequestMethod("POST");
			conn.setDoOutput(true);

			String params = "code=" + encode(code) + "&client_id=" + encode(CLIENT_ID) + "&client_secret="
					+ encode(CLIENT_SECRET) + "&redirect_uri=" + encode(redirectUri) + "&grant_type=authorization_code";

			try (OutputStream os = conn.getOutputStream()) {
				os.write(params.getBytes(StandardCharsets.UTF_8));
			}

			JsonObject tokenResponse = new Gson().fromJson(new InputStreamReader(conn.getInputStream()),
					JsonObject.class);

			String accessToken = tokenResponse.get("access_token").getAsString();

			// Fetch user profile
			URL userUrl = new URL("https://www.googleapis.com/oauth2/v2/userinfo");

			HttpURLConnection userConn = (HttpURLConnection) userUrl.openConnection();

			userConn.setRequestProperty("Authorization", "Bearer " + accessToken);

			JsonObject userResponse = new Gson().fromJson(new InputStreamReader(userConn.getInputStream()),
					JsonObject.class);

			GoogleUser user = new GoogleUser();

			user.setId(userResponse.get("id").getAsString());
			user.setName(userResponse.get("name").getAsString());
			user.setEmail(userResponse.get("email").getAsString());

			if (userResponse.has("picture")) {
				user.setPicture(userResponse.get("picture").getAsString());
			}
			System.out.println("Redirect URI: " + redirectUri);

			System.out.println("CLIENT ID: " + CLIENT_ID);
			System.out.println("REDIRECT URI: [" + redirectUri + "]");
			return user;

		} catch (Exception e) {

			throw new RuntimeException("Google OAuth failed", e);

		}

	}

}