package com.example.weatheringwithyou.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatheringwithyou.models.WeatherHistory
import com.example.weatheringwithyou.utils.WeatherIcons
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun WeatherCard(weather: WeatherHistory?) {
    if (weather == null) return

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    val backgroundEmoji = if (hour >= 18) "🌙" else WeatherIcons.weatherIconMap[weather.icon]

    val sunrise = remember(weather.sunrise) {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(weather.sunrise * 1000))
    }
    val sunset = remember(weather.sunset) {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(weather.sunset * 1000))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            /*.background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF73ABFF), Color(0xFF3F6AB7))
                )
            )*/
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = backgroundEmoji!!,
            fontSize = 160.sp,
            modifier = Modifier.align(Alignment.TopEnd)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "${weather.city}, ${weather.country}",
                style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                fontSize = 25.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = weather.temperatureInCelsius,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 60.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(50.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Text("🌅 Sunrise", color = Color.White, fontSize = 14.sp)
                Text(sunrise, color = Color.White, fontWeight = FontWeight.Medium)
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                Text("🌇 Sunset", color = Color.White, fontSize = 14.sp)
                Text(sunset, color = Color.White, fontWeight = FontWeight.Medium)
            }
        }
    }
}