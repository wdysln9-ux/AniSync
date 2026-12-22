package com.anisync.android.data.network

import android.util.Log
import com.anisync.android.util.DiagnosticLog

/**
 * The network layer's logging seam.
 *
 * `android.util.Log` is a stub on the JVM that throws rather than returning, which is why the gate
 * and the interceptors could not be unit tested without switching the whole test source set to
 * `returnDefaultValues`. That flag silences every Android stub in every test, so a test that
 * wandered into an Android API would quietly get a zero instead of failing loudly. One seam here is
 * cheaper than that trade.
 *
 * Tests set [enabled] to false. Nothing else touches it.
 */
internal object NetLog {

    @Volatile
    var enabled: Boolean = true

    fun d(tag: String, message: () -> String) {
        if (enabled) message().let { Log.d(tag, it); DiagnosticLog.append(tag, "D", it) }
    }

    fun i(tag: String, message: () -> String) {
        if (enabled) message().let { Log.i(tag, it); DiagnosticLog.append(tag, "I", it) }
    }

    fun w(tag: String, message: () -> String) {
        if (enabled) message().let { Log.w(tag, it); DiagnosticLog.append(tag, "W", it) }
    }
}
