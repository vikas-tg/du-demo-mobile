package com.tgdemo.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.spr.jetpack_loading.components.indicators.BallClipRotateMultipleIndicator
import com.tgdemo.R
import com.tgdemo.ui.components.BillingDashboardUI
import com.tgdemo.ui.theme.TGDemoTheme
import com.tgdemo.ui.theme.blue
import com.tgdemo.ui.theme.pink
import com.tgdemo.ui.theme.themeColor
import com.tgdemo.ui.theme.uxum
import com.tgdemo.ui.theme.yellow
import com.tgdemo.viewmodel.DynamicUIViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TGDemoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppUI(innerPadding)
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!", modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TGDemoTheme {
        Greeting("Android")
    }
}


@Composable
fun AppUI(innerPadding: PaddingValues, viewModel: DynamicUIViewModel = hiltViewModel()) {


    val uiState by viewModel.isLoading.collectAsState()

    var boxVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState() // Remember the scroll state

    val scope = rememberCoroutineScope()

    println("AppUI: ")

    LaunchedEffect(uiState) {
        if (!uiState) {
            boxVisible = true
            delay(300)
            boxVisible = false
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painterResource(id = R.drawable.bg), contentScale = ContentScale.FillBounds
            )
            .safeDrawingPadding()

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .paint(
                    painterResource(id = R.drawable.bg), contentScale = ContentScale.FillBounds
                )
                .safeDrawingPadding(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (viewModel.composableList.value.isEmpty()) Column {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Hello I'm James. How I can help you today?",
                    color = Color.White,
                    fontFamily = uxum,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Column(
                modifier = Modifier
                    .weight(11f)
                    .verticalScroll(scrollState)
                    .imePadding(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
//                if (uiState) {
//                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                        CircularProgressIndicator()
//                    }
//                } else {
//                    println("AppUI: render")
//                    RenderElement(uiStructure, onAction = {
//                        when (it) {
//                            "onSubmit" -> viewModel.handleSubmit()
//                        }
//                    }, inputValues = mutableMapOf())
//                }



                viewModel.composableList.value.forEach { composable ->
                    composable()
                    Spacer(modifier = Modifier.height(10.dp))

                    scope.launch {
                        delay(100)
                        scrollState.animateScrollTo(scrollState.maxValue)
                        delay(500)
                        scrollState.animateScrollTo(scrollState.maxValue)
                        delay(100)
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }
                }
                if (uiState) {
                    Box(
                        modifier = Modifier
                            .height(300.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
//                        CircularProgressIndicator()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BallClipRotateMultipleIndicator(color = Color.White)
                            Spacer(Modifier.height(50.dp))
                            Text("Processing User Query...", color = Color.White, fontFamily = uxum)
                        }

                    }
                }
                if (boxVisible) Box(
                    modifier = Modifier
                        .height(300.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {}

            }


            InputBox(
                modifier = Modifier
                    .padding(12.dp)
                    .weight(2f)
                    .fillMaxWidth()
                    .wrapContentHeight(),
                viewModel
            )


        }
    }
}

@Composable
fun InputBox(modifier: Modifier, viewModel: DynamicUIViewModel) {
//    Log.e("TAG", "InputBox: ")
    val keyboardController = LocalSoftwareKeyboardController.current
    var text by remember { mutableStateOf("") } // State to hold the text value}


    val infiniteTransition = rememberInfiniteTransition(label = "border")

    val scope = rememberCoroutineScope()
    // Animate the gradient’s offset to create movement
    val animatedOffset = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offset"
    )

    // Create the moving gradient
    val animatedBrush = Brush.linearGradient(
        colors = listOf(
            blue,
            pink,
            yellow
        ),
        start = Offset(animatedOffset.value, 0f),
        end = Offset(animatedOffset.value + 300f, 300f)
    )

    Box(
        modifier = modifier.border(
            width = 2.dp,
            brush = animatedBrush,
            shape = RoundedCornerShape(16.dp)
        )
    ) {
        OutlinedTextField(
            value = text, // The current text value
            onValueChange = { newText ->
                text = newText // Update the state when text changes
            },

            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.20f),
                errorContainerColor = themeColor.copy(alpha = 0.20f),
                disabledContainerColor = themeColor.copy(alpha = 0.20f),
                unfocusedContainerColor = themeColor.copy(alpha = 0.20f),
                focusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = themeColor,
                //                    focusedTextColor = Color.White,
                unfocusedBorderColor = Color.Transparent // Border color when unfocused
            ),
            placeholder = {
                Text(
                    "Write here...", color = Color.White.copy(alpha = 0.2f)
                )
            }, // Optional label

            trailingIcon = {
                IconButton(onClick = {
                    viewModel.prompt = text.trim()
                    scope.launch {
                        keyboardController?.hide()
                        if (text.isNotEmpty()) {
                            text = ""
//                                    viewModel.getGeneratedUI()
                            viewModel.getUserIntent()

                        }
                    }
                }) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_send),
                        contentDescription = "Send text"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(2.dp),
            shape = RoundedCornerShape(16.dp)
        )
    }
}