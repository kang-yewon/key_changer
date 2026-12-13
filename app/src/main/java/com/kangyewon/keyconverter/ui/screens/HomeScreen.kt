package com.kangyewon.keyconverter.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.kangyewon.keyconverter.model.KeySelectionTarget
import com.kangyewon.keyconverter.model.KeyTransposer
import com.kangyewon.keyconverter.model.NotationMode
import com.kangyewon.keyconverter.ui.components.KeyWheel
import com.kangyewon.keyconverter.ui.theme.BgDark
import com.kangyewon.keyconverter.ui.theme.SourceBlue
import com.kangyewon.keyconverter.ui.theme.SurfaceDark
import com.kangyewon.keyconverter.ui.theme.SurfaceElevated
import com.kangyewon.keyconverter.ui.theme.TargetCyan
import com.kangyewon.keyconverter.ui.theme.TextPrimary
import com.kangyewon.keyconverter.ui.theme.TextSecondary
import com.kangyewon.keyconverter.ui.theme.WheelDivider

@Composable
fun HomeScreen(
    sourceIndex: Int,
    targetIndex: Int,
    activeTarget: KeySelectionTarget,
    innerRotationDegrees: Float,
    notationMode: NotationMode,
    onSelectActiveTarget: (KeySelectionTarget) -> Unit,
    onOuterKeySelected: (Int) -> Unit,
    onInnerWheelRotateBy: (Float) -> Unit,
    onInnerWheelDragEnd: () -> Unit,
    onConvertClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Top right: Settings button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "설정",
                    tint = TextSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // 2. Center: Concentric Wheels
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val wheelSize = min(maxWidth, maxHeight)
            KeyWheel(
                sourceIndex = sourceIndex,
                targetIndex = targetIndex,
                innerRotationDegrees = innerRotationDegrees,
                notationMode = notationMode,
                onOuterKeySelected = onOuterKeySelected,
                onInnerWheelRotateBy = onInnerWheelRotateBy,
                onInnerWheelDragEnd = onInnerWheelDragEnd,
                modifier = Modifier.size(wheelSize)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Key Input Area: [ C ] → [ G ]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeyBox(
                label = KeyTransposer.labelFor(sourceIndex, notationMode),
                isActive = activeTarget == KeySelectionTarget.SOURCE,
                accentColor = SourceBlue,
                onClick = { onSelectActiveTarget(KeySelectionTarget.SOURCE) },
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "→",
                color = TextSecondary,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            KeyBox(
                label = KeyTransposer.labelFor(targetIndex, notationMode),
                isActive = activeTarget == KeySelectionTarget.TARGET,
                accentColor = TargetCyan,
                onClick = { onSelectActiveTarget(KeySelectionTarget.TARGET) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Bottom: Convert Button
        Button(
            onClick = onConvertClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SourceBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = "변환",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun KeyBox(
    label: String,
    isActive: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val backgroundColor = if (isActive) SurfaceElevated else SurfaceDark
    val borderColor = if (isActive) accentColor else WheelDivider
    val borderWidth = if (isActive) 2.5.dp else 1.dp

    Box(
        modifier = modifier
            .height(68.dp)
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isActive) Color.White else TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
