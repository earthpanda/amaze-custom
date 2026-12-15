/*
 * Copyright (C) 2014-2026 Arpit Khurana <arpitkh96@gmail.com>, Vishal Nehra <vishalmeham2@gmail.com>,
 * Emmanuel Messulam<emmanuelbendavid@gmail.com>, Raymond Lai <airwave209gt at gmail.com> and Contributors.
 *
 * This file is part of Amaze File Manager.
 *
 * Amaze File Manager is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.amaze.filemanager.home

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.amaze.filemanager.R
import com.amaze.filemanager.ui.activities.MainActivity
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29], application = Application::class)
class HomeContentSnapshotTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val launcher = ComponentName(context, MainActivity::class.java)

    @Test
    fun gridUsesTheDeclaredLauncherAndNineActionableCards() {
        val launcherInfo = context.packageManager.getActivityInfo(launcher, PackageManager.GET_META_DATA)
        assertTrue(launcherInfo.exported)
        assertEquals(R.xml.home_default_grid, launcherInfo.metaData.getInt("com.gentv.tv.home.DEFAULT_GRID"))

        val snapshot = JSONObject(HomeContentSnapshot.create(context, launcher, grid = true))
        val items = snapshot.getJSONArray("items")
        assertEquals(1, snapshot.getInt("protocolMajor"))
        assertEquals("media_grid", snapshot.getString("template"))
        assertEquals("public", snapshot.getString("privacy"))
        assertFalse(snapshot.getString("snapshotId").isBlank())
        assertEquals(HomeDestination.entries.size, items.length())
        HomeDestination.entries.forEachIndexed { index, destination ->
            val item = items.getJSONObject(index)
            assertEquals(destination.actionId, item.getString("id"))
            assertEquals(destination.actionId, item.getString("actionId"))
            assertEquals(launcher, ComponentName.unflattenFromString(item.getString("activity")))
            assertTrue(item.getString("image").startsWith("android.resource://${context.packageName}/"))
            assertEquals(index in 1..2, item.optBoolean("showCaption"))
            assertEquals(index >= 3, item.optBoolean("imageAsBackground"))
            val intent = Intent(Intent.ACTION_VIEW).putExtra("com.gentv.tv.home.ACTION_ID", destination.actionId)
            assertEquals(destination, HomeDestination.fromIntent(intent))
            assertNull(HomeDestination.fromIntent(intent.setAction(Intent.ACTION_MAIN)))
        }
    }

    @Test
    fun olderHostReceivesSixItemsWithoutGridPresentationFlags() {
        val snapshot = JSONObject(HomeContentSnapshot.create(context, launcher, grid = false))
        val items = snapshot.getJSONArray("items")
        assertEquals("media_row", snapshot.getString("template"))
        assertFalse(snapshot.getString("snapshotId").isBlank())
        assertEquals(6, items.length())
        repeat(items.length()) { index ->
            val item = items.getJSONObject(index)
            assertEquals(HomeDestination.entries[index].actionId, item.getString("actionId"))
            assertFalse(item.has("imageAsBackground"))
            assertFalse(item.has("showCaption"))
        }
    }
}
