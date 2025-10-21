package com.tgdemo.model

import com.google.gson.annotations.SerializedName


data class UserIntentAndData(

    @SerializedName("error") var error: Boolean? = null,
    @SerializedName("error_code") var errorCode: Int? = null,
    @SerializedName("message") var message: String? = null,
    @SerializedName("results") var results: Results? = Results(),

    )


data class Usage(

    @SerializedName("name") var name: String? = null,
    @SerializedName("used") var used: Double? = null,
    @SerializedName("icon") var icon: String? = null,

    )


data class CurrentPlan(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("features") var features: ArrayList<String> = arrayListOf(),
    @SerializedName("price") var price: Int? = null,
    @SerializedName("isDeleted") var isDeleted: Boolean? = null,
    @SerializedName("status") var status: Boolean? = null,
    @SerializedName("image") var image: String? = null,
    @SerializedName("data") var data: Double? = null,
    @SerializedName("minutes") var minutes: Float? = null,
    @SerializedName("duration") var duration: Int? = null,
    @SerializedName("data_used") var dataUsed: Int? = null,
    @SerializedName("minutes_used") var minutesUsed: Int? = null,
)


data class CurrentPlanDetails(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("current_plan") var currentPlan: CurrentPlan? = null,
    @SerializedName("data_used") var dataUsed: Double? = null,
    @SerializedName("minutes_used") var minutesUsed: Float? = null,

    )


data class Results(

    @SerializedName("intent") var intent: ArrayList<String> = arrayListOf(),
    @SerializedName("type") var type: String? = null,
    @SerializedName("plans") var plans: ArrayList<Plan> = arrayListOf(),
    @SerializedName("events") var events: ArrayList<Events> = arrayListOf(),
    @SerializedName("usage") var usage: ArrayList<Usage> = arrayListOf(),
    @SerializedName("sports") var sports: ArrayList<Sports> = arrayListOf(),
    @SerializedName("vips") var vips: ArrayList<Vips> = arrayListOf(),
    @SerializedName("secrets") var secrets: ArrayList<Secrets> = arrayListOf(),
    @SerializedName("topSpots") var topSpots: ArrayList<TopSpots> = arrayListOf(),
    @SerializedName("current_plan") var currentPlan: CurrentPlanDetails? = null,
    @SerializedName("recommended_plans") var recommendedPlans: ArrayList<Plan> = arrayListOf(),
)


data class Events(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("advance_pay") var advancePay: Int? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("location") var location: String? = null,
    @SerializedName("guests") var guests: ArrayList<String> = arrayListOf(),
    @SerializedName("date") var date: String? = null,
    @SerializedName("dateString") var dateString: String? = null,
    @SerializedName("image") var image: String? = null,
    @SerializedName("thumbnail") var thumbnail: String? = null,
    @SerializedName("type") var type: String? = null,

    )

data class Plan(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("features") var features: ArrayList<String> = arrayListOf(),
    @SerializedName("price") var price: Int? = null,
    @SerializedName("isDeleted") var isDeleted: Boolean? = null,
    @SerializedName("status") var status: Boolean? = null,
    @SerializedName("image") var image: String? = null,
    @SerializedName("data") var data: Int? = null,
    @SerializedName("minutes") var minutes: Int? = null,
    @SerializedName("duration") var duration: Int? = null,

    )


data class Sports(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("advance_pay") var advancePay: Int? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("location") var location: String? = null,
    @SerializedName("guests") var guests: ArrayList<String> = arrayListOf(),
    @SerializedName("date") var date: String? = null,
    @SerializedName("dateString") var dateString: String? = null,
    @SerializedName("image") var image: String? = null,
    @SerializedName("type") var type: String? = null,

    )


data class Vips(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("location") var location: String? = null,
    @SerializedName("date") var date: String? = null,
    @SerializedName("images") var images: ArrayList<String> = arrayListOf(),
    @SerializedName("type") var type: String? = null,

    )

data class Secrets(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("location") var location: String? = null,
    @SerializedName("date") var date: String? = null,
    @SerializedName("images") var images: ArrayList<String> = arrayListOf(),
    @SerializedName("type") var type: String? = null,

    )

data class TopSpots(

    @SerializedName("_id") var Id: String? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("dateString") var dateString: String? = null,
    @SerializedName("location") var location: String? = null,
    @SerializedName("date") var date: String? = null,
    @SerializedName("images") var images: ArrayList<String> = arrayListOf(),
    @SerializedName("type") var type: String? = null,

    )