package com.example.bluetoothexample.presentation.screen

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.content.ContextCompat.registerReceiver
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.core.app.ActivityCompat
import androidx.media3.exoplayer.ExoPlayer
import com.example.bluetoothexample.presentation.BlueToothDeviceCard
import com.example.bluetoothexample.ClientSocket
import com.example.bluetoothexample.Event
import com.example.bluetoothexample.activityResultLaunchers
import com.example.bluetoothexample.broadcast.DiscoverBluetoothDevicesBroadCast
import com.example.bluetoothexample.presentation.BluetoothViewModel
import kotlin.collections.find

@Composable
fun BlueToothDevicesScreen(
    context: Context,
    viewModel: BluetoothViewModel,
    modifier: Modifier
) {

    val bluetoothDevices = viewModel.deviceList.collectAsState().value
    var selectedPairedDevice: BlueToothDeviceCard? by remember {
        mutableStateOf(
            null
        )
    }
    var selectedDiscoveredDevice: BluetoothDevice? by remember{
        mutableStateOf(null)
    }
    var isDeviceClicked by remember { mutableStateOf(false) }
    var discoveredDevices by remember {
        mutableStateOf<List<BluetoothDevice>>(emptyList())
    }
    val bluetoothManager by lazy {
        getSystemService(
            context,
            BluetoothManager::class.java
        )
    }
    val bluetoothAdapter by lazy {
        bluetoothManager?.adapter
    }
    var discover by remember {
        mutableStateOf(false)
    }
    var discoverBtn by remember {
        mutableStateOf(false)
    }
    var deviceConnected by remember { mutableStateOf(false) }
    if (isDeviceClicked) {
        Log.d("TAGTOK",isDeviceClicked.toString())
        ClientSocket(selectedPairedDevice, bluetoothAdapter, selectedDiscoveredDevice) { connected ->
            if (connected) {
                deviceConnected = true
            }
            isDeviceClicked = false
        }
    }
    val(requestBluetooth,
        permissionLauncher,
        permissionLauncherForDiscovery
    ) = activityResultLaunchers(bluetoothAdapter) {
        viewModel.setDevices(it)
    }
    val expoPlayer = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(discover) {
        val broadCast = DiscoverBluetoothDevicesBroadCast {
            discoveredDevices = it
        }

        //Discover devices
        if (discover) {
            val filter = IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
                addAction(BluetoothDevice.ACTION_UUID)
            }
            registerReceiver(context, broadCast, filter, ContextCompat.RECEIVER_EXPORTED)
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_SCAN
                ) == PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                &&
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) == PackageManager.PERMISSION_GRANTED

            ) {
                bluetoothAdapter?.startDiscovery()
            } else {
                permissionLauncherForDiscovery.launch(
                    arrayOf(
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.BLUETOOTH,
                        Manifest.permission.BLUETOOTH_ADMIN,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            }
            if(bluetoothAdapter?.isDiscovering == true) {
                // cancel the discovery if it has already started
                bluetoothAdapter?.cancelDiscovery();
            }

            if(bluetoothAdapter?.startDiscovery() == true) {
                // bluetooth  started discovery
            }
            discover = false
            onDispose {
                context.unregisterReceiver(broadCast)
            }
        }
        onDispose {
            expoPlayer.release()
            broadCast.clearAbortBroadcast()
        }
    }

    LaunchedEffect(discoverBtn) {
        if (discoverBtn) {
            viewModel.discoverBluetoothDevices()
        }
    }
    LaunchedEffect(Unit) {
        viewModel.setupBluetooth()
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect {
            when (it) {
                is Event.BluetoothSetupEvent -> {
                    val bluetoothManager = getSystemService(context, BluetoothManager::class.java)
                    val blueToothAdapter: BluetoothAdapter? = bluetoothManager?.adapter
                    if (blueToothAdapter == null) {
                        //device does not support adapter
                        Toast.makeText(
                            context,
                            "this device does not support bluetooth",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@collect
                    } else {
                        Toast.makeText(context, "this device support bluetooth", Toast.LENGTH_SHORT)
                            .show()
                    }
                    val haveBluetoothPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.BLUETOOTH
                    ) == PackageManager.PERMISSION_GRANTED &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.BLUETOOTH_CONNECT
                            ) == PackageManager.PERMISSION_GRANTED

                    if (haveBluetoothPermission) {
                        //check bluetooth is enabled or not
                        if (blueToothAdapter?.isEnabled == false) {
                            //enable bluetooth
                            val enableIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                            requestBluetooth.launch(enableIntent)

                        } else {
                            val pairedDevices: Set<BluetoothDevice>? = blueToothAdapter?.bondedDevices
                            val deviceList = pairedDevices?.map { device ->
                                val deviceName = device.name
                                val deviceType = device.type
                                val hardWareAddress = device.address
                                BlueToothDeviceCard(
                                    deviceName, deviceType, hardWareAddress
                                )
                            }
                            viewModel.setDevices(deviceList)
                        }
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN,
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.BLUETOOTH,
                                Manifest.permission.BLUETOOTH_ADMIN,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            )
                        )
                    }
                    viewModel.resetEvent()
                }

                is Event.DiscoverDevicesEvent -> {
                    discover = true
                    viewModel.resetEvent()
                }
            }
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp)
            .border(
                border = BorderStroke(
                    2.dp, Color(0xFFC9FD8E)
                )
            )
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Already Paired devices")
        ///this already paired devices
        LazyColumn(
            modifier = Modifier
                .height(300.dp)
                .fillMaxWidth()
                .border(
                    border =
                        BorderStroke(2.dp, Color(0xFF3F43FF))
                )
                .padding(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            items(bluetoothDevices.size) { position ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    PairedDeviceScreen(bluetoothDevices, position,{
                        selectedPairedDevice = bluetoothDevices[position]
                        isDeviceClicked = true
                        selectedDiscoveredDevice = null
                    }) {
                        val foundedDevice = bluetoothAdapter?.bondedDevices?.find {
                            bluetoothDevices[position].name == it.name
                        }
                        val removeBondMethod = foundedDevice
                            ?.javaClass?.getMethod("removeBond")
                        removeBondMethod?.isAccessible = true
                        removeBondMethod?.invoke(foundedDevice)
                        viewModel.deletePairedDevice(bluetoothDevices[position])
                    }
                    if (deviceConnected && selectedPairedDevice == bluetoothDevices[position]) {
                        ExoPlayerScreen(modifier, expoPlayer)
                    }
                }
            }
        }
        Text("New Discovered Devices")
        if(discoverBtn){
            Box(modifier= Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center){
                CircularProgressIndicator(
                    modifier = Modifier.width(64.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
                .border(
                    border =
                        BorderStroke(2.dp, Color(0xFF3F43FF))
                )
                .padding(2.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            items(discoveredDevices.size) {
                if (discoveredDevices.size > 0){
                    discoverBtn = false
                }
                Row {
                    DiscoveredDeviceScreen(discoveredDevices, it) {
                        selectedDiscoveredDevice = discoveredDevices[it]
                        selectedPairedDevice = null
                        val action = IntentFilter().apply {
                            addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
                        }
                        if(selectedDiscoveredDevice?.bondState != BluetoothDevice.BOND_BONDED){
                            selectedDiscoveredDevice?.createBond()
                             val pairingReceiver = object: BroadcastReceiver(){
                                override fun onReceive(
                                    p0: Context?,
                                    p1: Intent?
                                ) {
                                    if(p1?.action == BluetoothDevice.ACTION_BOND_STATE_CHANGED){
                                        val device = p1.getParcelableExtra<BluetoothDevice>(
                                            BluetoothDevice.EXTRA_DEVICE)
                                      val bondState = p1.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE,BluetoothDevice.BOND_NONE)

                                      if(bondState == BluetoothDevice.BOND_BONDED){
                                          isDeviceClicked = true
                                      }
                                        context.unregisterReceiver(this)
                                    }
                                }
                            }
                            context.registerReceiver(pairingReceiver,action)
                        }else{
                            isDeviceClicked = true
                        }
                    }
                    if (deviceConnected && selectedDiscoveredDevice != null &&
                        selectedDiscoveredDevice == discoveredDevices[it]) {
                        ExoPlayerScreen(modifier, expoPlayer)
                    }
                }

            }
        }
        Button(onClick = {
            discoverBtn = true
        }, modifier.wrapContentSize()) {
            Text("Discover Devices")
        }
    }
}