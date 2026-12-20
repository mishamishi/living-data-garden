package com.example.livingdatagarden.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.livingdatagarden.AppSettings
import com.example.livingdatagarden.GardenFont
import com.example.livingdatagarden.R
import com.example.livingdatagarden.model.DataMode
import com.example.livingdatagarden.rememberNow
import com.example.livingdatagarden.ui.GardenViewModel
import com.example.livingdatagarden.updatedLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.livingdatagarden.ui.components.ReactiveGarden
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import java.util.Calendar
import kotlin.math.roundToInt

private val Ink = Color(0xFF1A1A1A)
private val Muted = Color(0xFF6B6B6B)

private fun nowTime(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

@Composable
fun TexturedBox(
    @DrawableRes bg: Int,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.CenterStart,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier, contentAlignment = contentAlignment) {
        Image(
            painter = painterResource(bg),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )
        content()
    }
}

@Composable
fun GardenIllustration(modifier: Modifier = Modifier) {
    Box(modifier) {
        listOf(
            R.drawable.green_bloom,
            R.drawable.air_bloom,
            R.drawable.water_bloom,
            R.drawable.energy_bloom
        ).forEach { res ->
            Image(
                painter = painterResource(res),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@Composable
private fun Info(label: String, value: String) {
    Column {
        Text(label, fontFamily = GardenFont, fontSize = 11.sp, color = Muted)
        Text(value, fontFamily = GardenFont, fontSize = 17.sp, color = Ink)
    }
}

@Composable
private fun ToggleSegment(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.fillMaxHeight().clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Image(
                painter = painterResource(R.drawable.bg_toggle_selected),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.matchParentSize()
            )
        }
        Text(label, fontFamily = GardenFont, fontSize = 20.sp, color = Ink)
    }
}

@Composable
fun HomeScreen(
    vm: GardenViewModel,
    onDashboard: () -> Unit
) {
    val now by rememberNow()
    val state by vm.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFE1FDA1))))
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = updatedLabel(),
            fontFamily = GardenFont,
            fontSize = 13.sp,
            color = Ink,
            modifier = Modifier
                .clickable { AppSettings.lastUpdated = Date() }
                .padding(start = 12.dp, top = 4.dp, bottom = 8.dp, end = 12.dp)
        )

        TexturedBox(R.drawable.bg_bubble, Modifier.fillMaxWidth().height(84.dp)) {
            Text(
                text = "Air’s quality is great today, so the air flower bloomed. Water and energy flowers are doing great as well.",
                fontFamily = GardenFont,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = Ink,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        ReactiveGarden(state, Modifier.fillMaxWidth().height(220.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Image(
                painter = painterResource(R.drawable.logo_ldg),
                contentDescription = "Living Data Garden",
                modifier = Modifier.width(190.dp)
            )
            Box(
                Modifier
                    .width(150.dp)
                    .height(84.dp)
                    .clickable(onClick = onDashboard)
            ) {
                TexturedBox(
                    R.drawable.bg_expand,
                    Modifier.align(Alignment.BottomStart).fillMaxWidth().height(70.dp)
                ) {
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("Expand", fontFamily = GardenFont, fontSize = 11.sp, color = Muted)
                        Text("Dashboard", fontFamily = GardenFont, fontSize = 19.sp, color = Ink)
                    }
                }
                Image(
                    painter = painterResource(R.drawable.ic_expand_circle),
                    contentDescription = null,
                    modifier = Modifier.align(Alignment.TopEnd).size(48.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        TexturedBox(R.drawable.bg_live_data, Modifier.fillMaxWidth().height(44.dp)) {
            Text(
                "Live Data",
                fontFamily = GardenFont,
                fontSize = 20.sp,
                color = Ink,
                modifier = Modifier.padding(start = 28.dp)
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TexturedBox(R.drawable.bg_time, Modifier.weight(0.85f).fillMaxHeight()) {
                Column(Modifier.padding(start = 16.dp)) {
                    Text("PM", fontFamily = GardenFont, fontSize = 18.sp, color = Muted)
                    Text("6:32", fontFamily = GardenFont, fontSize = 42.sp, color = Ink)
                    Spacer(Modifier.height(12.dp))
                    Text("Tue 13 Oct,\nlocal time", fontFamily = GardenFont, fontSize = 12.sp, color = Ink)
                }
            }
            Column(
                modifier = Modifier.weight(1.6f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TexturedBox(R.drawable.bg_city, Modifier.weight(1.2f).fillMaxHeight()) {
                        Box(Modifier.padding(start = 14.dp)) { Info("City", "Mexico City") }
                    }
                    TexturedBox(R.drawable.bg_temp, Modifier.weight(1f).fillMaxHeight()) {
                        Box(Modifier.padding(start = 14.dp)) { Info("Temperature", "28°C") }
                    }
                }
                TexturedBox(R.drawable.bg_latlon, Modifier.fillMaxWidth().weight(1f)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Box(Modifier.weight(1f)) { Info("Latitude", "19.4326° N") }
                        Box(Modifier.weight(1f).padding(start = 12.dp)) { Info("Altitude", "2,240 m") }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        TexturedBox(
            R.drawable.bg_toggle,
            Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(52.dp)
        ) {
            Row(Modifier.fillMaxSize().padding(6.dp)) {
                ToggleSegment(
                    label = "Live",
                    selected = state.mode == DataMode.LIVE,
                    modifier = Modifier.weight(1f)
                ) { vm.setMode(DataMode.LIVE) }

                ToggleSegment(
                    label = "Manual",
                    selected = state.mode == DataMode.MANUAL,
                    modifier = Modifier.weight(1f)
                ) { vm.setMode(DataMode.MANUAL) }
            }
        }

        // Time travel: only in Manual mode
        if (state.mode == DataMode.MANUAL) {
            Spacer(Modifier.height(8.dp))
            val shownHour = state.hour ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 4.dp)
                ) {
                    Text("Time travel", fontFamily = GardenFont, fontSize = 11.sp, color = Muted)
                    Text(   // tap the time to go back to now
                        String.format(Locale.getDefault(), "%02d:00", shownHour),
                        fontFamily = GardenFont, fontSize = 17.sp, color = Ink,
                        modifier = Modifier.clickable { vm.setHour(null) }
                    )
                }
                Slider(
                    value = shownHour.toFloat(),
                    onValueChange = { vm.setHour(it.roundToInt()) },
                    valueRange = 0f..23f,
                    steps = 22,
                    colors = SliderDefaults.colors(
                        thumbColor = Ink,
                        activeTrackColor = Ink,
                        inactiveTrackColor = Color(0x33000000),
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Electricity data from Electricity Maps", fontFamily = GardenFont, fontSize = 8.sp, color = Ink)
            Text("Water data from CONAGUA", fontFamily = GardenFont, fontSize = 8.sp, color = Ink)
            Text("Air data from Open-Meteo", fontFamily = GardenFont, fontSize = 8.sp, color = Ink)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun HomePreview() {
    HomeScreen(vm = viewModel(), onDashboard = {})
}