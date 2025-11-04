package com.mitrichmd.packages.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.drawablepainter.DrawablePainter
import com.mitrichmd.packages.Apk
import com.mitrichmd.packages.R
import com.mitrichmd.packages.calculateFileSha256
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DetailsScreen(
    apk: Apk,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var sha256 by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(apk.filePath) {
        if (apk.filePath != null && sha256 == null) {
            sha256 = withContext(Dispatchers.IO) {
                try {
                    calculateFileSha256(apk.filePath)
                } catch (e: Exception) {
                    e.printStackTrace()
                    context.getString(R.string.error_calculating_checksum)
                }
            }
        }
    }

    val newApk = apk.copy(sha256Hex = sha256)

    Scaffold() { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                newApk.icon?.let {
                    Image(
                        painter = DrawablePainter(newApk.icon),
                        contentDescription = stringResource(R.string.application_icon),
                        modifier = Modifier.size(72.dp)
                    )
                }
                Spacer(modifier = Modifier.padding(12.dp))
                Text(
                    text = newApk.appLabel,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    text = stringResource(R.string.version) + "${newApk.versionName}",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(R.string.pack) + newApk.packageName,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Text(
                    text = stringResource(R.string.sha_256) +
                            (newApk.sha256Hex ?: stringResource(R.string.calculating)),
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.padding(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Button(
                    onClick = { onBackClick() }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.go_back)
                    )
                    Spacer(modifier = Modifier.padding(12.dp))
                    Text(
                        text = stringResource(R.string.back),
                        fontSize = 18.sp
                    )
                }
                apk.launchIntent?.let {
                    Button(
                        onClick = {
                            context.startActivity(apk.launchIntent)
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.launch),
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.padding(12.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Launch,
                            contentDescription = stringResource(R.string.launch_application)
                        )
                    }
                }
            }
        }
    }
}