package com.example.malvoyantapp.Guidage

import android.content.Context
import com.example.malvoyantapp.data.model.settings.SettingsPreference
import com.example.malvoyantapp.data.model.settings.SettingsPreferenceDao
import com.example.malvoyantapp.navigation.data.Command
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Classe gestionnaire qui peut utiliser différents types de guidage
 * de manière polymorphe grâce à la classe abstraite Guidage
 */
class GuidageManager(
    private val context: Context,
    private val settingsDao: SettingsPreferenceDao,
    private val coroutineScope: CoroutineScope
) {

    private val guidageVocal: GuidageVocal = GuidageVocal(context, settingsDao)
    private val guidageHaptique: GuidageHaptique = GuidageHaptique(context, settingsDao)

    // Liste de tous les types de guidage disponibles
    private val guidages: List<Guidage> = listOf(guidageVocal, guidageHaptique)

    /**
     * Alerte tous les types de guidage activés en cas d'obstacle
     */
    fun alerterObstacleTousGuidages() {
        guidages.forEach { guidage ->
            coroutineScope.launch {
                if (guidage.isGuidageEnabled()) {
                    guidage.alerterObstacleSuspend()
                }
            }
        }
    }

    /**
     * Alerte de manière synchrone (version non-suspendante)
     */
    fun alerterObstacleTousGuidagesSync() {
        guidages.forEach { guidage ->
            guidage.alerterObstacle()
        }
    }

    /**
     * Alerte seulement le guidage vocal
     */
    fun alerterObstacleVocal() {
        guidageVocal.alerterObstacle()
    }

    /**
     * Alerte seulement le guidage haptique
     */
    fun alerterObstacleHaptique() {
        guidageHaptique.alerterObstacle()
    }

    /**
     * Démarre la navigation avec son + annonce vocale et vibration de succès
     */
    fun commencerNavigation() {
        // Son + annonce vocale
        guidageVocal.commencerNavigationComplete()

        // Vibration de succès pour confirmer le début
        guidageHaptique.success()
    }

    /**
     * Termine la navigation avec son + annonce vocale et vibration de succès
     */
    fun terminerNavigation() {
        // Son + annonce vocale
        guidageVocal.terminerNavigationComplete()

        // Vibration de succès pour confirmer la fin
        guidageHaptique.success()
    }

    /**
     * Guidage vocal complet avec gestion des succès haptiques
     */
    fun guidageVocalComplet(commandes: List<Command>) {
        // Démarrer la navigation avec tous les feedbacks
        commencerNavigation()

        // Traiter les commandes de guidage
        guidageVocal.guidageVocal(commandes)
    }

    /**
     * Version suspendante du guidage vocal complet
     */
    fun guidageVocalCompletSuspend(commandes: List<Command>) {
        coroutineScope.launch {
            // Démarrer la navigation avec tous les feedbacks
            commencerNavigation()

            // Traiter les commandes de guidage
            guidageVocal.guidageVocalSuspend(commandes)
        }
    }

    /**
     * Arrête tous les guidages en cours
     */
    fun arreterTousGuidages() {
        guidageVocal.arreter()
        guidageHaptique.stopVibration()
    }

    /**
     * Libère toutes les ressources
     */
    fun libererToutesRessources() {
        guidages.forEach { it.libererRessources() }
    }

    /**
     * Exemple d'utilisation polymorphe
     */
    fun exempleUtilisationPolymorphe() {
        // Grâce au polymorphisme, on peut traiter tous les guidages de la même manière
        guidages.forEach { guidage ->
            coroutineScope.launch {
                val settings = guidage.getSettings()
                println("Paramètres du guidage : $settings")

                if (guidage.isGuidageEnabled()) {
                    guidage.alerterObstacleSuspend()
                }
            }
        }
    }
}

/**
 * Exemple d'utilisation dans une activité
 */
class ExempleUtilisation {

    fun exempleDetectionObstacle(
        guidageManager: GuidageManager,
        obstacleDetecte: Boolean
    ) {
        if (obstacleDetecte) {
            // Déclenche l'alerte sur tous les types de guidage activés
            guidageManager.alerterObstacleTousGuidagesSync()
        }
    }

    fun exempleNavigationComplete(
        guidageManager: GuidageManager,
        commandes: List<Command>
    ) {
        // Utilisation du guidage complet avec début et fin automatiques
        guidageManager.guidageVocalComplet(commandes)
    }

    fun exempleUtilisationSpecifique(
        guidageVocal: GuidageVocal,
        guidageHaptique: GuidageHaptique
    ) {
        // Utilisation polymorphe avec la classe abstraite
        val guidages: List<Guidage> = listOf(guidageVocal, guidageHaptique)

        guidages.forEach { guidage ->
            // Chaque guidage implémente alerterObstacle à sa manière
            guidage.alerterObstacle()
        }

        // On peut aussi utiliser les méthodes spécifiques de chaque classe
        if (guidageVocal is GuidageVocal) {
            guidageVocal.parler("Attention, obstacle détecté!")
        }

        if (guidageHaptique is GuidageHaptique) {
            guidageHaptique.success() // Vibration de succès
        }
    }
}

/**
 * Factory pour créer les instances de guidage
 */
class GuidageFactory {

    companion object {
        fun creerGuidageVocal(
            context: Context,
            settingsDao: SettingsPreferenceDao,
            onInitComplete: () -> Unit = {}
        ): Guidage {
            return GuidageVocal(context, settingsDao, onInitComplete)
        }

        fun creerGuidageHaptique(
            context: Context,
            settingsDao: SettingsPreferenceDao
        ): Guidage {
            return GuidageHaptique(context, settingsDao)
        }

        fun creerTousLesGuidages(
            context: Context,
            settingsDao: SettingsPreferenceDao
        ): List<Guidage> {
            return listOf(
                creerGuidageVocal(context, settingsDao),
                creerGuidageHaptique(context, settingsDao)
            )
        }
    }
}

/**
 * Interface pour les observateurs d'obstacles
 */
interface ObstacleObserver {
    fun onObstacleDetecte()
    fun onObstacleElimine()
}

/**
 * Classe qui gère la détection d'obstacles et notifie les guidages
 */
class DetecteurObstacles(
    private val guidageManager: GuidageManager
) : ObstacleObserver {

    override fun onObstacleDetecte() {
        // Alerte tous les types de guidage
        guidageManager.alerterObstacleTousGuidagesSync()
    }

    override fun onObstacleElimine() {
        // Ici on pourrait ajouter une méthode pour signaler que l'obstacle est éliminé
        // Par exemple, un son différent ou une vibration différente
    }
}

/**
 * Exemple d'extension de la classe abstraite pour un nouveau type de guidage
 */
class GuidageLumineux(
    context: Context,
    settingsDao: SettingsPreferenceDao
) : Guidage(context, settingsDao) {

    // Simulation d'un contrôleur de LED/Flash
    private var isFlashAvailable = true

    override fun alerterObstacle() {
        // Implémentation spécifique : faire clignoter le flash
        if (isFlashAvailable) {
            flasherLumiere()
        }
    }

    override suspend fun alerterObstacleSuspend() {
        if (isGuidageEnabled()) {
            alerterObstacle()
        }
    }

    override suspend fun isGuidageEnabled(): Boolean {
        return try {
            val settings = settingsDao.getSettings().first()
            settings?.let {
                // Supposons qu'il y ait un paramètre pour le guidage lumineux
                // settings.isLuminousActive ?: false
                false // Pour l'exemple
            } ?: false
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getSettings(): SettingsPreference? {
        return settingsDao.getSettings().first()
    }

    override fun observeSettings(): Flow<SettingsPreference?> {
        return settingsDao.getSettings()
    }

    override fun libererRessources() {
        // Éteindre le flash si allumé
        eteindreLumiere()
    }

    private fun flasherLumiere() {
        // Simulation du clignotement du flash
        println("Flash: Clignotement pour alerter d'un obstacle")
    }

    private fun eteindreLumiere() {
        println("Flash: Éteint")
    }
}