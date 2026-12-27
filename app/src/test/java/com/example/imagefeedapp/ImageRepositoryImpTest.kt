package com.example.imagefeedapp


import com.example.imagefeedapp.data.network.NetworkMonitor
import com.example.imagefeedapp.data.remote.ImageDto
import com.example.imagefeedapp.data.remote.UnsplashApiService
import com.example.imagefeedapp.data.remote.UrlsDto
import com.example.imagefeedapp.data.repository.ImageRepositoryImpl
import com.example.imagefeedapp.domain.model.FeedUiState
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import java.io.IOException
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever


class ImageRepositoryImplTest {

    private val unSplashApiService = mock(UnsplashApiService::class.java)
    private val networkMonitor = mock(NetworkMonitor::class.java)

    private lateinit var impl: ImageRepositoryImpl


    @Before
    fun setup() {
        impl = ImageRepositoryImpl(unSplashApiService, networkMonitor)
    }

    private fun givenConnected(connected: Boolean) {
        whenever(networkMonitor.isConnected).thenReturn(flowOf(connected))
    }

    private fun feedFakeImages(n: Int, startId: Int = 1): List<ImageDto> =
        List(n) { i ->
            val id = startId + i
            ImageDto(
                id.toString(),
                id,
                id * 2,
                id * 3,
                UrlsDto("https://small/$id", "https://regular/$id")
            )
        }

    private suspend fun givenThreePagesOfImages() {
        whenever(unSplashApiService.getImageInformation(1, 20))
            .thenReturn(feedFakeImages(20, startId = 1))
        whenever(unSplashApiService.getImageInformation(2, 20))
            .thenReturn(feedFakeImages(20, startId = 21))
        whenever(unSplashApiService.getImageInformation(3, 20))
            .thenReturn(feedFakeImages(20, startId = 41))
    }


    @Test
    fun returnsNoConnectionAndSkipsApiWhenOffline() = runTest {
        givenConnected(false)
        val states = impl.getImages().toList()
        assertEquals(listOf(FeedUiState.NoConnection), states)
        verifyNoInteractions(unSplashApiService)
    }

    @Test
    fun returnsConnectionAndAPISucceeds() = runTest {
        givenConnected(true)
        givenThreePagesOfImages()
        val states = impl.getImages().toList()
        assertEquals(2, states.size)
        assertEquals(FeedUiState.Loading, states[0])
        assertTrue(states[1] is FeedUiState.Success)

    }

    @Test
    fun returnsFiftyImagesAndSequenceNumber() = runTest {

        givenConnected(true)
        givenThreePagesOfImages()
        val states = impl.getImages().toList()
        val images = (states[1] as FeedUiState.Success).imageModel
        assertEquals(50, images.size)
        assertEquals(41, images[40].sequenceNumber)
        assertEquals(50, images[49].sequenceNumber)
        assertEquals((1..50).toList(), images.map { it.sequenceNumber })
    }


    @Test
    fun returnsMapping() = runTest {
        givenConnected(true)
        givenThreePagesOfImages()
        val states = impl.getImages().toList()
        val images = ((states[1] as FeedUiState.Success).imageModel).toList()
        assertEquals("21", images[20].id)
        assertEquals("https://small/21", images[20].smallImageUrl)
    }

    @Test
    fun returnsFailure() = runTest {
        givenConnected(true)
        whenever(unSplashApiService.getImageInformation(1, 20))
            .thenAnswer { throw IOException("Page 1 throws error ") }
        whenever(unSplashApiService.getImageInformation(2, 20))
            .thenReturn(feedFakeImages(20, startId = 21))
        whenever(unSplashApiService.getImageInformation(3, 20))
            .thenReturn(feedFakeImages(20, startId = 41))
        val states = impl.getImages().toList()
        assertEquals(2, states.size)
        assertEquals(FeedUiState.Loading, states[0])
        assertEquals(FeedUiState.Failure("Error Occurred"), states[1])
        verify(unSplashApiService, never()).getImageInformation(page = 2, perPage = 20)
        verify(unSplashApiService, never()).getImageInformation(page = 3, perPage = 20)
    }

    @Test
    fun returnsThirdPageFailure() = runTest {
        givenConnected(true)
        whenever(unSplashApiService.getImageInformation(1, 20))
            .thenReturn(feedFakeImages(20, startId = 1))
        whenever(unSplashApiService.getImageInformation(2, 20))
            .thenReturn(feedFakeImages(20, startId = 21))
        whenever(unSplashApiService.getImageInformation(3, 20))
            .thenAnswer { throw IOException("Page 3 throws error") }
        val states = impl.getImages().toList()
        assertEquals(2, states.size)
        assertEquals(FeedUiState.Loading, states[0])
        assertEquals(FeedUiState.Failure("Error Occurred"), states[1])
    }

    @Test
    fun returnsEmptyListFromAllPages()=runTest{
givenConnected(true)
        whenever(unSplashApiService.getImageInformation(1, 20))
            .thenReturn (emptyList())
        whenever(unSplashApiService.getImageInformation(2, 20))
            .thenReturn (emptyList())
        whenever(unSplashApiService.getImageInformation(3, 20))
            .thenReturn (emptyList())
        val states = impl.getImages().toList()
        val images = (states[1] as FeedUiState.Success).imageModel
        assertTrue(images.isEmpty())

    }

}