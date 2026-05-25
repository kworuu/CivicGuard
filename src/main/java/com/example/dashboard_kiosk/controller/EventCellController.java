package com.example.dashboard_kiosk.controller;

import com.example.dashboard_kiosk.KioskConstants;
import com.example.dashboard_kiosk.model.EvacuationSite;
import com.example.dashboard_kiosk.observer.DashboardViewObserver;
import com.example.util.CenterEvent;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Consumer;

/**
 * Controller for the right-edge sliding events drawer.
 *
 * <p>The drawer now renders one card per evacuation center coming from the
 * centers refresh (every DB row), not just the recent-events query, so newly
 * migrated barangay centers always appear. Active centers are listed first,
 * inactive ones below, each block sorted A-Z (Discord online/offline style).</p>
 */
public final class EventCellController implements Initializable, DashboardViewObserver {

    @FXML private VBox          eventCellRoot;
    @FXML private VBox          alertsContainerVBox;
    @FXML private TextField     searchField;
    @FXML private ToggleButton  sortToggle;
    @FXML private ScrollPane    eventScrollPane;

    public static final double DRAWER_WIDTH_PX  = 300.0;
    public static final double SLIDE_DURATION_MS = 280.0;

    private boolean drawerOpen = false;

    /** Master list — one entry per evacuation center. */
    private final List<EvacuationSite> allCenters = new ArrayList<>();
    /** Latest event label per centerId, keyed by id string. */
    private final java.util.Map<String, CenterEvent> latestEvents = new java.util.HashMap<>();

    private Consumer<String> onEventSelected;
    private Runnable         onToggleComplete;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (eventCellRoot != null) {
            eventCellRoot.setTranslateX(DRAWER_WIDTH_PX);
            eventCellRoot.setVisible(false);
        }
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> render());
        }
    }

    public void setOnEventSelected(Consumer<String> handler) { this.onEventSelected = handler; }
    public void setOnToggleComplete(Runnable handler)        { this.onToggleComplete = handler; }
    public boolean isDrawerOpen()                            { return drawerOpen; }

    // ── Observer hooks ─────────────────────────────────────────────────────

    @Override
    public void onCentersRefreshed(List<EvacuationSite> centers) {
        allCenters.clear();
        if (centers != null) allCenters.addAll(centers);
        render();
    }

    @Override
    public void onEventsRefreshed(List<CenterEvent> events) {
        latestEvents.clear();
        if (events != null) {
            for (CenterEvent e : events) {
                latestEvents.putIfAbsent(String.valueOf(e.centerId()), e);
            }
        }
        render();
    }

    @Override
    public void onCenterEventReceived(CenterEvent event) {
        if (event == null) return;
        latestEvents.put(String.valueOf(event.centerId()), event);
        render();
    }

    // ── Sort toggle ────────────────────────────────────────────────────────

    @FXML
    private void handleSortToggle() {
        if (sortToggle != null) {
            sortToggle.setText(sortToggle.isSelected() ? "Z→A" : "A→Z");
        }
        render();
    }

    // ── Drawer control ─────────────────────────────────────────────────────

    public void toggleDrawer() {
        if (eventCellRoot == null) return;
        if (!drawerOpen) eventCellRoot.setVisible(true);

        TranslateTransition slide = new TranslateTransition(
                Duration.millis(SLIDE_DURATION_MS), eventCellRoot);
        slide.setToX(drawerOpen ? DRAWER_WIDTH_PX : 0);

        boolean wasOpen = drawerOpen;
        slide.setOnFinished(e -> {
            if (wasOpen) eventCellRoot.setVisible(false);
            if (onToggleComplete != null) onToggleComplete.run();
        });

        drawerOpen = !drawerOpen;
        slide.play();
    }

    @FXML
    private void handleClose() {
        if (drawerOpen) toggleDrawer();
    }

    // ── Rendering ──────────────────────────────────────────────────────────

    /**
     * A center is "active" when it has a current event that is not the
     * placeholder "No active event".
     */
    private boolean isActive(EvacuationSite site) {
        String label = site.eventLabel();
        return label != null
                && !label.isBlank()
                && !"No active event".equalsIgnoreCase(label.trim());
    }

    private void render() {
        if (alertsContainerVBox == null) return;

        String query = searchField != null ? searchField.getText() : "";
        final String q = query == null ? "" : query.trim().toLowerCase();

        boolean descending = sortToggle != null && sortToggle.isSelected();
        Comparator<EvacuationSite> byName =
                Comparator.comparing(s -> s.title() == null ? "" : s.title().toLowerCase());
        if (descending) byName = byName.reversed();

        List<EvacuationSite> active   = new ArrayList<>();
        List<EvacuationSite> inactive = new ArrayList<>();
        for (EvacuationSite s : allCenters) {
            if (!q.isEmpty() && !matches(s, q)) continue;
            (isActive(s) ? active : inactive).add(s);
        }
        active.sort(byName);
        inactive.sort(byName);

        alertsContainerVBox.getChildren().clear();

        if (!active.isEmpty()) {
            alertsContainerVBox.getChildren().add(sectionHeader("ACTIVE — " + active.size()));
            for (EvacuationSite s : active) alertsContainerVBox.getChildren().add(buildCard(s, true));
        }
        if (!inactive.isEmpty()) {
            alertsContainerVBox.getChildren().add(sectionHeader("INACTIVE — " + inactive.size()));
            for (EvacuationSite s : inactive) alertsContainerVBox.getChildren().add(buildCard(s, false));
        }
        if (active.isEmpty() && inactive.isEmpty()) {
            Label empty = new Label("No event centers found.");
            empty.getStyleClass().add("detail-meta");
            alertsContainerVBox.getChildren().add(empty);
        }
    }

    private boolean matches(EvacuationSite s, String q) {
        return contains(s.title(), q)
                || contains(s.barangay(), q)
                || contains(s.eventLabel(), q);
    }

    private static boolean contains(String field, String q) {
        return field != null && field.toLowerCase().contains(q);
    }

    private Label sectionHeader(String text) {
        Label header = new Label(text);
        header.getStyleClass().add("kiosk-event-section-header");
        return header;
    }

    private VBox buildCard(EvacuationSite site, boolean active) {
        VBox card = new VBox(5);
        card.getStyleClass().addAll(
                KioskConstants.CSS_ALERT_ITEM,
                active ? KioskConstants.CSS_ALERT_WARNING : KioskConstants.CSS_ALERT_INFO);

        CenterEvent ev = latestEvents.get(site.id());
        String timeText = ev != null && ev.timestamp() != null
                ? ev.timestamp()
                : (site.updatedAt() != null ? site.updatedAt() : "");

        Label timeLabel = new Label((active ? "● " : "○ ") + timeText);
        timeLabel.getStyleClass().add(KioskConstants.CSS_ALERT_TIME);

        Label titleLabel = new Label(site.title());
        titleLabel.getStyleClass().add(KioskConstants.CSS_ALERT_TITLE);

        Label bodyLabel = new Label(
                active ? site.eventLabel() : "No active event");
        bodyLabel.getStyleClass().add(KioskConstants.CSS_ALERT_BODY);

        card.getChildren().addAll(timeLabel, titleLabel, bodyLabel);

        card.setStyle("-fx-cursor: hand;");
        card.setOnMouseClicked(e -> {
            if (onEventSelected != null) onEventSelected.accept(site.id());
        });
        return card;
    }

    // ── Legacy mutators kept for tests / non-observer callers ──────────────

    public void renderAll(List<CenterEvent> events) {
        onEventsRefreshed(events);
    }

    public void prependEvent(CenterEvent event) {
        onCenterEventReceived(event);
    }
}
