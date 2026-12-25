package com.cgvsu.rasterization;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;

public class Rasterization {

    public static void drawRectangle(
            final GraphicsContext graphicsContext,
            final int x, final int y, final int width, final int height,
            final Color color) {
        final PixelWriter pixelWriter = graphicsContext.getPixelWriter();
        for (int row = y; row < y + height; ++row)
            for (int col = x; col < x + width; ++col)
                pixelWriter.setColor(col, row, color);
    }

    public static void drawEllipse(GraphicsContext graphicsContext, int centerX, int centerY,
                                   int radiusX, int radiusY, Color color) {
        PixelWriter pixelWriter = graphicsContext.getPixelWriter();
        double width = graphicsContext.getCanvas().getWidth();
        double height = graphicsContext.getCanvas().getHeight();

        EllipseRasterizer.rasterize(centerX, centerY, radiusX, radiusY, (x, y) -> {
            // Отсекаем пиксели за границами холста.
            if (x >= 0 && x < width && y >= 0 && y < height) {
                pixelWriter.setColor(x, y, color);
            }
        });
    }
}
