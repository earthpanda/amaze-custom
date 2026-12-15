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

import android.content.Context
import android.content.Intent
import com.amaze.filemanager.ui.activities.AboutActivity
import com.amaze.filemanager.ui.activities.PreferencesActivity

enum class HomeDestination(val actionId: String) {
    STORAGE("storage"),
    RECENT("recent"),
    APPS("apps"),
    FTP("ftp"),
    SEARCH("search"),
    NETWORK("network"),
    SETTINGS("settings"),
    ABOUT("about"),
    UPDATE("update"),
    ;

    fun activityIntent(context: Context): Intent? =
        when (this) {
            SETTINGS, UPDATE ->
                Intent(Intent.ACTION_VIEW)
                    .setClass(context, PreferencesActivity::class.java)
                    .putExtra(EXTRA_ACTION_ID, actionId)
            ABOUT -> Intent(context, AboutActivity::class.java)
            else -> null
        }

    companion object {
        private const val EXTRA_ACTION_ID = "com.gentv.tv.home.ACTION_ID"

        @JvmStatic
        fun fromIntent(intent: Intent): HomeDestination? {
            if (intent.action != Intent.ACTION_VIEW) return null
            val actionId = intent.getStringExtra(EXTRA_ACTION_ID)
            return entries.firstOrNull { it.actionId == actionId }
        }
    }
}
