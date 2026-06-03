package com.example.util

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

data class SmartTasbeehDevice(
    val name: String,
    val address: String,
    val battery: Int,
    val brand: String,
    val isSimulated: Boolean = false
)

class SmartTasbeehBleController(private val context: Context) {

    enum class ConnectionState {
        DISCONNECTED, SCANNING, CONNECTING, CONNECTED
    }

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _connectedDevice = MutableStateFlow<SmartTasbeehDevice?>(null)
    val connectedDevice: StateFlow<SmartTasbeehDevice?> = _connectedDevice

    private val _scannedDevices = MutableStateFlow<List<SmartTasbeehDevice>>(emptyList())
    val scannedDevices: StateFlow<List<SmartTasbeehDevice>> = _scannedDevices

    private val _ringClickEvent = MutableStateFlow<Int>(0) // Emits incremental signals
    val ringClickEvent: StateFlow<Int> = _ringClickEvent

    // Simulated devices lists
    private val simulatedRings = listOf(
        SmartTasbeehDevice("Bstwsh Smart Ring (BW01)", "BF:28:0C:C9:5F:C0", 98, "Bstwsh", true),
        SmartTasbeehDevice("iQibla Zikr1 Lite", "AA:BB:CC:DD:EE:01", 92, "iQibla", true),
        SmartTasbeehDevice("Zikr Ring Pro v2", "AA:BB:CC:DD:EE:02", 85, "iQibla", true),
        SmartTasbeehDevice("Smart Tasbih Flex", "FF:11:22:33:44:55", 60, "TasbeehCo", true),
        SmartTasbeehDevice("Digital Counter R1", "99:88:77:66:55:44", 100, "FaithTech", true)
    )

    private val handler = Handler(Looper.getMainLooper())
    private var bluetoothGatt: BluetoothGatt? = null

    // Real BLE elements
    private val bluetoothAdapter: BluetoothAdapter? by lazy {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        manager?.adapter
    }

    // Typical UUID for Tasbeeh standard BLE serial characteristics
    private val SERVICE_UUID_TASBEEH = UUID.fromString("0000ffe0-0000-1000-8000-00805f9b34fb")
    private val CHAR_UUID_CLICK = UUID.fromString("0000ffe1-0000-1000-8000-00805f9b34fb")

    // Specifically configured hardware UUIDs for BW01 Smart Tasbeeh ring
    private val SERVICE_UUID_BW01 = UUID.fromString("0000fda0-0000-1000-8000-00805f9b34fb")
    private val CHAR_UUID_CLICK_BW01 = UUID.fromString("0000fda1-0000-1000-8000-00805f9b34fb")

    fun startScanning() {
        if (_connectionState.value == ConnectionState.SCANNING) return
        
        _connectionState.value = ConnectionState.SCANNING
        _scannedDevices.value = emptyList()

        // Populate simulated devices first to make sure emulator is 100% interactive
        handler.postDelayed({
            if (_connectionState.value == ConnectionState.SCANNING) {
                _scannedDevices.value = simulatedRings
            }
        }, 1500)

        // Real BLE Scan trigger with filters configured for BW01 Smart Tasbeeh and standard Tasbeeh devices
        try {
            val scanner = bluetoothAdapter?.bluetoothLeScanner
            
            // Define filters list to target BW01 and standard Tasbeeh designs
            val filters = mutableListOf(
                ScanFilter.Builder().setDeviceName("Bstwsh Smart Ring (BW01)").build(),
                ScanFilter.Builder().setDeviceName("BW01").build(),
                ScanFilter.Builder().setDeviceName("Bstwsh").build(),
                ScanFilter.Builder().setServiceUuid(ParcelUuid(SERVICE_UUID_TASBEEH)).build(),
                ScanFilter.Builder().setServiceUuid(ParcelUuid(SERVICE_UUID_BW01)).build()
            )

            // Integrate user's specific MAC address filter
            try {
                filters.add(ScanFilter.Builder().setDeviceAddress("BF:28:0C:C9:5F:C0").build())
            } catch (e: Exception) {
                Log.e("SmartTasbeehBLE", "Could not register address filter parser: ${e.message}")
            }

            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()

            scanner?.startScan(filters, settings, bleScanCallback)
        } catch (e: SecurityException) {
            Log.e("SmartTasbeehBLE", "Location/Bluetooth permissions missing for real search: ${e.message}")
        }
    }

    fun stopScanning() {
        if (_connectionState.value == ConnectionState.SCANNING) {
            _connectionState.value = ConnectionState.DISCONNECTED
            try {
                val scanner = bluetoothAdapter?.bluetoothLeScanner
                scanner?.stopScan(bleScanCallback)
            } catch (e: SecurityException) {
                Log.e("SmartTasbeehBLE", "Permission error stopping scan: ${e.message}")
            }
        }
    }

    fun connectDevice(device: SmartTasbeehDevice) {
        stopScanning()
        _connectionState.value = ConnectionState.CONNECTING

        if (device.isSimulated) {
            // Simulate stable connection
            handler.postDelayed({
                _connectionState.value = ConnectionState.CONNECTED
                _connectedDevice.value = device
                Log.d("SmartTasbeehBLE", "Simulated Smart Tasbeeh Connected: ${device.name}")
            }, 2000)
        } else {
            // Connect physical device
            val bluetoothDevice = bluetoothAdapter?.getRemoteDevice(device.address)
            if (bluetoothDevice != null) {
                try {
                    bluetoothGatt = bluetoothDevice.connectGatt(context, true, gattCallback)
                } catch (e: SecurityException) {
                    Log.e("SmartTasbeehBLE", "Permission denied for GATT connection: ${e.message}")
                    _connectionState.value = ConnectionState.DISCONNECTED
                }
            } else {
                _connectionState.value = ConnectionState.DISCONNECTED
            }
        }
    }

    fun disconnectDevice() {
        bluetoothGatt?.disconnect()
        bluetoothGatt?.close()
        bluetoothGatt = null
        _connectionState.value = ConnectionState.DISCONNECTED
        _connectedDevice.value = null
    }

    // Simulated Tasbeeh Ring Click Trigger (interactive UI helper)
    fun simulateRingCountIncrement() {
        if (_connectionState.value == ConnectionState.CONNECTED) {
            _ringClickEvent.value += 1
        }
    }

    // Real BLE Scan Callback
    private val bleScanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            super.onScanResult(callbackType, result)
            result?.device?.let { device ->
                try {
                    val deviceAddress = device.address ?: ""
                    var deviceName = device.name ?: "Unknown Ring"
                    
                    // Match either correct hexadecimal zero or common capital letter O input typos
                    val isBstwshMac = deviceAddress.equals("BF:28:0C:C9:5F:C0", ignoreCase = true) || 
                                     deviceAddress.equals("BF:28:0C:C9:5F:CO", ignoreCase = true)
                                     
                    val isBstwshDevice = isBstwshMac || 
                                        deviceName.contains("Bstwsh", ignoreCase = true) || 
                                        deviceName.contains("BW01", ignoreCase = true)
                    
                    if (isBstwshDevice && (deviceName == "Unknown Ring" || deviceName.isEmpty())) {
                        deviceName = "Bstwsh Smart Ring (BW01)"
                    }
                    
                    val brandName = if (isBstwshDevice) "Bstwsh" else "SmartRing"
                    
                    // Check if it's already in list
                    val currentList = _scannedDevices.value
                    if (currentList.none { it.address == device.address }) {
                        val newDevice = SmartTasbeehDevice(
                            name = deviceName,
                            address = device.address,
                            battery = 88, // Default fallback Battery
                            brand = brandName,
                            isSimulated = false
                        )
                        _scannedDevices.value = currentList + newDevice
                    }
                } catch (e: SecurityException) {
                    Log.e("SmartTasbeehBLE", "Permission error reading device properties: ${e.message}")
                }
            }
        }
    }

    // Real BLE GATT Connection Callback
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            super.onConnectionStateChange(gatt, status, newState)
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                try {
                    _connectionState.value = ConnectionState.CONNECTED
                    var deviceName = gatt?.device?.name ?: "BLE Smart Ring"
                    val deviceAddress = gatt?.device?.address ?: "00:00"
                    
                    val isBstwshDevice = deviceAddress.equals("BF:28:0C:C9:5F:C0", ignoreCase = true) || 
                                        deviceAddress.equals("BF:28:0C:C9:5F:CO", ignoreCase = true) ||
                                        deviceName.contains("Bstwsh", ignoreCase = true) ||
                                        deviceName.contains("BW01", ignoreCase = true)
                                        
                    if (isBstwshDevice && (deviceName == "Unknown Ring" || deviceName == "BLE Smart Ring")) {
                        deviceName = "Bstwsh Smart Ring (BW01)"
                    }
                    val brandName = if (isBstwshDevice) "Bstwsh" else "GATT Bluetooth Ring"
                    
                    _connectedDevice.value = SmartTasbeehDevice(
                        name = deviceName,
                        address = deviceAddress,
                        battery = 75,
                        brand = brandName,
                        isSimulated = false
                    )
                    gatt?.discoverServices()
                } catch (e: SecurityException) {
                    Log.e("SmartTasbeehBLE", "Permission error: ${e.message}")
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                _connectionState.value = ConnectionState.DISCONNECTED
                _connectedDevice.value = null
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            super.onServicesDiscovered(gatt, status)
            if (status == BluetoothGatt.GATT_SUCCESS) {
                // Try standard tasbeeh service
                val serviceStd = gatt?.getService(SERVICE_UUID_TASBEEH)
                val characteristicStd = serviceStd?.getCharacteristic(CHAR_UUID_CLICK)
                
                // Try specifically configured BW01 service
                val serviceBw = gatt?.getService(SERVICE_UUID_BW01)
                val characteristicBw = serviceBw?.getCharacteristic(CHAR_UUID_CLICK_BW01)

                val targetChar = characteristicBw ?: characteristicStd

                if (targetChar != null) {
                    try {
                        gatt?.setCharacteristicNotification(targetChar, true)
                        Log.d("SmartTasbeehBLE", "Discovered & enabled click notifications for ${targetChar.uuid}")
                    } catch (e: SecurityException) {
                        Log.e("SmartTasbeehBLE", "GATT Error setting notification: ${e.message}")
                    }
                }
            }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?
        ) {
            super.onCharacteristicChanged(gatt, characteristic)
            if (characteristic?.uuid == CHAR_UUID_CLICK || characteristic?.uuid == CHAR_UUID_CLICK_BW01) {
                // Serial count data is read here (e.g. byte 0x01 is count signal)
                _ringClickEvent.value += 1
            }
        }
    }
}
