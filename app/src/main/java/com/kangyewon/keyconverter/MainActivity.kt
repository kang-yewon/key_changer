package com.kangyewon.keyconverter

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.kangyewon.keyconverter.model.KeySelectionTarget
import com.kangyewon.keyconverter.model.KeyTransposer
import com.kangyewon.keyconverter.model.NotationMode
import com.kangyewon.keyconverter.ui.screens.HomeScreen
import com.kangyewon.keyconverter.ui.screens.SettingsScreen
import com.kangyewon.keyconverter.ui.theme.KeyConverterTheme

private const val PREFS_NAME = "key_converter_prefs"
private const val KEY_NOTATION = "notation_mode"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            KeyConverterTheme {
                KeyConverterApp()
            }
        }
    }
}

private enum class AppScreen {
    HOME,
    SETTINGS
}

@Composable
private fun KeyConverterApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.HOME) }
    var notationMode by rememberSaveable {
        val saved = prefs.getString(KEY_NOTATION, NotationMode.SHARP.name)
        val initial = if (saved == NotationMode.FLAT.name) NotationMode.FLAT else NotationMode.SHARP
        mutableStateOf(initial)
    }
    var sourceIndex by rememberSaveable { mutableIntStateOf(KeyTransposer.DEFAULT_SOURCE_INDEX) }
    var targetIndex by rememberSaveable { mutableIntStateOf(KeyTransposer.DEFAULT_TARGET_INDEX) }
    var activeTarget by rememberSaveable { mutableStateOf(KeySelectionTarget.SOURCE) }
    var innerRotationDegrees by rememberSaveable { mutableFloatStateOf(0f) }

    when (currentScreen) {
        AppScreen.HOME -> {
            HomeScreen(
                sourceIndex = sourceIndex,
                targetIndex = targetIndex,
                activeTarget = activeTarget,
                innerRotationDegrees = innerRotationDegrees,
                notationMode = notationMode,
                onSelectActiveTarget = { activeTarget = it },
                onOuterKeySelected = { tappedIndex ->
                    when (activeTarget) {
                        KeySelectionTarget.SOURCE -> sourceIndex = tappedIndex
                        KeySelectionTarget.TARGET -> targetIndex = tappedIndex
                    }
                },
                onInnerWheelRotateBy = { deltaDegrees ->
                    innerRotationDegrees = KeyTransposer.normalizeAngle(
                        innerRotationDegrees + deltaDegrees
                    )
                },
                onInnerWheelDragEnd = {
                    val snappedSteps = KeyTransposer.snapAngleToSector(innerRotationDegrees)
                    innerRotationDegrees = snappedSteps * KeyTransposer.SECTOR_DEGREES
                    targetIndex = KeyTransposer.normalizeIndex(sourceIndex + snappedSteps)
                },
                onConvertClick = {
                    innerRotationDegrees = KeyTransposer.calculateRotationAngle(
                        sourceIndex = sourceIndex,
                        targetIndex = targetIndex
                    )
                },
                onSettingsClick = { currentScreen = AppScreen.SETTINGS }
            )
        }

        AppScreen.SETTINGS -> {
            BackHandler {
                currentScreen = AppScreen.HOME
            }
            SettingsScreen(
                notationMode = notationMode,
                onNotationChange = { newMode ->
                    notationMode = newMode
                    prefs.edit().putString(KEY_NOTATION, newMode.name).apply()
                },
                onBackClick = { currentScreen = AppScreen.HOME }
            )
        }
    }
}
