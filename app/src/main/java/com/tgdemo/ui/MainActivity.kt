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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.spr.jetpack_loading.components.indicators.BallClipRotateMultipleIndicator
import com.tgdemo.R
import com.tgdemo.ui.theme.TGDemoTheme
import com.tgdemo.ui.theme.blue
import com.tgdemo.ui.theme.pink
import com.tgdemo.ui.theme.uxum
import com.tgdemo.ui.theme.yellow
import com.tgdemo.viewmodel.DynamicUIViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
/**
 * The main activity for the TGDemo application.
 * This activity sets up the Compose content and enables edge-to-edge display.
 */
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


/**
 * The main composable for the application's UI.
 * It displays a chat-like interface with a dynamic list of composables, a loading indicator, and an input box.
 *
 * @param innerPadding Padding values provided by the Scaffold to avoid system bars.
 * @param viewModel The [DynamicUIViewModel] instance used to manage UI state and data.
 */
@Composable
fun AppUI(innerPadding: PaddingValues, viewModel: DynamicUIViewModel = hiltViewModel()) {


    val uiState by viewModel.isLoading.collectAsState()

    var boxVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState() // Remember the scroll state

    val scope = rememberCoroutineScope()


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
                    .weight(10f)
                    .verticalScroll(scrollState)
                    .imePadding(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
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

/**
 * A composable that provides a text input field with an animated border and a send button.
 *
 * @param modifier Modifier for this composable.
 * @param viewModel The [DynamicUIViewModel] to interact with when the send button is clicked.
 */
@Composable
fun InputBox(modifier: Modifier, viewModel: DynamicUIViewModel) {
    val keyboardController = LocalSoftwareKeyboardController.current
    var text by remember { mutableStateOf("") } // State to hold the text value}


    val infiniteTransition = rememberInfiniteTransition(label = "border")

    val scope = rememberCoroutineScope()
    val animatedOffset = infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1000f, animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "offset"
    )

    val animatedBrush = Brush.linearGradient(
        colors = listOf(
            blue, pink, yellow
        ), start = Offset(animatedOffset.value, 0f), end = Offset(animatedOffset.value + 300f, 300f)
    )

    Box(
        modifier = modifier.border(
            width = 2.dp, brush = animatedBrush, shape = RoundedCornerShape(16.dp)
        )
    ) {

        BasicTextField(
            value = text,
            onValueChange = { text = it },
            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
            cursorBrush = SolidColor(Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(horizontal = 0.dp, vertical = 0.dp), // no internal padding
            decorationBox = { innerTextField ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Box(Modifier.weight(1f)) {
                        if (text.isEmpty()) {
                            Text(
                                "Write here...",
                                color = Color.White.copy(alpha = 0.2f),
                                fontSize = 12.sp
                            )
                        }
                        innerTextField()
                    }
                    IconButton(onClick = {
                        viewModel.prompt = text.trim()
                        scope.launch {
                            keyboardController?.hide()
                            if (text.isNotEmpty()) {
                                text = ""
                                viewModel.getUserIntent()
                            }
                        }
                    }) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_send),
                            contentDescription = "Send text"
                        )
                    }
                }
            })
    }
}