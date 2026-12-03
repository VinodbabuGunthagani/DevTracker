package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import model.VisualResource;
import util.DBConnection;

public class VisualResourceDAO {

	// SAVE IMAGE
	public boolean addResource(VisualResource resource) {

		String sql = """
				    INSERT INTO visual_resources
				    (subtopic_id, image_url, thumbnail_url, title,
				     source_url, source_name, creator,
				     license_name, license_url)
				    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
				""";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, resource.getSubtopicId());
			ps.setString(2, resource.getImageUrl());
			ps.setString(3, resource.getThumbnailUrl());
			ps.setString(4, resource.getTitle());
			ps.setString(5, resource.getSourceUrl());
			ps.setString(6, resource.getSourceName());
			ps.setString(7, resource.getCreator());
			ps.setString(8, resource.getLicenseName());
			ps.setString(9, resource.getLicenseUrl());

			return ps.executeUpdate() > 0;

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	// GET IMAGES FOR SUBTOPIC
	public List<VisualResource> getResources(int subtopicId) {

		List<VisualResource> resources = new ArrayList<>();

		String sql = """
				    SELECT * FROM visual_resources
				    WHERE subtopic_id = ?
				    ORDER BY id ASC
				""";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, subtopicId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {

					VisualResource resource = new VisualResource();

					resource.setId(rs.getInt("id"));
					resource.setSubtopicId(rs.getInt("subtopic_id"));
					resource.setImageUrl(rs.getString("image_url"));
					resource.setThumbnailUrl(rs.getString("thumbnail_url"));
					resource.setTitle(rs.getString("title"));
					resource.setSourceUrl(rs.getString("source_url"));
					resource.setSourceName(rs.getString("source_name"));
					resource.setCreator(rs.getString("creator"));
					resource.setLicenseName(rs.getString("license_name"));
					resource.setLicenseUrl(rs.getString("license_url"));

					resources.add(resource);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return resources;
	}

	// CHECK IMAGE CACHE
	public boolean exists(int subtopicId) {

		String sql = """
				    SELECT COUNT(*) FROM visual_resources
				    WHERE subtopic_id = ?
				""";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, subtopicId);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getInt(1) > 0;
			}

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	// DELETE CACHED IMAGES
	public boolean deleteResources(int subtopicId) {

		String sql = """
				    DELETE FROM visual_resources
				    WHERE subtopic_id = ?
				""";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, subtopicId);
			return ps.executeUpdate() >= 0;

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
}