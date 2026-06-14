package com.example.smartpark.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/** A parking pin on the map: lat/lng, a label, and a tap action. */
data class MapMarker(val lat: Double, val lng: Double, val title: String, val onTap: () -> Unit = {})

/**
 * Real OpenStreetMap view (osmdroid) embedded in Compose — no API key or billing.
 * Used as the map backdrop on the Home and AI screens; floating UI sits on top.
 */
@Composable
fun OsmMap(
    modifier: Modifier = Modifier,
    centerLat: Double = 33.7077,
    centerLng: Double = 73.0563,
    zoom: Double = 14.5,
    markers: List<MapMarker> = emptyList(),
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            Configuration.getInstance().userAgentValue = ctx.packageName
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                controller.setZoom(zoom)
                controller.setCenter(GeoPoint(centerLat, centerLng))
                markers.forEach { m ->
                    overlays.add(Marker(this).apply {
                        position = GeoPoint(m.lat, m.lng)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = m.title
                        setOnMarkerClickListener { _, _ -> m.onTap(); true }
                    })
                }
                onResume()
            }
        },
        onRelease = { it.onDetach() },
    )
}
