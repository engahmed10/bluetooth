package com.example.bluetoothexample

sealed class Event {
    object BluetoothSetupEvent :Event()
    object DiscoverDevicesEvent: Event()

}