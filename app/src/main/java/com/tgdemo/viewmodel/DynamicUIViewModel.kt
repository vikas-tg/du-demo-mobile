package com.tgdemo.viewmodel

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.GsonBuilder
import com.tgdemo.R
import com.tgdemo.helper.RenderElement
import com.tgdemo.helper.UIElement
import com.tgdemo.helper.UIElementDeserializer
import com.tgdemo.helper.logLongString
import com.tgdemo.model.CurrentPlanDetails
import com.tgdemo.model.IgnoreFailureTypeAdapterFactory
import com.tgdemo.model.Usage
import com.tgdemo.repository.ApiRepository
import com.tgdemo.ui.components.CurrentPlanUI
import com.tgdemo.ui.components.EventScreenUI
import com.tgdemo.ui.components.PlansListUI
import com.tgdemo.ui.components.ReplyMessageUI
import com.tgdemo.ui.components.UsageCard
import com.tgdemo.ui.components.UserMessageUI
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStreamReader
import javax.inject.Inject

@HiltViewModel
class DynamicUIViewModel @Inject constructor(
    private val apiRepository: ApiRepository,
    private val applicationContext: Context,
) : ViewModel() {

    private var sessionId = ""

    private val _uiStructure = MutableStateFlow<UIElement>(UIElement.EmptyBox(""))
    val uiStructure = _uiStructure.asStateFlow()


    private val _isLoading = MutableStateFlow<Boolean>(false)
    val isLoading = _isLoading.asStateFlow()


    private val _scrollToBottomEvent = MutableSharedFlow<Unit>()
    val scrollToBottomEvent: SharedFlow<Unit> = _scrollToBottomEvent

    private val _html = MutableStateFlow<String>("")
    val html = _html.asStateFlow()

    private val _currentPlanDetails = mutableStateOf<CurrentPlanDetails?>(null)
    val currentPlanDetails = _currentPlanDetails

    var index = -1

    var prompt = ""

    var composableList = mutableStateOf(listOf<@Composable () -> Unit>())


    private val gson = GsonBuilder().registerTypeAdapter(
        UIElement::class.java, UIElementDeserializer()
    ).registerTypeAdapterFactory(IgnoreFailureTypeAdapterFactory()).create()

    init {
//        loadDynamicUI(prompt)
//        getSessionId()
    }

    fun handleSubmit() {
        println("Form submitted!")
    }

    fun getSessionId() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val res = apiRepository.createNewSession()
                if (res.isSuccessful) {
                    sessionId = res.body()?.session_id ?: ""
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }
    }

    fun getGeneratedUI(type: String, intent: String) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val hashmap = HashMap<String, Any>()
                hashmap["type"] = type
                hashmap["intent"] = intent
                hashmap["message"] = prompt
                _isLoading.value = true
                val res = apiRepository.generateUI(hashmap)
                _isLoading.value = false
//                if (res.isSuccessful) {
//                    val jsonResponse = res.body()?.string()

//                val jsonResponse = loadJsonFromRaw()


                if (res.isSuccessful && res.body() != null) {
//                        val jsonObject = JSONObject(jsonResponse)
//                        val uiJson = jsonObject.getJSONObject("ui").toString()
                    val jsonResponse = res.body()?.string() ?: "{}"
//                    Log.e("TAG", "loadDynamicUI:res  ${uiJson}\n\nUI:: ")
                    val uiStructure = gson.fromJson(jsonResponse, UIElement::class.java)

//                        Log.e("TAG", "loadDynamicUI:res  ${jsonResponse.toString()}\n\nUI:: ")
//                        Log.e("TAG", "loadDynamicUI:res  ${Gson().toJson(jsonResponse)}\n\nUI:: ")
                    logLongString("UI:: ", "${uiStructure}")
                    _isLoading.value = false
                    _uiStructure.value = uiStructure

                    composableList.value = composableList.value + {
                        RenderElement(uiStructure, onAction = {
                            when (it) {
                                "onSubmit" -> handleSubmit()
                            }
                        }, inputValues = mutableMapOf())
                    }


                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun getUserIntent() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _isLoading.value = true

                composableList.value = composableList.value + {
                    UserMessageUI(prompt)
                }
                _scrollToBottomEvent.emit(Unit)
                val hashMap = HashMap<String, Any>()
                hashMap["message"] = prompt
                val res = apiRepository.queryIntent(hashMap)
                if (res.isSuccessful) {
                    if (res.body()?.results?.plans.isNullOrEmpty() && res.body()?.results?.events.isNullOrEmpty() && res.body()?.results?.usage.isNullOrEmpty() && res.body()?.results?.currentPlan?.Id.isNullOrEmpty() && res.body()?.results?.recommendedPlans.isNullOrEmpty() && res.body()?.results?.sports.isNullOrEmpty() && res.body()?.results?.vips.isNullOrEmpty() && res.body()?.results?.secrets.isNullOrEmpty() && res.body()?.results?.secrets.isNullOrEmpty() && res?.body()?.results?.intent?.contains(
                            "billing"
                        ) == false
                    ) {
                        composableList.value = composableList.value + {
                            ReplyMessageUI(
                                res.body()?.message
                                    ?: "I didn't quite get that. Are you asking about events, usage, plans, your current plan, recommended plans, or top hot spots? Please clarify."
                            )
                        }
                    }

                    if (res.body()?.results?.currentPlan?.Id != null) {
                        composableList.value = composableList.value + {
//                            CurrentPlanUI(currentPlanDetails.value!!)
                            CurrentPlanUI(res.body()?.results?.currentPlan!!)
                        }
                    }
                    if (res.body()?.results?.usage?.isNotEmpty() == true) {
                        composableList.value = composableList.value + {
                            UsageCard(
                                usageList = res.body()?.results?.usage ?: emptyList<Usage>(),
                                currentPlan = res.body()?.results?.currentPlan
                            )
                        }
                    }
                    if (res.body()?.results?.plans?.isNotEmpty() == true) {
                        composableList.value = composableList.value + {
                            PlansListUI(res.body()?.results?.plans!!, title = "Available Plans")
                        }
                    }
                    if (res.body()?.results?.recommendedPlans?.isNotEmpty() == true) {
                        composableList.value = composableList.value + {
                            PlansListUI(
                                res.body()?.results?.recommendedPlans!!, title = "Recommended Plans"
                            )
                        }
                    }
                    if (res.body()?.results?.events?.isNotEmpty() == true) {
                        composableList.value = composableList.value + {
                            EventScreenUI(res.body()?.results?.events ?: arrayListOf())
                        }
                    }
                    if (res.body()?.results?.type == "Sports Events" || res.body()?.results?.type == "Top Hots" || res.body()?.results?.type == "Secret" || res.body()?.results?.type == "Special Spots" || res.body()?.results?.type == "Billing") {
                        getGeneratedUI(
                            type = res.body()?.results?.type ?: "",
                            intent = res.body()?.results?.intent?.firstOrNull() ?: ""
                        )
                    }
                    viewModelScope.launch {
                        delay(100)
                        _scrollToBottomEvent.emit(Unit)
                        delay(100)
                        _scrollToBottomEvent.emit(Unit)
                        delay(150)
                        _scrollToBottomEvent.emit(Unit)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun loadJsonFromRaw(): String? {
        try {
            val inputStream = applicationContext.resources.openRawResource(R.raw.billing)
            val reader = InputStreamReader(inputStream, Charsets.UTF_8)
            val json = reader.readText()
            reader.close()
            inputStream.close()
            return json
        } catch (ex: IOException) {
            ex.printStackTrace()
            return null
        }
    }
}
