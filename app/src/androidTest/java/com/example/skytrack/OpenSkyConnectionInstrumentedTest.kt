
package com.example.skytrack

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.skytrack.data.remote.OpenSkyConnectionTest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OpenSkyConnectionInstrumentedTest {

    @Test
    fun testOpenSkyConnection() = runBlocking {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val result = OpenSkyConnectionTest().testConnection()

        android.util.Log.d("SKYTRACK_OPENSKY", result)

        assertTrue(
            "OpenSky connection failed: $result",
            result.startsWith("SUCCESS")
        )
    }
}
