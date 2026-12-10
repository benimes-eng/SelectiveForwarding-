package com.example.selectivecallforwarder

import android.content.Context
import android.net.Uri
import android.telecom.Call
import android.telecom.CallScreeningService

/**
 * Incoming-call screening scaffold for Android 8.0 and later.
 *
 * CallScreeningService can allow or disallow an incoming call. It cannot
 * redirect an individual GSM call to another phone number. This service
 * deliberately allows every call until carrier-side selective forwarding
 * has been confirmed and integrated.
 */
class SelectiveCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val incomingNumber = normalize(callDetails.handle)

        val exceptions = getSharedPreferences("rules", Context.MODE_PRIVATE)
            .getStringSet("whitelist", emptySet())
            .orEmpty()
            .mapNotNull { normalize(Uri.fromParts("tel", it, null)) }
            .toSet()

        // This is only a local classification. It does not perform forwarding.
        @Suppress("UNUSED_VARIABLE")
        val isException = incomingNumber != null && incomingNumber in exceptions

        val response = CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()

        respondToCall(callDetails, response)
    }

    private fun normalize(uri: Uri?): String? {
        val rawNumber = uri?.schemeSpecificPart ?: return null
        val digits = rawNumber.filter(Char::isDigit)
        return digits.ifEmpty { null }
    }
}
