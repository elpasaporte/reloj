package me.parham1995.reloj

import android.app.Application
import android.util.AtomicFile
import me.parham1995.reloj.data.AccountStore
import me.parham1995.reloj.data.KeystoreSecretBox
import java.io.File

/** Holds the one [AccountStore] that the activity reads and the listener service writes. */
class RelojApplication : Application() {
    val accounts: AccountStore by lazy {
        AccountStore(AtomicFile(File(noBackupFilesDir, "accounts.sealed")), KeystoreSecretBox())
    }
}
