package com.personal.samsungirremote.ir

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.ConsumerIrManager
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

enum class EmitterState {
    /** ConsumerIrManager exists and reports an emitter. */
    READY,

    /** getSystemService returned null: this ROM exposes no consumer IR service at all. */
    NO_SERVICE,

    /** The service exists but hasIrEmitter() is false: no HAL behind it. */
    NO_EMITTER
}

sealed interface TransmitResult {
    data object Sent : TransmitResult
    data object NoEmitter : TransmitResult
    data class Failed(val message: String) : TransmitResult
}

/**
 * The one place that talks to ConsumerIrManager. Everything else in the app goes through here.
 */
class TvRemoteRepository(context: Context) {

    private val appContext = context.applicationContext

    private val manager: ConsumerIrManager? = try {
        appContext.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
    } catch (t: Throwable) {
        null
    }

    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "ir-transmit").apply { isDaemon = true }
    }

    private val lastError = AtomicReference<String?>(null)

    val hasSystemFeature: Boolean = try {
        appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CONSUMER_IR)
    } catch (t: Throwable) {
        false
    }

    val hasEmitter: Boolean = try {
        manager?.hasIrEmitter() == true
    } catch (t: Throwable) {
        false
    }

    val state: EmitterState = when {
        manager == null -> EmitterState.NO_SERVICE
        !hasEmitter -> EmitterState.NO_EMITTER
        else -> EmitterState.READY
    }

    val isReady: Boolean get() = state == EmitterState.READY

    val carrierRanges: List<IntRange> = try {
        manager?.carrierFrequencies?.map { IntRange(it.minFrequency, it.maxFrequency) } ?: emptyList()
    } catch (t: Throwable) {
        emptyList()
    }

    val frequency: Int = FrequencySelection.choose(FrequencySelection.DESIRED, carrierRanges)

    fun lastError(): String? = lastError.get()

    /**
     * Sends one frame on a single background thread. Safe to call from the main thread,
     * which is where every button press starts.
     */
    fun transmit(code: Int) {
        if (!isReady) {
            lastError.set("No IR emitter on this ROM")
            return
        }
        val pattern = Samsung32.encode(code)
        val carrier = frequency
        executor.execute {
            try {
                manager?.transmit(carrier, pattern)
                lastError.set(null)
            } catch (t: Throwable) {
                lastError.set(t.message ?: t.javaClass.simpleName)
            }
        }
    }

    /** Blocking send used by Diagnostics, so one frame can be reported on with its result. */
    fun transmitNow(code: Int): TransmitResult {
        if (!isReady) return TransmitResult.NoEmitter
        return try {
            manager?.transmit(frequency, Samsung32.encode(code))
            lastError.set(null)
            TransmitResult.Sent
        } catch (t: Throwable) {
            val message = t.message ?: t.javaClass.simpleName
            lastError.set(message)
            TransmitResult.Failed(message)
        }
    }
}
