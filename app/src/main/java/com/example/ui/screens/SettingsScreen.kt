package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MyFilesSettingsState
import com.example.ui.components.FrostedBackButton
import com.example.ui.components.MyFilesDivider
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.SettingsRow
import com.example.ui.components.ToggleRow
import com.example.ui.theme.MyFilesThemeDefaults
import com.example.ui.theme.ThemeMode

@Composable
fun SettingsScreen(
    settings: MyFilesSettingsState,
    hasStorageAccess: Boolean,
    onBack: () -> Unit,
    onPermissionsClick: () -> Unit,
    onClearStorageClick: () -> Unit,
    onPlainRowClick: (String, String) -> Unit,
    onEditHomeClick: () -> Unit,
    onShowHiddenChange: (Boolean) -> Unit,
    onShowCloudChange: (Boolean) -> Unit,
    onInAppViewerChange: (Boolean) -> Unit,
    onSelectPdfTextChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val tokens = MyFilesThemeDefaults.tokens
    val listState = rememberLazyListState()

    val fileMgmtLabel = stringResource(R.string.section_file_management)
    val advancedLabel = stringResource(R.string.section_advanced)
    val privacyLabel = stringResource(R.string.section_privacy)
    val appearanceLabel = stringResource(R.string.section_appearance)
    val settingsTitle = stringResource(R.string.settings_title)

    // Screen 5 behavior: collapses large title into small bar showing section currently in view
    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 36
        }
    }

    val collapsedTitle by remember(fileMgmtLabel, advancedLabel, privacyLabel, appearanceLabel) {
        derivedStateOf {
            when (listState.firstVisibleItemIndex) {
                0 -> settingsTitle
                1, 2 -> fileMgmtLabel
                3 -> advancedLabel
                4, 5 -> privacyLabel
                else -> appearanceLabel
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .navigationBarsPadding()
                .testTag("settings_scroll_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 60.dp,
                bottom = 36.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Large title inside scrolling content so it smoothly scrolls under the translucent bar
            item(key = "settings_large_title") {
                Text(
                    text = settingsTitle,
                    color = tokens.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 6.dp),
                )
            }

            // Section: File management
            item(key = "file_management") {
                Column {
                    SectionLabel(text = fileMgmtLabel, useSettingsStyle = true)
                    SectionCard(cornerRadius = tokens.settingsCardCornerRadius) {
                        val mobileDataTitle = stringResource(R.string.settings_allow_mobile_data)
                        SettingsRow(
                            title = mobileDataTitle,
                            onClick = {
                                onPlainRowClick(
                                    mobileDataTitle,
                                    "Choose whether cloud files can download or stream over mobile data connections.",
                                )
                            },
                            testTag = "settings_mobile_data_row",
                        )
                        MyFilesDivider(forceInset16 = true)
                        ToggleRow(
                            title = stringResource(R.string.settings_show_hidden),
                            checked = settings.showHiddenSystemFiles,
                            onCheckedChange = onShowHiddenChange,
                            testTag = "toggle_hidden_files",
                        )
                        MyFilesDivider(forceInset16 = true)
                        ToggleRow(
                            title = stringResource(R.string.settings_show_cloud),
                            checked = settings.showCloudFilesInCategories,
                            onCheckedChange = onShowCloudChange,
                            testTag = "toggle_cloud_files",
                        )
                        if (hasStorageAccess) {
                            MyFilesDivider(forceInset16 = true)
                            SettingsRow(
                                title = stringResource(R.string.settings_clear_storage),
                                onClick = onClearStorageClick,
                                testTag = "settings_clear_storage_row",
                            )
                        }
                    }
                }
            }

            // Separate single-row card: Edit home
            item(key = "edit_home") {
                SectionCard(cornerRadius = tokens.settingsCardCornerRadius) {
                    SettingsRow(
                        title = stringResource(R.string.settings_edit_home),
                        onClick = onEditHomeClick,
                        testTag = "settings_edit_home_row",
                    )
                }
            }

            // Section: Advanced
            item(key = "advanced") {
                Column {
                    SectionLabel(text = advancedLabel, useSettingsStyle = true)
                    SectionCard(cornerRadius = tokens.settingsCardCornerRadius) {
                        ToggleRow(
                            title = stringResource(R.string.settings_in_app_viewer),
                            checked = settings.useInAppViewer,
                            onCheckedChange = onInAppViewerChange,
                            isTwoLine = true,
                            testTag = "toggle_in_app_viewer",
                        )
                        MyFilesDivider(forceInset16 = true)
                        ToggleRow(
                            title = stringResource(R.string.settings_select_pdf_text),
                            checked = settings.selectTextFromPdfImages,
                            onCheckedChange = onSelectPdfTextChange,
                            isTwoLine = true,
                            testTag = "toggle_pdf_text",
                        )
                    }
                }
            }

            // Section: Privacy
            item(key = "privacy") {
                Column {
                    SectionLabel(text = privacyLabel, useSettingsStyle = true)
                    SectionCard(cornerRadius = tokens.settingsCardCornerRadius) {
                        val permissionsTitle = stringResource(R.string.settings_permissions)
                        SettingsRow(
                            title = permissionsTitle,
                            subtitle = if (hasStorageAccess) "Folder or media access granted" else "Tap to grant access",
                            onClick = onPermissionsClick,
                            testTag = "settings_permissions_row",
                        )
                        MyFilesDivider(forceInset16 = true)
                        val customServiceTitle = stringResource(R.string.settings_customization_service)
                        SettingsRow(
                            title = customServiceTitle,
                            subtitle = if (settings.customizationServiceOn) {
                                stringResource(R.string.settings_on)
                            } else {
                                stringResource(R.string.settings_off)
                            },
                            onClick = {
                                onPlainRowClick(
                                    customServiceTitle,
                                    "Tailored file suggestions and storage tips are currently turned on.",
                                )
                            },
                            testTag = "settings_customization_row",
                        )
                    }
                }
            }

            // Separate card: About My Files + Contact us
            item(key = "about_contact") {
                SectionCard(cornerRadius = tokens.settingsCardCornerRadius) {
                    val aboutTitle = stringResource(R.string.settings_about)
                    SettingsRow(
                        title = aboutTitle,
                        onClick = {
                            onPlainRowClick(
                                aboutTitle,
                                "My Files version 1.0\nA clean, fast file manager with matching light and dark themes.",
                            )
                        },
                        testTag = "settings_about_row",
                    )
                    MyFilesDivider(forceInset16 = true)
                    val contactTitle = stringResource(R.string.settings_contact_us)
                    SettingsRow(
                        title = contactTitle,
                        onClick = {
                            onPlainRowClick(
                                contactTitle,
                                "Questions or feedback? Visit the Help Center or submit a diagnostics report.",
                            )
                        },
                        testTag = "settings_contact_row",
                    )
                }
            }

            // Section: Appearance (manual System / Light / Dark switch per PDF section 1)
            item(key = "appearance") {
                Column {
                    SectionLabel(text = appearanceLabel, useSettingsStyle = true)
                    SectionCard(cornerRadius = tokens.settingsCardCornerRadius) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Text(
                                text = "Theme",
                                color = tokens.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ThemeModeSelector(
                                currentMode = settings.themeMode,
                                onModeSelect = onThemeModeChange,
                            )
                        }
                    }
                }
            }
        }

        // Floating collapsing top bar with smooth vertical gradient scrim (matching Screenshot 7)
        val collapsedScrimBrush = remember(tokens.pageBackground) {
            Brush.verticalGradient(
                colors = listOf(
                    tokens.pageBackground.copy(alpha = 0.96f),
                    tokens.pageBackground.copy(alpha = 0.80f),
                    Color.Transparent,
                ),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .then(
                    if (isCollapsed) {
                        Modifier.background(collapsedScrimBrush)
                    } else {
                        Modifier.background(tokens.pageBackground)
                    },
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .align(Alignment.Center)
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FrostedBackButton(
                    onClick = onBack,
                    showCircleBackground = isCollapsed,
                    testTag = "settings_back_button",
                )
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedContent(
                    targetState = if (isCollapsed) collapsedTitle else "",
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "settings_collapsed_title",
                ) { titleText ->
                    Text(
                        text = titleText,
                        color = tokens.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.25).sp,
                        modifier = Modifier.testTag("settings_collapsed_bar_title"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeModeSelector(
    currentMode: ThemeMode,
    onModeSelect: (ThemeMode) -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val options = listOf(
        ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system),
        ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
        ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(tokens.pillFill)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (mode, label) ->
            val selected = currentMode == mode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) tokens.cardSurface else tokens.pillFill)
                    .clickable { onModeSelect(mode) }
                    .testTag("theme_mode_${mode.name.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (selected) tokens.accent else tokens.textSecondary,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}
