package com.tgdemo.repository

import com.tgdemo.api.DynamicUIApiImpl
import com.tgdemo.model.SessionModel
import com.tgdemo.model.UserIntentAndData
import okhttp3.ResponseBody
import retrofit2.Response
import javax.inject.Inject

class ApiRepository @Inject constructor(
    private val apiService: DynamicUIApiImpl,
) {
    suspend fun createNewSession(): Response<SessionModel> {
        return apiService.getSessionId()
    }

    suspend fun getUserIntentAndData(prompt: String): Response<UserIntentAndData> {
        return apiService.getUserIntentData(prompt)
    }

    suspend fun generateUI(body: HashMap<String, Any>): Response<ResponseBody> {
        return apiService.generateUI(body)
    }
    suspend fun queryIntent(body: HashMap<String, Any>): Response<UserIntentAndData>{
        return apiService.getUserIntentQuery(body)
    }

}