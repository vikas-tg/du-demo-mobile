package com.tgdemo.repository

import com.tgdemo.api.DynamicUIApiImpl
import com.tgdemo.model.SessionModel
import com.tgdemo.model.UserIntentAndData
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

/**
 * Repository for handling API calls related to the Dynamic UI.
 *
 * This class acts as a mediator between the data source (DynamicUIApiImpl) and the rest of the application.
 * It provides a clean API for fetching data from the network.
 *
 * @property apiService The Retrofit service implementation for making network requests.
 */
class ApiRepository @Inject constructor(
    private val apiService: DynamicUIApiImpl,
) {
    /**
     * Creates a new session by requesting a session ID from the backend.
     *
     * @return A Retrofit [Response] containing the [SessionModel].
     */
    suspend fun createNewSession(): Response<SessionModel> {
        return apiService.getSessionId()
    }

    suspend fun generateUI(body: HashMap<String, Any>): Response<ResponseBody> {
        return apiService.generateUI(body)
    }
    suspend fun queryIntent(body: HashMap<String, Any>): Response<UserIntentAndData>{
        return apiService.getUserIntentQuery(body)
    }

}