package com.example.whatsapp.presentation.updatescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.whatsapp.R
import com.example.whatsapp.presentation.bottomnavigation.BottomNavigationBar
import com.example.whatsapp.presentation.navigation.Routes

@Composable
fun UpdateScreen(navHostController: NavHostController) {
    val scrollState = rememberScrollState()

    val sampleStatus = listOf(
        StatusData(R.drawable.shahyan, name = "شايان أحمد", time = "الآن"),
        StatusData(R.drawable.salleh, name = "صالح حياة", time = "منذ 10 دقائق"),
        StatusData(R.drawable.haider, name = "حيدر علي", time = "منذ ساعة"),
        StatusData(R.drawable.mrbeast, name = "مستر بيست", time = "منذ 10 ساعات")
    )

    val sampleChannels = listOf(
        Channel(R.drawable.talal, name = "طلال فاينز", description = "محتوى ترفيهي يومي"),
        Channel(R.drawable.taimoor, name = "تيمور وشركاه", description = "أخبار ومواقف طريفة"),
        Channel(R.drawable.whatsapp_icon, name = "واتساب", description = "أحدث الأخبار والتحديثات حول العالم"),
        Channel(R.drawable.mrbeast, name = "مستر بيست", description = "تحديات وفيديوهات حصرية")
    )

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {},
                containerColor = colorResource(id = R.color.light_green),
                modifier = Modifier.size(60.dp),
                contentColor = Color.White
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.camera),
                    contentDescription = stringResource(R.string.action_camera),
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        bottomBar = {
            BottomNavigationBar(
                navHostController = navHostController,
                selectedItem = 1,
                onClick = { index ->
                    when (index) {
                        0 -> if (navHostController.currentDestination?.route != Routes.HomeScreen.route) {
                            navHostController.navigate(Routes.HomeScreen.route) {
                                popUpTo(Routes.HomeScreen.route) { inclusive = true }
                            }
                        }
                        1 -> if (navHostController.currentDestination?.route != Routes.UpdateScreen.route) {
                            navHostController.navigate(Routes.UpdateScreen.route)
                        }
                        2 -> if (navHostController.currentDestination?.route != Routes.CommunitiesScreen.route) {
                            navHostController.navigate(Routes.CommunitiesScreen.route)
                        }
                        3 -> if (navHostController.currentDestination?.route != Routes.CallScreen.route) {
                            navHostController.navigate(Routes.CallScreen.route)
                        }
                    }
                }
            )
        },
        topBar = { TopBar() }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
        ) {
            Text(
                text = stringResource(R.string.updates_status),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            MyStatus()

            sampleStatus.forEach { StatusItem(statusData = it) }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()

            Text(
                text = stringResource(R.string.updates_channels),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = stringResource(R.string.updates_channels_desc),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.updates_find_channels),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            sampleChannels.forEach { ChannelItemDesign(channel = it) }
        }
    }
}