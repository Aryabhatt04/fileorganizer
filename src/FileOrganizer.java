import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

public class FileOrganizer extends Application {

    @Override
    public void start(Stage primaryStage) {
        Label label = new Label("Choose a folder to organize:");
        Button chooseFolderButton = new Button("Select Folder");
        TextArea statusArea = new TextArea();
        statusArea.setEditable(false);

        chooseFolderButton.setOnAction(e -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Select Folder to Organize");
            File folder = chooser.showDialog(primaryStage);
            if (folder != null) {
                organizeFiles(folder.toPath(), statusArea);
            }
        });

        VBox root = new VBox(10, label, chooseFolderButton, statusArea);
        root.setPadding(new Insets(10));
        Scene scene = new Scene(root, 500, 400);

        primaryStage.setTitle("Simple File Organizer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void organizeFiles(Path folder, TextArea statusArea) {
        if (!Files.isDirectory(folder)) return;

        String[][] categories = {
                {"Images", ".jpg", ".jpeg", ".png", ".gif", ".bmp"},
                {"Documents", ".txt", ".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx"},
                {"Videos", ".mp4", ".mkv", ".mov", ".avi"},
                {"Audio", ".mp3", ".wav", ".aac"},
                {"Archives", ".zip", ".rar", ".7z", ".tar", ".gz"}
        };

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder)) {
            for (Path file : stream) {
                if (Files.isRegularFile(file)) {
                    boolean moved = false;
                    for (String[] category : categories) {
                        for (int i = 1; i < category.length; i++) {
                            if (file.toString().toLowerCase().endsWith(category[i])) {
                                Path targetDir = folder.resolve(category[0]);
                                if (!Files.exists(targetDir)) Files.createDirectory(targetDir);
                                Files.move(file, targetDir.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                                statusArea.appendText("Moved: " + file.getFileName() + " -> " + category[0] + "\n");
                                moved = true;
                                break;
                            }
                        }
                        if (moved) break;
                    }
                    if (!moved) {
                        Path targetDir = folder.resolve("Others");
                        if (!Files.exists(targetDir)) Files.createDirectory(targetDir);
                        Files.move(file, targetDir.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                        statusArea.appendText("Moved: " + file.getFileName() + " -> Others\n");
                    }
                }
            }
            statusArea.appendText("✅ Organization complete!\n");
        } catch (IOException ex) {
            statusArea.appendText("⚠️ Error: " + ex.getMessage() + "\n");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
