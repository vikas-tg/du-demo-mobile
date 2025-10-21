package com.tgdemo.api


import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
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


    val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = "AIzaSyC_Ah6WdWysAP7ZnjIUWYVTRzbrOW_dWXs" // Accessing from BuildConfig
    )

    suspend fun getGeneratedUI(prompt: String): String {
        val fullPrompt = """
            You are a UI designer and must generate a JSON structure that describes a Jetpack Compose-style UI layout.
            Rules:
            1. Return valid JSON only.
            2. Use these types: Text, TextField, Button, Image, Spacer, Row, Column, Box, Card, Checkbox, Switch, Divider, Container, Progress, ListView, Screen.
            3. Each element has "type" and optional properties.
            4. Colors must be hex like "#2196F3".
            5. Font size numeric (e.g., 18).
            6. height numeric (e.g., 18).
            7. Alignments as strings ("center", "start", etc.).
            8. No markdown, no explanations.
            9. always use real image urls from unsplash.com or similar.
            10. Json should start from {"type": "Screen","title": "Login","content": { ... }} structure.

            User Request: $prompt
        """.trimIndent()


        /*val fullPrompt = """
            You are a UI designer and must generate a **mobile-friendly HTML webpage** that represents a UI layout similar to Jetpack Compose style.
            Rules:
            1. Return valid HTML only (no JSON, no markdown, no explanations, no comments).
            2. Use HTML elements: div, p, input, button, img, span, section, header, footer, form.
            3. Use CSS (inline or <style>) for layout, colors, font sizes, spacing, and alignment.
            4. Colors must be hex like "#2196F3".
            5. Font size numeric in px (e.g., 18px).
            6. Alignments as CSS properties (text-align, justify-content, align-items, etc.).
            7. Make it responsive and mobile-friendly (use flexbox, padding, margins).
            8. Include placeholders for text inputs and labels.
            9. Each UI element (text, button, input, image, etc.) should have a subtle **pop-in animation** on load to give an AI-generated effect (e.g., scale up from 0 to 1 with easing).

            User Request: $prompt
        """.trimIndent()*/


        /*   val request = OpenAIRequest(
   //            model = "gpt-4.1-turbo", // or gpt-4.1-turbo / gpt-5 when available
   //            model = "gemini-2.5-flash", // or gpt-4.1-turbo / gpt-5 when available
               messages = listOf(
                   Message(
                       "system",
                       "You are a helpful assistant that generates JSON for Android Compose UI."
                   ),
                   Message("user", fullPrompt)
               )
           )*/

        Log.e("TAG", "getGeneratedUI:  ")
//        request.model = "gpt-4.1"
        val jsonText = generativeModel.generateContent(fullPrompt).text
        Log.e("TAG", "getGeneratedUI: ${jsonText} ")
//        Log.e("TAG", "getGeneratedUI:: ${response.text} ${response.functionResponse?.response}")
//        val response = service.generateUI(generativeModel, request)


//        return "{}"
//        val jsonText = response.choices.firstOrNull()?.message?.content?.trim() ?: "{}"

        // Remove code fences if model adds them

        return jsonText?.removePrefix("```json")?.removePrefix("```")?.removeSuffix("```")?.trim()
            ?: "{}"

    }
}

