package com.example.malvoyantapp.Guidage

import android.speech.tts.TextToSpeech
import android.content.Context
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import com.example.malvoyantapp.navigation.data.Command
import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import com.example.malvoyantapp.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.*

class GuidageVocal(
    private val context: Context,
    private val settingsDao: SettingsPreferenceDao,
    private val onInitComplete: () -> Unit = {}
) : TextToSpeech.OnInitListener {

    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false
    private var toneGenerator: ToneGenerator? = null

    // MediaPlayer simple pour les sons
    private var mediaPlayer: MediaPlayer? = null

    init {
        initializeTextToSpeech()
        initializeToneGenerator()
    }

    private fun initializeTextToSpeech() {
        textToSpeech = TextToSpeech(context, this)
    }

    private fun initializeToneGenerator() {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80)
        } catch (e: RuntimeException) {
            // En cas d'erreur, on continue sans les tonalités
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech?.let { tts ->
                // Configuration de la langue française
                val result = tts.setLanguage(Locale.FRENCH)
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Fallback sur l'anglais si le français n'est pas disponible
                    tts.setLanguage(Locale.getDefault())
                }

                // Configuration des paramètres vocaux
                tts.setSpeechRate(0.8f) // Vitesse légèrement ralentie pour la clarté
                tts.setPitch(1.0f)

                isInitialized = true
                onInitComplete()
            }
        }
    }

    /**
     * Vérifie si le guidage vocal est activé dans les paramètres
     */
    private suspend fun isVocalGuidanceEnabled(): Boolean {
        return try {
            val settings = settingsDao.getSettings().first()
            settings?.isVocalActive ?: true // Par défaut activé si pas de paramètres
        } catch (e: Exception) {
            true // Par défaut activé en cas d'erreur
        }
    }

    /**
     * Vérifie de manière synchrone si le vocal est activé (pour les cas où on ne peut pas utiliser suspend)
     */
    private fun isVocalGuidanceEnabledSync(): Boolean {
        return try {
            runBlocking {
                isVocalGuidanceEnabled()
            }
        } catch (e: Exception) {
            true // Par défaut activé en cas d'erreur
        }
    }

    /**
     * Méthode générique pour jouer un son MP3
     */
    private fun playSound(soundResId: Int) {
        if (!isVocalGuidanceEnabledSync()) return

        mediaPlayer?.release() // Libère l'ancien MediaPlayer si existant
        mediaPlayer = MediaPlayer.create(context, soundResId)
        mediaPlayer?.setOnCompletionListener {
            it.release()
        }
        mediaPlayer?.start()
    }

    fun jouerSonDebutNavigation() {
        if (!isVocalGuidanceEnabledSync()) return
        playSound(R.raw.start_navigation)
    }

    fun jouerSonFinNavigation() {
        if (!isVocalGuidanceEnabledSync()) return
        playSound(R.raw.end_navigation)
    }

    fun jouerAlerteObjet() {
        if (!isVocalGuidanceEnabledSync()) return
        playSound(R.raw.obstacle_alert)
    }

    fun jouerAlerteDeviation() {
        if (!isVocalGuidanceEnabledSync()) return
        playSound(R.raw.warning_deviation)
    }

    fun arreterSon() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.stop()
            }
            player.release()
        }
        mediaPlayer = null
    }

    /**
     * Annonce vocale de début de navigation
     */
    fun annoncerDebutNavigation() {
        if (!isVocalGuidanceEnabledSync()) return
        val message = "Début de la navigation. Écoutez attentivement les instructions."
        parler(message)
    }

    /**
     * Annonce vocale de fin de navigation
     */
    fun annoncerFinNavigation() {
        if (!isVocalGuidanceEnabledSync()) return
        val message = "Navigation terminée. Vous êtes arrivé à destination."
        parler(message)
    }

    /**
     * Interprète une commande Walk en instruction vocale
     */
    private fun interpreterWalk(walkCommand: Command.Walk): String {
        val distance = walkCommand.distance

        return when {
            distance < 1.0 -> "Continuez de marcher sur ${String.format("%.0f", distance * 100)} centimètres"
            distance < 10.0 -> "Continuez de marcher sur ${String.format("%.1f", distance)} mètres"
            distance < 100.0 -> "Continuez de marcher sur ${String.format("%.0f", distance)} mètres"
            distance < 1000.0 -> "Continuez de marcher sur ${String.format("%.0f", distance)} mètres, soit environ ${String.format("%.1f", distance/100)} pâtés de maisons"
            else -> "Continuez de marcher sur ${String.format("%.2f", distance/1000)} kilomètres"
        }
    }

    /**
     * Interprète une commande Rotate en instruction vocale
     */
    private fun interpreterRotate(rotateCommand: Command.Rotate): String {
        val degrees = rotateCommand.degree
        val direction = if (degrees > 0) "droite" else "gauche"
        val absoluteDegrees = kotlin.math.abs(degrees)

        return when {
            absoluteDegrees == 0 -> "Vous êtes dans la bonne direction"
            absoluteDegrees <= 15 -> "Tournez-vous légèrement vers la $direction"
            absoluteDegrees <= 45 -> "Tournez-vous vers la $direction d'environ $absoluteDegrees degrés"
            absoluteDegrees <= 90 -> "Tournez-vous vers la $direction d'un quart de tour"
            absoluteDegrees <= 135 -> "Tournez-vous vers la $direction d'environ $absoluteDegrees degrés"
            absoluteDegrees <= 180 -> "Tournez-vous vers la $direction d'un demi-tour"
            else -> "Faites demi-tour vers la $direction"
        }
    }

    /**
     * Interprète une commande individuelle
     */
    private fun interpreterCommande(command: Command): String {
        return when (command) {
            is Command.Walk -> interpreterWalk(command)
            is Command.Rotate -> interpreterRotate(command)
        }
    }

    /**
     * Méthode principale pour le guidage vocal
     */
    fun guidageVocal(commandes: List<Command>) {
        if (!isVocalGuidanceEnabledSync()) return

        // Jouer le son de début
        jouerSonDebutNavigation()

        // Attendre un peu puis annoncer le début
        Handler(Looper.getMainLooper()).postDelayed({
            annoncerDebutNavigation()

            // Attendre puis commencer les instructions
            Handler(Looper.getMainLooper()).postDelayed({
                when {
                    commandes.isEmpty() -> {
                        val messageArrivee = "Félicitations ! Vous êtes arrivé à destination"
                        parler(messageArrivee)
                        Handler(Looper.getMainLooper()).postDelayed({
                            annoncerFinNavigation()
                            jouerSonFinNavigation()
                        }, 2000)
                    }

                    commandes.size == 1 -> {
                        val instruction = interpreterCommande(commandes[0])
                        parler(instruction)
                        Handler(Looper.getMainLooper()).postDelayed({
                            annoncerFinNavigation()
                            jouerSonFinNavigation()
                        }, 3000)
                    }

                    else -> {
                        // Traitement séquentiel des commandes multiples
                        traiterCommandesSequentiellement(commandes, 0)
                    }
                }
            }, 2000)
        }, 1000)
    }

    /**
     * Version suspendante de guidageVocal pour les contextes de coroutines
     */
    suspend fun guidageVocalSuspend(commandes: List<Command>) {
        if (!isVocalGuidanceEnabled()) return

        // Déléguer à la version normale
        guidageVocal(commandes)
    }

    /**
     * Traite les commandes de manière séquentielle avec des pauses
     */
    private fun traiterCommandesSequentiellement(
        commandes: List<Command>,
        index: Int
    ) {
        if (!isVocalGuidanceEnabledSync()) return

        if (index >= commandes.size) {
            // Fin des commandes
            Handler(Looper.getMainLooper()).postDelayed({
                annoncerFinNavigation()
                jouerSonFinNavigation()
            }, 1000)
            return
        }

        val instruction = interpreterCommande(commandes[index])

        // Ajouter une pause entre les instructions pour la clarté
        val instructionAvecPause = if (index < commandes.size - 1) {
            "$instruction. Pause."
        } else {
            instruction
        }

        parler(instructionAvecPause)

        // Passer à la commande suivante après un délai
        Handler(Looper.getMainLooper()).postDelayed({
            traiterCommandesSequentiellement(commandes, index + 1)
        }, 3000) // Pause de 3 secondes entre les instructions
    }

    /**
     * Énonce un texte
     */
    fun parler(texte: String) {
        if (!isVocalGuidanceEnabledSync()) return

        if (!isInitialized) {
            // Si TTS n'est pas encore initialisé, attendre
            Handler(Looper.getMainLooper()).postDelayed({
                parler(texte)
            }, 100)
            return
        }

        textToSpeech?.speak(texte, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    /**
     * Version suspendante de parler
     */
    suspend fun parlerSuspend(texte: String) {
        if (!isVocalGuidanceEnabled()) return
        parler(texte)
    }

    fun arreter() {
        textToSpeech?.stop()
        arreterSon()
    }

    fun libererRessources() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null

        toneGenerator?.release()
        toneGenerator = null

        mediaPlayer?.release()
        mediaPlayer = null

        isInitialized = false
    }

    /**
     * Vérifie si le service TTS est prêt
     */
    fun estPret(): Boolean = isInitialized

    /**
     * Vérifie si un son MP3 est en cours de lecture
     */
    fun estEnCoursDeJouerSon(): Boolean {
        return try {
            mediaPlayer?.isPlaying == true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Méthode utilitaire pour créer des instructions de guidage complètes
     */
    fun creerInstructionComplete(commandes: List<Command>): String {
        return when {
            commandes.isEmpty() -> "Vous êtes arrivé à destination"
            commandes.size == 1 -> interpreterCommande(commandes[0])
            else -> {
                val instructions = commandes.map { interpreterCommande(it) }
                "Instructions de navigation : ${instructions.joinToString(". Ensuite, ")}."
            }
        }
    }

    /**
     * Obtient les paramètres actuels de façon asynchrone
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
}

/**
 * Classe utilitaire pour créer des exemples de commandes
 */
object ExemplesCommandes {

    fun exempleDestinationProche(): List<Command> = listOf(
        Command.Walk(5.2)
    )

    fun exempleAvecRotation(): List<Command> = listOf(
        Command.Rotate(45),
        Command.Walk(10.0)
    )

    fun exempleComplexe(): List<Command> = listOf(
        Command.Rotate(-30),
        Command.Walk(15.5),
        Command.Rotate(90),
        Command.Walk(8.3)
    )

    fun exempleArrivee(): List<Command> = emptyList()

    fun exempleNavigationLongue(): List<Command> = listOf(
        Command.Rotate(-90),
        Command.Walk(25.0),
        Command.Rotate(45),
        Command.Walk(12.5),
        Command.Rotate(90),
        Command.Walk(8.0)
    )

    fun exempleRotationsMultiples(): List<Command> = listOf(
        Command.Rotate(30),
        Command.Rotate(-60),
        Command.Rotate(90),
        Command.Walk(15.0)
    )
}