package com.example.malvoyantapp.data.model.device

enum class DeviceType {
    RASPBERRY_PI,
    CEINTURE_INTELLIGENTE,
    CEINTURE_VIBRANTE,
    CEINTURE_NORMAL,
    BRACELET_INTELLIGENT,
    BRACELET_VIBRANT,
    BRACELET_NORMAL,
    LUNETTES_INTELLIGENTES,
    LUNETTES_LIDAR,
    LUNETTES_NORMAL,
    CASQUE_AUDIO_INTELLIGENT,
    CASQUE_NORMAL
}

enum class OperationalStatus {
    EN_SERVICE,
    EN_PANNE,
}

enum class ConnectionStatus {
    ACTIVE ,
    INACTIVE
}

enum class MpuStatus {
    OK ,
    EN_PANNE
}

enum class UltrasonicStatus {
    OK ,
    EN_PANNE
}


