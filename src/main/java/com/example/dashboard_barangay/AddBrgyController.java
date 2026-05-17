package com.example.dashboard_barangay;

import com.example.auth.SessionContext;
import com.example.dao.EvacuationCenterDao;
import com.example.model.EvacuationCenter;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class AddBrgyController {
    @FXML private TextField centerNameField;
    @FXML private TextField addressPathField;
    @FXML private TextField photoPathField;
    @FXML private ImageView photoPreview1;
    @FXML private Label placeholderLabel1;
    @FXML private Button btnOpenMap_extension; // You can safely delete or unmap this button from FXML
    @FXML private Button btnCancel;

    private BigDecimal selectedLat;
    private BigDecimal selectedLon;
    private File selectedPhotoFile;
    private final EvacuationCenterDao centerDao = new EvacuationCenterDao();

    public void initialize() {
        btnCancel.setOnAction(e -> closeWindow());
        placeholderLabel1.setVisible(true);
        photoPreview1.setImage(null);

        // Optional: Hide the old inline map trigger button since picking now happens beforehand
        if (btnOpenMap_extension != null) {
            btnOpenMap_extension.setVisible(false);
            btnOpenMap_extension.setManaged(false);
        }
    }

    public void setLocationData(String address, double lat, double lon) {
        addressPathField.setText(address);
        this.selectedLat = BigDecimal.valueOf(lat);
        this.selectedLon = BigDecimal.valueOf(lon);
    }

    @FXML
    private void OpenMap_extension(ActionEvent event) {
        // Bypassed! Retained only to avoid unexpected parsing errors if FXML is not unmapped yet.
    }

    @FXML
    private void handleBrowsePhoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Center Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(centerNameField.getScene().getWindow());
        if (selectedFile != null) {
            selectedPhotoFile = selectedFile;
            photoPathField.setText(selectedFile.getName()); // Show file name instead of long absolute paths
            Image image = new Image(selectedFile.toURI().toString());
            photoPreview1.setImage(image);
            placeholderLabel1.setVisible(false);
        }
    }

    @FXML
    private void handleInsert(ActionEvent event) {
        String name = centerNameField.getText().trim();
        String address = addressPathField.getText().trim();

        if (name.isEmpty() || address.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Name and Address are required.");
            return;
        }

        // --- DUAL DIRECTION FILE PROCESSING LAYER ---
        String finalSavedResourcePath = null;
        if (selectedPhotoFile != null) {
            finalSavedResourcePath = copyImageToResourceFolders(selectedPhotoFile);
        }

        try {
            SessionContext session = SessionContext.current();
            if (session == null || session.getUser() == null) return;
            Long userId = session.getUser().id();

            Double lat = selectedLat != null ? selectedLat.doubleValue() : 10.3157;
            Double lon = selectedLon != null ? selectedLon.doubleValue() : 123.8854;

            // Save the dynamic, clean resource path directly into the database record layer
            EvacuationCenter center = new EvacuationCenter(
                    0, name, address, userId, finalSavedResourcePath, lat, lon, LocalDateTime.now()
            );

            centerDao.save(center);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Center '" + name + "' registered successfully!");
            closeWindow();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", e.getMessage());
        }
    }

    /**
     * Copies the chosen file directly to project workspace resources and active build target target folders simultaneously.
     */
    private String copyImageToResourceFolders(File sourceFile) {
        String originalName = sourceFile.getName();
        String extension = originalName.substring(originalName.lastIndexOf("."));
        String uniqueName = "center_" + System.currentTimeMillis() + extension;

        try {
            // Layer A: Copy to local physical development codebase structure (for source persistence)
            File devImagesDirectory = new File("src/main/resources/com/example/dashboard_barangay/images");
            if (!devImagesDirectory.exists()) {
                devImagesDirectory.mkdirs();
            }
            File devDestFile = new File(devImagesDirectory, uniqueName);
            Files.copy(sourceFile.toPath(), devDestFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            // Layer B: Mirror to current active target build directory so components load it immediately
            var runtimeUrl = getClass().getResource("/com/example/dashboard_barangay/");
            if (runtimeUrl != null) {
                File runtimeDir = new File(runtimeUrl.toURI());
                File runtimeImagesDir = new File(runtimeDir, "images");
                if (!runtimeImagesDir.exists()) {
                    runtimeImagesDir.mkdirs();
                }
                File runDestFile = new File(runtimeImagesDir, uniqueName);
                Files.copy(sourceFile.toPath(), runDestFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            // Return relative resource locator matching standard JavaFX layout paths
            return "/com/example/dashboard_barangay/images/" + uniqueName;

        } catch (Exception e) {
            System.err.println("Critical error mapping and copying files: " + e.getMessage());
            return null;
        }
    }

    @FXML private void handleCancel(ActionEvent event) { closeWindow(); }
    private void closeWindow() { ((Stage) centerNameField.getScene().getWindow()).close(); }
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title); alert.setHeaderText(null); alert.setContentText(content); alert.showAndWait();
    }
}