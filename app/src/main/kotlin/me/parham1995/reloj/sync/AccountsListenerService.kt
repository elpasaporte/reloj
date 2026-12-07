package me.parham1995.reloj.sync

import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import me.parham1995.reloj.RelojApplication

/**
 * Receives the accounts from the phone. Google Play services starts it for
 * messages on the manifest's path, and only from an app with this app's id and
 * signing certificate.
 */
class AccountsListenerService : WearableListenerService() {
    override fun onMessageReceived(messageEvent: MessageEvent) {
        Inbox((application as RelojApplication).accounts).receive(messageEvent.path, messageEvent.data)
    }
}
