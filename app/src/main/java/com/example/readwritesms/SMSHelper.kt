package com.example.readwritesms

import android.app.role.RoleManager
import android.app.role.RoleManager.ROLE_SMS
import android.content.ContentValues
import android.content.Context
import android.content.Context.ROLE_SERVICE
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.provider.Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT
import android.provider.Telephony.Sms.Intents.EXTRA_PACKAGE_NAME
import androidx.activity.result.ActivityResultLauncher
import com.example.readwritesms.data.SMSModel

fun getAllSMS(context: Context): List<SMSModel> {
    val smsList = mutableListOf<SMSModel>()

    try {
        val cursor = context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE
            ),
            null,
            null,
            Telephony.Sms.DEFAULT_SORT_ORDER
        )

        cursor?.use {
            val addressIndex = it.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndex(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndex(Telephony.Sms.DATE)

            while (it.moveToNext()) {
                val address = it.getString(addressIndex)
                val body = it.getString(bodyIndex)
                val date = java.util.Date(it.getLong(dateIndex)).toString()

                smsList.add(SMSModel(address, body, date))
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    return smsList
}

fun insertSMS(context: Context, address: String, body: String) {
    try {
        val values = ContentValues().apply {
            put(Telephony.Sms.ADDRESS, address)
            put(Telephony.Sms.BODY, body)
            put(Telephony.Sms.DATE, System.currentTimeMillis())
            put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_INBOX)
        }

        context.contentResolver.insert(Telephony.Sms.CONTENT_URI, values)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun requestDefaultSmsPackageChange(
    context: Context,
    launcher: ActivityResultLauncher<Intent>
) {
    try {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(ROLE_SERVICE) as RoleManager
            roleManager.createRequestRoleIntent(ROLE_SMS)
        } else {
            Intent(ACTION_CHANGE_DEFAULT).apply {
                putExtra(EXTRA_PACKAGE_NAME, context.packageName)
            }
        }
        launcher.launch(intent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}