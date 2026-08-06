package dao;

import java.sql.*;

import model.User;
import util.DBConnection;

public class RememberTokenDAO {

	// Save a remember-me token
	public boolean saveToken(int userId, String tokenHash, Timestamp expiresAt) {

		String sql = """
				INSERT INTO remember_tokens(user_id, token_hash, expires_at)
				VALUES (?, ?, ?)
				""";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, userId);
			ps.setString(2, tokenHash);
			ps.setTimestamp(3, expiresAt);

			return ps.executeUpdate() > 0;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	// Find the user using a remember token
	public User findUserByToken(String tokenHash) {

		String sql = """
				SELECT u.*
				FROM remember_tokens rt
				JOIN users u ON rt.user_id = u.id
				WHERE rt.token_hash = ?
				AND rt.expires_at > NOW()
				""";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, tokenHash);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {

				User user = new User();

				user.setId(rs.getInt("id"));
				user.setName(rs.getString("name"));
				user.setEmail(rs.getString("email"));
				user.setPassword(rs.getString("password"));

				return user;
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

		return null;
	}

	// Delete one token
	public boolean deleteToken(String tokenHash) {

		String sql = "DELETE FROM remember_tokens WHERE token_hash=?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, tokenHash);

			return ps.executeUpdate() > 0;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

	// Delete all remember-me sessions of a user
	public boolean deleteUserTokens(int userId) {

		String sql = "DELETE FROM remember_tokens WHERE user_id=?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, userId);

			return ps.executeUpdate() > 0;

		} catch (Exception e) {
			e.printStackTrace();
		}

		return false;
	}

}