package com.tgdemo.ui

import android.util.Log
import android.webkit.WebView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.tgdemo.helper.RenderElement
import com.tgdemo.R
import com.tgdemo.model.Event
import com.tgdemo.viewmodel.DynamicUIViewModel
import kotlinx.coroutines.delay

@Composable
fun DynamicUIScreen(prompt: String, viewModel: DynamicUIViewModel = hiltViewModel()) {

//    var isLoading by remember { mutableStateOf(true) }
//
//    LaunchedEffect(Unit) {
//        delay(2000) // Simulate loading delay
//        isLoading = false
//    }
//
//    if(isLoading)
//        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//            CircularProgressIndicator()
//        }
//    else
//    GourmetHomeScreen()
//
//
////    @Composable
////    fun GourmetBottomBar() {
////        BottomNavigation {
////            BottomNavigationItem(icon = { Icon(Icons.Default.Home, contentDescription = null) }, label = { Text("Home") }, selected = true, onClick = {})
////            BottomNavigationItem(icon = { Icon(Icons.Default.Menu, contentDescription = null) }, label = { Text("Menu") }, selected = false, onClick = {})
////            BottomNavigationItem(icon = { Icon(Icons.Default.List, contentDescription = null) }, label = { Text("Orders") }, selected = false, onClick = {})
////        }
////    }

    // Models
    viewModel.prompt = prompt
//    viewModel.loadDynamicUI(viewModel.prompt)


    val uiState by viewModel.isLoading.collectAsState()
    val html by viewModel.html.collectAsState()
    val uiStructure by viewModel.uiStructure.collectAsState()

    if (uiState) {
        Log.e("TAG", "DynamicUIScreen: $uiState")
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        RenderElement(uiStructure, onAction = {
            when (it) {
                "onSubmit" -> viewModel.handleSubmit()
            }
        }, inputValues = mutableMapOf())
    }


//    when {
//        uiState == null -> {
//            Log.e("TAG", "DynamicUIScreen: ${uiState} ${uiState}" )
//            CircularProgressIndicator()
//        }
//
//        else -> RenderElement(
//            uiState!!,
//            onAction = {},
//            inputValues = mutableMapOf()
//        ) /*{ action ->
//            when (action) {
//                "onSubmit" -> viewModel.handleSubmit()
//            }
//        }*/
//    }
}

@Composable
fun AIMobileWebPageScreen(htmlContent: String) {
    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        }
    )
}


@Composable
fun GourmetHomeScreen() {
    val specials = listOf(
        Special(
            "Lemon Butter Salmon",
            "$22.00",
            4.8,
            "https://t3.ftcdn.net/jpg/08/30/54/58/360_F_830545851_gzulBf4vUiDF12EM1tBCC07DhNxmM00B.jpg"
        ),
        Special(
            "Herb-Crusted Chicken",
            "$29.00",
            4.6,
            "https://t4.ftcdn.net/jpg/06/39/84/27/360_F_639842716_DHKbdGVGjYkHQ2k5VH6KECJoxGt3Egkc.jpg"
        ),
        Special(
            "Herb-Crusted Chicken",
            "$61.00",
            3.2,
            "https://media.istockphoto.com/id/1348318884/photo/plate-of-mexican-food-tacos.jpg?s=612x612&w=0&k=20&c=Vt8vi4-sCaum6YrzAiAkH7lUJK5mtp2zYT3uYw1M7iA="
        )
    )

    val events = listOf(
        Event(
            title = "Skyline Sessions: Martin Garrix",
            artists = "Martin Garrix | Justin Mylo",
            location = "Dubai | Coca-Cola Arena",
            date = "Fri, 21 Nov, 9:00 PM",
            videoRes = R.raw.video1,
            thumbRes = R.drawable.ss1
        ),
        Event(
            title = "Global Art Forum: Dubai 2025",
            artists = "Refik Anadol | TeamLab",
            location = "Dubai | Museum of the Future",
            date = "Wed, 03 Dec, 10:00 AM",
            videoRes = R.raw.video2,
            thumbRes = R.drawable.ss2
        ),
        Event(
            title = "Desert Soundwave Festival",
            artists = "Kygo | Amr Diab",
            location = "Dubai | Al Marmoom Desert",
            date = "Wed, 31 Dec, 6:00 PM",
            videoRes = R.raw.video3,
            thumbRes = R.drawable.ss3
        ),
    )

    Scaffold(
        topBar = { GourmetTopBar() },
//            bottomBar = { GourmetBottomBar() }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(top = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AnimatedItem(0) {
                BannerSection()
            }
//            AnimatedItem(1) {
//                SpecialsSection(specials)
//            }
//            Spacer(modifier = Modifier.height(16.dp))
//            EventsSection(events)
        }
    }
}

@Composable
fun BannerSection() {
    AnimatedImage(
        imageUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D&auto=format&fit=crop&w=1170&q=80",
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp)),
    )
}

@Composable
fun AnimatedImage(
    imageUrl: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    animationDuration: Int = 600,
    enableZoomIn: Boolean = true,
    enableFadeIn: Boolean = true,
) {
    var visible by remember { mutableStateOf(false) }

    // Scale animation (for zoom-in effect)
    val scale by animateFloatAsState(
        targetValue = if (visible && enableZoomIn) 1f else 0.85f,
        animationSpec = tween(durationMillis = animationDuration, easing = FastOutSlowInEasing)
    )

    // Alpha animation (for fade-in effect)
    val alpha by animateFloatAsState(
        targetValue = if (visible && enableFadeIn) 1f else 0f,
        animationSpec = tween(durationMillis = animationDuration)
    )

    // Trigger animation once when visible
    LaunchedEffect(Unit) { visible = true }

    Image(
        painter = rememberAsyncImagePainter(model = imageUrl),
        contentDescription = null,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .clip(RoundedCornerShape(cornerRadius)),
        contentScale = ContentScale.Crop
    )
}


@Composable
fun GourmetTopBar() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(vertical = 20.dp, horizontal = 12.dp)
    ) {
        Box(modifier = Modifier.height(20.dp))
        Text("Your Location", color = Color.Gray, fontSize = 12.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("New York, Las Cruces", color = Color.White, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = "",
            onValueChange = {},
            placeholder = { Text("Select date to reservation") },
            leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color.White.copy(alpha = 0.2f)),
//                colors = TextFieldDefaults.outlinedTextFieldColors(
//                    focusedBorderColor = Color.Gray,
//                    unfocusedBorderColor = Color.Gray,
//                    textColor = Color.White,
//                    placeholderColor = Color.Gray
//                )
        )
    }
}

/*@Composable
fun SpecialsSection(specials: List<Special>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Specials", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow {
            items(specials) { special ->
                AnimatedItem(specials.indexOf(special) + 2) {
                    Card(
                        modifier = Modifier
                            .width(180.dp)
                            .padding(end = 12.dp),
                        shape = RoundedCornerShape(12.dp),

                        ) {
                        Column {
                            Image(
                                painter = rememberImagePainter(special.imageUrl),
                                contentDescription = null,
                                modifier = Modifier
                                    .height(120.dp)
                                    .fillMaxWidth(),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                special.name,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .fillMaxWidth()
                            ) {
                                Text(
                                    special.price,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${special.rating}", fontSize = 12.sp)
                                }

                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventsSection(events: List<Event>) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Upcoming Events", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(8.dp))
        events.forEach { event ->
            AnimatedItem(events.indexOf(event) + 5) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(12.dp),

                    ) {
                    Row {
                        AnimatedImage(
                            imageUrl = event.imageUrl,
                            modifier = Modifier
                                .height(120.dp)
                                .width(120.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(event.title, fontWeight = FontWeight.Bold)
                            Text(event.description, fontSize = 12.sp, color = Color.Gray)
                            Row {
                                Text(
                                    "${event.date}",
                                    fontSize = 12.sp,
                                    color = Color.Black,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(color = Color.Gray.copy(alpha = 0.4f))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)

                                )
                                Box(modifier = Modifier.width(10.dp))
                                Text(
                                    "$${event.seatsLeft} seats left",
                                    fontSize = 12.sp,
                                    color = Color.Black,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(color = Color.Gray.copy(alpha = 0.4f))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}*/

@Composable
fun AnimatedItem(
    index: Int,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }

    // Trigger the animation with delay based on item index
    LaunchedEffect(Unit) {
        delay(index * 150L) // 150ms gap between each item
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(600)) + slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = tween(600)
        )
    ) {
        content()
    }
}


data class Special(val name: String, val price: String, val rating: Double, val imageUrl: String)
