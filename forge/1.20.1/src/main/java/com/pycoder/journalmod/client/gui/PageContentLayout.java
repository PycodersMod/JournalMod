package com.pycoder.journalmod.client.gui;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/** Paginates text lines and indivisible images within one page's body area. */
final class PageContentLayout {
    private PageContentLayout() {}

    static List<Page> paginate(List<? extends FlowElement> content,
                               double areaWidth, double areaHeight, double lineHeight) {
        if (!Double.isFinite(areaWidth) || areaWidth <= 0.0
                || !Double.isFinite(areaHeight) || areaHeight <= 0.0
                || !Double.isFinite(lineHeight) || lineHeight <= 0.0) {
            throw new IllegalArgumentException("Page and line dimensions must be positive and finite");
        }

        List<Page> pages = new ArrayList<>();
        List<PlacedElement> current = new ArrayList<>();
        double usedHeight = 0.0;
        boolean textMustStartFreshPage = false;

        for (FlowElement element : content) {
            if (element instanceof TextLine text) {
                if (textMustStartFreshPage || usedHeight + lineHeight > areaHeight) {
                    finishPage(pages, current);
                    current = new ArrayList<>();
                    usedHeight = 0.0;
                }
                current.add(new PlacedText(text.line(), usedHeight));
                usedHeight += lineHeight;
                textMustStartFreshPage = false;
                continue;
            }

            ImageBlock image = (ImageBlock) element;
            PageImageLayout.Fit fit = PageImageLayout.fit(areaWidth, areaHeight,
                    image.width(), image.height());

            if (!fit.fitsAtVerticalOffset(usedHeight, areaHeight)) {
                finishPage(pages, current);
                current = new ArrayList<>();
                usedHeight = 0.0;
            }

            current.add(new PlacedImage(image.resource(), image.width(), image.height(), fit.scale(),
                    fit.width(), fit.height(), fit.offsetX(), usedHeight));
            usedHeight += fit.height();

            if (fit.fillsHeight()) {
                finishPage(pages, current);
                current = new ArrayList<>();
                usedHeight = 0.0;
                textMustStartFreshPage = false;
            } else {
                textMustStartFreshPage = areaHeight - usedHeight <= lineHeight;
            }
        }

        finishPage(pages, current);
        if (pages.isEmpty()) {
            pages.add(new Page(List.of()));
        }
        return List.copyOf(pages);
    }

    private static void finishPage(List<Page> pages, List<PlacedElement> elements) {
        if (!elements.isEmpty()) {
            pages.add(new Page(List.copyOf(elements)));
        }
    }

    sealed interface FlowElement permits TextLine, ImageBlock {}

    record TextLine(FormattedCharSequence line) implements FlowElement {}

    record ImageBlock(ResourceLocation resource, int width, int height) implements FlowElement {}

    record Page(List<PlacedElement> elements) {}

    sealed interface PlacedElement permits PlacedText, PlacedImage {
        double y();
    }

    record PlacedText(FormattedCharSequence line, double y) implements PlacedElement {}

    record PlacedImage(ResourceLocation resource, int textureWidth, int textureHeight,
                       double scale, double width, double height,
                       double xOffset, double y) implements PlacedElement {}
}
