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
import com.tgdemo.model.Plan
import com.tgdemo.model.Usage
import com.tgdemo.repository.ApiRepository
import com.tgdemo.ui.components.CurrentPlanUI
import com.tgdemo.ui.components.EventScreenUI
import com.tgdemo.ui.components.NotMatched
import com.tgdemo.ui.components.PlansListUI
import com.tgdemo.ui.components.UsageCard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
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

    fun getGeneratedUI() {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val hashmap = HashMap<String, Any>()
                hashmap["session_id"] = sessionId
                hashmap["query"] = prompt
//                val res = apiRepository.generateUI(hashmap)
                _isLoading.value = false
//                if (res.isSuccessful) {
//                    val jsonResponse = res.body()?.string()

                val jsonResponse = loadJsonFromRaw()

                if (jsonResponse != null) {
//                        val jsonObject = JSONObject(jsonResponse)
//                        val uiJson = jsonObject.getJSONObject("ui").toString()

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
                val res = apiRepository.getUserIntentAndData(prompt)
                if (res.isSuccessful) {

                    if (res.body()?.results?.intent?.contains("not_matched") == true) {
                        composableList.value = composableList.value - {
                            EventScreenUI()
                        }
                        composableList.value = composableList.value + {
                            NotMatched()
                        }
                        index = composableList.value.size - 1
                    }

                    if (res.body()?.results?.currentPlan?.Id != null) {
                        composableList.value = composableList.value + {
                            CurrentPlanUI(currentPlanDetails.value!!)
                        }
                    }
                    if (res.body()?.results?.usage?.isNotEmpty() == true) {
                        composableList.value = composableList.value + {
                            UsageCard(usageList = res.body()?.results?.usage ?: emptyList<Usage>())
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
                                res.body()?.results?.recommendedPlans!!,
                                title = "Recommended Plans"
                            )
                        }
                    }
                    if (res.body()?.results?.events?.isNotEmpty() == true) {
                        composableList.value = composableList.value + {
                            EventScreenUI()
                        }
                    }
                    if (res.body()?.results?.sports?.isNotEmpty() == true) {
                        getGeneratedUI()
//                        composableList.value = composableList.value + {
//                            HotNearBy(res.body()?.results?.topSpots ?: arrayListOf())
//                        }
//                        composableList.value = composableList.value + {
//                            SpecialSpot(
//                                res.body()?.results?.vips ?: arrayListOf(),
//                                res.body()?.results?.secrets ?: arrayListOf()
//                            )
//                        }
//                        composableList.value = composableList.value + {
//                            ZoomInWrapper(delayMillis = 2000) {
//                                SportEvents(res.body()?.results?.sports ?: arrayListOf())
//                            }
//                        }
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
            val inputStream = applicationContext.resources.openRawResource(R.raw.layout)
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
