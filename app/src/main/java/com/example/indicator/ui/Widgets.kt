package com.example.indicator.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val defaultPadding = 6.dp
val myModifier = Modifier.padding(horizontal = 0.dp, vertical = 0.dp)

@Composable
fun ButtonCard(
    desc: String = "Desc",
    onAuthClick: () -> Unit = {},
    buttonText: String = "Button",
    buttonEnabled: Boolean = true
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = myModifier
    ) {
        Text(
            text = desc,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(defaultPadding))
        Button(
            onClick = onAuthClick,
            enabled = buttonEnabled,
            modifier = Modifier
                .wrapContentHeight()
                .width(96.dp)
        ) {
            Text(text = buttonText)
        }
    }
}

@Composable
fun InputButtonCard(
    value: String = "",
    label: String = "",
    onValueChange: (String) -> Unit = {},
    onAuthClick: () -> Unit = {},
    buttonText: String = "Button",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = myModifier
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            singleLine = true
        )
        Spacer(modifier = Modifier.width(10.dp))
        Button(
            onClick = onAuthClick,
            modifier = Modifier
                .wrapContentHeight()
                .width(96.dp)
        ) {
            Text(text = buttonText)
        }
    }
}

@Composable
fun SwitchCard(
    desc: String = "Desc",
    onCheckedChange: (Boolean) -> Unit = {},
    isEnabled: Boolean = true,
    isChecked: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = myModifier
    ) {
        Text(
            text = desc,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        SwitchMinimalExample(onCheckedChange, isEnabled, isChecked)
    }
}

@Composable
fun SwitchMinimalExample(
    onCheckedChange: (Boolean) -> Unit,
    isEnabled: Boolean,
    isChecked: Boolean = false
) {
    var checked by remember { mutableStateOf(isChecked) }

    Switch(
        checked = checked,
        onCheckedChange = {
            checked = it
            onCheckedChange(it)
        },
        enabled = isEnabled,
        modifier = Modifier.wrapContentHeight()
    )
}


@Composable
fun RadioButtonGroup(
    desc: String = "Desc",
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column(
        modifier = myModifier
    ) {
        Text(
            text = desc, fontSize = 14.sp
        )
        options.forEach { option ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (option == selectedOption),
                        onClick = { onOptionSelected(option) }
                    )
                    .padding(defaultPadding)
            ) {
                RadioButton(
                    selected = (option == selectedOption),
                    onClick = null // null because we're handling the click on the entire row
                )
                Text(
                    text = option,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = defaultPadding)
                )
            }
        }
    }
}

@Composable
fun TitleText(
    title: String = ""
) {
    Text(
        text = title,
        fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
        fontSize = 20.sp,
        modifier = Modifier.padding(top = defaultPadding)
    )
}