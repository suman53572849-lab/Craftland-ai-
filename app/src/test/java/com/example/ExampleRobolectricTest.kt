package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameMode
import com.example.data.MapBlueprint
import com.example.data.MapTheme
import com.example.data.ObjectType
import com.example.data.PlacedObject
import com.example.data.TemplatesData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Craftland AI", appName)
    }

    @Test
    fun `verify pro templates contain valid game modes and spawns`() {
        val templates = TemplatesData.proTemplates
        assertTrue("Templates list should not be empty", templates.isNotEmpty())

        val rush1v1 = templates.firstOrNull { it.gameMode == GameMode.CLASH_SQUAD_1V1 }
        assertNotNull("1v1 Rush template should exist", rush1v1)
        assertTrue("1v1 template should have placed objects", rush1v1!!.objects.isNotEmpty())

        val spawnsA = rush1v1.objects.filter { it.type == ObjectType.SPAWN_A }
        val spawnsB = rush1v1.objects.filter { it.type == ObjectType.SPAWN_B }
        assertTrue("Should have Team A spawn points", spawnsA.isNotEmpty())
        assertTrue("Should have Team B spawn points", spawnsB.isNotEmpty())
        assertTrue("Settings should have infinite ammo for 1v1", rush1v1.settings.infiniteAmmo)
    }
}
