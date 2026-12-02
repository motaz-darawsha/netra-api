package io.github.motazdarawsha.netra.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/** Creates or loads the single bearer secret without logging or exposing it. */
public final class ApiKeyProvider {
    private static final int KEY_BYTES = 32;
    private final SecureRandom secureRandom;
    public ApiKeyProvider() { this(new SecureRandom()); }
    ApiKeyProvider(SecureRandom secureRandom) { this.secureRandom = secureRandom; }

    public String loadOrCreateApiKey(Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)) return readAndValidate(file);
        byte[] bytes = new byte[KEY_BYTES];
        secureRandom.nextBytes(bytes);
        String key = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Path temp = Files.createTempFile(file.toAbsolutePath().getParent(), ".api-key-", ".tmp");
        try {
            restrictPermissions(temp);
            Files.writeString(temp, key + "\n", StandardCharsets.US_ASCII);
            try {
                // A same-directory hard link publishes the complete file atomically without
                // replacing a key created by another plugin process in a startup race.
                Files.createLink(file, temp);
            } catch (java.nio.file.FileAlreadyExistsException race) {
                return readAndValidate(file);
            } catch (UnsupportedOperationException unsupported) {
                try { Files.move(temp, file); }
                catch (java.nio.file.FileAlreadyExistsException race) { return readAndValidate(file); }
            } catch (java.nio.file.FileSystemException linkUnavailable) {
                if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)) return readAndValidate(file);
                try { Files.move(temp, file); }
                catch (java.nio.file.FileAlreadyExistsException race) { return readAndValidate(file); }
            }
            restrictPermissions(file);
            return key;
        } finally {
            java.util.Arrays.fill(bytes, (byte) 0);
            Files.deleteIfExists(temp);
        }
    }

    private static String readAndValidate(Path file) throws IOException {
        if (Files.isSymbolicLink(file) || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
            throw new IOException("API key path is not a regular file");
        long size = Files.size(file);
        if (size != 44) throw new IOException("API key file has invalid length");
        String key = Files.readString(file, StandardCharsets.US_ASCII).trim();
        try {
            byte[] decoded = Base64.getUrlDecoder().decode(key);
            boolean valid = decoded.length == KEY_BYTES
                && Base64.getUrlEncoder().withoutPadding().encodeToString(decoded).equals(key)
                && hasSufficientDiversity(decoded);
            java.util.Arrays.fill(decoded, (byte) 0);
            if (!valid) throw new IOException("API key file is malformed or has insufficient key diversity");
            restrictPermissions(file);
        } catch (IllegalArgumentException invalid) {
            throw new IOException("API key file is invalid");
        }
        return key;
    }

    private static boolean hasSufficientDiversity(byte[] key) {
        int[] counts = new int[256];
        int distinct = 0;
        for (byte value : key) if (counts[value & 0xff]++ == 0) distinct++;
        if (distinct < 16) return false;
        double entropyPerByte = 0;
        for (int count : counts) {
            if (count == 0) continue;
            double probability = (double) count / key.length;
            entropyPerByte -= probability * (Math.log(probability) / Math.log(2));
        }
        // This heuristic rejects obvious low-diversity placeholders; only generated keys
        // are guaranteed to originate from SecureRandom and carry 256 bits of entropy.
        return entropyPerByte >= 3.5;
    }

    private static void restrictPermissions(Path file) throws IOException {
        try { Files.setPosixFilePermissions(file, Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE)); }
        catch (UnsupportedOperationException ignored) { /* Platform does not expose POSIX permissions. */ }
    }
}
