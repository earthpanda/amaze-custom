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

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.WeakHashMap

object AppUpdater {
    private class CheckState(var interactive: Boolean, var job: Job? = null)

    private val checks = WeakHashMap<Activity, CheckState>()
    private val dialogs = WeakHashMap<Activity, UpdateDialog>()

    @JvmStatic
    fun checkAndPrompt(
        activity: Activity,
        scope: CoroutineScope,
        repository: String,
        interactive: Boolean = true,
    ) {
        if (dialogs[activity]?.isShowing == true) return
        checks[activity]?.let { ongoing ->
            if (interactive) {
                ongoing.interactive = true
                Toast.makeText(activity, "正在检查更新", Toast.LENGTH_SHORT).show()
            }
            return
        }
        val state = CheckState(interactive)
        checks[activity] = state
        if (interactive) Toast.makeText(activity, "正在检查更新", Toast.LENGTH_SHORT).show()
        state.job =
            scope.launch(Dispatchers.Main.immediate) {
                try {
                    val release = check(activity, repository)
                    if (activity.isFinishing || activity.isDestroyed) return@launch
                    if (release == null) {
                        Log.i("AppUpdate", "没有新版本")
                        if (state.interactive) Toast.makeText(activity, "暂时没有更新", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.i("AppUpdate", "发现新版本 ${release.versionName}")
                        val dialog = UpdateDialog(activity, scope, release) { dialogs.remove(activity) }
                        dialogs[activity] = dialog
                        dialog.show()
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    Log.w("AppUpdate", "检查更新失败", error)
                    if (state.interactive && !activity.isFinishing && !activity.isDestroyed) {
                        Toast.makeText(activity, "检查更新失败，请稍后重试", Toast.LENGTH_SHORT).show()
                    }
                } finally {
                    checks.remove(activity)
                }
            }
    }

    @JvmStatic
    suspend fun check(
        context: Context,
        repository: String,
    ): AvailableRelease? = ReleaseSource.check(repository, UpdatePackage.currentCode(context))

    @JvmStatic
    fun cleanupInstalled(context: Context) = UpdatePackage.cleanupInstalled(context)
}
