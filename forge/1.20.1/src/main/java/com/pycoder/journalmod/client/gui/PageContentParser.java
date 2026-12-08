package com.pycoder.journalmod.client.gui;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses inline image references while preserving all surrounding legacy text. */
final class PageContentParser {
    private static final Pattern IMAGE_MARKER = Pattern.compile(
            "(?<!\\[)\\[\\[image:([a-z0-9_.-]+):([a-z0-9/._-]+)]](?!\\])");

    private PageContentParser() {}

    static List<Segment> parse(String content) {
        List<Segment> segments = new ArrayList<>();
        Matcher matcher = IMAGE_MARKER.matcher(content);
        int textStart = 0;

        while (matcher.find()) {
            ResourceLocation resource = ResourceLocation.tryParse(matcher.group(1) + ":" + matcher.group(2));
            if (resource == null || !resource.getPath().endsWith(".png")) {
                continue;
            }

            if (matcher.start() > textStart) {
                segments.add(new Text(content.substring(textStart, matcher.start())));
            }
            segments.add(new Image(resource));
            textStart = matcher.end();
        }

        if (textStart < content.length()) {
            segments.add(new Text(content.substring(textStart)));
        }
        return List.copyOf(segments);
    }

    sealed interface Segment permits Text, Image {}

    record Text(String value) implements Segment {}

    record Image(ResourceLocation resource) implements Segment {
        String marker() {
            return "[[image:" + this.resource + "]]";
        }
    }
}
