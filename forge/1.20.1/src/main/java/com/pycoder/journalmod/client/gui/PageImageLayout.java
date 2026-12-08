package com.pycoder.journalmod.client.gui;

/** Pure image sizing rules for a single journal page content area. */
final class PageImageLayout {
    private PageImageLayout() {}

    static Fit fit(double areaWidth, double areaHeight, double imageWidth, double imageHeight) {
        requirePositiveFinite("areaWidth", areaWidth);
        requirePositiveFinite("areaHeight", areaHeight);
        requirePositiveFinite("imageWidth", imageWidth);
        requirePositiveFinite("imageHeight", imageHeight);

        double widthScale = areaWidth / imageWidth;
        double heightScale = areaHeight / imageHeight;
        double scale = Math.min(widthScale, heightScale);
        double width = imageWidth * scale;
        double height = imageHeight * scale;
        boolean fillsHeight = widthScale >= heightScale;
        double offsetX = fillsHeight ? (areaWidth - width) / 2.0 : 0.0;
        return new Fit(scale, width, height, offsetX, areaHeight - height, fillsHeight);
    }

    private static void requirePositiveFinite(String name, double value) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be positive and finite");
        }
    }

    record Fit(double scale, double width, double height, double offsetX,
               double remainingHeight, boolean fillsHeight) {
        boolean canTextFollow(double lineHeight) {
            return !this.fillsHeight && Double.isFinite(lineHeight) && lineHeight > 0.0
                    && this.remainingHeight > lineHeight;
        }

        boolean fitsAtVerticalOffset(double usedHeight, double areaHeight) {
            if (!Double.isFinite(usedHeight) || usedHeight < 0.0 || usedHeight > areaHeight) {
                return false;
            }
            if (this.fillsHeight) {
                return usedHeight == 0.0;
            }
            return this.height <= areaHeight - usedHeight;
        }
    }
}
