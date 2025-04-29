package com.example.malvoyantapp.data.model.device

import androidx.room.TypeConverter


class Converters {

    /*
    // DeviceType
    @TypeConverter
    fun fromDeviceType(type: DeviceType): String = type.name

    @TypeConverter
    fun toDeviceType(value: String): DeviceType = DeviceType.valueOf(value)
    */
    // OperationalStatus
    @TypeConverter
    fun fromOperationalStatus(status: OperationalStatus): String = status.name

    @TypeConverter
    fun toOperationalStatus(value: String): OperationalStatus = OperationalStatus.valueOf(value)

    // ConnectionStatus
    @TypeConverter
    fun fromConnectionStatus(status: ConnectionStatus): String = status.name

    @TypeConverter
    fun toConnectionStatus(value: String): ConnectionStatus = ConnectionStatus.valueOf(value)

    // MpuStatus
    @TypeConverter
    fun fromMpuStatus(status: MpuStatus): String = status.name

    @TypeConverter
    fun toMpuStatus(value: String): MpuStatus = MpuStatus.valueOf(value)

    // UltrasonicStatus
    @TypeConverter
    fun fromUltrasonicStatus(status: UltrasonicStatus): String = status.name

    @TypeConverter
    fun toUltrasonicStatus(value: String): UltrasonicStatus = UltrasonicStatus.valueOf(value)
}
