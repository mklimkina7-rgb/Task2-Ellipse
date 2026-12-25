package com.cgvsu.rasterizationfxapp;

import com.cgvsu.rasterization.Rasterization;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class RasterizationController {
    @FXML
    private Canvas canvas;

    @FXML
    private void initialize() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Горизонтальный эллипс, вертикальный эллипс и окружность.
        Rasterization.drawEllipse(gc, 180, 125, 140, 65, Color.DARKBLUE);
        Rasterization.drawEllipse(gc, 435, 145, 55, 110, Color.DARKGREEN);
        Rasterization.drawEllipse(gc, 665, 125, 75, 75, Color.DARKRED);

        // Сильное сжатие по разным осям и небольшой эллипс.
        Rasterization.drawEllipse(gc, 180, 350, 140, 20, Color.PURPLE);
        Rasterization.drawEllipse(gc, 435, 390, 14, 100, Color.DARKORANGE);
        Rasterization.drawEllipse(gc, 665, 350, 24, 14, Color.BLACK);
        Rasterization.drawEllipse(gc, 180, 470, 100, 1, Color.DARKCYAN);
    }
}
