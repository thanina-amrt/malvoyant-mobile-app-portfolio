package com.example.malvoyantapp.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.malvoyantapp.data.repository.DeviceStateRepository

class DeviceStateViewModel : ViewModel() {
    private val repository = DeviceStateRepository()

    private val _messages = MutableLiveData<String>()
    val messages: LiveData<String> = _messages

    fun connect() {
        repository.connect { message ->
            _messages.postValue(message.toString())
        }
    }

    fun sendMessage(msg: String) {
        repository.sendMessage(msg)
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}
