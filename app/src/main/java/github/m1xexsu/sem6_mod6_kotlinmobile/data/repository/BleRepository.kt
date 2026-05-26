package github.m1xexsu.sem6_mod6_kotlinmobile.data.repository


import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.util.Log
import android.annotation.SuppressLint
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

@SuppressLint("MissingPermission")
class BleRepository(context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val TAG = "BleRepository"

    private val appContext = context.applicationContext
    private val bluetoothManager = appContext.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
    private val adapter = bluetoothManager.adapter

    private val _devices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val devices: StateFlow<List<BluetoothDevice>> = _devices

    private val _heartRate = MutableStateFlow<String?>(null)  // "72 bpm"
    val heartRate: StateFlow<String?> = _heartRate

    private val _connectionState = MutableStateFlow("Disconnected")
    val connectionState: StateFlow<String> = _connectionState

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning

    private var currentGatt: BluetoothGatt? = null

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val addr = device.address
            val name = device.name ?: "<без имени>"
            val rssi = result.rssi
            val now = System.currentTimeMillis()

            Log.d(TAG, "onScanResult: $name - $addr rssi=$rssi")

            // Обновляем время последнего обнаружения
            lastSeen[addr] = now

            val current = _devices.value.toMutableList()
            val idx = current.indexOfFirst { it.address == addr }
            if (idx == -1) {
                current.add(device)
                _devices.value = current.toList()
                Log.i(TAG, "Устройство добавлено: $name ($addr)")
            } else {
                // Если имя изменилось — обновим объект в списке (чтобы UI увидел изменение)
                val existing = current[idx]
                if (existing.name != device.name) {
                    current[idx] = device
                    _devices.value = current.toList()
                    Log.i(TAG, "Имя устройства обновлено: $addr -> $name")
                }
            }
        }

        override fun onScanFailed(errorCode: Int) {
            _isScanning.value = false
            Log.w(TAG, "Сканирование провалилось: errorCode = $errorCode")
        }
    }

    // map deviceAddress -> last seen epoch millis
    private val lastSeen = mutableMapOf<String, Long>()
    private val pruneThresholdMs = 15_000L // remove devices not seen for 15s

    init {
        Log.i(TAG, "Инициализация BleRepository, adapter = ${adapter != null}")

        // Периодически очищаем устаревшие устройства
        scope.launch {
            while (true) {
                delay(5000)
                pruneStaleDevices()
            }
        }
    }

    private fun pruneStaleDevices() {
        val now = System.currentTimeMillis()
        val toRemove = lastSeen.filter { now - it.value > pruneThresholdMs }.keys
        if (toRemove.isNotEmpty()) {
            val current = _devices.value.toMutableList()
            for (addr in toRemove) {
                val removed = current.removeAll { it.address == addr }
                lastSeen.remove(addr)
                if (removed) Log.i(TAG, "Устройство $addr удалено из списка — не обнаруживалось более ${pruneThresholdMs}ms")
            }
            _devices.value = current.toList()
        }
    }

    private fun hasConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun startScan() {
        // Проверяем базовые разрешения для сканирования BLE
        val canScan = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        }
        if (!canScan) {
            Log.w(TAG, "Нет разрешения на сканирование BLE (BLUETOOTH_SCAN / ACCESS_FINE_LOCATION)")
            return
        }
        if (adapter == null) {
            Log.w(TAG, "Bluetooth адаптер отсутствует")
            return
        }

        if (!adapter.isEnabled) {
            Log.w(TAG, "Bluetooth выключен (adapter.isEnabled == false)")
            return
        }

        val scanner = adapter.bluetoothLeScanner
        if (scanner == null) {
            Log.w(TAG, "BLE сканер недоступен")
            return
        }

        Log.i(TAG, "Запуск сканирования BLE")
        _devices.value = emptyList()  // очищаем список
        lastSeen.clear()

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        scanner.startScan(null, settings, scanCallback)
        _isScanning.value = true
    }

    fun stopScan() {
        // Остановка сканирования — не требует дополнительных проверок
        Log.i(TAG, "Остановка сканирования BLE")
        adapter?.bluetoothLeScanner?.stopScan(scanCallback)
        _isScanning.value = false
    }

    @SuppressLint("MissingPermission")
    fun connect(device: BluetoothDevice) {
        if (!hasConnectPermission()) {
            Log.w(TAG, "Нет разрешения BLUETOOTH_CONNECT для подключения к устройству")
            return
        }
        Log.i(TAG, "Подключение к устройству: ${device.name ?: "<без имени>"} ${device.address}")
        stopScan()
        try {
            currentGatt = device.connectGatt(appContext, false, gattCallback)
            _connectionState.value = "Connecting"
        } catch (t: Throwable) {
            Log.e(TAG, "connectGatt failed: ${t.message}", t)
            _connectionState.value = "Error"
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        if (!hasConnectPermission()) {
            Log.w(TAG, "Нет разрешения BLUETOOTH_CONNECT для отключения от устройства")
            return
        }
        Log.i(TAG, "Отключение от GATT")
        try {
            currentGatt?.disconnect()
            currentGatt?.close()
        } catch (t: Throwable) {
            Log.e(TAG, "Ошибка при disconnect/close: ${t.message}", t)
        }
        currentGatt = null
        _connectionState.value = "Disconnected"
        _heartRate.value = null
    }

    @SuppressLint("MissingPermission")
    fun refreshData() {
        if (!hasConnectPermission()) {
            Log.w(TAG, "Нет разрешения BLUETOOTH_CONNECT для чтения данных")
            return
        }
        currentGatt?.let { gatt ->
            val service = gatt.getService(HEART_RATE_SERVICE_UUID)
            val characteristic = service?.getCharacteristic(HEART_RATE_MEASUREMENT_UUID)
            characteristic?.let {
                val success = gatt.readCharacteristic(it)
                Log.i(TAG, "Ручное обновление данных: $success")
            } ?: run {
                Log.w(TAG, "Характеристика Heart Rate Measurement не найдена при ручном обновлении")
            }
        } ?: run {
            Log.w(TAG, "refreshData вызван, но GATT не подключен")
        }
    }

    @Suppress("DEPRECATION")
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                _connectionState.value = "Connected"
                gatt.discoverServices()
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                _connectionState.value = "Disconnected"
                _heartRate.value = null
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            Log.i(TAG, "onServicesDiscovered: status = $status")

            if (!hasConnectPermission()) {
                Log.w(TAG, "Нет разрешения BLUETOOTH_CONNECT при onServicesDiscovered")
                return
            }

            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt.getService(HEART_RATE_SERVICE_UUID)
                if (service == null) {
                    Log.w(TAG, "Heart Rate Service НЕ НАЙДЕН!")
                    return
                }

                val characteristic = service.getCharacteristic(HEART_RATE_MEASUREMENT_UUID)
                if (characteristic == null) {
                    Log.w(TAG, "Heart Rate Measurement НЕ НАЙДЕНА!")
                    return
                }

                // Включаем уведомления
                gatt.setCharacteristicNotification(characteristic, true)

                val descriptor = characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG_UUID)
                if (descriptor != null) {
                    descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    gatt.writeDescriptor(descriptor)
                    Log.i(TAG, "Запись CCC-дескриптора отправлена")
                }

                scope.launch {
                    delay(500)
                    val readSuccess = gatt.readCharacteristic(characteristic)
                    Log.i(TAG, "Первое чтение после задержки: $readSuccess")
                }
            } else {
                Log.w(TAG, "Обнаружение сервисов провалилось: status = $status")
            }
        }

        @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
        override fun onCharacteristicRead(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic, status: Int) {
            Log.d(TAG, "onCharacteristicRead: status = $status, uuid = ${characteristic.uuid}")
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val value = characteristic.value
                Log.d(TAG, "Значение получено (hex): ${value?.joinToString(" ") { "%02x".format(it) } ?: "null"}")
                parseHeartRateData(characteristic)
            } else {
                Log.w(TAG, "Ошибка чтения: status = $status")
            }
        }

        @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            Log.d(TAG, "onCharacteristicChanged: uuid = ${characteristic.uuid}")
            parseHeartRateData(characteristic)
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt, descriptor: BluetoothGattDescriptor, status: Int) {
            Log.d(TAG, "onDescriptorWrite: status = $status, uuid = ${descriptor.uuid}")
            if (status == BluetoothGatt.GATT_SUCCESS) {
                Log.i(TAG, "Дескриптор CCC успешно записан — уведомления должны работать")
            } else {
                Log.w(TAG, "Ошибка записи дескриптора: $status")
            }
        }

        private fun parseHeartRateData(characteristic: BluetoothGattCharacteristic) {
            val value = characteristic.value ?: run {
                Log.w(TAG, "Значение характеристики пустое (null)")
                return
            }

            if (value.isEmpty()) {
                Log.w(TAG, "Значение характеристики пустое (0 байт)")
                return
            }

            Log.d(TAG, "Получено значение (hex): ${value.joinToString(" ") { "%02x".format(it) }}")
            Log.d(TAG, "Длина: ${value.size} байт")

            if (value.size < 2) {
                Log.w(TAG, "Слишком короткое значение для Heart Rate Measurement (size=${value.size})")
                return
            }

            val flags = value[0].toInt() and 0xFF
            Log.d(TAG, "Flags: $flags")

            val is16Bit = (flags and 0x01) != 0
            val heartRate = if (is16Bit) {
                if (value.size < 3) {
                    Log.w(TAG, "Heart Rate Measurement ожидает 16-bit значение, но размер слишком мал")
                    return
                }
                (value[1].toInt() and 0xFF) or ((value[2].toInt() and 0xFF) shl 8)
            } else {
                value[1].toInt() and 0xFF
            }

            val hrText = "$heartRate bpm"
            _heartRate.value = hrText

            Log.i(TAG, "Пульс прочитан: $hrText")
        }
    }

    companion object {
        private val HEART_RATE_SERVICE_UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
        private val HEART_RATE_MEASUREMENT_UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
        private val CLIENT_CHARACTERISTIC_CONFIG_UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    }
}