package com.example.map_logic_v2;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ExplorerMapHtmlProvider {

    // --- CACHE LAYER (Singleton approach for resources) ---
    private static String cachedHeadInjection = null;

    private ExplorerMapHtmlProvider() {}

    /**
     * Loads the Leaflet CSS and JS into memory ONCE per application lifecycle.
     */
    private static void initializeResources() {
        if (cachedHeadInjection != null) return;

        String localCss = readLocalResource("/leaflet/leaflet.css");
        String localJs = readLocalResource("/leaflet/leaflet.js");
        String markerClusterCss = readLocalResource("/leaflet/MarkerCluster.css");
        String markerClusterDefaultCss = readLocalResource("/leaflet/MarkerCluster.Default.css");
        String markerClusterJs = readLocalResource("/leaflet/leaflet.markercluster.js");



        if (localCss != null && localJs != null) {
            cachedHeadInjection = "<style>\n" + localCss + "\n" + markerClusterCss + "\n" + markerClusterDefaultCss + "\n</style>\n" +
                    "<script>var L_DISABLE_3D = true;</script>\n" +
                    "<script>\n" + localJs + "\n</script>\n" +
                    "<script>\n" + markerClusterJs + "\n</script>\n";
        } else {
            System.err.println("WARNING: Local Leaflet resources not found. Falling back to CDN.");
            cachedHeadInjection = "<link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />\n" +
                    "<script>var L_DISABLE_3D = true;</script>\n" +
                    "<script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>\n" +
                    "<link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet.markercluster@1.5.3/dist/MarkerCluster.css\" />\n" +
                    "<link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet.markercluster@1.5.3/dist/MarkerCluster.Default.css\" />\n" +
                    "<script src=\"https://unpkg.com/leaflet.markercluster@1.5.3/dist/leaflet.markercluster.js\"></script>\n";
        }
    }

    private static String readLocalResource(String path) {
        try (InputStream is = ExplorerMapHtmlProvider.class.getResourceAsStream(path)) {
            if (is == null) return null;
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("Failed to read local resource: " + path);
            return null;
        }
    }

    // --- BASE HTML TEMPLATE (DRY Principle Applied) ---
    private static final String BASE_HTML_TEMPLATE = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8" />
            __HEAD_INJECTION__
            <style>
                body { padding: 0; margin: 0; background-color: #0f172a; }
                html, body, #map { height: 100%; width: 100%; }

                .marker-wrap {
                    position: relative; width: 140px; height: 60px;
                    display: flex; flex-direction: column; align-items: center;
                }
                .pin-container { position: relative; width: 36px; height: 36px; }
                .custom-pin {
                    width: 36px; height: 36px; color: #10b981;
                    filter: drop-shadow(0px 4px 4px rgba(0,0,0,0.5));
                    position: relative; z-index: 5;
                }
                .pulse {
                    position: absolute; top: 0; left: 0;
                    width: 36px; height: 36px;
                    border-radius: 50%;
                    background: #10b981;
                    opacity: 0.6;
                    z-index: 1;
                    animation: radar 2s infinite;
                }
                @keyframes radar {
                    0%   { transform: scale(1);   opacity: 0.6; }
                    100% { transform: scale(2.5); opacity: 0; }
                }
                .pin-label {
                    background: rgba(15,23,42,0.95); color: white; padding: 5px 10px;
                    border-radius: 6px; font-family: 'Segoe UI', sans-serif;
                    font-size: 11px; font-weight: 600;
                    white-space: nowrap; margin-top: 4px; border: 1px solid #334155;
                }
                .pin-bounce { animation: bounce 0.5s ease; }
                @keyframes bounce {
                    0%, 100% { transform: translateY(0); }
                    50%       { transform: translateY(-12px); }
                }
            </style>
        </head>
        <body>
            <div id="map"></div>
            <script>
                var centers    = __CENTERS_JSON__;
                var markerMap  = {};
                var centersById = {};
                centers.forEach(function(c) { centersById[c.id] = c; });

                var isPinning = false;
                window.enablePinningMode = function() {
                    isPinning = true;
                    document.getElementById('map').style.cursor = 'crosshair';
                    document.querySelector('.leaflet-container').style.cursor = 'crosshair';
                };

                function makeIcon(c, zoomLevel) {
                        var pinColor   = '#10b981';
                        var pulseShow  = (c.active !== false);
            
                        if (zoomLevel < 15) {
                            return L.divIcon({
                                className: '',
                                html: '<div style="width:12px;height:12px;background:' + pinColor +
                                      ';border-radius:50%;border:2px solid white;box-shadow:0 0 4px rgba(0,0,0,0.5)"></div>',
                                iconSize: [12, 12],
                                iconAnchor: [6, 6]
                            });
                        }
                        var pulseHtml = pulseShow
                            ? '<div class="pulse" style="background:' + pinColor + '"></div>'
                            : '';
                        var svgIcon = '<div class="pin-container">' + pulseHtml +
                            '<svg class="custom-pin" style="color:' + pinColor + '" viewBox="0 0 24 36" xmlns="http://www.w3.org/2000/svg">' +
                            '<path d="M12 0C5.373 0 0 5.373 0 12c0 8.438 11.125 23.336 11.535 23.893a.596.596 0 0 0 .93 0C12.875 35.336 24 20.438 24 12c0-6.627-5.373-12-12-12z" fill="currentColor"/>' +
                            '<path d="M12 5L7 9v6h3v-4h4v4h3V9l-5-4z" fill="#ffffff"/></svg></div>';
                        var html = '<div class="marker-wrap"><div id="pin-' + c.id + '">' + svgIcon + '</div></div>';
                        return L.divIcon({ className: 'custom-icon', html: html, iconSize: [140, 60], iconAnchor: [70, 36] });
                    }

                setTimeout(function () {
                    __MAP_INITIALIZATION_SCRIPT__
                }, 500);
            </script>
        </body>
        </html>
        """;

    public static String getMapHTML(String centersJson, double brgyLat, double brgyLng, int zoom, int tilePort) {
        initializeResources();

        String initScript = """
            var brgyLat  = %s;
            var brgyLng  = %s;
            var brgyZoom = %s;
            var homeLatLng = L.latLng(brgyLat, brgyLng);

            var map = L.map('map', { center: [brgyLat, brgyLng], zoom: brgyZoom, minZoom: 10, maxZoom: 17 });
            
            map.on('movestart', function() { document.querySelectorAll('.pulse').forEach(function(el) { el.style.animationPlayState = 'paused'; }); });
            map.on('moveend', function() { document.querySelectorAll('.pulse').forEach(function(el) { el.style.animationPlayState = 'running'; }); });

            L.tileLayer('http://localhost:%s/{z}/{x}/{y}.png').addTo(map);

            map.on('click', function(e) {
                if (isPinning) {
                    isPinning = false;
                    document.getElementById('map').style.cursor = '';
                    document.querySelector('.leaflet-container').style.cursor = '';
                    if (window.javaBridge) window.javaBridge.onMapClicked(e.latlng.lat, e.latlng.lng);
                }
            });

            var thresholdMeters = 1500;
            map.on('move', function() {
                var dist = map.distance(homeLatLng, map.getCenter());
                if (window.javaBridge) window.javaBridge.toggleHomeButton(dist > thresholdMeters);
            });

            window.flyHome = function() { map.flyTo(homeLatLng, brgyZoom, { duration: 1.5 }); };

            map.on('zoomend', function() {
                var z = map.getZoom();
                Object.keys(markerMap).forEach(function(id) {
                    var c = centersById[id];
                    if (c) markerMap[id].setIcon(makeIcon(c, z));
                });
            });

            var clusterGroup = L.markerClusterGroup({ maxClusterRadius: 60, disableClusteringAtZoom: 15 });
            centers.forEach(function(c) {
                var marker = L.marker([c.lat, c.lng], { icon: makeIcon(c, map.getZoom()) });
                marker.on('click', function() { if (window.javaBridge) window.javaBridge.onMarkerClick(String(c.id)); });
                markerMap[c.id] = marker;
                clusterGroup.addLayer(marker);
            });
            map.addLayer(clusterGroup);

            window.updateMarkers = function(newCenters) {
                clusterGroup.clearLayers();
                markerMap  = {}; centersById = {};
                newCenters.forEach(function(c) { centersById[c.id] = c; });
                newCenters.forEach(function(c) {
                    var marker = L.marker([c.lat, c.lng], { icon: makeIcon(c, map.getZoom()) });
                    marker.on('click', function() { if (window.javaBridge) window.javaBridge.onMarkerClick(String(c.id)); });
                    markerMap[c.id] = marker;
                    clusterGroup.addLayer(marker);
                });
            };

            window.highlightMarker = function(id) {
                var p = document.getElementById('pin-' + id);
                if (p) { p.classList.remove('pin-bounce'); void p.offsetWidth; p.classList.add('pin-bounce'); }
                if (markerMap[id]) map.panTo(markerMap[id].getLatLng());
            };
        """.formatted(brgyLat, brgyLng, zoom, tilePort);

        return BASE_HTML_TEMPLATE
                .replace("__HEAD_INJECTION__", cachedHeadInjection)
                .replace("__CENTERS_JSON__", centersJson)
                .replace("__MAP_INITIALIZATION_SCRIPT__", initScript);
    }

    public static String getCityMapHTML(String centersJson, double swLat, double swLng, double neLat, double neLng, double centerLat, double centerLng, int maxZoom, int tilePort) {
        initializeResources();

        String initScript = """
            var homeLatLng = L.latLng(%s, %s);
            var brgyZoom   = 12;

            var map = L.map('map', { center: [%s, %s], zoom: brgyZoom, minZoom: 11, maxZoom: %s });
            
            map.on('movestart', function() { document.querySelectorAll('.pulse').forEach(function(el) { el.style.animationPlayState = 'paused'; }); });
            map.on('moveend', function() { document.querySelectorAll('.pulse').forEach(function(el) { el.style.animationPlayState = 'running'; }); });

            L.tileLayer('http://localhost:%s/{z}/{x}/{y}.png').addTo(map);

            var thresholdMeters = 3000;
            var isZoomedIn = false;

            map.on('zoomend', function() {
                isZoomedIn = map.getZoom() > 14;
                var z = map.getZoom();
                Object.keys(markerMap).forEach(function(id) {
                    var c = centersById[id];
                    if (c) markerMap[id].setIcon(makeIcon(c, z));
                });
            });

            map.on('move', function() {
                var dist = map.distance(homeLatLng, map.getCenter());
                if (window.javaBridge) window.javaBridge.toggleHomeButton(dist > thresholdMeters || isZoomedIn);
            });

            window.flyHome = function() { map.flyTo(homeLatLng, brgyZoom, { duration: 1.5 }); };

            var clusterGroup = L.markerClusterGroup({ maxClusterRadius: 60, disableClusteringAtZoom: 15 });
            centers.forEach(function(c) {
                var marker = L.marker([c.lat, c.lng], { icon: makeIcon(c, map.getZoom()) });
                marker.on('click', function() { if (window.javaBridge) window.javaBridge.onMarkerClick(String(c.id)); });
                markerMap[c.id] = marker;
                clusterGroup.addLayer(marker);
            });
            map.addLayer(clusterGroup);

            window.updateMarkers = function(newCenters) {
                clusterGroup.clearLayers();
                markerMap   = {}; centersById = {};
                newCenters.forEach(function(c) { centersById[c.id] = c; });
                newCenters.forEach(function(c) {
                    var marker = L.marker([c.lat, c.lng], { icon: makeIcon(c, map.getZoom()) });
                    marker.on('click', function() { if (window.javaBridge) window.javaBridge.onMarkerClick(String(c.id)); });
                    markerMap[c.id] = marker;
                    clusterGroup.addLayer(marker);
                });
            };

            window.highlightMarker = function(id) {
                var p = document.getElementById('pin-' + id);
                if (p) { p.classList.remove('pin-bounce'); void p.offsetWidth; p.classList.add('pin-bounce'); }
                if (markerMap[id]) map.panTo(markerMap[id].getLatLng());
            };
        """.formatted(centerLat, centerLng, centerLat, centerLng, maxZoom, tilePort);

        return BASE_HTML_TEMPLATE
                .replace("__HEAD_INJECTION__", cachedHeadInjection)
                .replace("__CENTERS_JSON__", centersJson)
                .replace("__MAP_INITIALIZATION_SCRIPT__", initScript);
    }
}
