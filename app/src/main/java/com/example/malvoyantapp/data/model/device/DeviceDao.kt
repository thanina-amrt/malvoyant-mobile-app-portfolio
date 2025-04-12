package com.example.malvoyantapp.data.model.device

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    fun insertDevice(device: Device)



    @Delete
    fun deleteDevice(device: Device)

    @Query("SELECT * FROM Device")
    fun getAllDevices(): Flow<List<Device>>


    @Query("SELECT * FROM Device WHERE serialNumber = :id")
    fun getDeviceById(id: Int): Device?

    


}