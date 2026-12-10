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
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mockito.mock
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
    private fun givenConnected(connected:Boolean){
        whenever(networkMonitor.isConnected).thenReturn(flowOf(connected))
    }

        private fun feedFakeImages(n: Int, startId: Int = 1): List<ImageDto> =
            List(n) { i ->
                val id = startId + i
                ImageDto(id.toString(), id, id * 2, id * 3, UrlsDto("https://small/$id", "https://regular/$id"))
            }


    @Test
    fun returnsNoConnectionAndSkipsApiWhenOffline() = runTest {
        givenConnected(false)

        val states = impl.getImages().toList()

        assertEquals(listOf(FeedUiState.NoConnection), states)
        verifyNoInteractions(unSplashApiService)
    }

}