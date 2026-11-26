package dev.alenajam.opendialer.feature.inCall.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import dev.alenajam.opendialer.core.common.ui.AppIcon
import dev.alenajam.opendialer.core.common.ui.DefaultAppIcons
import dev.alenajam.opendialer.core.common.CallBackgroundType
import dev.alenajam.opendialer.core.common.SharedPreferenceHelper
import dev.alenajam.opendialer.core.common.getActivity
import dev.alenajam.opendialer.core.common.ui.AppProviders
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun InCallScreen(
    viewModel: InCallViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val durationMillis by viewModel.activeCallDuration.collectAsStateWithLifecycle(0L)
    val context = LocalContext.current

    val canMerge = uiState.canMerge
    val telecomCanHold = uiState.canHold
    val hasSecondaryCall = uiState.hasSecondaryCall
    val secondaryCallerName = uiState.secondaryCallerName
    val canSwap = hasSecondaryCall
    // Add call uses the telecom-provided capability. It is hidden once a
    // secondary call is present (two independent calls or a conference plus a
    // held call), since the map size check is unreliable for conferences where
    // the parent call inflates the count.
    val canAddCall = uiState.canAddCall && !hasSecondaryCall
    // When two calls are present, Swap replaces Hold in the More panel (they
    // would otherwise both toggle the same primary/secondary state).
    val canHold = telecomCanHold && !canSwap
    // In a conference with a secondary call, splitting a participant would
    // produce three independent calls, so the split affordance is hidden.
    val canManageConference = uiState.canManageConference
    val showSplitInManage = canManageConference && !hasSecondaryCall

    var showManageSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Dismiss the sheet when there is no longer a conference to manage, so a
    // stale `showManageSheet = true` can't re-open it when a new conference forms.
    LaunchedEffect(canManageConference) {
        if (!canManageConference) showManageSheet = false
    }

    if (showManageSheet && canManageConference) {
        ModalBottomSheet(
            onDismissRequest = { showManageSheet = false },
            sheetState = sheetState
        ) {
            ManageConferenceSheet(
                participants = uiState.conferenceParticipants,
                showSplit = showSplitInManage,
                onSplit = { call -> viewModel.split(call) },
                onHangup = { call -> viewModel.hangup(call) }
            )
        }
    }

    val isIncoming = uiState.isIncomingCall || uiState.isIncoming
    var bgConfig by remember(isIncoming) {
        mutableStateOf(
            if (isIncoming) SharedPreferenceHelper.getIncomingCallBackground(context)
            else SharedPreferenceHelper.getOutgoingCallBackground(context)
        )
    }

    DisposableEffect(context, isIncoming) {
        val prefs = SharedPreferenceHelper.getSharedPreferences(context)
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            val incomingKeys = listOf(
                SharedPreferenceHelper.KEY_INCOMING_CALL_BG_TYPE,
                SharedPreferenceHelper.KEY_INCOMING_CALL_BG_COLOR,
                SharedPreferenceHelper.KEY_INCOMING_CALL_BG_IMAGE_PATH
            )
            val outgoingKeys = listOf(
                SharedPreferenceHelper.KEY_OUTGOING_CALL_BG_TYPE,
                SharedPreferenceHelper.KEY_OUTGOING_CALL_BG_COLOR,
                SharedPreferenceHelper.KEY_OUTGOING_CALL_BG_IMAGE_PATH
            )
            
            if (isIncoming && incomingKeys.contains(key)) {
                bgConfig = SharedPreferenceHelper.getIncomingCallBackground(context)
            } else if (!isIncoming && outgoingKeys.contains(key)) {
                bgConfig = SharedPreferenceHelper.getOutgoingCallBackground(context)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val imageFile = bgConfig.imagePath?.let { File(it) }?.takeIf { it.exists() }
    val isCustomColor = bgConfig.type == CallBackgroundType.COLOR && bgConfig.color != null
    val isCustomImage = bgConfig.type == CallBackgroundType.IMAGE && imageFile != null

    val isDark = when {
        isCustomImage -> true
        isCustomColor -> Color(bgConfig.color ?: 0).luminance() < 0.5f
        else -> false
    }

    val textColor: Color? = when {
        isCustomImage || isCustomColor -> if (isDark) Color.White else Color.Black
        else -> null
    }
    val textColorSecondary: Color? = when {
        isCustomImage || isCustomColor -> (if (isDark) Color.White else Color.Black).copy(alpha = 0.75f)
        else -> null
    }
    // Default and image backgrounds use a transparent surface. For Default, AppTheme (inside
    // AppProviders) draws the same sky gradient as the main screen behind it. Reading
    // MaterialTheme here would resolve the platform theme outside AppProviders, which is opaque white.
    val surfaceColor = if (isCustomColor) Color(bgConfig.color ?: 0) else Color.Transparent

    AppProviders {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = surfaceColor
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (isCustomImage) {
                    AsyncImage(
                        model = imageFile,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f))
                    )
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    InCallDetails(
                        callerName = uiState.callerName,
                        callerNumber = uiState.callerNumber,
                        callerNumberLabel = uiState.callerNumberLabel,
                        status = uiState.status,
                        durationMillis = durationMillis,
                        callerImageUri = uiState.callerImageUri,
                        isConference = canManageConference,
                        textColor = textColor,
                        textColorSecondary = textColorSecondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 32.dp)
                    )
                }

                if (hasSecondaryCall && secondaryCallerName != null && !uiState.isIncoming) {
                    SecondaryCallBanner(
                        callerName = secondaryCallerName,
                        modifier = Modifier
                            .statusBarsPadding()
                            .align(Alignment.TopCenter)
                    )
                }

            if (uiState.isIncoming) {
                IncomingCallControls(
                    onHangup = viewModel::hangup,
                    onAnswer = viewModel::answer,
                    onMessage = { viewModel.hangup(it) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            } else {
                InCallControls(
                    isMuted = uiState.isMuted,
                    isSpeaker = uiState.isSpeaker,
                    audioRoutes = uiState.audioRoutes,
                    isHolding = uiState.isHolding,
                    canManageConference = canManageConference,
                    canMerge = canMerge,
                    canSwap = canSwap,
                    canHold = canHold,
                    showAddCall = !hasSecondaryCall,
                    canAddCall = canAddCall,
                    controlsEnabled = uiState.status != CallStatus.CONNECTING &&
                        uiState.status != CallStatus.DISCONNECTING &&
                        uiState.status != CallStatus.DISCONNECTED,
                    canHangup = uiState.status != CallStatus.DISCONNECTING &&
                        uiState.status != CallStatus.DISCONNECTED,
                    onHangup = viewModel::hangup,
                    onMute = viewModel::turnMute,
                    onSpeaker = viewModel::turnSpeaker,
                    onAudioRouteSelected = viewModel::selectAudioRoute,
                    onHold = viewModel::hold,
                    onAddCall = { viewModel.addCall(activity = context.getActivity() as Activity) },
                    onMerge = { viewModel.merge() },
                    onSwap = { viewModel.swap() },
                    onManageConference = { showManageSheet = true },
                    onDigitPress = viewModel::startDtmf,
                    onDigitRelease = viewModel::stopDtmf,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
}

enum class OpenSection {
    ADDITIONAL_ACTIONS,
    DIALPAD
}

@Preview(showBackground = true, widthDp = 380, heightDp = 760)
@Composable
fun VivoInCallScreenPreview() {
    val vivoRed = Color(0xFFFF3636)
    val vivoGreen = Color(0xFF32BF55)
    val cardBg = Color(0xFF161B22).copy(alpha = 0.85f)
    val cardBorder = Color(0xFF242C38)
    val textPrimary = Color(0xFFF9FAFB)
    val textSecondary = Color(0xFF9CA3AF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1217))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(Color(0xFF0D253A), Color(0xFF0E1217), Color(0xFF131822))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 64.dp, bottom = 48.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Incoming call",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF38BDF8)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Jane Doe",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp),
                    color = textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Mobile · +1 (555) 234-5678",
                    style = MaterialTheme.typography.bodyMedium,
                    color = textSecondary
                )

                Spacer(Modifier.height(36.dp))

                // OriginOS Hero Contact Card (Stylish Card replacing circular avatar)
                Surface(
                    modifier = Modifier
                        .width(200.dp)
                        .height(210.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0x331E293B),
                    border = BorderStroke(
                        1.5.dp,
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(
                                Color(0x8038BDF8),
                                Color(0x200F77FF)
                            )
                        )
                    ),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(96.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF1E293B),
                            border = BorderStroke(1.dp, Color(0x5538BDF8))
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                    )
                                )
                            ) {
                                Text(
                                    "JD",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp
                                    ),
                                    color = Color(0xFF38BDF8)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0x330F77FF),
                            border = BorderStroke(1.dp, Color(0x4D38BDF8))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF38BDF8))
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "VERIFIED CONTACT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Color(0xFF7DD3FC)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cardBg,
                    border = BorderStroke(1.dp, cardBorder),
                    modifier = Modifier.padding(bottom = 36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(DefaultAppIcons.message, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Reply with a message",
                            color = textPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(vivoRed),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(DefaultAppIcons.hangup, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Decline", color = textSecondary, style = MaterialTheme.typography.labelMedium)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(vivoGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            AppIcon(DefaultAppIcons.phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Answer", color = textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
