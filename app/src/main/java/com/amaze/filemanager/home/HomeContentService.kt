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

import android.app.Service
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.RemoteException
import com.amaze.filemanager.ui.activities.MainActivity

class HomeContentService : Service() {
    private val launcher by lazy { ComponentName(this, MainActivity::class.java) }
    private val messenger = Messenger(Handler(Looper.getMainLooper(), ::reply))

    override fun onBind(intent: Intent) = messenger.binder.takeIf { intent.action == BIND_CONTENT }

    private fun reply(request: Message): Boolean {
        val caller = request.replyTo ?: return true
        if (
            request.what != REQUEST ||
            request.data.getInt("protocolMajor") != 1 ||
            request.data.getString("component")?.let(ComponentName::unflattenFromString) != launcher
        ) {
            return true
        }

        val grid = request.data.getBoolean("mediaGrid")
        val snapshot = HomeContentSnapshot.create(this, launcher, grid)
        try {
            caller.send(
                Message.obtain(null, SNAPSHOT).apply {
                    arg1 = request.arg1
                    data = Bundle().apply { putString("snapshot", snapshot) }
                },
            )
        } catch (_: RemoteException) {
            // The request may outlive the caller's session.
        }
        return true
    }

    private companion object {
        const val BIND_CONTENT = "com.gentv.tv.home.BIND_CONTENT"
        const val REQUEST = 1
        const val SNAPSHOT = 2
    }
}
