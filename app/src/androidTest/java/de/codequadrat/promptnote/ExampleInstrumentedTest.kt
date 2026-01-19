/**
 * ExampleInstrumentedTest.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 */

package de.codequadrat.promptnote

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("de.codequadrat.promptnote", appContext.packageName)
    }
}
