package com.example.imagefeedapp.data.repository

import com.example.imagefeedapp.data.mapper.toImageModel
import com.example.imagefeedapp.data.network.NetworkMonitor
import com.example.imagefeedapp.data.remote.UnsplashApiService
import com.example.imagefeedapp.domain.repository.ImageRepository
import com.example.imagefeedapp.domain.model.FeedUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import okio.IOException
import retrofit2.HttpException
import javax.inject.Inject

class ImageRepositoryImpl @Inject constructor(
    private val unSplashApiService: UnsplashApiService,
    private val networkMonitor: NetworkMonitor
) : ImageRepository {
    override fun getImages(): Flow<FeedUiState> = flow {
        val isConnected = networkMonitor.isConnected.first()

        if (!isConnected) {
            emit(FeedUiState.NoConnection)
           return@flow  // stop here, no point continuing
        }
        emit(FeedUiState.Loading)

        try {
            val page1 = unSplashApiService.getImageInformation(page = 1, perPage = 20)
            val page2 = unSplashApiService.getImageInformation(page = 2, perPage = 20)
            val page3 = unSplashApiService.getImageInformation(page = 3, perPage = 20)

            val images = (page1 + page2 + page3)
                .mapIndexed { index, dto ->  dto.toImageModel(seqNum = index + 1) }
                .take(50)

            emit(FeedUiState.Success(images))
        } catch (e: IOException) {
            emit(FeedUiState.Failure("Network error"))
        } catch (e: HttpException) {
            emit(FeedUiState.Failure("Server error ${e.code()}"))
        }
    }
}