package com.marcadorbaralho.app.ui.screens.dice

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marcadorbaralho.app.ui.theme.appTopBarColors
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class CubeFaceSpec(
    val number: Int,
    val normal: Vec3,
    val uAxis: Vec3,
    val vAxis: Vec3
)

private val CUBE_FACES = listOf(
    CubeFaceSpec(1, Vec3(0f, 0f, 1f), Vec3(1f, 0f, 0f), Vec3(0f, 1f, 0f)),
    CubeFaceSpec(6, Vec3(0f, 0f, -1f), Vec3(-1f, 0f, 0f), Vec3(0f, 1f, 0f)),
    CubeFaceSpec(2, Vec3(1f, 0f, 0f), Vec3(0f, 0f, -1f), Vec3(0f, 1f, 0f)),
    CubeFaceSpec(5, Vec3(-1f, 0f, 0f), Vec3(0f, 0f, 1f), Vec3(0f, 1f, 0f)),
    CubeFaceSpec(3, Vec3(0f, -1f, 0f), Vec3(1f, 0f, 0f), Vec3(0f, 0f, 1f)),
    CubeFaceSpec(4, Vec3(0f, 1f, 0f), Vec3(1f, 0f, 0f), Vec3(0f, 0f, -1f))
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiceRollerScreen(onBack: () -> Unit) {
    var currentFace by remember { mutableIntStateOf(1) }
    var isRolling by remember { mutableStateOf(false) }
    var rollHistory by remember { mutableStateOf<List<Int>>(emptyList()) }

    // Inicia levemente inclinado em 3D para mostrar profundidade do cubo
    val rotX = remember { Animatable(-18f) }
    val rotY = remember { Animatable(24f) }
    val rotZ = remember { Animatable(0f) }
    val jumpScale = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    fun targetAnglesForFace(face: Int): Pair<Float, Float> = when (face) {
        1 -> 0f to 0f
        2 -> 0f to -90f
        3 -> -90f to 0f
        4 -> 90f to 0f
        5 -> 0f to 90f
        else -> 0f to 180f
    }

    fun rollDice() {
        if (isRolling) return
        scope.launch {
            isRolling = true
            val finalValue = Random.nextInt(1, 7)
            val (baseRx, baseRy) = targetAnglesForFace(finalValue)

            // Adiciona voltas completas extras em 3D e um leve ângulo estético ao pousar
            val extraTurnsX = 360f * Random.nextInt(2, 4)
            val extraTurnsY = 360f * Random.nextInt(2, 4)
            val extraTurnsZ = 360f * Random.nextInt(1, 3)

            val nextRx = (rotX.value - (rotX.value % 360f)) + extraTurnsX + baseRx - 14f
            val nextRy = (rotY.value - (rotY.value % 360f)) + extraTurnsY + baseRy + 18f
            val nextRz = (rotZ.value - (rotZ.value % 360f)) + extraTurnsZ

            val j1 = launch {
                rotX.animateTo(nextRx, animationSpec = tween(900, easing = FastOutSlowInEasing))
            }
            val j2 = launch {
                rotY.animateTo(nextRy, animationSpec = tween(900, easing = FastOutSlowInEasing))
            }
            val j3 = launch {
                rotZ.animateTo(nextRz, animationSpec = tween(900, easing = FastOutSlowInEasing))
            }
            val j4 = launch {
                jumpScale.animateTo(1.22f, animationSpec = tween(320))
                jumpScale.animateTo(0.95f, animationSpec = tween(260))
                jumpScale.animateTo(1f, animationSpec = tween(320))
            }

            j1.join()
            j2.join()
            j3.join()
            j4.join()

            currentFace = finalValue
            rollHistory = (listOf(finalValue) + rollHistory).take(12)
            isRolling = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = appTopBarColors(),
                title = { Text("Dado 3D (6 lados)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Toque no dado 3D ou no botão abaixo para girar",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(240.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !isRolling
                        ) { rollDice() }
                ) {
                    Dice3DCube(
                        rotXDeg = rotX.value,
                        rotYDeg = rotY.value,
                        rotZDeg = rotZ.value,
                        scale = jumpScale.value,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = if (isRolling) "Girando dado 3D..." else "Resultado: $currentFace",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Button(
                    onClick = { rollDice() },
                    enabled = !isRolling,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(Icons.Default.Casino, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRolling) "Girando..." else "Girar Dado",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Últimas jogadas", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            if (rollHistory.isNotEmpty()) {
                                IconButton(onClick = { rollHistory = emptyList() }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.DeleteSweep, contentDescription = "Limpar histórico")
                                }
                            }
                        }
                        if (rollHistory.isEmpty()) {
                            Text(
                                "Nenhuma jogada ainda.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rollHistory.forEach { num ->
                                    AssistChip(onClick = {}, label = { Text(num.toString(), fontWeight = FontWeight.Bold) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Dice3DCube(
    rotXDeg: Float,
    rotYDeg: Float,
    rotZDeg: Float,
    scale: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val halfSize = size.minDimension * 0.25f * scale
        val cameraDistance = size.minDimension * 1.45f

        // Sombra projetada no "chão" abaixo do cubo
        drawOval(
            color = Color(0x28000000),
            topLeft = Offset(center.x - halfSize * 1.1f, center.y + halfSize * 1.35f),
            size = androidx.compose.ui.geometry.Size(halfSize * 2.2f, halfSize * 0.42f)
        )

        val visibleFaces = CUBE_FACES.mapNotNull { face ->
            val rotNormal = rotate3D(face.normal, rotXDeg, rotYDeg, rotZDeg)
            // Back-face culling: só desenha faces viradas para a câmera
            if (rotNormal.z <= 0.01f) return@mapNotNull null

            val corners3D = listOf(
                add3D(scale3D(face.normal, halfSize), add3D(scale3D(face.uAxis, -halfSize), scale3D(face.vAxis, -halfSize))),
                add3D(scale3D(face.normal, halfSize), add3D(scale3D(face.uAxis, halfSize), scale3D(face.vAxis, -halfSize))),
                add3D(scale3D(face.normal, halfSize), add3D(scale3D(face.uAxis, halfSize), scale3D(face.vAxis, halfSize))),
                add3D(scale3D(face.normal, halfSize), add3D(scale3D(face.uAxis, -halfSize), scale3D(face.vAxis, halfSize)))
            ).map { rotate3D(it, rotXDeg, rotYDeg, rotZDeg) }

            val avgZ = corners3D.sumOf { it.z.toDouble() }.toFloat() / 4f
            Triple(face, rotNormal, corners3D to avgZ)
        }.sortedBy { it.third.second }

        visibleFaces.forEach { (face, rotNormal, pair) ->
            val corners3D = pair.first
            val projected = corners3D.map { project3D(it, center, cameraDistance) }

            val facePath = Path().apply {
                moveTo(projected[0].x, projected[0].y)
                lineTo(projected[1].x, projected[1].y)
                lineTo(projected[2].x, projected[2].y)
                lineTo(projected[3].x, projected[3].y)
                close()
            }

            // Iluminação 3D simples baseada no ângulo da normal
            val lightIntensity = (0.76f + 0.24f * rotNormal.z).coerceIn(0.68f, 1f)
            val faceFill = Color(
                red = lightIntensity,
                green = lightIntensity,
                blue = (lightIntensity * 0.98f).coerceAtMost(1f),
                alpha = 1f
            )

            drawPath(path = facePath, color = faceFill)
            drawPath(
                path = facePath,
                color = accentColor.copy(alpha = 0.65f),
                style = Stroke(width = 3.5f, join = StrokeJoin.Round)
            )

            // Desenha os pips (bolinhas) da face projetados em perspectiva 3D
            val pipColor = if (face.number == 1) Color(0xFFDC2626) else Color(0xFF141B17)
            val pipRadiusFactor = if (face.number == 1) 0.22f else 0.16f
            val pipOffsets = pipOffsetsForFace(face.number)

            pipOffsets.forEach { (u, v) ->
                val pipCenter3D = add3D(
                    scale3D(face.normal, halfSize * 1.005f),
                    add3D(scale3D(face.uAxis, u * halfSize), scale3D(face.vAxis, v * halfSize))
                )
                val pipPath = Path()
                val segments = 14
                for (i in 0 until segments) {
                    val angle = (2.0 * PI * i / segments).toFloat()
                    val du = cos(angle) * pipRadiusFactor * halfSize
                    val dv = sin(angle) * pipRadiusFactor * halfSize
                    val worldPt = add3D(
                        pipCenter3D,
                        add3D(scale3D(face.uAxis, du), scale3D(face.vAxis, dv))
                    )
                    val rotatedPt = rotate3D(worldPt, rotXDeg, rotYDeg, rotZDeg)
                    val screenPt = project3D(rotatedPt, center, cameraDistance)
                    if (i == 0) pipPath.moveTo(screenPt.x, screenPt.y) else pipPath.lineTo(screenPt.x, screenPt.y)
                }
                pipPath.close()
                drawPath(path = pipPath, color = pipColor)
            }
        }
    }
}

private fun pipOffsetsForFace(face: Int): List<Pair<Float, Float>> = when (face) {
    1 -> listOf(0f to 0f)
    2 -> listOf(-0.46f to -0.46f, 0.46f to 0.46f)
    3 -> listOf(-0.48f to -0.48f, 0f to 0f, 0.48f to 0.48f)
    4 -> listOf(-0.46f to -0.46f, 0.46f to -0.46f, -0.46f to 0.46f, 0.46f to 0.46f)
    5 -> listOf(-0.48f to -0.48f, 0.48f to -0.48f, 0f to 0f, -0.48f to 0.48f, 0.48f to 0.48f)
    else -> listOf(
        -0.46f to -0.50f, 0.46f to -0.50f,
        -0.46f to 0f, 0.46f to 0f,
        -0.46f to 0.50f, 0.46f to 0.50f
    )
}

private fun rotate3D(v: Vec3, rxDeg: Float, ryDeg: Float, rzDeg: Float): Vec3 {
    val rx = (rxDeg * PI / 180.0).toFloat()
    val ry = (ryDeg * PI / 180.0).toFloat()
    val rz = (rzDeg * PI / 180.0).toFloat()

    // Rotação em X
    val y1 = v.y * cos(rx) - v.z * sin(rx)
    val z1 = v.y * sin(rx) + v.z * cos(rx)
    val x1 = v.x

    // Rotação em Y
    val x2 = x1 * cos(ry) + z1 * sin(ry)
    val z2 = -x1 * sin(ry) + z1 * cos(ry)
    val y2 = y1

    // Rotação em Z
    val x3 = x2 * cos(rz) - y2 * sin(rz)
    val y3 = x2 * sin(rz) + y2 * cos(rz)

    return Vec3(x3, y3, z2)
}

private fun project3D(v: Vec3, center: Offset, cameraDistance: Float): Offset {
    val denom = (cameraDistance - v.z).coerceAtLeast(40f)
    val factor = cameraDistance / denom
    return Offset(center.x + v.x * factor, center.y + v.y * factor)
}

private fun add3D(a: Vec3, b: Vec3) = Vec3(a.x + b.x, a.y + b.y, a.z + b.z)
private fun scale3D(v: Vec3, s: Float) = Vec3(v.x * s, v.y * s, v.z * s)
