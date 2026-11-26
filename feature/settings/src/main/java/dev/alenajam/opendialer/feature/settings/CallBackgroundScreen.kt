package dev.alenajam.opendialer.feature.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import dev.alenajam.opendialer.core.common.CallBackgroundConfig
import dev.alenajam.opendialer.core.common.CallBackgroundPresets
import dev.alenajam.opendialer.core.common.CallBackgroundType
import dev.alenajam.opendialer.core.common.SharedPreferenceHelper
import dev.alenajam.opendialer.core.common.copy
import dev.alenajam.opendialer.core.common.ui.AppIcon
import dev.alenajam.opendialer.core.common.ui.LocalAppIcons
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CallBackgroundScreen(onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val icons = LocalAppIcons.current
    // Saveable so the tab survives activity recreation while the photo picker is open.
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    // Direction the photo picker was opened for. The result can arrive after recreation, so it must
    // not depend on whichever tab happens to be selected at that point.
    var pickForIncoming by rememberSaveable { mutableStateOf(true) }
    var incomingConfig by remember {
        mutableStateOf(SharedPreferenceHelper.getIncomingCallBackground(context))
    }
    var outgoingConfig by remember {
        mutableStateOf(SharedPreferenceHelper.getOutgoingCallBackground(context))
    }

    val isIncomingTab = selectedTabIndex == 0
    val activeConfig = if (isIncomingTab) incomingConfig else outgoingConfig

    fun updateConfig(newConfig: CallBackgroundConfig) {
        if (isIncomingTab) {
            incomingConfig = newConfig
            SharedPreferenceHelper.setIncomingCallBackground(context, newConfig)
        } else {
            outgoingConfig = newConfig
            SharedPreferenceHelper.setOutgoingCallBackground(context, newConfig)
        }
    }

    val pickMedia = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val forIncoming = pickForIncoming
            val savedPath = SharedPreferenceHelper.saveCallBackgroundImage(context, uri, forIncoming)
            if (savedPath != null) {
                if (forIncoming) {
                    val newConfig = SharedPreferenceHelper.getIncomingCallBackground(context)
                        .copy(type = CallBackgroundType.IMAGE, imagePath = savedPath)
                    SharedPreferenceHelper.setIncomingCallBackground(context, newConfig)
                    incomingConfig = newConfig
                } else {
                    val newConfig = SharedPreferenceHelper.getOutgoingCallBackground(context)
                        .copy(type = CallBackgroundType.IMAGE, imagePath = savedPath)
                    SharedPreferenceHelper.setOutgoingCallBackground(context, newConfig)
                    outgoingConfig = newConfig
                }
            } else {
                Toast.makeText(context, R.string.failed_to_load_image, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchImagePicker() {
        pickForIncoming = isIncomingTab
        pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.call_background)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        AppIcon(icons.arrowLeft, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding.copy(top = innerPadding.calculateTopPadding(), start = 16.dp, end = 16.dp))
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text(stringResource(R.string.incoming_call)) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text(stringResource(R.string.outgoing_call)) }
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.call_screen_preview),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )

            CallScreenPreviewCard(
                isIncoming = isIncomingTab,
                config = activeConfig
            )

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BackgroundOptionRow(
                        title = stringResource(R.string.background_default),
                        description = stringResource(R.string.background_default_description),
                        selected = activeConfig.type == CallBackgroundType.DEFAULT,
                        onClick = {
                            updateConfig(activeConfig.copy(type = CallBackgroundType.DEFAULT))
                        }
                    )

                    Spacer(Modifier.height(12.dp))

                    BackgroundOptionRow(
                        title = stringResource(R.string.background_color),
                        description = stringResource(R.string.background_color_description),
                        selected = activeConfig.type == CallBackgroundType.COLOR,
                        onClick = {
                            val color = activeConfig.color ?: CallBackgroundPresets.first()
                            updateConfig(
                                activeConfig.copy(
                                    type = CallBackgroundType.COLOR,
                                    color = color
                                )
                            )
                        }
                    )

                    AnimatedVisibility(visible = activeConfig.type == CallBackgroundType.COLOR) {
                        Column(modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)) {
                            Text(
                                text = stringResource(R.string.choose_background_color),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            ColorSelectorRow(
                                selectedColor = activeConfig.color ?: CallBackgroundPresets.first(),
                                onColorSelected = { color ->
                                    updateConfig(
                                        activeConfig.copy(
                                            type = CallBackgroundType.COLOR,
                                            color = color
                                        )
                                    )
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    BackgroundOptionRow(
                        title = stringResource(R.string.background_image),
                        description = stringResource(R.string.background_image_description),
                        selected = activeConfig.type == CallBackgroundType.IMAGE,
                        onClick = {
                            if (activeConfig.imagePath?.let { File(it).exists() } == true) {
                                updateConfig(activeConfig.copy(type = CallBackgroundType.IMAGE))
                            } else {
                                launchImagePicker()
                            }
                        }
                    )

                    AnimatedVisibility(visible = activeConfig.type == CallBackgroundType.IMAGE) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            val imageFile = activeConfig.imagePath?.let { File(it) }?.takeIf { it.exists() }
                            if (imageFile != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    AsyncImage(
                                        model = imageFile,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    OutlinedButton(
                                        onClick = {
                                            launchImagePicker()
                                        }
                                    ) {
                                        Text(stringResource(R.string.change_image))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    TextButton(
                                        onClick = {
                                            SharedPreferenceHelper.clearCallBackgroundImage(context, isIncomingTab)
                                            updateConfig(
                                                activeConfig.copy(
                                                    type = CallBackgroundType.DEFAULT,
                                                    imagePath = null
                                                )
                                            )
                                        }
                                    ) {
                                        Text(stringResource(R.string.remove_image))
                                    }
                                }
                            } else {
                                Button(
                                    onClick = {
                                        launchImagePicker()
                                    }
                                ) {
                                    AppIcon(icons.image, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(stringResource(R.string.select_image))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BackgroundOptionRow(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ColorSelectorRow(
    selectedColor: Int,
    onColorSelected: (Int) -> Unit
) {
    val icons = LocalAppIcons.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CallBackgroundPresets.forEach { colorInt ->
            val isSelected = colorInt == selectedColor
            val color = Color(colorInt)
            val checkTint = if (color.luminance() < 0.5f) Color.White else Color.Black
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(color)
                    .clickable { onColorSelected(colorInt) }
                    .border(
                        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, Color.Gray.copy(alpha = 0.3f)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    AppIcon(
                        icon = icons.check,
                        contentDescription = null,
                        tint = checkTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CallScreenPreviewCard(
    isIncoming: Boolean,
    config: CallBackgroundConfig
) {
    val icons = LocalAppIcons.current
    val imageFile = config.imagePath?.let { File(it) }?.takeIf { it.exists() }
    val isCustomColor = config.type == CallBackgroundType.COLOR && config.color != null
    val isCustomImage = config.type == CallBackgroundType.IMAGE && imageFile != null

    val isDark = when {
        isCustomImage -> true
        isCustomColor -> Color(config.color ?: 0).luminance() < 0.5f
        else -> false
    }

    val textColor = when {
        isCustomImage || isCustomColor -> if (isDark) Color.White else Color.Black
        else -> MaterialTheme.colorScheme.onSurface
    }
    val textSecondaryColor = when {
        isCustomImage || isCustomColor -> (if (isDark) Color.White else Color.Black).copy(alpha = 0.7f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = Modifier
            .size(width = 220.dp, height = 340.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(24.dp))
            .background(
                if (isCustomColor) Color(config.color ?: 0) else MaterialTheme.colorScheme.surface
            ),
        contentAlignment = Alignment.Center
    ) {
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 24.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(if (isIncoming) R.string.incoming_call else R.string.outgoing_call),
                    style = MaterialTheme.typography.bodySmall,
                    color = textSecondaryColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.preview_caller_name),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp),
                    color = textColor,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCustomImage || isCustomColor) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(
                        icon = icons.person,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            if (isIncoming) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935)),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(icons.hangup, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF43A047)),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(icons.phone, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935)),
                    contentAlignment = Alignment.Center
                ) {
                    AppIcon(icons.hangup, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
