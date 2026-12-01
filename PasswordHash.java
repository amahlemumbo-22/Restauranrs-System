package com.restaurant.DBConnect;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordHash {
	private static final int ITERATIONS = 210000;
	private static final int KEY_LENGTH = 256;
	private static final int SALT_LENGTH = 16;
	private static final SecureRandom RANDOM = new SecureRandom();

	private PasswordHash() {
	}

	public static String newSalt() {
		byte[] salt = new byte[SALT_LENGTH];
		RANDOM.nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt);
	}

	public static String hash(String password, String salt) {
		PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), ITERATIONS,
				KEY_LENGTH);
		try {
			byte[] derived = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
			return Base64.getEncoder().encodeToString(derived);
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Password hashing is unavailable.", e);
		} finally {
			spec.clearPassword();
		}
	}

	public static boolean matches(String password, String salt, String expectedHash) {
		byte[] actual = hash(password, salt).getBytes(java.nio.charset.StandardCharsets.US_ASCII);
		byte[] expected = expectedHash.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
		return MessageDigest.isEqual(actual, expected);
	}
}
