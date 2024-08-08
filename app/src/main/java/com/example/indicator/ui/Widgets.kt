package com.example.indicator.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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
    enabled: Boolean = true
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
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Button(
            onClick = onAuthClick,
            enabled = enabled,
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
        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            enabled = isEnabled,
            modifier = Modifier.wrapContentHeight()
        )
    }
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

@Composable
fun OptionCard(
    desc: String,
    buttonText: String,
    selected: Boolean,
    onOptionSelected: () -> Unit,
    onButtonClick: () -> Unit,
    buttonEnabled: Boolean = true
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = myModifier
            .selectable(
                selected = selected,
                onClick = onOptionSelected
            )
            .padding(defaultPadding)
    ) {
        RadioButton(
            selected = selected,
            onClick = null // We handle the click on the entire row
        )
        Text(
            text = desc,
            fontSize = 14.sp,
            modifier = Modifier
                .weight(1f)
                .padding(start = defaultPadding)
        )
        Spacer(modifier = Modifier.width(defaultPadding))
        Button(
            onClick = onButtonClick,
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
fun RadioButtonGroupWithButtons(
    desc: String = "",
    options: List<Pair<String, String>> =listOf ( // Default options
        Pair("One", "Button1"),
        Pair("Two", "Button2")
    ), // Pair of description and button text
    selectedOption: String = "One",
    onOptionSelected: (String) -> Unit = {},
    onButtonClick: (String) -> Unit = {}
) {
    Column(modifier = myModifier) {
        Text(text = desc, fontSize = 14.sp)
        options.forEach { option ->
            OptionCard(
                desc = option.first,
                buttonText = option.second,
                selected = option.first == selectedOption,
                onOptionSelected = { onOptionSelected(option.first) },
                onButtonClick = { onButtonClick(option.first) }
            )
        }
    }
}