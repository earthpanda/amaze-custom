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

package com.example.appupdater

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ReleaseSourceTest {
    private val repository = "example/project"

    private fun manifest() =
        JSONObject()
            .put("schemaVersion", 1)
            .put("versionCode", 3)
            .put("versionName", "0.2.0")
            .put("apkUrl", "https://github.com/example/project/releases/download/v0.2.0/project.apk")
            .put("size", 1234)
            .put("sha256", "a".repeat(64))

    @Test fun newerReleaseUsesNumericVersionCode() {
        val release = ReleaseSource.parse(repository, 2, manifest())!!
        assertEquals(3L, release.versionCode)
        assertEquals("0.2.0", release.versionName)
        assertNull(ReleaseSource.parse(repository, 3, manifest()))
        assertNull(ReleaseSource.parse(repository, 4, manifest()))
    }

    @Test fun refusesInvalidSourceAndIntegrityMetadata() {
        fun rejected(data: JSONObject) = assertThrows(Exception::class.java) { ReleaseSource.parse(repository, 1, data) }
        rejected(manifest().put("apkUrl", "https://github.com/other/project/releases/download/v1/project.apk"))
        rejected(manifest().put("apkUrl", "http://github.com/example/project/releases/download/v1/project.apk"))
        rejected(manifest().put("apkUrl", "https://github.com/example/project/releases/download/v1/project.apk?token=x"))
        rejected(manifest().put("sha256", "invalid"))
        rejected(manifest().put("size", MAX_APK_BYTES + 1))
        rejected(manifest().put("schemaVersion", 2))
    }
}
