package com.example.dashboard_kiosk.controller;

import com.example.dashboard_kiosk.KioskConstants;
import com.example.dashboard_kiosk.model.EvacuationSite;
import com.example.dashboard_kiosk.observer.DashboardViewObserver;
import com.example.dashboard_kiosk.observer.KioskDataSubject;
import com.example.dashboard_kiosk.session.PublicSessionMode;
import com.example.dashboard_kiosk.session.SessionContext;
import com.example.dashboard_kiosk.session.SessionMode;
import com.example.map_logic_v2.ExplorerMapHtmlProvider;
import com.example.map_tiles.TilePrefetchService;
import com.example.model.EvacueeRecord;
import com.example.util.CenterEvent;
import com.example.util.Route;
import com.example.util.Router;
import com.example.util.SearchTableUtility;
import javafx.application.Platform;
import javafx.animation.TranslateTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebView;
import javafx.util.Duration;
import netscape.javascript.JSObject;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public final class KioskDashboardController implements DashboardViewObserver {

    // ─── Map ───────────────────────────────────────────────────────────────
    @FXML private WebView miniMapWebView;

    // ─── Detail modal (injected via fx:include) ────────────────────────────
    @FXML private AnchorPane            detailModal;
    @FXML private DetailModalController detailModalController;

    // ─── Bottom TabPane ────────────────────────────────────────────────────
    @FXML private TabPane bottomTabPane;
    @FXML private Tab     tabCentersOverview;

    // ─── Centers table ─────────────────────────────────────────────────────
    @FXML private TableView<EvacuationSite>           centerTableView;
    @FXML private TableColumn<EvacuationSite, String> colCenterName;
    @FXML private TableColumn<EvacuationSite, String> colCenterAddress;
    @FXML private TableColumn<EvacuationSite, String> colCenterBarangay;
    @FXML private TableColumn<EvacuationSite, String> colCenterStatus;
    @FXML private TableColumn<EvacuationSite, String> colCenterCreatedAt;

    // ─── Header controls ───────────────────────────────────────────────────
    @FXML private HBox               topRightOverlay;
    @FXML private TextField          searchField;
    @FXML private ListView<String>   searchResultsList;
    @FXML private Button             btnBarangayLogin;
    @FXML private Button             btnAdminLogin;
    @FXML private Button             btnEventsToggle;
    @FXML private AnchorPane         rootPane;

    // ─── Embedded controllers (via <fx:include>) ───────────────────────────
    @FXML private EventCellController eventCellController;

    // ─── Mutable state ─────────────────────────────────────────────────────
    private final ObservableList<EvacuationSite> centerData =
            FXCollections.observableArrayList();
    private final ObservableList<EvacueeRecord> evacueeData =
            FXCollections.observableArrayList();
    private String      selectedCenterId;
    private SessionMode sessionMode = new PublicSessionMode();

    private KioskMapBridge   mapBridge;

    private boolean mapInitialized   = false;
    private boolean mapContentLoaded = false;

    private RosterTabHelper rosterTabHelper;

    // ─── Lifecycle ─────────────────────────────────────────────────────────
    @FXML
    public void initialize() {
        configureCenterTableColumns();
        configureSearch();
        applySessionMode();
        registerObservers();
        setupMapShell();
        wireEventDrawer();
        wireDetailModal();
        KioskDataSubject.getInstance().refreshAll();
    }

    public void setSessionMode(SessionMode mode) {
        if (mode == null) return;
        this.sessionMode = mode;
        applySessionMode();
    }

    // ─── Configuration ─────────────────────────────────────────────────────
    private void configureCenterTableColumns() {
        bindStringColumn(colCenterName,      EvacuationSite::title);
        bindStringColumn(colCenterAddress,   EvacuationSite::address);
        bindStringColumn(colCenterBarangay,  EvacuationSite::barangay);
        bindStringColumn(colCenterStatus,    EvacuationSite::status);
        bindStringColumn(colCenterCreatedAt, EvacuationSite::createdAt);
        if (centerTableView != null) {
            centerTableView.setItems(centerData);

            // Clicking a table row opens that center's detail modal and
            // highlights its map marker (issue #2).
            centerTableView.getSelectionModel().selectedItemProperty()
                    .addListener((obs, oldSel, newSel) -> {
                        if (newSel != null) {
                            triggerMapMarkerHighlight(newSel.id());
                            showDetailModal(newSel);
                        }
                    });
        }
    }

    /**
     * Wires the centers-table filter and the floating search dropdown.
     * Typing filters the bottom table AND populates a dropdown of matching
     * center names; picking one focuses the map and opens the detail modal.
     */
    private void configureSearch() {
        if (searchField == null) return;

        if (centerTableView != null) {
            SearchTableUtility.setupSearch(
                    searchField, centerTableView, centerData,
                    (site, query) -> {
                        if (query == null || query.isBlank()) return true;
                        String q = query.toLowerCase();
                        return matches(site.title(),    q)
                                || matches(site.address(),  q)
                                || matches(site.barangay(), q);
                    }
            );
        }

        if (searchResultsList != null) {
            searchField.textProperty().addListener(
                    (obs, oldVal, newVal) -> updateSearchDropdown(newVal));

            searchResultsList.setOnMouseClicked(e -> {
                String picked = searchResultsList.getSelectionModel().getSelectedItem();
                if (picked != null) selectCenterByName(picked);
            });

            // Hide the dropdown when focus leaves the search field. The hide
            // is deferred so a click landing on a dropdown item is processed
            // before the list is removed.
            searchField.focusedProperty().addListener((obs, was, isNow) -> {
                if (!isNow) {
                    Platform.runLater(() -> {
                        if (searchResultsList != null
                                && !searchResultsList.isFocused()
                                && !searchResultsList.isHover()) {
                            hideSearchDropdown();
                        }
                    });
                } else {
                    updateSearchDropdown(searchField.getText());
                }
            });
        }
    }

    /**
     * Places the dropdown ListView directly under the search field. The
     * ListView lives on the root AnchorPane so it is never clipped by the
     * header; its position is computed from the field's scene coordinates.
     */
    private void positionSearchDropdown() {
        if (searchResultsList == null || searchField == null || rootPane == null) return;
        javafx.geometry.Bounds fieldInRoot =
                rootPane.sceneToLocal(searchField.localToScene(searchField.getBoundsInLocal()));
        AnchorPane.setLeftAnchor(searchResultsList, fieldInRoot.getMinX());
        AnchorPane.setTopAnchor(searchResultsList, fieldInRoot.getMaxY() + 4.0);
        searchResultsList.setPrefWidth(Math.max(220.0, fieldInRoot.getWidth()));
    }

    private void updateSearchDropdown(String query) {
        if (searchResultsList == null) return;

        if (query == null || query.isBlank()) {
            hideSearchDropdown();
            return;
        }
        String q = query.toLowerCase();
        List<String> matches = centerData.stream()
                .filter(s -> matches(s.title(), q)
                        || matches(s.address(), q)
                        || matches(s.barangay(), q))
                .map(EvacuationSite::title)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .limit(8)
                .collect(Collectors.toList());

        if (matches.isEmpty()) {
            hideSearchDropdown();
            return;
        }
        searchResultsList.setItems(FXCollections.observableArrayList(matches));
        // Size the list to its content (up to maxHeight) so it never shows
        // empty rows and never gets cut to the field's height.
        searchResultsList.setPrefHeight(Math.min(260.0, matches.size() * 34.0 + 4.0));
        positionSearchDropdown();
        searchResultsList.setVisible(true);
        searchResultsList.setManaged(true);
        searchResultsList.toFront();
    }

    private void hideSearchDropdown() {
        if (searchResultsList == null) return;
        searchResultsList.setVisible(false);
        searchResultsList.setManaged(false);
    }

    /** Resolves a center by display name, then focuses map + opens modal. */
    private void selectCenterByName(String name) {
        centerData.stream()
                .filter(s -> s.title() != null && s.title().equalsIgnoreCase(name))
                .findFirst()
                .ifPresent(site -> {
                    hideSearchDropdown();
                    triggerMapMarkerHighlight(site.id());
                    showDetailModal(site);
                });
    }

    /**
     * Called by the detail modal's "Search where I'm assigned to" action.
     * Pre-fills the search field with the center name so the dropdown and
     * the bottom centers table both filter to that center.
     */
    private void focusSearchOnCenter(EvacuationSite site) {
        if (site == null || searchField == null) return;
        searchField.setText(site.title());
        searchField.requestFocus();
        searchField.positionCaret(searchField.getText().length());
        updateSearchDropdown(site.title());
        if (bottomTabPane != null && tabCentersOverview != null) {
            bottomTabPane.getSelectionModel().select(tabCentersOverview);
        }
    }

    private void applySessionMode() {
        sessionMode.applyTo(new SessionContext(
                btnBarangayLogin, btnAdminLogin, searchField, btnEventsToggle));
    }

    private void registerObservers() {
        KioskDataSubject subject = KioskDataSubject.getInstance();
        subject.registerObserver(this);
        if (eventCellController != null) subject.registerObserver(eventCellController);
    }

    private void wireEventDrawer() {
        if (eventCellController == null) return;
        eventCellController.setOnEventSelected(this::focusCenterOnMap);
        eventCellController.setOnToggleComplete(() -> {
            if (topRightOverlay != null) {
                TranslateTransition transition = new TranslateTransition(
                        Duration.millis(EventCellController.SLIDE_DURATION_MS), topRightOverlay);
                transition.setToX(eventCellController.isDrawerOpen() ? -EventCellController.DRAWER_WIDTH_PX : 0);
                transition.play();
            }
        });
    }

    private void wireDetailModal() {
        rosterTabHelper = new RosterTabHelper(bottomTabPane, evacueeData);
        rosterTabHelper.initialize(tabCentersOverview, null);

        if (detailModal != null) {
            detailModal.setTranslateX(16.0);
            detailModal.setTranslateY(-16.0);
        }
        if (detailModalController != null) {
            detailModalController.setOnSearchAssigned(this::focusSearchOnCenter);
            detailModalController.setOnOpenRoster(this::openRosterForCenter);
        }
    }

    // ─── DashboardViewObserver hooks ───────────────────────────────────────
    @Override
    public void onCentersRefreshed(List<EvacuationSite> centers) {
        centerData.setAll(centers);

        if (!mapContentLoaded && !centers.isEmpty()) {
            loadMapWithData(centers);
            mapContentLoaded = true;
        } else if (mapContentLoaded) {
            pushMarkersToMap(centers);
        }
    }

    @Override
    public void onEvacueesRefreshed(List<EvacueeRecord> evacuees) {
        evacueeData.setAll(evacuees);
    }

    @Override
    public void onCenterEventReceived(CenterEvent event) {
        // Detail modal no longer auto-opens a roster tab on a center event.
        if (selectedCenterId != null
                && String.valueOf(event.centerId()).equals(selectedCenterId)) {
            findCenterById(selectedCenterId).ifPresent(this::showDetailModal);
        }
    }

    // ─── UI event handlers ─────────────────────────────────────────────────
    @FXML private void handleMenuClick() {
        if (eventCellController != null) {
            boolean opening = !eventCellController.isDrawerOpen();
            eventCellController.toggleDrawer();
            if (topRightOverlay != null) {
                TranslateTransition transition = new TranslateTransition(
                        Duration.millis(EventCellController.SLIDE_DURATION_MS), topRightOverlay);
                transition.setToX(opening ? -EventCellController.DRAWER_WIDTH_PX : 0);
                transition.play();
            }
        }
    }

    @FXML private void handleAdminLogin()    { Router.getInstance().navigate(Route.ADMIN_LOGIN);    }
    @FXML private void handleBarangayLogin() { Router.getInstance().navigate(Route.BARANGAY_LOGIN); }

    // ─── Detail modal ──────────────────────────────────────────────────────
    private void showDetailModal(EvacuationSite site) {
        if (detailModalController == null || site == null) return;
        selectedCenterId = site.id();
        detailModalController.show(site);
    }

    // ─── Map ───────────────────────────────────────────────────────────────
    private void setupMapShell() {
        if (miniMapWebView == null) return;

        miniMapWebView.getEngine().setJavaScriptEnabled(true);
        miniMapWebView.getEngine().setUserAgent("CivicGuard/1.0");
        miniMapWebView.getEngine().setOnAlert(evt ->
                System.out.println(KioskConstants.LOG_MAP_DEBUG + evt.getData()));

        miniMapWebView.setOnMouseExited(e -> {
            try {
                miniMapWebView.getEngine().executeScript(
                        "var evt = new MouseEvent('mouseup'," +
                                "{bubbles:true,cancelable:true,clientX:0,clientY:0});" +
                                "document.dispatchEvent(evt);"
                );
            } catch (Exception ex) { /* non-fatal */ }
        });
    }

    private void loadMapWithData(List<EvacuationSite> centers) {
        if (miniMapWebView == null) return;

        miniMapWebView.getEngine().getLoadWorker().stateProperty()
                .addListener((obs, oldS, newS) -> {
                    if (newS != Worker.State.SUCCEEDED) return;
                    installJsBridge();
                    mapInitialized = true;
                });

        int tilePort = startTileServerSafely();

        double swLat = 10.250429;
        double swLng = 123.864302;
        double neLat = 10.503349;
        double neLng = 123.877159;
        double centerLat = (swLat + neLat) / 2.0;
        double centerLng = (swLng + neLng) / 2.0;
        int maxZoom = 17;

        String centersJson = buildCentersJson(centers);

        miniMapWebView.getEngine().loadContent(
                ExplorerMapHtmlProvider.getCityMapHTML(
                        centersJson,
                        swLat, swLng, neLat, neLng,
                        centerLat, centerLng,
                        maxZoom, tilePort
                )
        );
    }

    private void installJsBridge() {
        try {
            JSObject window = (JSObject) miniMapWebView.getEngine().executeScript("window");
            this.mapBridge  = new KioskMapBridge(this);
            window.setMember(KioskConstants.JS_BRIDGE_MEMBER, this.mapBridge);
        } catch (Exception e) {
            System.err.println(KioskConstants.LOG_PREFIX + "Failed to install JS Bridge: " + e.getMessage());
        }
    }

    private int startTileServerSafely() {
        try {
            return TilePrefetchService.getInstance().startServer();
        } catch (Exception ex) {
            System.err.println(KioskConstants.LOG_PREFIX + "Tile server start failed: " + ex.getMessage());
            return -1;
        }
    }

    private void pushMarkersToMap(List<EvacuationSite> centers) {
        if (!mapInitialized) return;
        String json   = buildCentersJson(centers);
        String script = "if(window.updateMarkers) window.updateMarkers(" + json + ");";
        Platform.runLater(() -> {
            try {
                miniMapWebView.getEngine().executeScript(script);
            } catch (Exception e) {
                System.err.println(KioskConstants.LOG_PREFIX + "updateMarkers failed: " + e.getMessage());
            }
        });
    }

    private void focusCenterOnMap(String centerId) {
        triggerMapMarkerHighlight(centerId);
        findCenterById(centerId).ifPresentOrElse(
                this::showDetailModal,
                () -> {
                    // No match: clear the modal instead of leaving the
                    // previously shown center visible.
                    System.err.println(KioskConstants.LOG_PREFIX
                            + "focusCenterOnMap: no center for id=" + centerId);
                    if (detailModalController != null) detailModalController.hide();
                    selectedCenterId = null;
                });
    }

    private void triggerMapMarkerHighlight(String centerId) {
        if (miniMapWebView == null || centerId == null || !mapInitialized) return;
        try {
            miniMapWebView.getEngine().executeScript(
                    String.format(KioskConstants.JS_HIGHLIGHT_MARKER_FMT, centerId));
        } catch (Exception ignored) { }
    }

    /**
     * Looks a center up by id. The id is normalised first because the
     * JavaFX WebView bridge can stringify a numeric marker id as "5.0"
     * (or with surrounding whitespace) while EvacuationSite stores "5".
     * Without this normalisation the lookup silently fails and the
     * previously shown modal stays on screen — the "Bulacao always shows"
     * symptom.
     */
    private Optional<EvacuationSite> findCenterById(String centerId) {
        String target = normalizeId(centerId);
        if (target.isEmpty()) return Optional.empty();
        return centerData.stream()
                .filter(s -> normalizeId(s.id()).equals(target))
                .findFirst();
    }

    /** Trims whitespace and strips a trailing ".0" from numeric ids. */
    private static String normalizeId(String id) {
        if (id == null) return "";
        String t = id.trim();
        if (t.endsWith(".0")) t = t.substring(0, t.length() - 2);
        return t;
    }

    /**
     * Builds the marker JSON for the map. Only ACTIVE centers are included,
     * so inactive centers produce no marker and stay off the map (issue #2).
     * A center is active when it has a real event label (not the
     * "No active event" placeholder). Centers with invalid coordinates are
     * also skipped. The full center list (active + inactive) is still shown
     * in the events drawer and the bottom table.
     */
    private static String buildCentersJson(List<EvacuationSite> centers) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (EvacuationSite c : centers) {
            if (c.latitude() == 0.0 || c.longitude() == 0.0) continue;   // skip invalid coords only
            if (!first) sb.append(',');
            first = false;
            sb.append(String.format(
                    "{\"id\":\"%s\",\"name\":\"%s\",\"lat\":%s,\"lng\":%s,\"active\":%b}",
                    escape(c.id()), escape(c.title()),
                    c.latitude(), c.longitude(), isActive(c)));
        }
        return sb.append(']').toString();
    }

    private static boolean isActive(EvacuationSite c) {
        String label = c.eventLabel();
        return label != null
                && !label.isBlank()
                && !"No active event".equalsIgnoreCase(label.trim());
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\"", "\\\"").replace("\n", " ");
    }

    private static boolean matches(String field, String lowerQuery) {
        return field != null && field.toLowerCase().contains(lowerQuery);
    }

    private static <T> void bindStringColumn(
            TableColumn<T, String> col,
            java.util.function.Function<T, String> getter) {
        if (col == null) return;
        col.setCellValueFactory(c -> new SimpleStringProperty(getter.apply(c.getValue())));
    }

    // ─── JavaScript bridge ─────────────────────────────────────────────────
    public static class KioskMapBridge {
        private final KioskDashboardController controller;
        public KioskMapBridge(KioskDashboardController controller) {
            this.controller = controller;
        }
        /**
         * Invoked by the map JS with the clicked marker's id. The id is
         * forwarded as-is; the controller resolves it against centerData.
         * If every marker opens the same center, the JS layer is passing a
         * constant id — verify the marker's data-id wiring in
         * ExplorerMapHtmlProvider.getCityMapHTML.
         */
        public void onMarkerClick(String centerId) {
            if (centerId == null) return;
            Platform.runLater(() -> controller.focusCenterOnMap(centerId.trim()));
        }
        public void toggleHomeButton(boolean show) {
            // Intentionally empty for kiosk — prevents JS errors.
        }
    }
    /** Opens (or focuses) an evacuee roster tab for the given center. */
    private void openRosterForCenter(EvacuationSite site) {
        if (site == null || rosterTabHelper == null) return;
        rosterTabHelper.openRosterTab(site);
        if (bottomTabPane != null) {
            bottomTabPane.getSelectionModel().selectLast();
        }
    }
}