package dev.haseeb.forestquest;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HighScoreTable {

    private static final String FILE_NAME = "highscores.txt";

    private record Entry(String name, int score) {
    }

    public static void addScore(String name, int score) {
        List<Entry> entries = loadEntries();
        entries.add(new Entry(name, score));
        entries.sort(Comparator.comparingInt(Entry::score).reversed());
        if (entries.size() > 10) {
            entries = entries.subList(0, 10);
        }
        saveEntries(entries);
    }

    public static void showHighScoresWindow() {
        List<Entry> entries = loadEntries();

        VBox root = new VBox(5);
        root.setPadding(new Insets(10));

        if (entries.isEmpty()) {
            root.getChildren().add(new Label("No highscores yet."));
        } else {
            int index = 1;
            for (Entry e : entries) {
                Label label = new Label(index + ". " + e.name() + " - " + e.score());
                root.getChildren().add(label);
                index++;
            }
        }

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Highscores");
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        stage.showAndWait();
    }

    private static List<Entry> loadEntries() {
        List<Entry> entries = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return entries;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 2) {
                    try {
                        int score = Integer.parseInt(parts[1]);
                        entries.add(new Entry(parts[0], score));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return entries;
    }

    private static void saveEntries(List<Entry> entries) {
        File file = new File(FILE_NAME);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (Entry e : entries) {
                writer.write(e.name() + ";" + e.score());
                writer.newLine();
            }
        } catch (IOException ignored) {
        }
    }
}

