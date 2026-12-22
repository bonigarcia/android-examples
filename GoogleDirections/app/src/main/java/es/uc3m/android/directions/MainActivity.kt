/*
 * (C) Copyright 2025 Boni Garcia (https://bonigarcia.github.io/)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package es.uc3m.android.directions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import es.uc3m.android.directions.model.Route
import es.uc3m.android.directions.ui.theme.MyAppTheme
import es.uc3m.android.directions.viewmodel.RoutesViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RouteMapperApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun RouteMapperApp(modifier: Modifier = Modifier, viewModel: RoutesViewModel = viewModel()) {
    val routes by viewModel.routes.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    var origin by rememberSaveable { mutableStateOf("") }
    var destination by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = origin,
            onValueChange = { origin = it },
            label = { Text(stringResource(R.string.origin)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = destination,
            onValueChange = { destination = it },
            label = { Text(stringResource(R.string.destination)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.computeRoutes(origin, destination) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && origin.isNotBlank() && destination.isNotBlank()
        ) {
            Text(stringResource(if (isLoading) R.string.loading else R.string.get_directions))
        }

        errorMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.error, it), color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (routes.isNotEmpty()) {
            RouteMapView(routes = routes)
        }
    }
}

@Composable
fun RouteMapView(routes: List<Route>) {
    // For route selection if multiple routes exist
    var selectedRouteIndex by remember(routes) { mutableIntStateOf(0) }
    val selectedRoute = routes[selectedRouteIndex]

    // Convert the GeoJSON coordinates (longitude, latitude) to LatLng objects
    val points = remember(selectedRoute) {
        selectedRoute.polyline.geoJsonLinestring.coordinates.map { LatLng(it[1], it[0]) }
    }

    // Default to the start location
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(points.first(), 12f)
    }

    Column(Modifier.fillMaxSize()) {
        // Route selector if multiple routes
        if (routes.size > 1) {
            RouteSelector(routes, selectedRouteIndex) { index ->
                selectedRouteIndex = index
            }
        }

        Text(stringResource(R.string.distance, selectedRoute.localizedValues.distance.text))
        Text(stringResource(R.string.duration, selectedRoute.localizedValues.duration.text))
        Spacer(modifier = Modifier.height(8.dp))

        // Render map
        GoogleMap(
            modifier = Modifier.weight(1f),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(mapType = MapType.NORMAL)
        ) {
            // Draw the selected route
            Polyline(points = points, color = Color.Blue, width = 8f)

            // Add markers for start and end
            Marker(
                state = rememberUpdatedMarkerState(position = points.first()),
                title = stringResource(R.string.start)
            )
            Marker(
                state = rememberUpdatedMarkerState(position = points.last()),
                title = stringResource(R.string.end)
            )
        }
    }
}

@Composable
fun RouteSelector(
    routes: List<Route>, selectedIndex: Int, onSelectionChanged: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        routes.forEachIndexed { index, route ->
            Button(
                onClick = { onSelectionChanged(index) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (index == selectedIndex) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = stringResource(R.string.route_label, index + 1), maxLines = 1
                )
            }
            if (index < routes.size - 1) Spacer(modifier = Modifier.width(4.dp))
        }
    }
}
