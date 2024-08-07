package com.example.indicator.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.indicator.ui.theme.IndicatorTheme

val mediumPadding = 12.dp

@Composable
fun ButtonCard(
    title: String = "Title",
    desc: String = "Desc",
    onAuthClick: () -> Unit = {},
    buttonText: String = "Button",
    buttonEnabled: Boolean = true
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (title != "") {
                Text(
                    text = title, fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = desc, fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Button(
            onClick = onAuthClick,
            enabled = buttonEnabled,
            modifier = Modifier
                .wrapContentHeight()
                .width(108.dp)
        ) {
            Text(text = buttonText)
        }
    }
}

@Composable
fun InputButtonCard(
    title: String = "Title",
    value: String = "",
    onValueChange: (String) -> Unit = {},
    onAuthClick: () -> Unit = {},
    buttonText: String = "Button",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (title.isNotEmpty()) {
                Text(
                    text = title, fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            TextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text("Enter a number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Button(
            onClick = onAuthClick,
            modifier = Modifier
                .wrapContentHeight()
                .width(108.dp)
        ) {
            Text(text = buttonText)
        }
    }
}

@Composable
fun SwitchCard(
    title: String = "Title",
    desc: String = "Desc",
    onCheckedChange: (Boolean) -> Unit = {},
    isEnabled: Boolean = true,
    isChecked: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (title != "") {
                Text(
                    text = title, fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = desc, fontSize = 14.sp
            )
        }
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


@Preview
@Composable
fun WidgetPreview() {
    IndicatorTheme(darkTheme = false) {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            Card(
//        modifier = Modifier.padding(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(mediumPadding),
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(mediumPadding)
                ) {
                    ButtonCard()
                    SwitchCard()
                }
            }

        }
    }
}

@Composable
fun RadioButtonGroup(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column {
        options.forEach { option ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (option == selectedOption),
                        onClick = { onOptionSelected(option) }
                    )
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (option == selectedOption),
                    onClick = null // null because we're handling the click on the entire row
                )
                Text(
                    text = option,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }
        }
    }
}