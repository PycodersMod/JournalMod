package com.pycoder.journalmod.network;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertFalse;

class DedicatedServerClassloadingTest {
    @Test
    void sharedOpenBookPacketDoesNotReferenceMinecraftClientClasses() throws IOException {
        String resourcePath = "com/pycoder/journalmod/network/OpenJournalBookPacket.class";
        try (InputStream classBytes = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (classBytes == null) {
                throw new AssertionError("Compiled shared packet class is missing: " + resourcePath);
            }
            String constantPool = new String(classBytes.readAllBytes(), StandardCharsets.ISO_8859_1);
            assertFalse(constantPool.contains("net/minecraft/client/"),
                    "Shared packet bytecode must not link Minecraft client classes on a dedicated server");
        }
    }
}
