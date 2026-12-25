package com.cgvsu.rasterization;

import org.junit.jupiter.api.Test;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EllipseRasterizerTest {
    private record Point(int x, int y) {}

    private Set<Point> draw(int cx, int cy, int a, int b) {
        Set<Point> pixels = new HashSet<>();
        EllipseRasterizer.rasterize(cx, cy, a, b, (x, y) ->
                assertTrue(pixels.add(new Point(x, y)), "Повтор пикселя: " + x + "," + y));
        return pixels;
    }

    @Test
    void extremePointsAndBounds() {
        for (int a : new int[]{1, 2, 8, 30, 100}) {
            for (int b : new int[]{1, 2, 8, 30, 100}) {
                Set<Point> pixels = draw(12, -3, a, b);
                assertTrue(pixels.contains(new Point(12 + a, -3)));
                assertTrue(pixels.contains(new Point(12 - a, -3)));
                assertTrue(pixels.contains(new Point(12, -3 + b)));
                assertTrue(pixels.contains(new Point(12, -3 - b)));
                for (Point p : pixels) {
                    assertTrue(Math.abs(p.x() - 12) <= a);
                    assertTrue(Math.abs(p.y() + 3) <= b);
                }
            }
        }
    }

    @Test
    void symmetricAboutBothAxes() {
        Set<Point> pixels = draw(25, 40, 35, 18);
        for (Point p : pixels) {
            assertTrue(pixels.contains(new Point(50 - p.x(), p.y())));
            assertTrue(pixels.contains(new Point(p.x(), 80 - p.y())));
        }
    }

    @Test
    void swappedSemiaxesRotateContour() {
        Set<Point> expected = new HashSet<>();
        for (Point p : draw(0, 0, 35, 12)) {
            expected.add(new Point(p.y(), p.x()));
        }
        assertEquals(expected, draw(0, 0, 12, 35));
    }

    @Test
    void contourIsConnectedAndNotFilled() {
        for (int a : new int[]{1, 2, 10, 40, 100}) {
            for (int b : new int[]{1, 2, 10, 40, 100}) {
                Set<Point> pixels = draw(0, 0, a, b);
                assertFalse(pixels.contains(new Point(0, 0)));
                Set<Point> visited = new HashSet<>();
                ArrayDeque<Point> queue = new ArrayDeque<>();
                Point start = pixels.iterator().next();
                visited.add(start);
                queue.add(start);
                while (!queue.isEmpty()) {
                    Point current = queue.removeFirst();
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            Point next = new Point(current.x() + dx, current.y() + dy);
                            if (pixels.contains(next) && visited.add(next)) {
                                queue.add(next);
                            }
                        }
                    }
                }
                assertEquals(pixels, visited);
            }
        }
    }

    @Test
    void translationMovesEveryPixel() {
        Set<Point> expected = new HashSet<>();
        for (Point p : draw(0, 0, 25, 13)) {
            expected.add(new Point(p.x() - 20, p.y() + 15));
        }
        assertEquals(expected, draw(-20, 15, 25, 13));
    }

    @Test
    void degenerateEllipseIsPointOrSegment() {
        assertEquals(Set.of(new Point(4, 5)), draw(4, 5, 0, 0));
        assertEquals(Set.of(new Point(4, 4), new Point(4, 5), new Point(4, 6)),
                draw(4, 5, 0, 1));
        assertEquals(Set.of(new Point(3, 5), new Point(4, 5), new Point(5, 5)),
                draw(4, 5, 1, 0));
    }

    @Test
    void rejectsNegativeSemiaxesAndCoordinateOverflow() {
        assertThrows(IllegalArgumentException.class, () -> draw(0, 0, -1, 2));
        assertThrows(IllegalArgumentException.class, () -> draw(0, 0, 2, -1));
        assertThrows(IllegalArgumentException.class,
                () -> draw(Integer.MAX_VALUE, 0, 1, 1));
    }

    @Test
    void circleIsSymmetricUnderCoordinateSwap() {
        Set<Point> pixels = draw(0, 0, 50, 50);
        for (Point p : pixels) {
            assertTrue(pixels.contains(new Point(p.y(), p.x())));
        }
    }
}
