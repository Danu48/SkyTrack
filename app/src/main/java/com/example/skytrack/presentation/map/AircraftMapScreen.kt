
package com.example.skytrack.presentation.map

import android.os.Bundle
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.skytrack.domain.model.Flight

import com.google.gson.JsonObject

import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource

import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import android.view.MotionEvent

private const val AIRCRAFT_SOURCE_ID = "aircraft-source"
private const val AIRCRAFT_LAYER_ID = "aircraft-layer"

@Composable
fun AircraftMapScreen(
    viewModel: FlightViewModel,
    modifier: Modifier = Modifier
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val montreal = LatLng(45.5017, -73.5673)

    var aircraftSource by remember {
        mutableStateOf<GeoJsonSource?>(null)
    }

    var mapReady by remember {
        mutableStateOf(false)
    }

    var selectedFlight by remember {
        mutableStateOf<Flight?>(null)
    }

    val mapView = remember {
        MapLibre.getInstance(context)

        MapView(context).apply {
            onCreate(Bundle())
        }
    }

    // MAP LIFECYCLE
    DisposableEffect(lifecycleOwner, mapView) {

        val observer = LifecycleEventObserver { _, event ->

            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {

        Text(
            text = "SkyTrack - Montreal Airspace",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(16.dp)
        )

        // MAPLIBRE MAP
        AndroidView(
            factory = {

                mapView.apply {

                    getMapAsync { map ->

                        map.setStyle(
                            Style.Builder().fromUri(
                                "https://tiles.openfreemap.org/styles/liberty"
                            )
                        ) { style ->

                            map.cameraPosition =
                                CameraPosition.Builder()
                                    .target(montreal)
                                    .zoom(9.0)
                                    .build()

                            // CREATE EMPTY GEOJSON SOURCE
                            val source = GeoJsonSource(
                                AIRCRAFT_SOURCE_ID,
                                FeatureCollection.fromFeatures(
                                    emptyArray<Feature>()
                                )
                            )

                            style.addSource(source)

                            // CREATE AIRCRAFT SYMBOL LAYER
                            val aircraftLayer = SymbolLayer(
                                AIRCRAFT_LAYER_ID,
                                AIRCRAFT_SOURCE_ID
                            )

                            aircraftLayer.withProperties(

                                // Airplane symbol
                                PropertyFactory.textField("✈"),

                                PropertyFactory.textSize(24f),

                                // Rotate using aircraft heading
                                PropertyFactory.textRotate(
                                    Expression.get("heading")
                                ),

                                PropertyFactory.textRotationAlignment("map"),

                                PropertyFactory.textAllowOverlap(true),

                                PropertyFactory.textIgnorePlacement(true),

                                PropertyFactory.textColor("#1565C0"),

                                PropertyFactory.textHaloColor("#FFFFFF"),

                                PropertyFactory.textHaloWidth(1.5f)
                            )

                            style.addLayer(aircraftLayer)

                            // AIRCRAFT CLICK LISTENER
                            map.addOnMapClickListener { latLng ->

                                val screenPoint = map.projection.toScreenLocation(latLng)

                                val features = map.queryRenderedFeatures(
                                    screenPoint,
                                    AIRCRAFT_LAYER_ID
                                )

                                if (features.isNotEmpty()) {

                                    val icao24 = features[0]
                                        .getStringProperty("icao24")

                                    selectedFlight = uiState.flights.find {
                                        it.id.equals(icao24, ignoreCase = true)
                                    }
                                } else {
                                    selectedFlight = null
                                }

                                true
                            }

                            aircraftSource = source

                            mapReady = true
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Log.d(
            "SKYTRACK_MAP",
            "LaunchedEffect triggered. mapReady=$mapReady"
        )

// UPDATE AIRCRAFT POSITIONS
// UPDATE AIRCRAFT POSITIONS
        LaunchedEffect(
            mapReady,
            uiState.aircraftPositions
        ) {

            if (!mapReady) {
                return@LaunchedEffect
            }

            val source = aircraftSource
                ?: return@LaunchedEffect

            val features = uiState.aircraftPositions.mapNotNull { aircraft ->

                val latitude = aircraft.latitude
                    ?.takeIf {
                        it.isFinite() && it in -90.0..90.0
                    }
                    ?: return@mapNotNull null

                val longitude = aircraft.longitude
                    ?.takeIf {
                        it.isFinite() && it in -180.0..180.0
                    }
                    ?: return@mapNotNull null

                val matchingFlight = uiState.flights.find {
                    it.id.equals(aircraft.icao24, ignoreCase = true)
                }

                val properties = JsonObject().apply {

                    aircraft.heading?.let { heading ->
                        if (heading.isFinite()) {
                            addProperty("heading", heading)
                        }
                    }

                    addProperty(
                        "icao24",
                        aircraft.icao24
                    )

                    addProperty(
                        "flightNumber",
                        matchingFlight?.flightNumber
                            ?: aircraft.callsign
                            ?: "Unknown aircraft"
                    )
                }

                Feature.fromGeometry(
                    Point.fromLngLat(longitude, latitude),
                    properties
                )
            }

            Log.d(
                "SKYTRACK_MAP",
                "OpenSky aircraft received: ${uiState.aircraftPositions.size}"
            )

            Log.d(
                "SKYTRACK_MAP",
                "GeoJSON features created: ${features.size}"
            )

            source.setGeoJson(
                FeatureCollection.fromFeatures(
                    features.toTypedArray()
                )
            )
        }

        // MAP INFORMATION
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                "${uiState.aircraftPositions.count {
                    it.latitude != null && it.longitude != null
                }} aircraft detected"
            )

            Button(
                onClick = viewModel::loadFlights
            ) {
                Text("Refresh")
            }
        }
    }
}
