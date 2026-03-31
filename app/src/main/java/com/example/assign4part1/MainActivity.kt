package com.example.assign4part1

import android.content.Context
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.assign4part1.ui.theme.Assign4part1Theme
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var gyroscope: Sensor? = null
    private var rotX by mutableStateOf(0f)
    private var rotY by mutableStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        enableEdgeToEdge()
        setContent {
            Assign4part1Theme {
                Maze(rotX, rotY)
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        rotX = event.values[0]
        rotY = event.values[1]

    }

    override fun onResume() {
        super.onResume()
        gyroscope?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Assign4part1Theme {
        Greeting("Android")
    }
}

// asked ai for this one
fun collides(x: Float, y: Float, radius: Float, walls: List<Rect>): Boolean {
    for (wall in walls) {
        val closestX = x.coerceIn(wall.left, wall.right)
        val closestY = y.coerceIn(wall.top, wall.bottom)

        val dx = x - closestX
        val dy = y - closestY

        if (dx * dx + dy * dy < radius * radius) {
            return true
        }
    }
    return false
}

@Composable
fun Maze(rotX: Float, rotY: Float) {
    val ballRadius = 30f

    var ballX by remember { mutableStateOf(200f)}
    var ballY by remember { mutableStateOf(200f) }

    var velocityX by remember { mutableStateOf(0f) }
    var velocityY by remember { mutableStateOf(0f) }

    val sensitivity = 2.0f
    val friction = 0.95f

    val walls = listOf(
        Rect(300f, 0f, 320f, 600f),
        Rect(100f, 400f, 500f, 420f)
    )
    // asked ai for this one
    LaunchedEffect(rotX, rotY) {
        while (true) {

            // Convert rotation → velocity
            velocityX += -rotY * sensitivity
            velocityY += rotX * sensitivity

            // Apply friction
            velocityX *= friction
            velocityY *= friction

            val newX = ballX + velocityX
            val newY = ballY + velocityY

            if (!collides(newX, ballY, ballRadius, walls)) {
                ballX = newX
            } else {
                velocityX = 0f
            }

            if (!collides(ballX, newY, ballRadius, walls)) {
                ballY = newY
            } else {
                velocityY = 0f
            }
            delay(16L)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.Red,
                radius = ballRadius,
                center = Offset(ballX, ballY)
            )

            walls.forEach {
                drawRect(
                    color = Color.Blue,
                    topLeft = Offset(it.left, it.top),
                    size = Size(it.width, it.height)
                )
            }
        }
    }
}