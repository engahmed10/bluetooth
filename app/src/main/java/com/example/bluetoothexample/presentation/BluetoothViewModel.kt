package com.example.bluetoothexample.presentation

import androidx.lifecycle.ViewModel
import com.example.bluetoothexample.Event
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class BluetoothViewModel: ViewModel() {

    private var _deviceList = MutableStateFlow<List<BlueToothDeviceCard>>(emptyList())
    var deviceList = _deviceList.asStateFlow()

    private var _events = MutableSharedFlow<Event>(replay = 1)
    val events = _events.asSharedFlow()

    suspend fun setupBluetooth(
    ) {
       _events.emit(Event.BluetoothSetupEvent)
    }
    @OptIn(ExperimentalCoroutinesApi::class)
    fun resetEvent(){
        _events.resetReplayCache()
    }
    suspend fun discoverBluetoothDevices(){
        _events.emit(Event.DiscoverDevicesEvent)
    }

    fun setDevices(deviceList: List<BlueToothDeviceCard>?) {
        deviceList?.let {
            _deviceList.value = it
        }
    }

    fun deletePairedDevice(device: BlueToothDeviceCard){
       _deviceList.value = _deviceList.value.filter { it != device }
    }

}