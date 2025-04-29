//package com.example.malvoyantapp
//
//import com.example.malvoyantapp.data.model.device.ConnectionStatus
//import com.example.malvoyantapp.data.model.device.Device
//import com.example.malvoyantapp.data.model.device.DeviceDao
//import com.example.malvoyantapp.data.model.device.DeviceType
//import com.example.malvoyantapp.data.model.device.MpuStatus
//import com.example.malvoyantapp.data.model.device.OperationalStatus
//import com.example.malvoyantapp.data.model.device.UltrasonicStatus
//import kotlinx.coroutines.Dispatchers
//
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.launch
//
//fun insertDevices(deviceDao: DeviceDao) {
//    val device1 = Device(
//        serialNumber = 123,
//        type = DeviceType.CASQUE_AUDIO_INTELLIGENT,
//        operationalStatus = OperationalStatus.EN_SERVICE,
//        connectionStatus = ConnectionStatus.ACTIVE,
//        mpuStatus = MpuStatus.OK,
//        ultrasonicStatus = UltrasonicStatus.OK,
//        batteryLevel = 80
//    )
//
//    /*val device2 = Device(
//        serialNumber = 2,
//        type = DeviceType.LUNETTES_LIDAR,
//        operationalStatus = OperationalStatus.EN_MAINTENANCE,
//        connectionStatus = ConnectionStatus.ACTIVE,
//        mpuStatus = MpuStatus.OK,
//        ultrasonicStatus = UltrasonicStatus.OK,
//        batteryLevel = 50
//    )*/
//
//    CoroutineScope(Dispatchers.IO).launch {
//        deviceDao.insertDevice(device1)
//        //deviceDao.insertDevice(device2)
//    }
//}