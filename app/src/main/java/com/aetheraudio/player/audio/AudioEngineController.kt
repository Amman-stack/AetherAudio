package com.aetheraudio.player.audio

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.os.Build
import com.aetheraudio.player.model.EqSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AudioEngineController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var equalizer: Equalizer? = null
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var currentAudioSessionId: Int = 0

    private val _isBitPerfectActive = MutableStateFlow(false)
    val isBitPerfectActive: StateFlow<Boolean> = _isBitPerfectActive.asStateFlow()

    private val _isUsbDacConnected = MutableStateFlow(false)
    val isUsbDacConnected: StateFlow<Boolean> = _isUsbDacConnected.asStateFlow()

    private var bitPerfectEnabledPref: Boolean = true
    private var currentEqSettings: EqSettings = EqSettings()

    // 10 standard audiophile target frequencies in Hz
    val targetFrequencies = listOf(32, 64, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            evaluateAudioDevices()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            evaluateAudioDevices()
        }
    }

    init {
        audioManager?.registerAudioDeviceCallback(deviceCallback, null)
        evaluateAudioDevices()
    }

    fun attachAudioSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentAudioSessionId) return
        currentAudioSessionId = audioSessionId

        releaseEqualizer()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    true, 10,
                    false, 0,
                    false, 0,
                    false
                ).build()

                val dp = DynamicsProcessing(0, audioSessionId, config)
                for (i in targetFrequencies.indices) {
                    val band = DynamicsProcessing.EqBand(true, targetFrequencies[i].toFloat(), 0f)
                    dp.setPreEqBandAllChannelsTo(i, band)
                }
                dynamicsProcessing = dp
                applyEqSettings(currentEqSettings)
                evaluateBitPerfectPipeline()
                return
            } catch (e: Exception) {
                // Fall back to legacy 5-band Equalizer if HAL rejects DynamicsProcessing
                releaseEqualizer()
                e.printStackTrace()
            }
        }

        try {
            val eq = Equalizer(0, audioSessionId)
            equalizer = eq
            applyEqSettings(currentEqSettings)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        evaluateBitPerfectPipeline()
    }

    fun setBitPerfectPreference(enabled: Boolean) {
        bitPerfectEnabledPref = enabled
        evaluateBitPerfectPipeline()
    }

    private fun evaluateAudioDevices() {
        if (audioManager == null) return
        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val hasUsb = devices.any {
            it.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
            it.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
            it.type == AudioDeviceInfo.TYPE_USB_ACCESSORY
        }
        _isUsbDacConnected.value = hasUsb
        evaluateBitPerfectPipeline()
    }

    private fun evaluateBitPerfectPipeline() {
        if (!bitPerfectEnabledPref) {
            _isBitPerfectActive.value = false
            return
        }

        val usbConnected = _isUsbDacConnected.value
        if (Build.VERSION.SDK_INT >= 34 && audioManager != null && usbConnected) {
            try {
                val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                val usbDevice = devices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
                    it.type == AudioDeviceInfo.TYPE_USB_HEADSET
                }

                if (usbDevice != null) {
                    val supportedMixers = audioManager.getSupportedMixerAttributes(usbDevice)
                    val supportsBitPerfect = supportedMixers.any {
                        it.mixerBehavior == android.media.AudioMixerAttributes.MIXER_BEHAVIOR_BIT_PERFECT
                    }
                    _isBitPerfectActive.value = supportsBitPerfect || supportedMixers.isNotEmpty()
                } else {
                    _isBitPerfectActive.value = false
                }
            } catch (e: Exception) {
                _isBitPerfectActive.value = usbConnected
            }
        } else {
            _isBitPerfectActive.value = usbConnected
        }
    }

    fun applyEqSettings(settings: EqSettings) {
        currentEqSettings = settings

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val dp = dynamicsProcessing
            if (dp != null) {
                try {
                    dp.enabled = !settings.isBypassed
                    if (!settings.isBypassed) {
                        for (i in targetFrequencies.indices) {
                            val gainDb = settings.bandLevels.getOrElse(i) { 0f }.coerceIn(-12f, 12f)
                            dp.setPreEqBandAllChannelsTo(
                                i,
                                DynamicsProcessing.EqBand(true, targetFrequencies[i].toFloat(), gainDb)
                            )
                        }
                    }
                    return
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        val eq = equalizer ?: return
        try {
            if (settings.isBypassed) {
                eq.enabled = false
                return
            }

            eq.enabled = true
            val numBands = eq.numberOfBands.toInt()
            if (numBands <= 0) return

            val minLevel = eq.bandLevelRange[0]
            val maxLevel = eq.bandLevelRange[1]

            for (bandIndex in 0 until numBands) {
                val centerFreqHz = eq.getCenterFreq(bandIndex.toShort()) / 1000
                val nearestIndex = findNearestTargetIndex(centerFreqHz)
                val levelDb = settings.bandLevels.getOrElse(nearestIndex) { 0f }
                val millibels = (levelDb * 100).toInt().coerceIn(minLevel.toInt(), maxLevel.toInt())
                eq.setBandLevel(bandIndex.toShort(), millibels.toShort())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun findNearestTargetIndex(freqHz: Int): Int {
        var minDiff = Int.MAX_VALUE
        var bestIndex = 0
        for ((index, target) in targetFrequencies.withIndex()) {
            val diff = kotlin.math.abs(freqHz - target)
            if (diff < minDiff) {
                minDiff = diff
                bestIndex = index
            }
        }
        return bestIndex
    }

    fun releaseEqualizer() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                dynamicsProcessing?.enabled = false
                dynamicsProcessing?.release()
            } catch (_: Exception) {}
            dynamicsProcessing = null
        }
        try {
            equalizer?.enabled = false
            equalizer?.release()
        } catch (_: Exception) {}
        equalizer = null
    }

    fun release() {
        releaseEqualizer()
        try {
            audioManager?.unregisterAudioDeviceCallback(deviceCallback)
        } catch (_: Exception) {}
    }
}
