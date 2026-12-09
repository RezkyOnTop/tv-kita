package id.rezky.tvkita.ui

import id.rezky.tvkita.data.Channel
import id.rezky.tvkita.data.FavoritesStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private class FakeFavorites(private var ids: Set<String> = emptySet()) : FavoritesStore {
        override fun get(): Set<String> = ids
        override fun set(ids: Set<String>) {
            this.ids = ids
        }
    }

    private val rcti = Channel("rcti", "RCTI", "TV Nasional", url = "https://x/rcti.m3u8")
    private val tvri = Channel("tvri", "TVRI Nasional", "TV Nasional", url = "https://x/tvri.m3u8")
    private val jabar = Channel("tvri-jabar", "TVRI Jawa Barat", "TVRI Daerah", url = "https://x/jabar.m3u8")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(
        channels: List<Channel> = listOf(rcti, tvri, jabar),
        favorites: FakeFavorites = FakeFavorites(),
        refresher: suspend () -> List<Channel> = { channels }
    ) = HomeViewModel(
        initial = { channels },
        favorites = favorites,
        refresher = refresher
    )

    @Test
    fun `toggleFavorite adds then removes the channel from the favorites section`() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(listOf("TV Nasional", "TVRI Daerah"), vm.state.value.sections.map { it.title })

        vm.toggleFavorite("rcti")
        advanceUntilIdle()

        val withFavorite = vm.state.value.sections
        assertEquals("Favorit", withFavorite.first().title)
        assertEquals(listOf("RCTI"), withFavorite.first().channels.map { it.name })
        assertTrue("rcti" in vm.state.value.favorites)

        vm.toggleFavorite("rcti")
        advanceUntilIdle()

        assertEquals(listOf("TV Nasional", "TVRI Daerah"), vm.state.value.sections.map { it.title })
        assertFalse("rcti" in vm.state.value.favorites)
    }

    @Test
    fun `favorites section is hidden while there are no favorites`() = runTest(dispatcher) {
        val vm = viewModel()
        advanceUntilIdle()

        assertFalse(vm.state.value.sections.any { it.title == "Favorit" })
    }

    @Test
    fun `refresh marks refreshing while running then clears it`() = runTest(dispatcher) {
        val gate = CompletableDeferred<List<Channel>>()
        val vm = viewModel(refresher = { gate.await() })
        advanceUntilIdle()

        vm.refresh()
        advanceUntilIdle()

        assertTrue(vm.state.value.refreshing)

        gate.complete(listOf(rcti, tvri, jabar))
        advanceUntilIdle()

        assertFalse(vm.state.value.refreshing)
    }

    @Test
    fun `refresh keeps old channels and reports a message when it fails`() = runTest(dispatcher) {
        val vm = viewModel(refresher = { throw RuntimeException("offline") })
        advanceUntilIdle()

        vm.refresh()
        advanceUntilIdle()

        assertNotNull(vm.state.value.message)
        assertFalse(vm.state.value.refreshing)
        assertEquals(2, vm.state.value.sections.size)
    }
}
