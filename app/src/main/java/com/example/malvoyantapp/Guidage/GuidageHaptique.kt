package com.example.malvoyantapp.Guidage


import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class GuidageHaptique(
    private val context: Context,
    private val settingsDao: SettingsPreferenceDao
) {

    private var vibrator: Vibrator? = null

    init {
        initializeVibrator()
    }

    private fun initializeVibrator() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    /**
     * Vérifie si le guidage haptique est activé dans les paramètres
     */
    private suspend fun isHapticGuidanceEnabled(): Boolean {
        return try {
            val settings = settingsDao.getSettings().first()
            settings?.isHapticActive ?: false
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Vérifie de manière synchrone si le haptique est activé
     */
    private fun isHapticGuidanceEnabledSync(): Boolean {
        return try {
            runBlocking {
                isHapticGuidanceEnabled()
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Vérifie si la vibration est supportée par l'appareil
     */
    private fun isVibrationSupported(): Boolean {
        return vibrator?.hasVibrator() == true
    }

    /**
     * Méthode générique pour faire vibrer avec un effet donné
     */
    private fun vibrate(effect: VibrationEffect) {
        if (!isHapticGuidanceEnabledSync() || !isVibrationSupported()) return
        vibrator?.vibrate(effect)
    }

    /**
     * Bip court : Succès
     * Vibration courte de 200ms pour indiquer une action réussie
     */
    fun success() {
        if (!isHapticGuidanceEnabledSync()) return

        val effect = VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)
        vibrate(effect)
    }

    /**
     * Version suspendante de success
     */
    suspend fun successSuspend() {
        if (!isHapticGuidanceEnabled()) return
        success()
    }

    /**
     * Bip long : Erreur/Échec
     * Vibration longue de 1000ms pour indiquer une erreur
     */
    fun failure() {
        if (!isHapticGuidanceEnabledSync()) return

        val effect = VibrationEffect.createOneShot(1000, VibrationEffect.DEFAULT_AMPLITUDE)
        vibrate(effect)
    }

    /**
     * Version suspendante de failure
     */
    suspend fun failureSuspend() {
        if (!isHapticGuidanceEnabled()) return
        failure()
    }

    /**
     * Bip répétitif : Alerte/Danger
     * Série de 3 vibrations répétitives pour indiquer une alerte
     */
    fun alert() {
        if (!isHapticGuidanceEnabledSync()) return

        // Pattern : pause initiale, puis 3 vibrations de 300ms avec pauses de 200ms
        val pattern = longArrayOf(0, 300, 200, 300, 200, 300)
        val effect = VibrationEffect.createWaveform(pattern, -1) // -1 = ne pas répéter
        vibrate(effect)
    }

    /**
     * Version suspendante de alert
     */
    suspend fun alertSuspend() {
        if (!isHapticGuidanceEnabled()) return
        alert()
    }

    /**
     * Arrête toute vibration en cours
     */
    fun stopVibration() {
        vibrator?.cancel()
    }

    /**
     * Obtient les paramètres actuels
     */
    suspend fun getSettings(): SettingsPreference? {
        return settingsDao.getSettings().first()
    }

    /**
     * Flow pour observer les changements de paramètres
     */
    fun observeSettings(): Flow<SettingsPreference?> {
        return settingsDao.getSettings()
    }

    /**
     * Libère les ressources
     */
    fun libererRessources() {
        stopVibration()
        vibrator = null
    }
}