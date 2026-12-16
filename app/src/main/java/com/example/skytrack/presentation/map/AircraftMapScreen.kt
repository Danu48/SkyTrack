
package com.example.skytrack.presentation.map

import android.annotation.SuppressLint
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
import android.graphics.BitmapFactory
import com.google.gson.JsonObject
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import com.example.skytrack.R
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import android.view.MotionEvent
import org.maplibre.android.camera.CameraUpdateFactory

private const val AIRCRAFT_SOURCE_ID = "aircraft-source"

@SuppressLint("SuspiciousIndentation")
@Composable
fun AircraftMapScreen(
    viewModel: FlightViewModel,
    selectedFlight: Flight?,
    onFlightSelected: (Flight?) -> Unit,
    modifier: Modifier = Modifier
) {
    var mapController by remember {
        mutableStateOf<org.maplibre.android.maps.MapLibreMap?>(null)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val currentFlights by rememberUpdatedState(uiState.flights)

    val currentOnFlightSelected by rememberUpdatedState(onFlightSelected)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val montreal = LatLng(45.5017, -73.5673)

    var aircraftSource by remember {
        mutableStateOf<GeoJsonSource?>(null)
    }

    var mapReady by remember {
        mutableStateOf(false)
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

            // Do not destroy the MapView here.
            // The navigation destination may be restored later.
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
                        mapController = map
                        Log.e(
                            "SKYTRACK_MAP",
                            "MAP ASYNC CALLBACK RECEIVED"
                        )
                        map.setStyle(
                            Style.Builder().fromUri(
                                "https://tiles.openfreemap.org/styles/liberty"
                            )
                        ) { style ->
                            Log.e(
                                "SKYTRACK_MAP",
                                "MAP STYLE LOADED"
                            )
                            map.cameraPosition =
                                CameraPosition.Builder()
                                    .target(montreal)
                                    .zoom(9.0)
                                    .build()

                            // ENABLE MAP GESTURES
                            //map.uiSettings.apply {
                            //    isZoomGesturesEnabled = true
                            //    isScrollGesturesEnabled = true
                            //    isRotateGesturesEnabled = true
                            //    isTiltGesturesEnabled = true
                            //}

                            // CREATE EMPTY GEOJSON SOURCE
                            val source = GeoJsonSource(
                                AIRCRAFT_SOURCE_ID,
                                FeatureCollection.fromFeatures(
                                    emptyArray<Feature>()
                                )
                            )

                            style.addSource(source)

                            Log.e(
                                "SKYTRACK_MAP",
                                "SOURCE ADDED: ${style.getSource(AIRCRAFT_SOURCE_ID) != null}"
                            )


// CREATE AIRCRAFT CIRCLE LAYER
                            //val aircraftLayer = CircleLayer(
                            //    AIRCRAFT_LAYER_ID,
                            //    AIRCRAFT_SOURCE_ID
                            //)
//
                            //aircraftLayer.withProperties(
                            //    PropertyFactory.circleRadius(12f),
                            //    PropertyFactory.circleColor("#FF0000"),
                            //    PropertyFactory.circleStrokeColor("#FFFFFF"),
                            //    PropertyFactory.circleStrokeWidth(3f),
                            //    PropertyFactory.circleOpacity(1f)
                            //)

// ADD LAYER ONLY ONCE
                            //style.addLayer(aircraftLayer)
// LOAD AIRCRAFT ICON
                            val aircraftBitmap = BitmapFactory.decodeResource(
                                context.resources,
                                R.drawable.aircraft_icon
                            )

                            style.addImage(
                                "aircraft-icon",
                                aircraftBitmap
                            )

                            Log.e(
                                "SKYTRACK_MAP",
                                "AIRCRAFT ICON REGISTERED"
                            )

                            // CREATE AIRCRAFT SYMBOL LAYER
                            val aircraftSymbolLayer = SymbolLayer(
                                "aircraft-symbol-layer",
                                AIRCRAFT_SOURCE_ID
                            )

                            aircraftSymbolLayer.withProperties(

                                PropertyFactory.iconImage("aircraft-icon"),

                                PropertyFactory.iconSize(0.4f),

                                PropertyFactory.iconRotate(
                                    Expression.get("heading")
                                ),

                                PropertyFactory.iconRotationAlignment("map"),

                                PropertyFactory.iconAllowOverlap(true),

                                PropertyFactory.iconIgnorePlacement(true)
                            )

                            style.addLayer(aircraftSymbolLayer)

                            Log.e(
                                "SKYTRACK_MAP",
                                "AIRCRAFT SYMBOL LAYER ADDED"
                            )

                            Log.e(
                                "SKYTRACK_MAP",
                                "AIRCRAFT CIRCLE LAYER ADDED"
                            )


                            // TEMPORARY AIRCRAFT RENDERING TEST
                            //val debugLayer = CircleLayer(
                            //    "aircraft-debug-layer",
                            //    AIRCRAFT_SOURCE_ID
                            //)

                            //debugLayer.withProperties(
                            //    PropertyFactory.circleRadius(20f),
                            //    PropertyFactory.circleColor("#FF0000"),
                            //    PropertyFactory.circleOpacity(1f),
                            //    PropertyFactory.circleStrokeColor("#FFFFFF"),
                            //    PropertyFactory.circleStrokeWidth(3f)
                            //)
                            //style.addLayer(debugLayer)

                            // AIRCRAFT CLICK LISTENER

                            map.addOnMapClickListener { latLng ->

                                val screenPoint = map.projection.toScreenLocation(latLng)

                                val clickRect = android.graphics.RectF(
                                    screenPoint.x - 40f,
                                    screenPoint.y - 40f,
                                    screenPoint.x + 40f,
                                    screenPoint.y + 40f
                                )

                                val features = map.queryRenderedFeatures(
                                    clickRect,
                                    "aircraft-symbol-layer"
                                )

                                if (features.isNotEmpty()) {

                                    val icao24 = features.first()
                                        .getStringProperty("icao24")

                                    val flight = currentFlights.find {
                                        it.id.equals(icao24, ignoreCase = true)
                                    }

                                    if (flight != null) {
                                        Log.d(
                                            "SKYTRACK_CLICK",
                                            "Selected aircraft: ${flight.id}"
                                        )

                                        currentOnFlightSelected(flight)
                                    } else {
                                        Log.w(
                                            "SKYTRACK_CLICK",
                                            "Aircraft not found in flights: $icao24"
                                        )
                                    }

                                } else {
                                    Log.d(
                                        "SKYTRACK_CLICK",
                                        "No aircraft marker detected"
                                    )
                                }

                                true
                            }

                            aircraftSource = source

                            mapReady = true

                            Log.e(
                                "SKYTRACK_MAP",
                                "MAP INITIALIZED SUCCESSFULLY"
                            )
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
            "MAP SCREEN COMPOSED - mapReady=$mapReady"
        )

// UPDATE AIRCRAFT POSITIONS
// UPDATE AIRCRAFT POSITIONS
// UPDATE AIRCRAFT POSITIONS FROM FLIGHTS
        LaunchedEffect(
            mapReady,
            uiState.flights,
            uiState.aircraftPositions
        ) {
            Log.e(
                "SKYTRACK_MAP",
                "UPDATE EFFECT STARTED - mapReady=$mapReady"
            )

            Log.e(
                "SKYTRACK_MAP",
                "Flights available: ${uiState.flights.size}"
            )
            Log.e(
                "SKYTRACK_MAP",
                "Checking map readiness"
            )

            if (!mapReady) {
                return@LaunchedEffect
            }

            val source = aircraftSource
                ?: return@LaunchedEffect


                uiState.flights.take(5).forEach { flight ->
                    Log.d(
                        "SKYTRACK_MAP",
                        "AIRCRAFT: ${flight.id}, ${flight.latitude}, ${flight.longitude}"
                    )
                }

                val features = uiState.flights.mapNotNull { flight ->

                val latitude = flight.latitude
                    ?.takeIf {
                        it.isFinite() && it in -90.0..90.0
                    }
                    ?: return@mapNotNull null

                val longitude = flight.longitude
                    ?.takeIf {
                        it.isFinite() && it in -180.0..180.0
                    }
                    ?: return@mapNotNull null

                // Retrieve heading from OpenSky
                val aircraft = uiState.aircraftPositions.find {
                    it.icao24.equals(flight.id, ignoreCase = true)
                }

                val properties = JsonObject().apply {

                    addProperty(
                        "icao24",
                        flight.id
                    )

                    addProperty(
                        "heading",
                        aircraft?.heading?.takeIf { it.isFinite() } ?: 0.0
                    )

                    addProperty(
                        "flightNumber",
                        flight.flightNumber ?: "Unknown aircraft"
                    )
                }

                Feature.fromGeometry(
                    Point.fromLngLat(longitude, latitude),
                    properties
                )
            }

            Log.d(
                "SKYTRACK_MAP",
                "Flights received: ${uiState.flights.size}"
            )

            Log.d(
                "SKYTRACK_MAP",
                "GeoJSON features created: ${features.size}"
            )

            // tester avec un faux avion
            //val testFeature = Feature.fromGeometry(
            //    Point.fromLngLat(-73.5673, 45.5017)
            //)


            mapController?.getStyle { style ->

                val currentSource =
                    style.getSourceAs<GeoJsonSource>(AIRCRAFT_SOURCE_ID)

                if (currentSource != null) {

                    currentSource.setGeoJson(
                        FeatureCollection.fromFeatures(
                            features.toTypedArray()
                        )
                    )

                    Log.d(
                        "SKYTRACK_MAP",
                        "Aircraft source updated: ${features.size}"
                    )
                }
            }

            Log.e(
                "SKYTRACK_MAP",
                "SUBMITTED FEATURE COUNT: ${features.size}"
            )

            Log.e(
                "SKYTRACK_MAP",
                "SOURCE ID: ${source.id}"
            )

            Log.e(
                "SKYTRACK_MAP",
                "STYLE SOURCE EXISTS: ${
                    mapController?.style?.getSource(AIRCRAFT_SOURCE_ID) != null
                }"
            )
            mapController?.getStyle { style ->

                val updatedSource =
                    style.getSourceAs<GeoJsonSource>(AIRCRAFT_SOURCE_ID)

                Log.e(
                    "SKYTRACK_MAP",
                    "SOURCE EXISTS AFTER UPDATE: ${updatedSource != null}"
                )

                Log.e(
                    "SKYTRACK_MAP",
                    "SOURCE OBJECT MATCHES: ${updatedSource === source}"
                )
            }

            Log.e(
                "SKYTRACK_MAP",
                "HARDCODED AIRCRAFT TEST SUBMITTED"
            )
            Log.e(
                "SKYTRACK_MAP",
                "GEOJSON BEFORE UPDATE: ${
                    FeatureCollection.fromFeatures(
                        features.toTypedArray()
                    ).toJson()
                }"
            )
            Log.e(
                "SKYTRACK_MAP",
                "SOURCE BEFORE UPDATE: ${
                    mapController?.style?.getSource(AIRCRAFT_SOURCE_ID) != null
                }"
            )

            Log.e(
                "SKYTRACK_MAP",
                "SAME SOURCE OBJECT: ${
                    mapController?.style?.getSource(AIRCRAFT_SOURCE_ID) === source
                }"
            )


        }


        // MOVE CAMERA TO SELECTED AIRCRAFT
        LaunchedEffect(mapReady, selectedFlight?.id) {

            val flight = selectedFlight ?: return@LaunchedEffect

            val latitude = flight.latitude ?: return@LaunchedEffect
            val longitude = flight.longitude ?: return@LaunchedEffect

            if (!latitude.isFinite() || !longitude.isFinite()) {
                return@LaunchedEffect
            }

            mapController?.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    LatLng(latitude, longitude),
                    11.5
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
        }
    }
}
