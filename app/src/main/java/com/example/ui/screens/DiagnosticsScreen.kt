package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HookState
import com.example.data.ModuleHealthState
import com.example.ui.components.GlassSurface
import com.example.ui.components.TiltState
import com.example.viewmodel.ColorCCUiState
import com.example.viewmodel.ColorCCViewModel
import com.example.xposed.CrashGuard

@Composable
fun DiagnosticsScreen(
    state: ColorCCUiState,
    health: ModuleHealthState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassSurface(
                look = state.look,
                shape = CircleShape,
                tilt = tilt,
                cornerRadiusDp = 24.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = { viewModel.openSettings() },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("diagnostics_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = stringResource(R.string.label_diagnostics),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(Modifier.weight(1f))
            GlassSurface(
                look = state.look,
                shape = CircleShape,
                tilt = tilt,
                cornerRadiusDp = 24.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = { viewModel.refreshDiagnostics() },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("diagnostics_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_diagnostics),
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Module & ROM Status Hero Card
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(28.dp),
                tilt = tilt,
                accentTint = if (health.lsposedActive) Color(0xFF34C759) else Color(0xFF9E8CFF),
                isActive = health.lsposedActive,
                cornerRadiusDp = 28.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (health.lsposedActive) Icons.Rounded.CheckCircle else Icons.Rounded.HealthAndSafety,
                            contentDescription = null,
                            tint = if (health.lsposedActive) Color(0xFF5CE083) else Color(0xFFB3A6FF),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (health.lsposedActive) "LSPosed module active" else "Companion preview mode",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = if (health.lsposedActive) {
                                    "Hooked into System UI via safe reflection"
                                } else {
                                    "Enable ColorCC in LSPosed with System UI in scope"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }

                    DiagInfoLine("ROM", health.romFlavor.ifBlank { "Detecting..." })
                    DiagInfoLine("Android", "${health.androidRelease} (API ${health.sdkInt})")
                    DiagInfoLine("QS host", health.qsStack)
                    DiagInfoLine("Live blur", if (health.blurCapable) "Supported (RenderEffect)" else "Frosted fallback active")
                    DiagInfoLine("Shade layout", if (state.look.splitShadeEnabled) "Right-edge QS pulldown (full width)" else "Stock single shade")
                }
            }

            // 3-Crash Kill-Switch Watchdog Card
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(26.dp),
                tilt = tilt,
                accentTint = if (health.autoDisabled) Color(0xFFFF4D6D) else Color(0xFF3E8BFF),
                isActive = health.autoDisabled,
                cornerRadiusDp = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (health.autoDisabled) Icons.Rounded.WarningAmber else Icons.Rounded.HealthAndSafety,
                                contentDescription = null,
                                tint = if (health.autoDisabled) Color(0xFFFF8FA3) else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Crash-guard watchdog", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        StatusBadge(
                            label = "${health.crashCount} / ${health.maxCrashes}",
                            color = if (health.autoDisabled) Color(0xFFFF4D6D) else Color(0xFF34C759)
                        )
                    }

                    Text(
                        text = if (health.autoDisabled) {
                            "ColorCC disabled hooks after 3 System UI crashes to keep your phone usable. Reset the counter and restart System UI to retry."
                        } else {
                            "Automatically switches back to the stock AOSP panel after 3 System UI crashes."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.74f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PillActionButton(
                            label = "Reset crash count",
                            icon = Icons.Rounded.Refresh,
                            onClick = { viewModel.resetCrashCounter() },
                            testTagName = "reset_crash_counter_button",
                            modifier = Modifier.weight(1f)
                        )
                        PillActionButton(
                            label = "Copy root cmd",
                            icon = Icons.Rounded.ContentCopy,
                            onClick = {
                                copyToClipboard(context, "ColorCC reset", CrashGuard.RESET_SHELL_COMMAND)
                                viewModel.notifyStatus("Copied reset shell command")
                            },
                            testTagName = "copy_reset_cmd_button",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Per-Hook Attachment Status Card
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(26.dp),
                tilt = tilt,
                cornerRadiusDp = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BugReport, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("AOSP System UI hooks", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }

                    health.hookStatuses.forEach { hook ->
                        val badgeColor = when (hook.state) {
                            HookState.ACTIVE -> Color(0xFF34C759)
                            HookState.FALLBACK -> Color(0xFFFFB703)
                            HookState.MISSING -> Color(0xFF8E8E93)
                            HookState.STANDBY -> Color(0xFF9E8CFF)
                            HookState.ERROR -> Color(0xFFFF4D6D)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    text = hook.target,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                                    color = Color.White
                                )
                                Text(
                                    text = hook.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.68f)
                                )
                            }
                            StatusBadge(label = hook.state.label, color = badgeColor)
                        }
                    }
                }
            }

            // Exportable Diagnostic Log Viewer
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(26.dp),
                tilt = tilt,
                cornerRadiusDp = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Terminal, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Diagnostic logs", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                        Text(
                            text = "${health.logs.size} lines",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillActionButton(
                            label = "Copy",
                            icon = Icons.Rounded.ContentCopy,
                            onClick = {
                                copyToClipboard(context, "ColorCC logs", viewModel.formatLogsReport())
                                viewModel.notifyStatus("Diagnostic report copied")
                            },
                            testTagName = "copy_logs_button",
                            modifier = Modifier.weight(1f)
                        )
                        PillActionButton(
                            label = "Share",
                            icon = Icons.Rounded.Share,
                            onClick = {
                                shareTextReport(context, viewModel.formatLogsReport())
                            },
                            testTagName = "share_logs_button",
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.clearDiagnosticLogs() },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .testTag("clear_logs_button")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear logs", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x88100C14))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (health.logs.isEmpty()) {
                            Text(
                                text = "ColorCC: No log entries yet.",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = Color.White.copy(alpha = 0.55f)
                            )
                        } else {
                            health.logs.asReversed().forEach { entry ->
                                val lineColor = when (entry.level) {
                                    "ERROR" -> Color(0xFFFF8FA3)
                                    "WARN" -> Color(0xFFFFD166)
                                    else -> Color(0xFFDDE3FF)
                                }
                                Text(
                                    text = "ColorCC: [${entry.timestamp}] ${entry.tag}: ${entry.message}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp
                                    ),
                                    color = lineColor
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DiagInfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.62f))
        Text(
            value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = Color.White
        )
    }
}

@Composable
private fun StatusBadge(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.22f))
            .border(1.dp, color.copy(alpha = 0.55f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White
        )
    }
}

@Composable
private fun PillActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun shareTextReport(context: Context, report: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ColorCC AOSP Diagnostic Report")
            putExtra(Intent.EXTRA_TEXT, report)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share ColorCC logs").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
