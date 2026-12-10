package com.example.selectivecallforwarder

import android.telecom.Call
import android.telecom.CallScreeningService
import android.content.Context
import android.net.Uri

/**
 * Android 9 (API 28) incoming-call screening scaffold.
 *
 * IMPORTANT:
 * CallScreeningService can allow or disallow a call. It cannot redirect an
 * individual GSM call to another phone number. This service deliberately
 * allows calls; it never rejects callers as a fake substitute for forwarding.
 */
class SelectiveCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(callDetails, CallResponse.Builder().setDisallowCall(false).build())
            return
        }

        val incoming = normalize(callDetails.handle)
        val exceptions = getSharedPreferences("rules", Context.MODE_PRIVATE)
            .getStringSet("whitelist", emptySet())
            .orEmpty()
            .mapNotNull { normalize(Uri.parse("tel:$it")) }
            .toSet()

        // Both exception and non-exception callers are currently allowed.
        // Carrier selective-forwarding support must be verified before
        // non-exception callers can be routed elsewhere.
        val isException = incoming != null && exceptions.contains(incoming)
        val response = CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()

        // Keep this variable for debugging / future carrier integration.
        @Suppress("UNUSED_VARIABLE")
        val reservedForFutureRoutingDecision = isException

        respondToCall(callDetails, response)
    }

    private fun normalize(uri: Uri?): String? {
        val raw = uri?.schemeSpecificPart ?: return null
        val digits = raw.filter { it.isDigit() }
        return digits.takeIf { it.isNotEmpty() }
    }
}
