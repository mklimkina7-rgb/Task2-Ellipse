package com.cgvsu.rasterization;

import java.util.Objects;

/** Построение пикселей контура эллипса методом средней точки. */
public final class EllipseRasterizer {

    private EllipseRasterizer() {
    }

    @FunctionalInterface
    public interface PixelPlotter {
        void plot(int x, int y);
    }

    public static void rasterize(int centerX, int centerY, int radiusX,
                                 int radiusY, PixelPlotter plotter) {
        Objects.requireNonNull(plotter, "plotter");
        if (radiusX < 0 || radiusY < 0) {
            throw new IllegalArgumentException("Полуоси не могут быть отрицательными");
        }
        if ((long) centerX - radiusX < Integer.MIN_VALUE
                || (long) centerX + radiusX > Integer.MAX_VALUE
                || (long) centerY - radiusY < Integer.MIN_VALUE
                || (long) centerY + radiusY > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Координаты эллипса вне диапазона int");
        }

        // Вырожденный случай: точка или отрезок.
        if (radiusX == 0) {
            for (long y = (long) centerY - radiusY; y <= (long) centerY + radiusY; y++) {
                plotter.plot(centerX, (int) y);
            }
            return;
        }
        if (radiusY == 0) {
            for (long x = (long) centerX - radiusX; x <= (long) centerX + radiusX; x++) {
                plotter.plot((int) x, centerY);
            }
            return;
        }

        // Основной алгоритм использует большую полуось по X.
        // Если необходимо, при выводе пикселей меняем оси обратно.
        if (radiusX >= radiusY) {
            rasterizeQuadrant(radiusX, radiusY,
                    (x, y) -> plotSymmetric(centerX, centerY, x, y, plotter));
        } else {
            rasterizeQuadrant(radiusY, radiusX,
                    (x, y) -> plotSymmetric(centerX, centerY, y, x, plotter));
        }
    }

    private static void rasterizeQuadrant(int a, int b, PixelPlotter plotter) {
        double a2 = (double) a * a;
        double b2 = (double) b * b;
        int x = 0;
        int y = b;
        double dx = 0;
        double dy = 2 * a2 * y;

        // Первая область: |dy/dx| < 1, на каждом шаге увеличиваем X.
        double decision = b2 - a2 * b + a2 / 4.0;
        while (dx < dy) {
            plotter.plot(x, y);
            x++;
            dx += 2 * b2;
            if (decision < 0) {
                decision += dx + b2;
            } else {
                y--;
                dy -= 2 * a2;
                decision += dx - dy + b2;
            }
        }

        // Вторая область: |dy/dx| >= 1, на каждом шаге уменьшаем Y.
        decision = b2 * (x + 0.5) * (x + 0.5)
                + a2 * (y - 1.0) * (y - 1.0) - a2 * b2;
        while (y > 0) {
            plotter.plot(x, y);
            y--;
            dy -= 2 * a2;
            if (decision > 0) {
                decision += a2 - dy;
            } else {
                x++;
                dx += 2 * b2;
                decision += dx - dy + a2;
            }
        }

        // Для очень плоских эллипсов при округлении Y может стать нулем
        // раньше, чем X достигнет полуоси. Завершаем контур.
        for (long endX = x; endX <= a; endX++) {
            plotter.plot((int) endX, 0);
        }
    }

    private static void plotSymmetric(int cx, int cy, int x, int y, PixelPlotter plotter) {
        plotter.plot(cx + x, cy + y);
        if (x != 0) {
            plotter.plot(cx - x, cy + y);
        }
        if (y != 0) {
            plotter.plot(cx + x, cy - y);
            if (x != 0) {
                plotter.plot(cx - x, cy - y);
            }
        }
    }
}
