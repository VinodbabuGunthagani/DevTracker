
package service.visual;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class SerpApiClient {

	private static final String API_URL = "https://serpapi.com/search.json";

	private final String apiKey;
	private final HttpClient client;

	public SerpApiClient() {

		this.apiKey = System.getenv("SERPAPI_API_KEY");

		this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
	}

	public JsonObject searchImages(String query) throws Exception {

		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalStateException("SERPAPI_API_KEY environment variable is missing");
		}

		if (query == null || query.isBlank()) {
			throw new IllegalArgumentException("Image search query cannot be empty");
		}

		String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);

		String url = API_URL + "?engine=google_images" + "&q=" + encodedQuery + "&api_key=" + apiKey;

		HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds(30))
				.header("Accept", "application/json").GET().build();

		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

		if (response.statusCode() != 200) {
			throw new RuntimeException("SerpApi HTTP error: " + response.statusCode());
		}

		JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();

		if (json.has("error")) {
			throw new RuntimeException("SerpApi error: " + json.get("error").getAsString());
		}

		return json;
	}
}
