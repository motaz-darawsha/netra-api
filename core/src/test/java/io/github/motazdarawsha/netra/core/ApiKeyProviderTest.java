package io.github.motazdarawsha.netra.core;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Base64;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApiKeyProviderTest {
    @TempDir Path directory;
    @Test void createsAndReusesA256BitKeyWithOwnerOnlyPermissions() throws Exception {
        Path file = directory.resolve("api-key.txt"); ApiKeyProvider provider = new ApiKeyProvider();
        String first = provider.loadOrCreateApiKey(file);
        assertEquals(32, Base64.getUrlDecoder().decode(first).length);
        try {
            Files.setPosixFilePermissions(file, Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE,
                PosixFilePermission.GROUP_READ, PosixFilePermission.OTHERS_READ));
        } catch (UnsupportedOperationException ignored) { }
        assertEquals(first, provider.loadOrCreateApiKey(file));
        assertTrue(Files.isRegularFile(file));
        try {
            assertEquals(Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE), Files.getPosixFilePermissions(file));
        } catch (UnsupportedOperationException ignored) {
            assertTrue(Files.exists(file, LinkOption.NOFOLLOW_LINKS));
        }
    }
    @Test void failsClosedForInvalidExistingKey() throws Exception {
        Path file = directory.resolve("api-key.txt"); Files.writeString(file, "example-key\n");
        assertThrows(java.io.IOException.class, () -> new ApiKeyProvider().loadOrCreateApiKey(file));
    }

    @Test void rejectsAKeyWithInsufficientByteDiversity() throws Exception {
        Path file = directory.resolve("api-key.txt");
        Files.writeString(file, Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[32]) + "\n");
        assertThrows(java.io.IOException.class, () -> new ApiKeyProvider().loadOrCreateApiKey(file));
    }

    @Test void refusesAnExistingSymbolicLink() throws Exception {
        Path target = directory.resolve("other.txt"); Files.writeString(target, "example-key\n");
        Path file = directory.resolve("api-key.txt"); Files.createSymbolicLink(file, target.getFileName());
        assertThrows(java.io.IOException.class, () -> new ApiKeyProvider().loadOrCreateApiKey(file));
    }
}
