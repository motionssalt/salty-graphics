package com.motionssalt.saltygraphics.uikit.controls

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import com.motionssalt.saltygraphics.uikit.structure.SaltyIcon
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconButton
import com.motionssalt.saltygraphics.uikit.structure.SaltyIconSize
import com.motionssalt.saltygraphics.uikit.structure.SaltyTextTone

/** Text field with a search glyph and a clear action that appears once there is text. */
@Composable
fun SaltySearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    onSearch: () -> Unit = {}
) {
    SaltyTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        leadingIcon = { SaltyIcon(Icons.Default.Search, tone = SaltyTextTone.SECONDARY, size = SaltyIconSize.MD) },
        trailingIcon = if (value.isNotEmpty()) {
            { SaltyIconButton(Icons.Default.Close, "Clear search", onClick = { onValueChange("") }) }
        } else null
    )
}
