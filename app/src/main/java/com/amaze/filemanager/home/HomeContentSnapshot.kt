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

import android.content.ComponentName
import android.content.Context
import android.content.res.XmlResourceParser
import com.amaze.filemanager.R
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser

internal object HomeContentSnapshot {
    fun create(
        context: Context,
        launcher: ComponentName,
        grid: Boolean,
    ): String {
        val items = JSONArray()
        var title = ""
        context.resources.getXml(R.xml.home_default_grid).use { xml ->
            while (xml.next() != XmlPullParser.END_DOCUMENT) {
                if (xml.eventType != XmlPullParser.START_TAG) continue
                when (xml.name) {
                    "grid" -> title = xml.textAttribute(context, "title").orEmpty()
                    "item" -> {
                        if (!grid && items.length() == 6) break
                        items.put(xml.item(context, launcher, grid))
                    }
                }
            }
        }
        return JSONObject()
            .put("protocolMajor", 1)
            .put("snapshotId", if (grid) "file-tools-grid" else "file-tools-row")
            .put("template", if (grid) "media_grid" else "media_row")
            .put("title", title)
            .put("privacy", "public")
            .put("ttlSeconds", 300)
            .put("items", items)
            .toString()
    }

    private fun XmlResourceParser.item(
        context: Context,
        launcher: ComponentName,
        grid: Boolean,
    ): JSONObject {
        val id = getAttributeValue(null, "id")
        val action = getAttributeValue(null, "actionId")
        val image = getAttributeResourceValue(null, "image", 0)
        return JSONObject()
            .put("id", id)
            .put("title", textAttribute(context, "title"))
            .put("subtitle", textAttribute(context, "subtitle"))
            .put("activity", launcher.flattenToShortString())
            .put("actionId", action)
            .apply {
                if (image != 0) put("image", "android.resource://${context.packageName}/$image")
                if (grid) {
                    put("group", textAttribute(context, "group"))
                    if (getAttributeBooleanValue(null, "showCaption", false)) put("showCaption", true)
                    if (getAttributeBooleanValue(null, "imageAsBackground", false)) {
                        put("imageAsBackground", true)
                    }
                }
            }
    }

    private fun XmlResourceParser.textAttribute(
        context: Context,
        name: String,
    ): String? {
        val resourceId = getAttributeResourceValue(null, name, 0)
        return if (resourceId != 0) context.getString(resourceId) else getAttributeValue(null, name)
    }
}
