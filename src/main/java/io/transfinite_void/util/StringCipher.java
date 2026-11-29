package io.transfinite_void.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Runtime decoder for the string-encrypted build ({@code gradlew build_encrypt string} / {@code heavy}).
 * <p>
 * The build-time tool ({@code buildSrc/.../EncryptTool}) rewrites every {@code LDC "..."} of the mod's own classes into
 * {@code StringCipher.d("<base64>")}; this class reverses that transformation. The key lives in the jar, so this raises
 * the effort needed to read the code, it is not a cryptographic secret.
 */
public final class StringCipher {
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
}
