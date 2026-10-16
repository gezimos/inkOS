package com.github.gezimos.inkos.ui.dialogs

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.github.gezimos.inkos.R
import com.github.gezimos.inkos.helper.IconOverrides
import com.github.gezimos.inkos.helper.IconPackUtility
import com.github.gezimos.inkos.helper.IconUtility
import com.github.gezimos.inkos.style.SettingsTheme
import com.github.gezimos.inkos.style.Theme
import com.github.gezimos.inkos.ui.compose.SettingsComposable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun IconPickerSheet(
    appLabel: String,
    packageName: String,
    packPackage: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val textArgb = Theme.colors.text.toArgb()
    val tintArgb = remember(packPackage, textArgb) {
        if (IconPackUtility.isThemedPack(context, packPackage)) textArgb else 0
    }
    var names by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(packPackage) {
        names = withContext(Dispatchers.IO) { IconPackUtility.listPackDrawables(context, packPackage) }
    }
    var query by remember { mutableStateOf("") }
    val filtered = remember(names, query) {
        fun key(text: String) = text.lowercase().filter { it.isLetterOrDigit() }
        val q = key(query)
        if (q.isNotEmpty()) {
            names.filter { key(it).contains(q) }
        } else {
            val label = key(appLabel)
            val (matches, rest) = names.partition { label.isNotEmpty() && key(it).contains(label) }
            matches + rest
        }
    }
    val hasOverride = remember { IconOverrides.get(packageName) != null }
    val cellPx = with(LocalDensity.current) { 40.dp.roundToPx() }

    Column(modifier = Modifier.fillMaxWidth()) {
        SheetTitle(appLabel)
        if (hasOverride) {
            SettingsComposable.SettingsHomeItem(
                title = stringResource(R.string.reset_icon),
                imageVector = Icons.Rounded.Restore,
                onClick = {
                    IconOverrides.set(context, packageName, null)
                    onDismiss()
                },
                horizontalPadding = 0.dp,
                verticalPadding = 8.dp,
                focusVerticalPadding = 16.dp
            )
        }
        val textStyle = SettingsTheme.typography.item.copy(color = Theme.colors.text)
        BasicTextField(
            value = query,
            onValueChange = { query = it.replace("\n", "") },
            singleLine = true,
            textStyle = textStyle,
            cursorBrush = SolidColor(Theme.colors.text),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .border(1.dp, Theme.colors.text, RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            decorationBox = { field ->
                Box {
                    if (query.isEmpty()) {
                        Text(stringResource(R.string.search), style = textStyle, color = Theme.colors.text.copy(alpha = 0.5f))
                    }
                    field()
                }
            }
        )
        LazyVerticalGrid(
            columns = GridCells.Adaptive(56.dp),
            modifier = Modifier.fillMaxWidth().heightIn(max = 56.dp * 4)
        ) {
            items(filtered, key = { it }) { name ->
                val bitmap by produceState<android.graphics.Bitmap?>(null, name, tintArgb) {
                    value = withContext(Dispatchers.IO) {
                        IconPackUtility.getPackDrawable(context, packPackage, name)
                            ?.let { IconUtility.packIconBitmap(it, cellPx, tintArgb) }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clickable {
                            IconOverrides.set(context, packageName, IconOverrides.Override(packPackage, name))
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    bitmap?.let {
                        Image(bitmap = it.asImageBitmap(), contentDescription = name, modifier = Modifier.size(40.dp))
                    }
                }
            }
        }
    }
}
