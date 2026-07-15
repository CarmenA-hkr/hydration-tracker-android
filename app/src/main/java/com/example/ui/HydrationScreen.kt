package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HydrationIntake
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HydrationScreen(
    viewModel: HydrationViewModel,
    modifier: Modifier = Modifier
) {
    val totalIntake by viewModel.totalIntakeMl.collectAsState()
    val intakes by viewModel.intakes.collectAsState()
    val target = viewModel.dailyTargetMl

    var showResetDialog by remember { mutableStateOf(false) }

    // State for congratulatory toast or animation trigger when goal is reached
    val isGoalReached = totalIntake >= target
    val progressFraction = (totalIntake.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    // Animated water level progress
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "Water progress animation"
    )

    // Pulsing effect for the central icon when water is added
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse transition")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse scale"
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Slate900, Color(0xFF090D16)))),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = "Oasis Logo",
                            tint = TurquoisePrimary,
                            modifier = Modifier
                                .size(28.dp)
                                .padding(end = 6.dp)
                        )
                        Text(
                            text = "Oasis Hydratation",
                            fontWeight = FontWeight.Bold,
                            color = Slate100,
                            fontSize = 20.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Slate100
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Section 1: Progress Circle + Quick stats
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Beautiful interactive Canvas for the circular progress
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(230.dp)
                        .testTag("progress_circle")
                ) {
                    // Outer glow circle
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 14.dp.toPx()
                        // Draw background track
                        drawCircle(
                            color = Slate800,
                            radius = size.minDimension / 2 - strokeWidth,
                            style = Stroke(width = strokeWidth)
                        )
                        
                        // Draw glowing track arc
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    TurquoisePrimary,
                                    TurquoiseSecondary,
                                    TurquoiseTertiary,
                                    TurquoisePrimary
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Inner card content
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        // Icon with pulsing anim
                        Icon(
                            imageVector = if (isGoalReached) Icons.Default.EmojiEvents else Icons.Default.WaterDrop,
                            contentDescription = "Water status icon",
                            tint = TurquoisePrimary,
                            modifier = Modifier
                                .size(48.dp)
                                .graphicsLayer {
                                    scaleX = if (isGoalReached) pulseScale else 1f
                                    scaleY = if (isGoalReached) pulseScale else 1f
                                }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${(progressFraction * 100).toInt()}%",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = Slate100
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$totalIntake / $target ml",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TurquoisePrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Fun personalized encouragement text based on current progress
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate800.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Slate700)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isGoalReached) Icons.Default.CheckCircle else Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = "Trend icon",
                            tint = if (isGoalReached) TurquoiseTertiary else TurquoisePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = when {
                                totalIntake == 0 -> "Commencez votre journée en buvant un verre d'eau !"
                                totalIntake < 500 -> "Bon début ! L'hydratation aide à rester concentré."
                                totalIntake < 1000 -> "Vous approchez de la moitié de votre objectif !"
                                totalIntake < 1500 -> "Super travail ! Vous êtes à plus de la moitié !"
                                totalIntake < target -> "Presque là ! Encore un petit effort."
                                else -> "Objectif atteint ! Votre corps vous dit merci ! 🎉"
                            },
                            fontSize = 14.sp,
                            color = Slate100,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Section 2: Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.9f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Large styled primary +250ml button
                Button(
                    onClick = { viewModel.addWater(250) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TurquoisePrimary,
                        contentColor = Slate900
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = TurquoisePrimary, spotColor = TurquoisePrimary)
                        .testTag("add_250_button"),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalDrink,
                        contentDescription = "Verre de 250ml",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Ajouter 250 ml",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Optional grid of alternative add buttons and reset button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small +100ml button for minor sips
                    OutlinedButton(
                        onClick = { viewModel.addWater(100) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("add_100_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Slate700),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TurquoisePrimary)
                    ) {
                        Text(
                            text = "+100 ml",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    // Large +500ml button for big bottles
                    OutlinedButton(
                        onClick = { viewModel.addWater(500) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("add_500_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Slate700),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TurquoisePrimary)
                    ) {
                        Text(
                            text = "+500 ml",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    // Reset button
                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("reset_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Slate800,
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Réinitialiser",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Reset",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Section 3: History list
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f)
            ) {
                Text(
                    text = "Journal d'aujourd'hui",
                    fontWeight = FontWeight.Bold,
                    color = Slate100,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (intakes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, Slate700.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .background(Slate800.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Opacity,
                                contentDescription = "Aucune boisson",
                                tint = Slate700,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Aucune boisson enregistrée pour aujourd'hui.",
                                color = Slate700,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(1.dp, Slate700, RoundedCornerShape(16.dp))
                            .background(Slate800.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .testTag("history_list"),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(intakes, key = { it.id }) { intake ->
                            IntakeItemRow(
                                intake = intake,
                                onDelete = { viewModel.deleteIntake(intake) }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Reset Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = Slate800,
            title = {
                Text(
                    text = "Réinitialiser ?",
                    fontWeight = FontWeight.Bold,
                    color = Slate100
                )
            },
            text = {
                Text(
                    text = "Voulez-vous vraiment effacer toutes vos boissons pour aujourd'hui ?",
                    color = Slate100
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetDailyIntake()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_reset_button")
                ) {
                    Text("Réinitialiser")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Slate100),
                    modifier = Modifier.testTag("cancel_reset_button")
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun IntakeItemRow(
    intake: HydrationIntake,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val formattedTime = remember(intake.timestamp) { formatter.format(Date(intake.timestamp)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Slate800, RoundedCornerShape(12.dp))
            .border(1.dp, Slate700, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(TurquoisePrimary.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = TurquoisePrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "+ ${intake.amountMl} ml",
                    color = Slate100,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = formattedTime,
                    color = Slate700,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Supprimer cette boisson",
                tint = Slate100.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
