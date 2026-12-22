/*
 * (C) Copyright 2026 Boni Garcia (https://bonigarcia.github.io/)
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
package es.uc3m.android.directions.model

// Request
data class RoutesRequest(
    val origin: Waypoint,
    val destination: Waypoint,
    val travelMode: String = "DRIVE",
    val computeAlternativeRoutes: Boolean = true,
    val polylineEncoding: String = "GEO_JSON_LINESTRING"
)

data class Waypoint(val address: String)

// Response
data class RoutesResponse(val routes: List<Route>?)

data class Route(
    val localizedValues: LocalizedValues,
    val polyline: RoutePolyline
)

data class LocalizedValues(val distance: LocalizedText, val duration: LocalizedText)

data class LocalizedText(val text: String)

data class RoutePolyline(val geoJsonLinestring: GeoJsonLinestring)

// Each point is a list with two values: longitude and latitude
data class GeoJsonLinestring(val coordinates: List<List<Double>>)
