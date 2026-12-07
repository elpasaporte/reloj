package me.parham1995.reloj.sync

import android.content.Context
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.tasks.await
import me.parham1995.reloj.totp.Protocol

/** Asks pasaporte-android to send its picked accounts again. False when no phone with it is reachable. */
suspend fun askPhone(context: Context): Boolean =
    try {
        val nodes =
            Wearable
                .getCapabilityClient(context)
                .getCapability(Protocol.PHONE_CAPABILITY, CapabilityClient.FILTER_REACHABLE)
                .await()
                .nodes
        val phone = nodes.firstOrNull { it.isNearby } ?: nodes.firstOrNull()
        if (phone == null) {
            false
        } else {
            Wearable.getMessageClient(context).sendMessage(phone.id, Protocol.REQUEST_PATH, ByteArray(0)).await()
            true
        }
    } catch (_: ApiException) {
        false
    }
