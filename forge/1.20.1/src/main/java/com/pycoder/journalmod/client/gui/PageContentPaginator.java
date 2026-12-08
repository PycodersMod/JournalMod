package com.pycoder.journalmod.client.gui;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Converts page text and image markers into paginated render elements. */
final class PageContentPaginator {
    private PageContentPaginator() {}

    static List<PageContentLayout.Page> paginate(
            String content,
            Function<String, List<FormattedCharSequence>> textWrapper,
            Function<ResourceLocation, Optional<PageImageLoader.Dimensions>> imageDimensions,
            double areaWidth,
            double areaHeight,
            double lineHeight) {
        List<PageContentLayout.FlowElement> flow = new ArrayList<>();
        String normalized = content.replace("\\n", "\n");

        for (PageContentParser.Segment segment : PageContentParser.parse(normalized)) {
            if (segment instanceof PageContentParser.Text text) {
                addTextLines(flow, textWrapper.apply(text.value()));
            } else if (segment instanceof PageContentParser.Image image) {
                Optional<PageImageLoader.Dimensions> dimensions = imageDimensions.apply(image.resource());
                if (dimensions.isPresent()) {
                    PageImageLoader.Dimensions size = dimensions.get();
                    flow.add(new PageContentLayout.ImageBlock(
                            image.resource(), size.width(), size.height()));
                } else {
                    addTextLines(flow, textWrapper.apply(image.marker()));
                }
            }
        }

        return PageContentLayout.paginate(flow, areaWidth, areaHeight, lineHeight);
    }

    private static void addTextLines(List<PageContentLayout.FlowElement> flow,
                                     List<FormattedCharSequence> lines) {
        for (FormattedCharSequence line : lines) {
            flow.add(new PageContentLayout.TextLine(line));
        }
    }
}
