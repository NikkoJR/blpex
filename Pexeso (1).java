package com.example.demo;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Pexeso extends Application {
    static final int SIZE = 6;
    static final int CROSS = 1;
    static final int LEFT = 2;
    static final int RIGHT = 3;

    int[][] tile = new int[SIZE][SIZE];
    int[][] player = new int[SIZE][SIZE];
    int selectedTile = CROSS;
    boolean blueTurn = true;
    int blueTime = 0;
    int redTime = 0;

    Canvas canvas = new Canvas();
    Label lbPlayer = new Label("Player: Blue");
    Label lbTime = new Label("Blue: 0 s     Red: 0 s");
    Label lbTile = new Label("Tile: Cross");

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        lbPlayer.setFont(Font.font(17));
        lbTime.setFont(Font.font(17));
        lbTile.setFont(Font.font(17));

        HBox topPanel = new HBox(45, lbPlayer, lbTime, lbTile);
        topPanel.setAlignment(Pos.CENTER);
        topPanel.setPrefHeight(48);
        root.setTop(topPanel);

        StackPane playground = new StackPane(canvas);
        root.setCenter(playground);

        Button btCross = new Button("Cross");
        Button btLeft = new Button("Turn left");
        Button btRight = new Button("Turn right");
        btCross.setOnAction(e -> chooseTile(CROSS, "Cross"));
        btLeft.setOnAction(e -> chooseTile(LEFT, "Turn left"));
        btRight.setOnAction(e -> chooseTile(RIGHT, "Turn right"));

        HBox bottomPanel = new HBox(20, btCross, btLeft, btRight);
        bottomPanel.setAlignment(Pos.CENTER);
        bottomPanel.setPrefHeight(48);
        root.setBottom(bottomPanel);

        canvas.widthProperty().bind(playground.widthProperty());
        canvas.heightProperty().bind(playground.heightProperty());
        canvas.widthProperty().addListener(e -> paint());
        canvas.heightProperty().addListener(e -> paint());
        canvas.setOnMouseClicked(e -> click(e.getX(), e.getY()));

        Timeline timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (blueTurn) {
                blueTime++;
            } else {
                redTime++;
            }
            lbTime.setText("Blue: " + blueTime + " s     Red: " + redTime + " s");
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        primaryStage.setTitle("Black");
        primaryStage.setScene(new Scene(root, 690, 720));
        primaryStage.show();

        paint();
    }

    void chooseTile(int value, String name) {
        selectedTile = value;
        lbTile.setText("Tile: " + name);
    }

    void paint() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double width = canvas.getWidth();
        double height = canvas.getHeight();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, width, height);

        double border = 28;
        double boardSize = Math.min(width - 2 * border, height - 2 * border);
        if (boardSize <= 0) {
            return;
        }

        double cell = boardSize / SIZE;
        double left = (width - boardSize) / 2;
        double top = (height - boardSize) / 2;

        gc.setFill(Color.WHITESMOKE);
        gc.fillRect(left, top, boardSize, boardSize);
        gc.setStroke(Color.GRAY);
        gc.setLineWidth(1);
        for (int i = 0; i <= SIZE; i++) {
            gc.strokeLine(left, top + i * cell, left + boardSize, top + i * cell);
            gc.strokeLine(left + i * cell, top, left + i * cell, top + boardSize);
        }

        drawSpecialCell(gc, left, top + (SIZE - 1) * cell, cell, "START", Color.DARKVIOLET);
        drawSpecialCell(gc, left + (SIZE - 1) * cell, top, cell, "GOAL", Color.DARKRED);

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (tile[row][col] != 0) {
                    drawTile(gc, row, col, left, top, cell);
                }
            }
        }
    }

    void drawSpecialCell(GraphicsContext gc, double x, double y, double cell, String text, Color color) {
        gc.setFill(Color.WHITE);
        gc.fillRect(x + 1, y + 1, cell - 2, cell - 2);
        gc.setStroke(color);
        gc.setLineWidth(Math.max(3, cell / 15));
        gc.strokeLine(x + cell * 0.2, y + cell / 2, x + cell * 0.8, y + cell / 2);
        gc.strokeLine(x + cell / 2, y + cell * 0.2, x + cell / 2, y + cell * 0.8);
        gc.setFill(color);
        gc.setFont(Font.font(Math.max(10, cell / 8)));
        gc.fillText(text, x + 4, y + cell - 5);
    }

    void drawTile(GraphicsContext gc, int row, int col, double left, double top, double cell) {
        double x = left + col * cell;
        double y = top + row * cell;
        double centerX = x + cell / 2;
        double centerY = y + cell / 2;

        gc.setStroke(player[row][col] == 1 ? Color.DODGERBLUE : Color.RED);
        gc.setLineWidth(Math.max(4, cell / 12));

        if (tile[row][col] == CROSS) {
            gc.strokeLine(x, centerY, x + cell, centerY);
            gc.strokeLine(centerX, y, centerX, y + cell);
        } else if (tile[row][col] == LEFT) {
            gc.beginPath();
            gc.moveTo(centerX, y + cell);
            gc.quadraticCurveTo(centerX, centerY, x, centerY);
            gc.stroke();
        } else {
            gc.beginPath();
            gc.moveTo(centerX, y + cell);
            gc.quadraticCurveTo(centerX, centerY, x + cell, centerY);
            gc.stroke();
        }
    }

    void click(double mouseX, double mouseY) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        double border = 28;
        double boardSize = Math.min(width - 2 * border, height - 2 * border);
        if (boardSize <= 0) {
            return;
        }

        double cell = boardSize / SIZE;
        double left = (width - boardSize) / 2;
        double top = (height - boardSize) / 2;
        int col = (int) ((mouseX - left) / cell);
        int row = (int) ((mouseY - top) / cell);

        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            return;
        }
        if ((row == SIZE - 1 && col == 0) || (row == 0 && col == SIZE - 1)) {
            return;
        }
        if (tile[row][col] != 0) {
            return;
        }

        tile[row][col] = selectedTile;
        player[row][col] = blueTurn ? 1 : 2;
        blueTurn = !blueTurn;
        lbPlayer.setText(blueTurn ? "Player: Blue" : "Player: Red");
        paint();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
