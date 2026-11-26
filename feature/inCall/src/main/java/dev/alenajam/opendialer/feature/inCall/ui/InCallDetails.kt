package dev.alenajam.opendialer.feature.inCall.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.alenajam.opendialer.core.common.CommonUtils
import dev.alenajam.opendialer.core.common.ui.ContactAvatar
import dev.alenajam.opendialer.core.common.ui.LocalAppIcons
import dev.alenajam.opendialer.core.common.ui.contactAvatarColorKey
import dev.alenajam.opendialer.feature.inCall.R

@Composable
fun InCallDetails(
    callerName: String,
    callerNumber: String,
    callerNumberLabel: String,
    status: CallStatus,
    durationMillis: Long,
    callerImageUri: String? = null,
    isConference: Boolean = false,
    modifier: Modifier = Modifier,
    showCallerImage: Boolean = true,
    useCompactCallerText: Boolean = false,
    textColor: Color? = null,
    textColorSecondary: Color? = null,
) {
    val icons = LocalAppIcons.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        val displayName = callerName.ifBlank { callerNumber.ifBlank { "Unknown" } }
        if (showCallerImage) {
            ContactAvatar(
                name = callerName.takeIf { it.isNotBlank() && it != callerNumber },
                photoUri = callerImageUri,
                colorKey = contactAvatarColorKey(callerName, callerNumber),
                fallbackIconModifier = Modifier.size(56.dp),
                avatarIcon = if (isConference) icons.conference else null,
                initialTextStyle = MaterialTheme.typography.displayLarge,
                modifier = Modifier.size(120.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        Text(
            text = displayName,
            style = if (useCompactCallerText) {
                MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                )
            } else {
                MaterialTheme.typography.headlineLarge
            },
            color = textColor ?: MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (callerName.isNotBlank() && callerNumber.isNotBlank() && callerName != callerNumber) {
            Text(
                text = if (callerNumberLabel.isBlank()) {
                    callerNumber
                } else {
                    stringResource(R.string.caller_number_subtitle, callerNumberLabel, callerNumber)
                },
                style = if (useCompactCallerText) {
                    MaterialTheme.typography.bodyMedium
                } else {
                    MaterialTheme.typography.bodyLarge
                },
                color = textColorSecondary ?: MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(if (useCompactCallerText) 0.dp else 12.dp))
        Text(
            text = if (status == CallStatus.ACTIVE) {
                CommonUtils.getDurationTimeString(durationMillis)
            } else {
                getCallStatusLabel(status)
            },
            style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp),
            color = textColorSecondary ?: MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun getCallStatusLabel(status: CallStatus): String = when (status) {
    CallStatus.RINGING -> stringResource(R.string.call_ringing_title)
    CallStatus.CONNECTING -> stringResource(R.string.call_connecting_title)
    CallStatus.HOLDING -> stringResource(R.string.call_holding_title)
    CallStatus.DIALING -> stringResource(R.string.call_dialing_title)
    CallStatus.DISCONNECTING -> stringResource(R.string.call_disconnecting_title)
    CallStatus.DISCONNECTED -> stringResource(R.string.call_disconnected_title)
    else -> ""
}
