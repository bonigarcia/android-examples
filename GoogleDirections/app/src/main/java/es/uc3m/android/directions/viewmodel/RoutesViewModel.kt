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
package es.uc3m.android.directions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import es.uc3m.android.directions.BuildConfig
import es.uc3m.android.directions.model.Route
import es.uc3m.android.directions.model.RoutesClient
import es.uc3m.android.directions.model.RoutesRequest
import es.uc3m.android.directions.model.Waypoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoutesViewModel : ViewModel() {
    private val _routes = MutableStateFlow<List<Route>>(emptyList())
    val routes: StateFlow<List<Route>> = _routes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun computeRoutes(origin: String, destination: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _routes.value = emptyList()
            try {
                val request = RoutesRequest(Waypoint(origin), Waypoint(destination))
                val response =
                    RoutesClient.apiService.computeRoutes(request, BuildConfig.MAPS_API_KEY)
                if (response.isSuccessful) {
                    _routes.value = response.body()?.routes.orEmpty()
                } else {
                    _errorMessage.value = "${response.code()} ${response.errorBody()?.string()}"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}
