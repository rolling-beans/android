package com.zaneschepke.wireguardautotunnel.ui.screens.tunnels.splittunnel.components

import android.content.pm.PackageManager
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.zaneschepke.wireguardautotunnel.R
import com.zaneschepke.wireguardautotunnel.ui.common.button.SurfaceRow
import com.zaneschepke.wireguardautotunnel.ui.common.text.DescriptionText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppListItem(
    entry: SplitPackageEntry,
    isSelected: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val icon =
        remember(entry.packageName, entry.installedPackage != null) {
            val appIcon =
                if (entry.installedPackage != null) {
                    try {
                        context.packageManager.getApplicationIcon(entry.packageName).takeIf {
                            it.intrinsicWidth != 0 && it.intrinsicHeight != 0
                        }
                    } catch (_: PackageManager.NameNotFoundException) {
                        null
                    }
                } else null
            appIcon ?: AppCompatResources.getDrawable(context, R.drawable.resource_package)!!
        }

    SurfaceRow(
        leading = {
            Image(
                painter = rememberDrawablePainter(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        },
        title = entry.name,
        description = {
            DescriptionText(
                if (entry.installedPackage == null)
                    stringResource(R.string.split_package_unavailable)
                else entry.packageName
            )
        },
        onClick = { onToggle(!isSelected) },
        trailing = {
            Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                    Checkbox(checked = isSelected, onCheckedChange = { onToggle(it) })
                }
            }
        },
    )
}
