package com.tgdemo.model

/*
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class OpenAIRequest(
//    @SerializedName("model") var model: String = "gpt-4.1-turbo", // or gpt-4.1-turbo / gpt-5 when available
    @SerializedName("messages") val messages: List<Message>,
    @SerializedName("temperature") val temperature: Double = 0.2,
): java.io.Serializable

data class Message(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String,
): java.io.Serializable


data class OpenAIResponse(
    val choices: List<Choice>,
) {

    data class Choice(
        @SerializedName("message") val message: MessageContent,
    ) : Serializable {
        data class MessageContent(
            @SerializedName("content") val content: String,
        ): Serializable
    }
}
*/
