package com.example.dashboard_kiosk.controller;

import com.example.dashboard_kiosk.model.EvacuationSite;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

/**
 * Controller for the floating bottom-left detail-modal overlay (read-only / kiosk).
 *
 * <p>The former "View Evacuee Roster" action has been replaced by
 * "Search where I'm assigned to": it forwards the current center to the
 * dashboard so the centers search field can be pre-filled with its name.</p>
 */
public final class DetailModalController {

    @FXML private AnchorPane modalRoot;
    @FXML private ImageView  imgOverlayCenter;
    @FXML private Label      labelOverlayName;
    @FXML private Label      labelOverlayAddress;
    @FXML private VBox       vboxOverlayItemsBox;
    @FXML private FlowPane   flowPaneOverlayPills;
    @FXML private Label      labelOverlayEvent;
    @FXML private Label      labelOverlayTimestamp;
    @FXML private Button     buttonOverlayClose;
    @FXML private Button buttonOpenRoster;

    private EvacuationSite currentSite;

    /** Invoked when the user taps "Search where I'm assigned to". */
    private Consumer<EvacuationSite> onOpenRoster;

    public AnchorPane getRoot() { return modalRoot; }

    public void setOnOpenRoster(Consumer<EvacuationSite> handler) {
        this.onOpenRoster = handler;
    }
    public void show(EvacuationSite site) {
        if (site == null) return;
        this.currentSite = site;

        labelOverlayName.setText(site.title());
        labelOverlayAddress.setText(site.address());

        labelOverlayEvent.setText(site.eventLabel() != null ? site.eventLabel() : "No active event");
        labelOverlayTimestamp.setText("Updated: " + (site.updatedAt() != null ? site.updatedAt() : "—"));

        renderSupplies(site.supplies() != null ? site.supplies() : List.of());

        if (imgOverlayCenter != null) {
            if (site.photoPath() != null && !site.photoPath().isBlank()) {
                try {
                    imgOverlayCenter.setImage(new Image(getClass().getResourceAsStream(site.photoPath())));
                } catch (Exception e) {
                    imgOverlayCenter.setImage(null);
                    System.err.println("Modal could not load image: " + site.photoPath());
                }
            } else {
                imgOverlayCenter.setImage(null);
            }
        }

        modalRoot.setVisible(true);
        modalRoot.setManaged(true);
    }

    public void hide() {
        if (modalRoot == null) return;
        modalRoot.setVisible(false);
        modalRoot.setManaged(false);
    }

    @FXML
    private void handleClose() {
        hide();
    }

    private void renderSupplies(List<String> supplies) {
        if (flowPaneOverlayPills == null) return;
        flowPaneOverlayPills.getChildren().clear();
        if (supplies.isEmpty()) {
            Label none = new Label("No supplies listed");
            none.getStyleClass().add("detail-meta");
            flowPaneOverlayPills.getChildren().add(none);
            return;
        }
        for (String supply : supplies) {
            Label pill = new Label(supply);
            pill.getStyleClass().addAll("brgy-pill", pillCategory(supply));
            flowPaneOverlayPills.getChildren().add(pill);
        }
    }

    private String pillCategory(String name) {
        String lower = name.toLowerCase();
        if (lower.contains("flashlight"))
            return "brgy-pill-flashlight";
        if (lower.contains("blanket"))
            return "brgy-pill-blankets";
        if (lower.contains("rice") || lower.contains("pancit") ||
                lower.contains("sardine") || lower.contains("food") || lower.contains("canton"))
            return "brgy-pill-food";
        if (lower.contains("water") || lower.contains("drink"))
            return "brgy-pill-water";
        if (lower.contains("hygiene") ||
                lower.contains("kit") || lower.contains("cloth"))
            return "brgy-pill-nonfood";
        return "brgy-pill-other";
    }

    @FXML
    private void handleOpenRoster() {
        if (onOpenRoster != null && currentSite != null) {
            onOpenRoster.accept(currentSite);
        }
    }
}