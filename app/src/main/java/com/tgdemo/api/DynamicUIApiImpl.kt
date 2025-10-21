package com.tgdemo.api


import com.tgUI.DynamicUIApi
import javax.inject.Inject

class DynamicUIApiImpl @Inject constructor(
    private val service: DynamicUIApi,
) {


    suspend fun getSessionId() = service.getSessionId()

    suspend fun generateUI(body: HashMap<String, Any>) =
        service.generateUI(body)

    suspend fun getUserIntentData(prompt: String) =
        service.analyzeIntent(prompt)

    suspend fun getUserIntentQuery(body: HashMap<String, Any>) =
        service.queryIntent(body)

}

