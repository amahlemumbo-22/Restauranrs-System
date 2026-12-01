package com.restaurant.Model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.restaurant.Bean.UserClass;
import com.restaurant.DBConnect.DBConnection;
import com.restaurant.DBConnect.PasswordHash;

public class LoginDAO {

	public UserClass authenticate(String username, String password, String companySlug) throws SQLException {
		String sql = "SELECT u.id, u.username, u.email, u.fname, u.lname, u.phone, u.roleid, "
				+ "u.company_id, u.password, u.password_salt, u.password_hash, c.slug "
				+ "FROM r_user u LEFT JOIN r_company c ON c.id=u.company_id "
				+ "WHERE u.username=? AND ((u.roleid=1 AND ?='') OR (c.slug=? AND c.company_status='ACTIVE'))";

		try (Connection connection = DBConnection.getConn();
				PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, username);
			statement.setString(2, companySlug);
			statement.setString(3, companySlug);
			try (ResultSet result = statement.executeQuery()) {
				if (!result.next() || !verifyPassword(connection, result, password)) {
					return null;
				}

				UserClass user = new UserClass();
				user.setId(result.getInt("id"));
				user.setUsername(result.getString("username"));
				user.setEmailid(result.getString("email"));
				user.setFirstname(result.getString("fname"));
				user.setLastname(result.getString("lname"));
				user.setPhone(result.getString("phone"));
				user.setRoleid(result.getInt("roleid"));
				user.setCompanyId(result.getInt("company_id"));
				user.setCompanySlug(result.getString("slug"));
				return user;
			}
		}
	}

	private boolean verifyPassword(Connection connection, ResultSet result, String password) throws SQLException {
		String salt = result.getString("password_salt");
		String expectedHash = result.getString("password_hash");
		if (salt != null && expectedHash != null) {
			return PasswordHash.matches(password, salt, expectedHash);
		}

		String legacyPassword = result.getString("password");
		if (legacyPassword == null || !MessageDigest.isEqual(
				legacyPassword.getBytes(StandardCharsets.UTF_8), password.getBytes(StandardCharsets.UTF_8))) {
			return false;
		}

		String newSalt = PasswordHash.newSalt();
		String newHash = PasswordHash.hash(password, newSalt);
		try (PreparedStatement upgrade = connection.prepareStatement(
				"UPDATE r_user SET password=NULL, password_salt=?, password_hash=? WHERE id=? AND password=?")) {
			upgrade.setString(1, newSalt);
			upgrade.setString(2, newHash);
			upgrade.setInt(3, result.getInt("id"));
			upgrade.setString(4, legacyPassword);
			upgrade.executeUpdate();
		}
		return true;
	}
}
