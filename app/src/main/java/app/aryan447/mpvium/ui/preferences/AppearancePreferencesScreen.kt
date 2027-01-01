package app.aryan447.mpvium.ui.preferences

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Opacity
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.WrapText
import kotlin.math.roundToInt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import app.aryan447.mpvium.ui.utils.LocalIsTv
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import app.aryan447.mpvium.R
import app.aryan447.mpvium.preferences.AppearancePreferences
import app.aryan447.mpvium.preferences.BannerScrollAnimation
import app.aryan447.mpvium.preferences.BottomNavLabels
import app.aryan447.mpvium.preferences.EpisodeRatingSource
import app.aryan447.mpvium.preferences.HomeSection
import app.aryan447.mpvium.preferences.BrowserPreferences
import app.aryan447.mpvium.preferences.GesturePreferences
import app.aryan447.mpvium.preferences.SubtitlesPreferences
import app.aryan447.mpvium.preferences.preference.collectAsState
import app.aryan447.mpvium.presentation.Screen
import app.aryan447.mpvium.presentation.components.ExpressiveChoiceRow
import app.aryan447.mpvium.ui.browser.MainTab
import app.aryan447.mpvium.ui.preferences.components.AppIconPicker
import app.aryan447.mpvium.ui.preferences.components.ThemePicker
import app.aryan447.mpvium.ui.theme.AppTheme
import app.aryan447.mpvium.ui.theme.DarkMode
import app.aryan447.mpvium.ui.theme.JetBrainsMonoFontFamily
import app.aryan447.mpvium.ui.theme.spacing
import app.aryan447.mpvium.ui.utils.LocalBackStack
import app.aryan447.mpvium.utils.media.CustomFontEntry
import app.aryan447.mpvium.utils.media.copyFontsFromDirectory
import app.aryan447.mpvium.utils.media.createFontFamilyFromFile
import app.aryan447.mpvium.utils.media.loadCustomFontEntries
import com.github.k1rakishou.fsaf.FileManager
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import me.zhanghai.compose.preference.ProvidePreferenceLocals
import me.zhanghai.compose.preference.SliderPreference
import me.zhanghai.compose.preference.TextFieldPreference
import org.koin.compose.koinInject

@Serializable
object AppearancePreferencesScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val isTv = LocalIsTv.current
        val preferences = koinInject<AppearancePreferences>()
        val browserPreferences = koinInject<BrowserPreferences>()
        val gesturePreferences = koinInject<GesturePreferences>()
        val subtitlesPreferences = koinInject<SubtitlesPreferences>()
        val fileManager = koinInject<FileManager>()
        val context = LocalContext.current
        val systemDarkTheme = isSystemInDarkTheme()
        val fontsFolder by subtitlesPreferences.fontsFolder.collectAsState()
        val appFont by preferences.appFont.collectAsState()
        var customFontEntries by remember { mutableStateOf<List<CustomFontEntry>>(emptyList()) }
        var fontFamiliesByName by remember { mutableStateOf<Map<String, FontFamily>>(emptyMap()) }
        LaunchedEffect(fontsFolder) {
            var entries = loadCustomFontEntries(context)
            if (entries.isEmpty() && fontsFolder.isNotBlank()) {
                withContext(Dispatchers.IO) {
                    copyFontsFromDirectory(context, fileManager, fontsFolder)
                }
                entries = loadCustomFontEntries(context)
            }
            val loadedFamilies = withContext(Dispatchers.IO) {
                entries.mapNotNull { entry ->
                    createFontFamilyFromFile(entry.file)?.let { entry.familyName to it }
                }.toMap()
            }
            customFontEntries = entries
            fontFamiliesByName = loadedFamilies
        }

        val darkMode by preferences.darkMode.collectAsState()
        val darkModeLabels = DarkMode.entries.associateWith { stringResource(it.titleRes) }
        val appTheme by preferences.appTheme.collectAsState()
        val appIcon by preferences.appIcon.collectAsState()
        val customThemes by preferences.customThemes.collectAsState()
        val selectedCustomThemeId by preferences.selectedCustomThemeId.collectAsState()
        val haptic = LocalHapticFeedback.current
        val backstack = LocalBackStack.current

        val unifiedTitlesTab by preferences.unifiedTitlesTab.collectAsState()
        val bottomNavTabs by preferences.bottomNavTabs.collectAsState()
        val tabsToShow = remember(unifiedTitlesTab) {
            if (unifiedTitlesTab) {
                listOf(
                    MainTab.HOME,
                    MainTab.TITLES,
                    MainTab.FOLDERS,
                    MainTab.LIBRARY,
                    MainTab.PLAYLISTS,
                    MainTab.AUDIO,
                )
            } else {
                listOf(
                    MainTab.HOME,
                    MainTab.SHOWS,
                    MainTab.MOVIES,
                    MainTab.FOLDERS,
                    MainTab.LIBRARY,
                    MainTab.PLAYLISTS,
                    MainTab.AUDIO,
                )
            }
        }

        // Determine if we're in dark mode for theme preview
        val isDarkMode = when (darkMode) {
            DarkMode.Dark -> true
            DarkMode.Light -> false
            DarkMode.System -> systemDarkTheme
        }

        val listState = rememberLazyListState()
        val highlightState = rememberSettingsHighlightState(
            screen = AppearancePreferencesScreen,
            listState = listState,
            keyToIndex = mapOf(
                "appearance.theme" to 1,
                "appearance.app_icon" to 1,
                "appearance.app_font" to 1,
                "appearance.amoled" to 1,
                "appearance.pill_nav" to 1,
                "appearance.compact_nav" to 1,
                "appearance.bottom_nav_labels" to 1,
                "appearance.bottom_nav_tabs" to 3,
                "appearance.unified_titles_tab" to 3,
                "appearance.compact_folders" to 5,
                "appearance.unlimited_name_lines" to 5,
                "appearance.show_unplayed_old_video_label" to 5,
                "appearance.unplayed_old_video_days" to 5,
                "appearance.auto_scroll" to 5,
                "appearance.tap_thumbnail_to_select" to 5,
                "appearance.show_network_thumbnails" to 5,
                "appearance.show_poster_ratings" to 5,
                "appearance.spoiler_free_show_mode" to 5,
                "appearance.motion_preview" to 5,
                "appearance.show_featured_hero" to 7,
                "appearance.home_sections" to 7,
            ),
        )

        Scaffold(
            topBar = {
                SettingsTopBar(title = stringResource(R.string.pref_appearance_title))
            },
        ) { padding ->
            ProvidePreferenceLocals {
                LazyColumn(
                    state = listState,
                    modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                ) {
                    item {
                        PreferenceSectionHeader(
                            title = stringResource(id = R.string.pref_appearance_category_theme),
                            count = 7,
                        )
                    }

                    item {
                        PreferenceCard {
                            Column(
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .settingsHighlightTarget(highlightState, "appearance.theme"),
                            ) {
                                // Dark mode selector
                                ExpressiveChoiceRow(
                                    options = DarkMode.entries,
                                    selected = darkMode,
                                    labelOf = { darkModeLabels.getValue(it) },
                                    onSelect = { preferences.darkMode.set(it) },
                                    equalWidth = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(MaterialTheme.spacing.medium),
                                )
                            }

                            PreferenceDivider()

                            // AMOLED mode state - need it before theme picker
                            val amoledMode by preferences.amoledMode.collectAsState()

                            // Theme picker - Aniyomi style
                            ThemePicker(
                                currentTheme = appTheme,
                                isDarkMode = isDarkMode,
                                onThemeSelected = { preferences.selectTheme(it) },
                                customThemes = customThemes,
                                selectedCustomThemeId = selectedCustomThemeId,
                                onCustomThemeSelected = { preferences.selectCustomTheme(it) },
                                onCreateTheme = { backstack.add(MyCanvasScreen()) },
                                onEditCustomTheme = { backstack.add(MyCanvasScreen(themeId = it.id)) },
                                onDeleteCustomTheme = { preferences.deleteCustomTheme(it.id) },
                                modifier = Modifier.padding(vertical = 8.dp),
                            )

                            PreferenceDivider()

                            // App icon switcher
                            AppIconPicker(
                                currentIcon = appIcon,
                                onIconSelected = { preferences.appIcon.set(it) },
                                modifier = Modifier
                                    .settingsHighlightTarget(highlightState, "appearance.app_icon")
                                    .padding(vertical = 8.dp),
                            )

                            PreferenceDivider()

                            // App font picker (applies everywhere except subtitles)
                            val jetbrainsLabel = stringResource(id = R.string.pref_appearance_app_font_jetbrains)
                            val systemFontLabel = stringResource(id = R.string.pref_appearance_app_font_system)
                            val fontOptions = remember(customFontEntries) {
                                listOf("", "system") + customFontEntries.map { it.familyName }
                            }
                            val effectiveAppFont = if (appFont in fontOptions) appFont else ""
                            ExpressiveListPreference(
                                value = effectiveAppFont,
                                onValueChange = preferences.appFont::set,
                                values = fontOptions,
                                valueToText = { key ->
                                    val label = when (key) {
                                        "" -> jetbrainsLabel
                                        "system" -> systemFontLabel
                                        else -> key
                                    }
                                    val previewFont = when (key) {
                                        "" -> JetBrainsMonoFontFamily
                                        "system" -> FontFamily.Default
                                        else -> fontFamiliesByName[key]
                                    }
                                    buildAnnotatedString {
                                        if (previewFont != null) {
                                            withStyle(SpanStyle(fontFamily = previewFont)) {
                                                append(label)
                                            }
                                        } else {
                                            append(label)
                                        }
                                    }
                                },
                                title = { Text(text = stringResource(id = R.string.pref_appearance_app_font_title)) },
                                summary = {
                                    val activeName = when (effectiveAppFont) {
                                        "" -> jetbrainsLabel
                                        "system" -> systemFontLabel
                                        else -> effectiveAppFont
                                    }
                                    val displayText = if (customFontEntries.isEmpty()) {
                                        stringResource(id = R.string.pref_appearance_app_font_hint, activeName)
                                    } else {
                                        activeName
                                    }
                                    val previewFont = when (effectiveAppFont) {
                                        "" -> JetBrainsMonoFontFamily
                                        "system" -> FontFamily.Default
                                        else -> fontFamiliesByName[effectiveAppFont]
                                    }
                                    Text(
                                        text = displayText,
                                        fontFamily = previewFont,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.TextFields) },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.app_font"),
                            )

                            PreferenceDivider()

                            // AMOLED mode toggle
                            HapticSwitchPreference(
                                value = amoledMode,
                                onValueChange = { newValue ->
                                    preferences.amoledMode.set(newValue)
                                },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.DarkMode) },
                                title = { Text(text = stringResource(id = R.string.pref_appearance_amoled_mode_title)) },
                                summary = {
                                    Text(
                                        text = if (appTheme == AppTheme.Glass) {
                                            stringResource(id = R.string.pref_appearance_amoled_mode_summary) + " (not used by Glass)"
                                        } else {
                                            stringResource(id = R.string.pref_appearance_amoled_mode_summary)
                                        },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.amoled"),
                                enabled = darkMode != DarkMode.Light && appTheme != AppTheme.Glass
                            )

                            if (!isTv) {
                                PreferenceDivider()

                                // Floating pill navigation bar toggle
                                val pillNavigationBar by preferences.pillNavigationBar.collectAsState()
                                HapticSwitchPreference(
                                    value = pillNavigationBar,
                                    onValueChange = { newValue ->
                                        preferences.pillNavigationBar.set(newValue)
                                    },
                                    icon = { PreferenceRowIcon(icon = Icons.Outlined.Smartphone) },
                                    title = { Text(text = stringResource(id = R.string.pref_appearance_pill_nav_title)) },
                                    summary = {
                                        Text(
                                            text = stringResource(id = R.string.pref_appearance_pill_nav_summary),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                    modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.pill_nav"),
                                )

                                PreferenceDivider()

                                // Compact navigation bar toggle
                                val compactNavigationBar by preferences.compactNavigationBar.collectAsState()
                                HapticSwitchPreference(
                                    value = compactNavigationBar,
                                    onValueChange = { newValue ->
                                        preferences.compactNavigationBar.set(newValue)
                                    },
                                    icon = { PreferenceRowIcon(icon = Icons.Outlined.Smartphone) },
                                    title = { Text(text = stringResource(id = R.string.pref_appearance_compact_nav_title)) },
                                    summary = {
                                        Text(
                                            text = stringResource(id = R.string.pref_appearance_compact_nav_summary),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                    modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.compact_nav"),
                                )

                                PreferenceDivider()

                                // Bottom navigation tab labels mode
                                val bottomNavLabels by preferences.bottomNavLabels.collectAsState()
                                ExpressiveListPreference(
                                    value = bottomNavLabels,
                                    onValueChange = preferences.bottomNavLabels::set,
                                    values = BottomNavLabels.entries,
                                    valueToText = { AnnotatedString(stringResource(it.titleRes)) },
                                    icon = { PreferenceRowIcon(icon = Icons.Outlined.TextFields) },
                                    title = { Text(text = stringResource(id = R.string.pref_appearance_bottom_nav_labels_title)) },
                                    summary = {
                                        Text(
                                            text = stringResource(id = bottomNavLabels.titleRes),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                    modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.bottom_nav_labels"),
                                )
                            }
                        }
                    }

                    item {
                        PreferenceSectionHeader(
                            title = stringResource(id = R.string.pref_appearance_category_seekbar),
                            count = 1,
                        )
                    }

                    item {
                        PreferenceCard {
                            val chaptersInSeekbar by preferences.chaptersInSeekbar.collectAsState()
                            HapticSwitchPreference(
                                value = chaptersInSeekbar,
                                onValueChange = { preferences.chaptersInSeekbar.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Bookmarks) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_chapters_in_seekbar_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_chapters_in_seekbar_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                            )
                        }
                    }

                    item {
                        PreferenceSectionHeader(
                            title = stringResource(id = R.string.pref_appearance_category_bottom_nav),
                            count = tabsToShow.size + 1,
                        )
                    }

                    item {
                        PreferenceCard(
                            modifier = Modifier.settingsHighlightTarget(
                                state = highlightState,
                                key = "appearance.bottom_nav_tabs",
                                isCard = true,
                            ),
                        ) {
                            Text(
                                text = stringResource(id = R.string.pref_appearance_bottom_nav_tabs_summary),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                            HapticSwitchPreference(
                                value = unifiedTitlesTab,
                                onValueChange = { enabled ->
                                    preferences.unifiedTitlesTab.set(enabled)
                                    val current = preferences.bottomNavTabs.get()
                                    val updated = if (enabled) {
                                        (current - "SHOWS" - "MOVIES") + "TITLES"
                                    } else {
                                        (current - "TITLES") + setOf("SHOWS", "MOVIES")
                                    }
                                    if (updated.isNotEmpty()) {
                                        preferences.bottomNavTabs.set(updated)
                                    }
                                },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Movie) },
                                title = { Text(text = stringResource(id = R.string.pref_appearance_unified_titles_tab_title)) },
                                summary = { Text(text = stringResource(id = R.string.pref_appearance_unified_titles_tab_summary)) },
                            )
                            PreferenceDivider()
                            tabsToShow.forEachIndexed { tabIndex, tab ->
                                val isEnabled = tab.key in bottomNavTabs
                                // Keep at least one tab: disable turning off the last one.
                                val canToggle = isEnabled && bottomNavTabs.size > 1 || !isEnabled
                                HapticSwitchPreference(
                                    value = isEnabled,
                                    onValueChange = { checked ->
                                        val updated =
                                            if (checked) bottomNavTabs + tab.key
                                            else bottomNavTabs - tab.key
                                        if (updated.isNotEmpty()) {
                                            preferences.bottomNavTabs.set(updated)
                                        }
                                    },
                                    icon = { PreferenceRowIcon(icon = tab.icon) },
                                    title = { Text(text = stringResource(tab.labelRes)) },
                                    enabled = canToggle,
                                )
                                if (tabIndex < tabsToShow.size - 1) {
                                    PreferenceDivider()
                                }
                            }
                        }
                    }

                    item {
                        PreferenceSectionHeader(
                            title = stringResource(id = R.string.pref_appearance_category_file_browser),
                            count = 8,
                        )
                    }

                    item {
                        PreferenceCard {
                            val compactFolders by browserPreferences.compactFolders.collectAsState()
                            HapticSwitchPreference(
                                value = compactFolders,
                                onValueChange = { browserPreferences.compactFolders.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Folder) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_compact_folders_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_compact_folders_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.compact_folders"),
                            )

                            PreferenceDivider()

                            val unlimitedNameLines by preferences.unlimitedNameLines.collectAsState()
                            HapticSwitchPreference(
                                value = unlimitedNameLines,
                                onValueChange = { preferences.unlimitedNameLines.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.WrapText) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_unlimited_name_lines_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_unlimited_name_lines_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.unlimited_name_lines"),
                            )

                            PreferenceDivider()

                            val showUnplayedOldVideoLabel by preferences.showUnplayedOldVideoLabel.collectAsState()
                            HapticSwitchPreference(
                                value = showUnplayedOldVideoLabel,
                                onValueChange = { preferences.showUnplayedOldVideoLabel.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.NewReleases) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_unplayed_old_video_label_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_unplayed_old_video_label_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.show_unplayed_old_video_label"),
                            )

                            PreferenceDivider()

                            val unplayedOldVideoDays by preferences.unplayedOldVideoDays.collectAsState()
                            SliderPreference(
                                value = unplayedOldVideoDays.toFloat(),
                                onValueChange = { preferences.unplayedOldVideoDays.set(it.roundToInt()) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Schedule) },
                                title = { Text(text = stringResource(id = R.string.pref_appearance_unplayed_old_video_days_title)) },
                                valueRange = 1f..30f,
                                summary = {
                                    Text(
                                        text = stringResource(
                                            id = R.string.pref_appearance_unplayed_old_video_days_summary,
                                            unplayedOldVideoDays,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                onSliderValueChange = { preferences.unplayedOldVideoDays.set(it.roundToInt()) },
                                sliderValue = unplayedOldVideoDays.toFloat(),
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.unplayed_old_video_days"),
                                enabled = showUnplayedOldVideoLabel
                            )

                            PreferenceDivider()

                            val autoScrollToLastPlayed by browserPreferences.autoScrollToLastPlayed.collectAsState()
                            HapticSwitchPreference(
                                value = autoScrollToLastPlayed,
                                onValueChange = { browserPreferences.autoScrollToLastPlayed.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.ArrowDownward) },
                                title = {
                                    Text(text = stringResource(R.string.pref_appearance_auto_scroll_title))
                                },
                                summary = {
                                    Text(
                                        text = stringResource(R.string.pref_appearance_auto_scroll_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.auto_scroll"),
                            )

                            PreferenceDivider()

                            val watchedThreshold by browserPreferences.watchedThreshold.collectAsState()
                            SliderPreference(
                                value = watchedThreshold.toFloat(),
                                onValueChange = { browserPreferences.watchedThreshold.set(it.roundToInt()) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.CheckCircle) },
                                sliderValue = watchedThreshold.toFloat(),
                                onSliderValueChange = { browserPreferences.watchedThreshold.set(it.roundToInt()) },
                                title = { Text(text = stringResource(id = R.string.pref_appearance_watched_threshold_title)) },
                                valueRange = 50f..100f,
                                valueSteps = 9,
                                summary = {
                                    Text(
                                        text = stringResource(
                                            id = R.string.pref_appearance_watched_threshold_summary,
                                            watchedThreshold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                            )

                            if (!isTv) {
                                PreferenceDivider()

                                val tapThumbnailToSelect by gesturePreferences.tapThumbnailToSelect.collectAsState()
                                HapticSwitchPreference(
                                    value = tapThumbnailToSelect,
                                    onValueChange = { gesturePreferences.tapThumbnailToSelect.set(it) },
                                    icon = { PreferenceRowIcon(icon = Icons.Outlined.TouchApp) },
                                    title = {
                                        Text(
                                            text = stringResource(id = R.string.pref_gesture_tap_thumbnail_to_select_title),
                                        )
                                    },
                                    summary = {
                                        Text(
                                            text = stringResource(id = R.string.pref_gesture_tap_thumbnail_to_select_summary),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                    modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.tap_thumbnail_to_select"),
                                )
                            }

                            PreferenceDivider()

                            val showNetworkThumbnails by preferences.showNetworkThumbnails.collectAsState()
                            HapticSwitchPreference(
                                value = showNetworkThumbnails,
                                onValueChange = { preferences.showNetworkThumbnails.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Cloud) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_network_thumbnails_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_network_thumbnails_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.show_network_thumbnails"),
                            )

                            PreferenceDivider()

                            val showDetailPoster by preferences.showDetailPoster.collectAsState()
                            HapticSwitchPreference(
                                value = showDetailPoster,
                                onValueChange = { preferences.showDetailPoster.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Movie) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_detail_poster_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_detail_poster_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.show_detail_poster"),
                            )

                            PreferenceDivider()

                            val showPosterRatings by preferences.showPosterRatings.collectAsState()
                            HapticSwitchPreference(
                                value = showPosterRatings,
                                onValueChange = { preferences.showPosterRatings.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Filled.Star) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_poster_ratings_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_show_poster_ratings_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.show_poster_ratings"),
                            )

                            PreferenceDivider()

                            val ratingSource by preferences.ratingSource.collectAsState()
                            ExpressiveListPreference(
                                value = ratingSource,
                                onValueChange = { preferences.ratingSource.set(it) },
                                values = EpisodeRatingSource.entries,
                                valueToText = { AnnotatedString(it.title) },
                                icon = { PreferenceRowIcon(icon = Icons.Filled.Star) },
                                title = {
                                    Text(text = stringResource(id = R.string.pref_appearance_rating_source_title))
                                },
                                summary = {
                                    Text(
                                        text = ratingSource.title,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.rating_source"),
                            )

                            PreferenceDivider()

                            val omdbApiKey by preferences.omdbApiKey.collectAsState()
                            TextFieldPreference(
                                value = omdbApiKey,
                                onValueChange = { preferences.omdbApiKey.set(it.trim()) },
                                title = { Text(stringResource(id = R.string.pref_appearance_omdb_api_key_title)) },
                                summary = {
                                    Text(
                                        text = if (omdbApiKey.isBlank()) {
                                            stringResource(id = R.string.pref_appearance_omdb_api_key_summary)
                                        } else {
                                            "Key set (${omdbApiKey.take(4)}****)"
                                        },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                textToValue = { it },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.VpnKey) },
                                textField = { value, onValueChange, _ ->
                                    TextField(
                                        value = value,
                                        onValueChange = onValueChange,
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text(stringResource(id = R.string.pref_appearance_omdb_api_key_placeholder)) },
                                        singleLine = true,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.omdb_api_key"),
                            )

                            PreferenceDivider()

                            val seriesGraphApiKey by preferences.seriesGraphApiKey.collectAsState()
                            TextFieldPreference(
                                value = seriesGraphApiKey,
                                onValueChange = { preferences.seriesGraphApiKey.set(it.trim()) },
                                title = { Text(stringResource(id = R.string.pref_appearance_series_graph_api_key_title)) },
                                summary = {
                                    Text(
                                        text = if (seriesGraphApiKey.isBlank()) {
                                            stringResource(id = R.string.pref_appearance_series_graph_api_key_summary)
                                        } else {
                                            "Key set (${seriesGraphApiKey.take(4)}****)"
                                        },
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                textToValue = { it },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.VpnKey) },
                                textField = { value, onValueChange, _ ->
                                    TextField(
                                        value = value,
                                        onValueChange = onValueChange,
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text(stringResource(id = R.string.pref_appearance_series_graph_api_key_placeholder)) },
                                        singleLine = true,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.series_graph_api_key"),
                            )

                            PreferenceDivider()

                            val spoilerFreeShowMode by preferences.spoilerFreeShowMode.collectAsState()
                            HapticSwitchPreference(
                                value = spoilerFreeShowMode,
                                onValueChange = { preferences.spoilerFreeShowMode.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Filled.VisibilityOff) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_spoiler_free_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_spoiler_free_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.spoiler_free_show_mode"),
                            )

                            PreferenceDivider()

                            val motionPreviewEnabled by preferences.motionPreviewEnabled.collectAsState()
                            HapticSwitchPreference(
                                value = motionPreviewEnabled,
                                onValueChange = { preferences.motionPreviewEnabled.set(it) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.VideoLibrary) },
                                title = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_motion_preview_title),
                                    )
                                },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_motion_preview_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.motion_preview"),
                            )
                        }
                    }

                    item {
                        PreferenceSectionHeader(
                            title = stringResource(id = R.string.pref_appearance_category_home),
                            count = HomeSection.entries.size,
                        )
                    }

                    item {
                        PreferenceCard(
                            modifier = Modifier.settingsHighlightTarget(
                                state = highlightState,
                                key = "appearance.home_sections",
                                isCard = true,
                            ),
                        ) {
                            val bannerScrollAnimation by preferences.bannerScrollAnimation.collectAsState()
                            ExpressiveListPreference(
                                value = bannerScrollAnimation,
                                onValueChange = preferences.bannerScrollAnimation::set,
                                values = BannerScrollAnimation.entries,
                                valueToText = { AnnotatedString(stringResource(it.titleRes)) },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Movie) },
                                title = { Text(text = stringResource(id = R.string.pref_appearance_banner_scroll_title)) },
                                summary = {
                                    Text(
                                        text = stringResource(id = bannerScrollAnimation.titleRes),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                modifier = Modifier.settingsHighlightTarget(highlightState, "appearance.banner_scroll_animation"),
                            )
                            PreferenceDivider()
                            val homeDoodleBackground by preferences.homeDoodleBackground.collectAsState()
                            HapticSwitchPreference(
                                modifier = Modifier.settingsHighlightTarget(
                                    state = highlightState,
                                    key = "appearance.home_doodle_background",
                                ),
                                value = homeDoodleBackground,
                                onValueChange = { preferences.homeDoodleBackground.set(it) },
                                title = { Text(stringResource(id = R.string.pref_appearance_home_doodle_title)) },
                                summary = {
                                    Text(
                                        text = stringResource(id = R.string.pref_appearance_home_doodle_summary),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                },
                                icon = { PreferenceRowIcon(icon = Icons.Outlined.Wallpaper) },
                            )
                            AnimatedVisibility(visible = homeDoodleBackground) {
                                Column {
                                    PreferenceDivider()
                                    val homeDoodleOpacity by preferences.homeDoodleOpacity.collectAsState()
                                    val clampedOpacity = homeDoodleOpacity.coerceIn(1, 100)
                                    var opacitySliderValue by remember(clampedOpacity) {
                                        mutableStateOf(clampedOpacity.toFloat())
                                    }
                                    SliderPreference(
                                        modifier = Modifier.settingsHighlightTarget(
                                            state = highlightState,
                                            key = "appearance.home_doodle_opacity",
                                        ),
                                        value = clampedOpacity.toFloat(),
                                        onValueChange = { raw ->
                                            val snapped = raw.roundToInt().coerceIn(1, 100)
                                            opacitySliderValue = snapped.toFloat()
                                            preferences.homeDoodleOpacity.set(snapped)
                                        },
                                        onSliderValueChange = { dragging ->
                                            opacitySliderValue = dragging.roundToInt().coerceIn(1, 100).toFloat()
                                        },
                                        sliderValue = opacitySliderValue,
                                        valueRange = 1f..100f,
                                        valueSteps = 0,
                                        icon = { PreferenceRowIcon(icon = Icons.Outlined.Opacity) },
                                        title = {
                                            Text(text = stringResource(id = R.string.pref_appearance_home_doodle_opacity_title))
                                        },
                                        summary = {
                                            Text(
                                                text = "${opacitySliderValue.roundToInt()}% · ${stringResource(id = R.string.pref_appearance_home_doodle_opacity_summary)}",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        },
                                    )
                                }
                            }
                            PreferenceDivider()
                            Text(
                                text = stringResource(id = R.string.pref_appearance_home_sections_summary),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            )
                            val orderRaw by preferences.homeSectionOrder.collectAsState()
                            val order = remember(orderRaw) { HomeSection.parseOrder(orderRaw) }
                            val showSpeedBinge by preferences.showSpeedBinge.collectAsState()
                            val showFeaturedHero by preferences.showFeaturedHero.collectAsState()
                            val showContinueWatching by preferences.showContinueWatching.collectAsState()
                            val showContinueListening by preferences.showContinueListening.collectAsState()
                            val showUpNext by preferences.showUpNext.collectAsState()
                            val showRecentlyAdded by preferences.showRecentlyAdded.collectAsState()
                            val showShowsSection by preferences.showShowsSection.collectAsState()
                            val showMoviesSection by preferences.showMoviesSection.collectAsState()
                            val showFoldersSection by preferences.showFoldersSection.collectAsState()
                            fun isVisible(section: HomeSection): Boolean = when (section) {
                                HomeSection.SPEED_BINGE -> showSpeedBinge
                                HomeSection.FEATURED -> showFeaturedHero
                                HomeSection.CONTINUE_WATCHING -> showContinueWatching
                                HomeSection.CONTINUE_LISTENING -> showContinueListening
                                HomeSection.UP_NEXT -> showUpNext
                                HomeSection.RECENTLY_ADDED -> showRecentlyAdded
                                HomeSection.SHOWS -> showShowsSection
                                HomeSection.MOVIES -> showMoviesSection
                                HomeSection.FOLDERS -> showFoldersSection
                            }
                            order.forEachIndexed { index, section ->
                                PreferenceDivider()
                                HomeSectionRow(
                                    title = section.title,
                                    icon = homeSectionIcon(section),
                                    visible = isVisible(section),
                                    onVisibleChange = { preferences.setHomeSectionVisible(section, it) },
                                    canMoveUp = index > 0,
                                    canMoveDown = index < order.lastIndex,
                                    onMoveUp = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        preferences.moveHomeSection(section, -1)
                                    },
                                    onMoveDown = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        preferences.moveHomeSection(section, 1)
                                    },
                                    modifier = when (section) {
                                        HomeSection.SPEED_BINGE -> Modifier.settingsHighlightTarget(highlightState, "appearance.show_speed_binge")
                                        HomeSection.FEATURED -> Modifier.settingsHighlightTarget(highlightState, "appearance.show_featured_hero")
                                        else -> Modifier
                                    },
                                )
                            }
                            PreferenceDivider()
                            TextButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    preferences.resetHomeSections()
                                },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            ) {
                                Text(text = stringResource(id = R.string.pref_layout_reset_default))
                            }
                        }
                    }

                }
            }
        }
    }
}

private fun homeSectionIcon(section: HomeSection): ImageVector =
    when (section) {
        HomeSection.SPEED_BINGE -> Icons.Filled.GridView
        HomeSection.FEATURED -> Icons.Outlined.Movie
        HomeSection.CONTINUE_WATCHING -> Icons.Outlined.History
        HomeSection.CONTINUE_LISTENING -> Icons.Outlined.Audiotrack
        HomeSection.UP_NEXT -> Icons.Outlined.SkipNext
        HomeSection.RECENTLY_ADDED -> Icons.Outlined.NewReleases
        HomeSection.SHOWS -> Icons.Outlined.Tv
        HomeSection.MOVIES -> Icons.Outlined.VideoLibrary
        HomeSection.FOLDERS -> Icons.Outlined.Folder
    }

@Composable
private fun HomeSectionRow(
    title: String,
    icon: ImageVector,
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PreferenceIconBox(icon = icon)
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onMoveUp, enabled = canMoveUp) {
            Icon(
                Icons.Filled.KeyboardArrowUp,
                contentDescription = stringResource(id = R.string.pref_appearance_home_section_move_up),
            )
        }
        IconButton(onClick = onMoveDown, enabled = canMoveDown) {
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(id = R.string.pref_appearance_home_section_move_down),
            )
        }
        Switch(
            checked = visible,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onVisibleChange(it)
            },
        )
    }
}
