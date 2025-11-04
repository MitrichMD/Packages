package com.mitrichmd.packages.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mitrichmd.packages.Apk
import com.mitrichmd.packages.R
import com.mitrichmd.packages.mapToApkList

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val packageManager = context.packageManager

    val apks = remember {
        val installedApplications = packageManager.getInstalledApplications(0)
            .sortedBy { it.loadLabel(packageManager).toString() }

        mapToApkList(installedApplications, packageManager)
    }

    var selectedApk by remember { mutableStateOf<Apk?>(null) }
    val listState = rememberLazyListState()

    BackHandler {
        if (selectedApk != null) {
            selectedApk = null
        } else {
            (context as Activity).finish()
        }
    }

    AnimatedContent(
        targetState = selectedApk,
        transitionSpec = {
            fadeIn(animationSpec = tween(300)).togetherWith(fadeOut(animationSpec = tween(300)))
        },
        label = stringResource(R.string.screen_transition)
    ) { apk ->
        when {
            apk == null -> {
                ExploreScreen(
                    apks = apks,
                    onItemClick = { selectedApk = it },
                    listState = listState
                )
            }

            else -> {
                DetailsScreen(
                    apk = apk,
                    onBackClick = { selectedApk = null }
                )
            }
        }
    }
}