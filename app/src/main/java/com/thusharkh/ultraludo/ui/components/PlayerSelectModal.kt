package com.thusharkh.ultraludo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.thusharkh.ultraludo.ui.theme.BackgroundDark
import com.thusharkh.ultraludo.ui.theme.BorderGlass
import com.thusharkh.ultraludo.ui.theme.BorderGold
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.LudoBlue
import com.thusharkh.ultraludo.ui.theme.LudoGreen
import com.thusharkh.ultraludo.ui.theme.LudoRed
import com.thusharkh.ultraludo.ui.theme.LudoYellow
import com.thusharkh.ultraludo.ui.theme.SurfaceDark
import com.thusharkh.ultraludo.ui.theme.SurfaceDarkElevated
import com.thusharkh.ultraludo.ui.theme.TextMuted
import com.thusharkh.ultraludo.ui.theme.TextPrimary
import com.thusharkh.ultraludo.ui.theme.TextSecondary

@Composable
fun PlayerSelectModal(
    isVsComputer: Boolean,
    onDismiss: () -> Unit,
    onStartMatch: (playerCount: Int, vsComputer: Boolean, playerNames: List<String>) -> Unit
) {
    var selectedPlayerCount by remember { mutableStateOf(4) }
    var p1Name by remember { mutableStateOf("Player 1 (Red)") }
    var p2Name by remember { mutableStateOf(if (isVsComputer) "Bot Green" else "Player 2 (Green)") }
    var p3Name by remember { mutableStateOf(if (isVsComputer) "Bot Yellow" else "Player 3 (Yellow)") }
    var p4Name by remember { mutableStateOf(if (isVsComputer) "Bot Blue" else "Player 4 (Blue)") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(SurfaceDark)
                .border(1.5.dp, BorderGold.copy(alpha = 0.6f), RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isVsComputer) "PLAY VS COMPUTER" else "LOCAL MULTIPLAYER",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldLight,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select number of players",
                    fontSize = 13.sp,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Player count selector pills (2, 3, 4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(2, 3, 4).forEach { count ->
                        val isSelected = selectedPlayerCount == count
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) {
                                        Brush.linearGradient(listOf(GoldPrimary, GoldDark))
                                    } else {
                                        Brush.linearGradient(listOf(SurfaceDarkElevated, Color(0xFF1E283F)))
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) GoldLight else BorderGlass,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedPlayerCount = count }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$count Players",
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) BackgroundDark else TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Active player colors preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val colors = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue).take(selectedPlayerCount)
                    colors.forEachIndexed { index, color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(2.dp, Color.White, CircleShape)
                        )
                        if (index < colors.size - 1) {
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceDarkElevated
                        )
                    ) {
                        Text(
                            text = "Cancel",
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            val names = listOf(p1Name, p2Name, p3Name, p4Name).take(selectedPlayerCount)
                            onStartMatch(selectedPlayerCount, isVsComputer, names)
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary
                        )
                    ) {
                        Text(
                            text = "START MATCH",
                            color = BackgroundDark,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}
