
package service.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import model.AIRequest;
import model.AIResponse;

public class OpenAIClient implements AIProvider {

	private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build();

	private static final String MODEL = "gpt-6-sol";

	@Override
	public AIResponse generate(AIRequest request, String apiKey) {

		AIResponse aiResponse = new AIResponse();

		try {
			Gson gson = new Gson();

			// Build messages
			JsonObject message = new JsonObject();
			message.addProperty("role", "user");
			message.addProperty("content", request.getPrompt());

			JsonArray messages = new JsonArray();
			messages.add(message);

			// Build request body
			JsonObject requestJson = new JsonObject();
			requestJson.addProperty("model", MODEL);
			requestJson.add("messages", messages);

			HttpRequest httpRequest = HttpRequest.newBuilder()
					.uri(URI.create("https://api.openai.com/v1/chat/completions")).timeout(Duration.ofMinutes(2))
					.header("Content-Type", "application/json").header("Authorization", "Bearer " + apiKey)
					.POST(HttpRequest.BodyPublishers.ofString(gson.toJson(requestJson))).build();

			HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

			JsonObject root = JsonParser.parseString(response.body()).getAsJsonObject();

			if (response.statusCode() < 200 || response.statusCode() >= 300) {

				String error = root.has("error") ? root.getAsJsonObject("error").get("message").getAsString()
						: response.body();

				int status = response.statusCode();

				boolean retryable = status == 429 || status == 500 || status == 502 || status == 503 || status == 504;

				aiResponse.setSuccess(false);
				aiResponse.setRetryable(retryable);
				aiResponse.setErrorMessage(error);

				return aiResponse;
			}

			String text = root.getAsJsonArray("choices").get(0).getAsJsonObject().getAsJsonObject("message")
					.get("content").getAsString();

			text = text.replace("```json", "").replace("```", "").trim();

			aiResponse.setSuccess(true);
			aiResponse.setResponse(text);
			aiResponse.setModelUsed(MODEL);

		} catch (Exception e) {

			aiResponse.setSuccess(false);
			aiResponse.setRetryable(true);
			aiResponse.setErrorMessage(e.getMessage());
		}

		return aiResponse;
	}
}
