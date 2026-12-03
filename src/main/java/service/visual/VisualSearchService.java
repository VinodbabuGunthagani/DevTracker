
package service.visual;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import dao.VisualResourceDAO;
import model.SubTopic;
import model.VisualResource;

public class VisualSearchService {

	private final SerpApiClient serpApi = new SerpApiClient();
	private final VisualResourceDAO resourceDAO = new VisualResourceDAO();

	private final Gson gson = new Gson();

	public List<VisualResource> searchAndCache(SubTopic subtopic) throws Exception {

		int subtopicId = subtopic.getId();

		// Return cached results if available
		if (resourceDAO.exists(subtopicId)) {
			return resourceDAO.getResources(subtopicId);
		}

		String keywordsJson = subtopic.getVisualKeywords();

		if (keywordsJson == null || keywordsJson.isBlank()) {
			return new ArrayList<>();
		}

		List<String> keywords = gson.fromJson(keywordsJson,
				com.google.gson.reflect.TypeToken.getParameterized(List.class, String.class).getType());

		if (keywords == null || keywords.isEmpty()) {
			return new ArrayList<>();
		}

		// One search per subtopic to conserve API credits
		String query = keywords.get(0);

		JsonObject response = serpApi.searchImages(query);

		if (!response.has("images_results")) {
			return new ArrayList<>();
		}

		JsonArray images = response.getAsJsonArray("images_results");

		int saved = 0;

		for (JsonElement element : images) {

			if (saved >= 9) {
				break;
			}

			JsonObject image = element.getAsJsonObject();

			String imageUrl = getValue(image, "original");
			String thumbnailUrl = getValue(image, "thumbnail");
			String title = getValue(image, "title");
			String sourceUrl = getValue(image, "link");
			String sourceName = getValue(image, "source");

			if (imageUrl == null || imageUrl.isBlank()) {
				continue;
			}

			VisualResource resource = new VisualResource();

			resource.setSubtopicId(subtopicId);
			resource.setImageUrl(imageUrl);
			resource.setThumbnailUrl(thumbnailUrl);
			resource.setTitle(title);
			resource.setSourceUrl(sourceUrl);
			resource.setSourceName(sourceName);

			// SerpApi does not establish reuse rights.
			// Do not invent creator or licence information.
			resource.setCreator(null);
			resource.setLicenseName(null);
			resource.setLicenseUrl(null);

			if (resourceDAO.addResource(resource)) {
				saved++;
			}
		}

		return resourceDAO.getResources(subtopicId);
	}

	private String getValue(JsonObject object, String key) {

		if (object.has(key) && !object.get(key).isJsonNull()) {
			return object.get(key).getAsString();
		}

		return null;
	}
}
