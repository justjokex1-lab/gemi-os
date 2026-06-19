package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.example.data.ForgedApp
import com.example.engine.GemiState
import com.example.engine.IconForgingEngine
import com.example.engine.PredictiveCortex

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GemiLeithSystemTheme {
                MainCortexLaunchpad()
            }
        }
    }
}

@Composable
fun GemiLeithSystemTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color(0xFF020202),
            primary = Color(0xFF00FFCC),
            secondary = Color(0xFFFF0055)
        ),
        content = content
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainCortexLaunchpad(cortex: PredictiveCortex = viewModel()) {
    val context = LocalContext.current
    val systemState by cortex.systemState.collectAsState()
    
    var forgedApps by remember { mutableStateOf<List<ForgedApp>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        forgedApps = IconForgingEngine.forgeSystemApps(context)
    }
    
    val breathSpec = cortex.obtainBreathingDuration(systemState)
    val transition = rememberInfiniteTransition(label = "CortexPulse")
    val breathingWave by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = breathSpec, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "SineWaveValue"
    )

    val ambientBackground = when (systemState) {
        GemiState.WARRIOR -> Brush.radialGradient(
            colors = listOf(Color(0xFF26000D), Color(0xFF020202)),
            center = Offset(500f, 200f),
            radius = 1200f
        )
        GemiState.CALM -> Brush.verticalGradient(
            colors = listOf(Color(0xFF000C0A), Color(0xFF020202))
        )
        else -> Brush.radialGradient(
            colors = listOf(Color(0xFF00141A), Color(0xFF020202)),
            center = Offset(500f, 500f),
            radius = 1500f
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            
            OSHeader(systemState = systemState, breathValue = breathingWave) { targetState ->
                cortex.mutateState(targetState)
            }

            Spacer(modifier = Modifier.height(28.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    top = 8.dp, 
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 80.dp
                )
            ) {
                items(forgedApps) { app ->
                    AppIconCell(
                        app = app,
                        systemState = systemState,
                        breathValue = breathingWave,
                        onClick = {
                            app.launchIntent?.let { intent ->
                                context.startActivity(intent)
                            } ?: Toast.makeText(context, "الحزمة غير متاحة للتشغيل", Toast.LENGTH_SHORT).show()
                        },
                        onLongClick = {
                            Toast.makeText(context, "الوصول السريع للنحت: ${app.label}", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        if (systemState == GemiState.WARRIOR) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = 16.dp)
                    .background(Color(0xFFFF0055).copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                    .drawBehind {
                        drawRoundRect(
                            color = Color(0xFFFF0055).copy(alpha = breathingWave),
                            style = Stroke(width = 1.dp.toPx()),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                        )
                    }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "STATUS: WARRIOR ACTIVE [120Hz VULKAN STABLE]",
                    color = Color(0xFFFF0055),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun OSHeader(
    systemState: GemiState,
    breathValue: Float,
    onStateChange: (GemiState) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "GemiLeith",
                color = if (systemState == GemiState.WARRIOR) Color(0xFFFF0055) else Color(0xFF00FFCC),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp,
                modifier = Modifier.drawBehind {
                    val strokeY = size.height + 6.dp.toPx()
                    drawLine(
                        color = (if (systemState == GemiState.WARRIOR) Color(0xFFFF0055) else Color(0xFF00FFCC))
                            .copy(alpha = breathValue),
                        start = Offset(0f, strokeY),
                        end = Offset(size.width * breathValue, strokeY),
                        strokeWidth = 3f
                    )
                }
            )
            Text(
                text = "CORTEX VERSION 16.0",
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val modes = listOf(GemiState.NORMAL, GemiState.WARRIOR, GemiState.CALM)
            modes.forEach { mode ->
                val active = systemState == mode
                val targetColor by animateColorAsState(
                    targetValue = if (active) {
                        if (mode == GemiState.WARRIOR) Color(0xFFFF0055) else Color(0xFF00FFCC)
                    } else {
                        Color.White.copy(alpha = 0.08f)
                    },
                    label = "ColorSync"
                )

                Button(
                    onClick = { onStateChange(mode) },
                    colors = ButtonDefaults.buttonColors(containerColor = targetColor),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(
                        text = mode.name,
                        color = if (active) Color.Black else Color.White.copy(alpha = 0.7f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconCell(
    app: ForgedApp,
    systemState: GemiState,
    breathValue: Float,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(10.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(60.dp)
                .graphicsLayer {
                    scaleX = breathValue
                    scaleY = breathValue
                }
                .drawBehind {
                    if (systemState != GemiState.CALM) {
                        drawCircle(
                            color = app.dominantColor.copy(alpha = 0.22f * breathValue),
                            radius = size.minDimension * 0.7f
                        )
                    }
                }
        ) {
            Icon(
                painter = rememberDrawablePainter(drawable = app.icon),
                contentDescription = app.label,
                tint = Color.Unspecified,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = app.label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp,
            maxLines = 1,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
