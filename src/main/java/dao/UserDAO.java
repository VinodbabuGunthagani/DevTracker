package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import model.GoogleUser;
import model.User;
import util.DBConnection;

public class UserDAO {

	public boolean register(User user) {

		String sql = "INSERT INTO users(name, email, password) VALUES(?, ?, ?)";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, user.getName());
			ps.setString(2, user.getEmail());
			ps.setString(3, user.getPassword());

			return ps.executeUpdate() > 0;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	public User getUserByEmail(String email) {

		User user = null;

		String sql = "SELECT * FROM users WHERE email = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, email);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {

					user = new User();

					user.setId(rs.getInt("id"));
					user.setName(rs.getString("name"));
					user.setEmail(rs.getString("email"));
					user.setPassword(rs.getString("password")); // BCrypt hash
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return user;
	}

	public User createGoogleUser(GoogleUser googleUser) {

		String sql = """
				INSERT INTO users
				(name, email, google_id, auth_provider, profile_picture)
				VALUES (?, ?, ?, ?, ?)
				""";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, googleUser.getName());
			ps.setString(2, googleUser.getEmail());
			ps.setString(3, googleUser.getId());
			ps.setString(4, "GOOGLE");
			ps.setString(5, googleUser.getPicture());

			ps.executeUpdate();

			try (ResultSet rs = ps.getGeneratedKeys()) {

				if (rs.next()) {

					User user = new User();

					user.setId(rs.getInt(1));
					user.setName(googleUser.getName());
					user.setEmail(googleUser.getEmail());

					return user;
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}
}