package org.arkikeskus.launcher.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import org.arkikeskus.launcher.data.SettingsRepository
import org.arkikeskus.launcher.model.AppItem
import org.arkikeskus.launcher.model.LauncherSettings
import org.arkikeskus.launcher.ui.LongPressScale
import org.arkikeskus.launcher.ui.expressive.ExpressiveActionRow

/** Settings > Gestures: swipes, left-edge app and press timings. */
@Composable
internal fun GesturesRows(s: LauncherSettings, allApps: List<AppItem>, actions: SettingsActions) {
    val resources = LocalResources.current
    var showLeftSwipePicker by rememberSaveable { mutableStateOf(false) }

    SettingRow("G1") {
        SwitchRow(stringResource(R.string.settings_swipe_up_drawer), s.swipeUpForDrawer, actions::setSwipeUp)
    }
    SettingRow("G2") {
        SwitchRow(stringResource(R.string.settings_swipe_down_notif), s.swipeDownForNotifications, actions::setSwipeDown)
    }
    SettingRow("G3") {
        SwitchRow(
            stringResource(R.string.settings_folder_swipe_first_app),
            stringResource(R.string.settings_folder_swipe_first_app_desc),
            s.folderSwipeOpensFirstApp,
            actions::setFolderSwipeOpensFirstApp,
        )
    }

    val leftSwipeLabel = allApps.firstOrNull { it.key == s.leftSwipeAppKey }?.label
        ?: stringResource(R.string.settings_left_edge_none)

    SettingRow("G4") {
        ExpressiveActionRow(
            label = stringResource(R.string.settings_left_edge),
            description = leftSwipeLabel,
        ) { showLeftSwipePicker = true }
    }

    val systemLongPress = rememberSystemLongPressTimeout()

    SettingRow("G6") {
        ScaleSliderRow(
            label = stringResource(R.string.settings_long_press_delay),
            description = stringResource(R.string.settings_long_press_delay_desc),
            value = s.longPressScale,
            onValueChange = actions::setLongPressScale,
            valueRange = LongPressScale.MIN..LongPressScale.MAX,
            step = 0.1f,
            valueText = { resources.getString(R.string.settings_millis, (systemLongPress * it).roundToInt()) },
        )
    }

    SettingRow("G7") {
        ScaleSliderRow(
            label = stringResource(R.string.settings_icon_swipe_distance),
            description = stringResource(R.string.settings_icon_swipe_distance_desc),
            value = s.iconSwipeDistance,
            onValueChange = actions::setIconSwipeDistance,
            valueRange = SettingsRepository.MIN_ICON_SWIPE_DISTANCE..SettingsRepository.MAX_ICON_SWIPE_DISTANCE,
            step = 0.5f,
            valueText = { resources.getString(R.string.settings_percent, (it * 100).roundToInt()) },
        )
    }

    if (showLeftSwipePicker) {
        SingleAppPicker(
            apps = allApps,
            onPick = { key ->
                actions.setLeftSwipeAppKey(key)
                showLeftSwipePicker = false
            },
            onDismiss = { showLeftSwipePicker = false },
        )
    }
}
