package com.example.caravoider;

import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class Game {
    private Group root;
    private Rectangle player;
    private ArrayList<Rectangle> obstacles;
    private ArrayList<Rectangle> coins;
    private Text scoreText;
    private int score;
    private boolean gameOver;
    private double width, height;
    private Set<KeyCode> keys;

    public Game(double width, double height) {
        this.width = width;
        this.height = height;
        root = new Group();
        keys = new HashSet<>();

        // Тёмная дорога
        Rectangle road = new Rectangle(width, height, Color.DARKGRAY);
        root.getChildren().add(road);

        // Игрок
        player = new Rectangle(50, 100, Color.BLUE);
        player.setTranslateX(width / 2 - 25);
        player.setTranslateY(height - 120);

        // Препятствия и монеты
        obstacles = new ArrayList<>();
        coins = new ArrayList<>();

        // Счёт
        score = 0;
        scoreText = new Text(10, 30, "Score: 0");
        scoreText.setFont(Font.font(24));
        scoreText.setFill(Color.WHITE);

        root.getChildren().addAll(player, scoreText);
    }

    public Group getRoot() {
        return root;
    }

    public void start(Scene scene) {
        scene.setOnKeyPressed(e -> {
            keys.add(e.getCode());
            if (e.getCode() == KeyCode.R && gameOver) {
                restartGame();
            }
        });

        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        AnimationTimer timer = new AnimationTimer() {
            long lastObstacle = 0;
            long lastCoin = 0;

            @Override
            public void handle(long now) {
                if (!gameOver) {
                    // Движение игрока
                    if (keys.contains(KeyCode.LEFT) || keys.contains(KeyCode.A)) {
                        if (player.getTranslateX() > 0)
                            player.setTranslateX(player.getTranslateX() - 5);
                    }
                    if (keys.contains(KeyCode.RIGHT) || keys.contains(KeyCode.D)) {
                        if (player.getTranslateX() < width - 50)
                            player.setTranslateX(player.getTranslateX() + 5);
                    }

                    // Создание препятствий
                    if (now - lastObstacle > 1_500_000_000L) {
                        Rectangle obstacle = new Rectangle(50, 50, Color.RED);
                        obstacle.setTranslateX(Math.random() * (width - 50));
                        obstacle.setTranslateY(-50);
                        obstacles.add(obstacle);
                        root.getChildren().add(obstacle);
                        lastObstacle = now;
                    }

                    // Создание монет
                    if (now - lastCoin > 2_000_000_000L) {
                        Rectangle coin = new Rectangle(30, 30, Color.GOLD);
                        coin.setTranslateX(Math.random() * (width - 30));
                        coin.setTranslateY(-30);
                        coins.add(coin);
                        root.getChildren().add(coin);
                        lastCoin = now;
                    }

                    // Коллизии
                    Iterator<Rectangle> obstacleIter = obstacles.iterator();
                    while (obstacleIter.hasNext()) {
                        Rectangle o = obstacleIter.next();
                        o.setTranslateY(o.getTranslateY() + 5);
                        if (o.getBoundsInParent().intersects(player.getBoundsInParent())) {
                            gameOver = true;
                            scoreText.setText("Game Over! Score: " + score + " (Press R to restart)");
                        }
                        if (o.getTranslateY() > height) {
                            root.getChildren().remove(o);
                            obstacleIter.remove();
                        }
                    }

                    Iterator<Rectangle> coinIter = coins.iterator();
                    while (coinIter.hasNext()) {
                        Rectangle c = coinIter.next();
                        c.setTranslateY(c.getTranslateY() + 5);
                        if (c.getBoundsInParent().intersects(player.getBoundsInParent())) {
                            score++;
                            scoreText.setText("Score: " + score);
                            root.getChildren().remove(c);
                            coinIter.remove();
                        } else if (c.getTranslateY() > height) {
                            root.getChildren().remove(c);
                            coinIter.remove();
                        }
                    }
                }
            }
        };
        timer.start();
    }

    private void restartGame() {
        player.setTranslateX(width / 2 - 25);
        player.setTranslateY(height - 120);

        for (Rectangle o : obstacles) root.getChildren().remove(o);
        for (Rectangle c : coins) root.getChildren().remove(c);
        obstacles.clear();
        coins.clear();

        score = 0;
        scoreText.setText("Score: 0");
        gameOver = false;
    }
}
