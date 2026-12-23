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
package es.uc3m.android.test

import es.uc3m.android.test.model.DummyJsonService
import es.uc3m.android.test.model.Recipe
import es.uc3m.android.test.model.Todo
import es.uc3m.android.test.model.Todos
import es.uc3m.android.test.viewmodel.RestViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

// Fake service: it returns fixed data, or it fails, without using the network
class FakeService(private val online: Boolean = true) : DummyJsonService {
    override suspend fun getTodos(): Response<Todos> {
        if (!online) throw IOException("No connection")
        val todo = Todo(id = 1, todo = "Study", completed = false, userId = 1)
        return Response.success(Todos(listOf(todo), total = 1, skip = 0, limit = 1))
    }

    override suspend fun addRecipe(recipe: Recipe): Response<Recipe> = Response.success(recipe)
}

@OptIn(ExperimentalCoroutinesApi::class)
class FakeServiceTest {
    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @Test
    fun fetchTodosTest() {
        val viewModel = RestViewModel(FakeService())
        viewModel.fetchTodos()
        assertEquals("Study", viewModel.todos.value.first().todo)
    }

    @Test
    fun noConnectionTest() {
        val viewModel = RestViewModel(FakeService(online = false))
        viewModel.fetchTodos()
        assertTrue(viewModel.todos.value.isEmpty())
        assertEquals("No connection", viewModel.snackMessage.value)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
