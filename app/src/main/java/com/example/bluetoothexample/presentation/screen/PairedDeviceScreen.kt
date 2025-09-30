package com.example.bluetoothexample.presentation.screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bluetoothexample.presentation.BlueToothDeviceCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PairedDeviceScreen(
    bluetoothDevices: List<BlueToothDeviceCard>,
    i: Int,
    deviceClicked: () -> Unit,
    deviceRemoveClick:() -> Unit
) {
    Card(
        modifier = Modifier
            .padding(2.dp)
            .wrapContentWidth(), onClick = {
            deviceClicked.invoke()
        }) {
        Text(bluetoothDevices[i].name)
        Text(bluetoothDevices[i].address)
    }
    Text("X", modifier = Modifier.size(30.dp).padding(top = 10.dp)
        .background(Color(0xFFF3EBEB)).clickable{
            deviceRemoveClick.invoke()
        },textAlign = TextAlign.Center)

}