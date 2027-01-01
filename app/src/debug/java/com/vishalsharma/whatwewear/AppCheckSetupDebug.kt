package com.vishalsharma.whatwewear

import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

// DEBUG builds only (your phone and the emulator when you press Run).
// The debug provider prints a secret in Logcat the first time. Register it in
// Firebase Console > App Check > your app > Manage debug tokens.
object AppCheckSetup {
    fun install() {
        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )
    }
}
