package com.reitut.supereartrainer.updates

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import com.reitut.supereartrainer.App

class InstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val state = (context.applicationContext as? App ?: return).updater.state
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_SUCCESS -> state.value = UpdateState.UpToDate
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                // Without CLEAR_TASK, Android shows the screens left by an earlier attempt instead of this one.
                context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                // Android does not say when the user leaves that screen without answering, so the app must offer the update again.
                (state.value as? UpdateState.Installing)?.let { state.value = it.ready }
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> state.value = UpdateState.Failed("The update was cancelled.")
            else -> state.value = UpdateState.Failed("Android could not install the update.")
        }
    }
}
