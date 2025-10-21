package com.tgUI

//import com.tgUI.datamodel.OpenAIRequest
//import com.tgUI.datamodel.OpenAIResponse
import com.tgdemo.constants.ApiRoutes
import com.tgdemo.model.SessionModel
import com.tgdemo.model.UserIntentAndData
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface DynamicUIApi {


    @Headers("Content-Type: application/json")
    @POST(ApiRoutes.NEW_SESSION)
    suspend fun getSessionId(): Response<SessionModel>

    @Headers("Content-Type: application/json")
    @POST(ApiRoutes.GENERATE_UI)
    suspend fun generateUI(@Body body: HashMap<String, Any>): Response<ResponseBody>

    @Headers("Content-Type: application/json")
    @GET(ApiRoutes.analyzeIntent)
    suspend fun analyzeIntent(@Query("message") message: String): Response<UserIntentAndData>

    @Headers("Content-Type: application/json")
    @POST(ApiRoutes.query)
    suspend fun queryIntent(@Body body: HashMap<String, Any>): Response<UserIntentAndData>

}
