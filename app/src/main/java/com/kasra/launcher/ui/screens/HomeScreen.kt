package com.kasra.launcher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kasra.launcher.model.AppInfo
import com.kasra.launcher.ui.components.IOSAppIcon
import com.kasra.launcher.ui.components.IOSDock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    apps: List<AppInfo>,
    loading: Boolean,
    onRefresh: () -> Unit,
    onLaunch: (AppInfo) -> Unit
) {
    val appsPerPage = 20
    val homePages = maxOf(1, (apps.size + appsPerPage - 1) / appsPerPage)
    val pagerState = rememberPagerState(pageCount = { homePages + 1 })
    val scope = rememberCoroutineScope()
    var libraryQuery by remember { mutableStateOf("") }
    var clock by remember { mutableStateOf(currentTime()) }
    var date by remember { mutableStateOf(currentDate()) }

    LaunchedEffect(Unit) {
        while (true) {
            clock = currentTime()
            date = currentDate()
            delay(30_000)
        }
    }

    BackHandler {
        libraryQuery = ""
        if (pagerState.currentPage != 0) {
            scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 30.dp, start = 10.dp, end = 10.dp, bottom = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "K A S R A",
                    color = Color.White,
                    fontSize = 12.sp,
                    letterSpacing = 4.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = clock,
                    color = Color.White,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = date,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                if (page == homePages) {
                    AppLibraryScreen(
                        apps = apps,
                        query = libraryQuery,
                        onQueryChange = { libraryQuery = it },
                        onLaunch = onLaunch
                    )
                } else {
                    val pageApps = apps.drop(page * appsPerPage).take(appsPerPage)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 5.dp,
                            end = 5.dp,
                            top = 12.dp,
                            bottom = 12.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(pageApps, key = { it.packageName }) { app ->
                            IOSAppIcon(app = app, onClick = { onLaunch(app) })
                        }
                    }
                    if (loading && pageApps.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    }
                }
            }

            if (pagerState.currentPage != homePages) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(homePages + 1) { index ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .sizeDot(if (pagerState.currentPage == index) 8.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pagerState.currentPage == index) Color.White
                                    else Color.White.copy(alpha = 0.45f)
                                )
                        )
                    }
                }
                IOSDock(
                    apps = apps,
                    onLaunch = onLaunch,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            } else {
                Spacer(Modifier.height(8.dp))
            }
        }

        if (loading && apps.isEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        }
    }
}

private fun Modifier.sizeDot(size: androidx.compose.ui.unit.Dp): Modifier =
    this.then(Modifier.size(size))

private fun currentTime(): String =
    SimpleDateFormat("HH:mm", Locale("fa", "IR")).format(Date())

private fun currentDate(): String =
    SimpleDateFormat("EEEE، d MMMM", Locale("fa", "IR")).format(Date())
