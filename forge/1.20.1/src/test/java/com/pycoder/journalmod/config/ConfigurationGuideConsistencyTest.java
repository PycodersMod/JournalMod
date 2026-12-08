package com.pycoder.journalmod.config;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationGuideConsistencyTest {
    @Test
    void progressionGuideDescribesOnlyRecordingPagesAsTheAwardCondition() throws IOException {
        Path guide = Path.of("..", "..", "docs", "CONFIGURATION_v4.0.0.md").normalize();
        String text = Files.readString(guide);

        assertTrue(text.contains("The player records the specified page ID in a Journal Book or Journal Book Space; picking up an unrecorded page does not trigger."));
        assertTrue(text.contains("只捡起未收录的书页不会触发"));
        assertTrue(text.contains("玩家将指定章节的任意书页记录进日志书或日志书空间"));
        assertTrue(text.contains("收录了全部已配置书页"));
        assertTrue(text.contains("One Journal Book or Journal Book Space contains all configured pages."));
    }
}
