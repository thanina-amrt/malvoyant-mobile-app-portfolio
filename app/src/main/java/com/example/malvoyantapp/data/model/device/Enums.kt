package com.example.malvoyantapp.data.model.device

enum class DeviceType {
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
    EN_VEILLE,
    EN_MAINTENANCE
}

enum class ConnectionStatus {
    EN_LIGNE,
    HORS_LIGNE
}
