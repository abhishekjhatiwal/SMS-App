package com.example.readwritesms.screen

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.readwritesms.data.SMSModel
import com.example.readwritesms.getAllSMS
import com.example.readwritesms.insertSMS
import com.example.readwritesms.requestDefaultSmsPackageChange

@Composable
fun SMSApp(context: Context) {
    var messages by remember { mutableStateOf<List<SMSModel>>(emptyList()) }
    var phoneNumber by remember { mutableStateOf("") }
    var messageBody by remember { mutableStateOf("") }
    var showDefaultSmsDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }

    // Launcher for changing default SMS app
    val smsAppLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            messages = getAllSMS(context)
        }
    }

    LaunchedEffect(Unit) {
        messages = getAllSMS(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
    ) {
        // Input Section
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = messageBody,
            onValueChange = { messageBody = it },
            label = { Text("Message") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    insertSMS(context, phoneNumber, messageBody)
                    phoneNumber = ""
                    messageBody = ""
                    messages = getAllSMS(context)
                }
            ) {
                Text("Save SMS")
            }

            Button(
                onClick = {
                    val isDefaultSmsApp = Telephony.Sms.getDefaultSmsPackage(context) == context.packageName
                    if (isDefaultSmsApp) {
                        showRestoreDialog = true
                    } else {
                        showDefaultSmsDialog = true
                    }
                }
            ) {
                Text("Change Default SMS handler")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Messages List
        LazyColumn {
            items(messages) { message ->
                MessageCard(message)
            }
        }
    }

    // Dialog for requesting default SMS app
    if (showDefaultSmsDialog) {
        AlertDialog(
            onDismissRequest = { showDefaultSmsDialog = false },
            title = { Text("Alert!") },
            text = {
                Text("This app needs to be temporarily set as the default SMS app to restore SMS.\n * After restoring all sms backup please change your default SMS handler.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDefaultSmsDialog = false
                        requestDefaultSmsPackageChange(context, smsAppLauncher)
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDefaultSmsDialog = false }
                ) {
                    Text("No")
                }
            }
        )
    }

    // Dialog for restoring default SMS app
    if (showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text("Change Default SMS Handler") },
            text = {
                Text("If you have successfully restored your SMS then make previous SMS app as default SMS handler")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreDialog = false
                        val intent = Intent(Intent.ACTION_MAIN)
                        intent.addCategory(Intent.CATEGORY_APP_MESSAGING)
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRestoreDialog = false }
                ) {
                    Text("No")
                }
            }
        )
    }
}