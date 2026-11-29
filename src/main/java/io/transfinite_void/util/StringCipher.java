package io.transfinite_void.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Runtime decoder for the string-encrypted builds ({@code gradlew build_encrypt <method>}).
 * <p>
 * The build-time tool ({@code buildSrc/.../EncryptTool}) rewrites the mod's own string constants:
 * <ul>
 *     <li>{@code string} / {@code heavy}: every {@code LDC "…"} becomes {@code StringCipher.d("<base64>")};</li>
 *     <li>{@code array} / {@code extreme}: all strings of a class are pooled into one {@code String[]} built by
 *     {@link #batch(String[])}, and each site reads {@code POOL[i]}.</li>
 * </ul>
 * {@link #K} is also used as the key of the number-obfuscation pass. The key lives in the jar, so this raises the effort
 * needed to read the code; it is not a cryptographic secret.
 */
public final class StringCipher {
	/** Key used by the number-obfuscation pass ({@code n} is stored as {@code (n ^ K)} and unmasked with {@code IXOR}). */
	public static final int K = 0x5F3759DF;

	private static final byte[] KEY = {
			0x2b, 0x7e, 0x15, (byte) 0x99, 0x4a, (byte) 0xc3, 0x61, 0x0d,
			(byte) 0xf4, 0x35, (byte) 0x8e, 0x1c, 0x73, (byte) 0xa9, 0x52, 0x6f,
	};

	private StringCipher() {
	}

	public static String d(String encoded) {
		if (encoded == null || encoded.isEmpty()) {
			return encoded;
		}

		byte[] bytes = Base64.getDecoder().decode(encoded);

		for (int i = 0; i < bytes.length; i++) {
			bytes[i] ^= KEY[(i * 7 + 3) % KEY.length];
		}

		return new String(bytes, StandardCharsets.UTF_8);
	}

	/** Decodes a whole pooled string array in one go (used by the {@code array} / {@code extreme} builds). */
	public static String[] batch(String[] encoded) {
		String[] decoded = new String[encoded.length];

		for (int i = 0; i < encoded.length; i++) {
			decoded[i] = d(encoded[i]);
		}

		return decoded;
	}
}
