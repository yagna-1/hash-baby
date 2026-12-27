package app.hashbaby

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp

/** Our own little drawings, each on a fixed grid that is scaled to the asked width. */
@Composable
private fun Toy(width: Dp, gridW: Float, gridH: Float, modifier: Modifier, draw: DrawScope.() -> Unit) =
    Canvas(modifier.width(width).height(width * (gridH / gridW))) {
        scale(size.width / gridW, pivot = Offset.Zero) { draw() }
    }

private fun DrawScope.dot(x: Float, y: Float, r: Float, c: Color) = drawCircle(c, r, Offset(x, y))
private fun DrawScope.oval(x: Float, y: Float, rx: Float, ry: Float, c: Color) =
    drawOval(c, Offset(x - rx, y - ry), Size(rx * 2, ry * 2))
private fun DrawScope.shape(d: String, c: Color) = drawPath(PathParser().parsePathString(d).toPath(), c)
private fun DrawScope.line(d: String, c: Color, w: Float) =
    drawPath(PathParser().parsePathString(d).toPath(), c, style = Stroke(w, cap = StrokeCap.Round))
private fun DrawScope.box(x: Float, y: Float, w: Float, h: Float, r: Float, c: Color) =
    drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r))

@Composable
fun Teddy(width: Dp, modifier: Modifier = Modifier, bow: Color = Candy.coral) = Toy(width, 120f, 132f, modifier) {
    val fur = Color(0xFFC98B5B); val pad = Color(0xFFF3D3B0); val ink = Color(0xFF4A2F22)
    for (x in listOf(30f, 90f)) { dot(x, 24f, 17f, fur); dot(x, 24f, 8f, pad) }
    rotate(30f, Offset(22f, 86f)) { oval(22f, 86f, 13f, 20f, fur) }
    rotate(-30f, Offset(98f, 86f)) { oval(98f, 86f, 13f, 20f, fur) }
    oval(60f, 93f, 32f, 30f, fur); dot(60f, 98f, 19f, pad)
    for (x in listOf(36f, 84f)) { dot(x, 116f, 14f, fur); dot(x, 117f, 7f, pad) }
    dot(60f, 46f, 35f, fur); oval(60f, 58f, 18f, 14f, pad)
    for (x in listOf(47f, 73f)) { dot(x, 42f, 4.5f, ink); dot(x + 1.5f, 40.5f, 1.5f, Color.White) }
    oval(60f, 52f, 6f, 4.5f, ink)
    line("M60 56v6M52 63q8 7 16 0", ink, 2.4f)
    for (x in listOf(37f, 83f)) dot(x, 54f, 5f, Color(0x8CFF9C9C))
    shape("M60 80l-15-8v16zM60 80l15-8v16z", bow); dot(60f, 80f, 5f, bow)
}

@Composable
fun Blocks(width: Dp, modifier: Modifier = Modifier) = Toy(width, 100f, 92f, modifier) {
    fun block(x: Float, y: Float, c: Color, turn: Float, mark: Int) = rotate(turn, Offset(x + 20, y + 20)) {
        box(x, y, 40f, 40f, 8f, c); box(x + 6, y + 6, 28f, 28f, 5f, Color.White)
        when (mark) {
            0 -> dot(x + 20, y + 20, 8f, c)
            1 -> shape("M${x + 20} ${y + 11}l9 17h-18z", c)
            else -> box(x + 12, y + 12, 16f, 16f, 2f, c)
        }
    }
    block(5f, 46f, Candy.coral, -4f, 0); block(52f, 46f, Candy.sky, 5f, 1); block(28f, 6f, Candy.sun, -9f, 2)
}

@Composable
fun Duck(width: Dp, modifier: Modifier = Modifier) = Toy(width, 100f, 80f, modifier) {
    val body = Color(0xFFFFD23F)
    oval(52f, 54f, 36f, 22f, body); dot(34f, 28f, 20f, body)
    shape("M16 28q-14 2-14 8q10 6 20-1z", Color(0xFFFF8A3D))
    dot(30f, 23f, 3.5f, Color(0xFF3B2A1A))
    shape("M52 50q16-8 28 2q-12 16-28-2z", Color(0xFFF5B700))
}

@Composable
fun Rings(width: Dp, modifier: Modifier = Modifier) = Toy(width, 90f, 90f, modifier) {
    box(41f, 8f, 8f, 78f, 4f, Color(0xFFB98A63))
    box(7f, 68f, 76f, 17f, 8.5f, Candy.grape); box(14f, 51f, 62f, 17f, 8.5f, Candy.sky)
    box(21f, 34f, 48f, 17f, 8.5f, Candy.leaf); box(28f, 17f, 34f, 17f, 8.5f, Candy.coral)
    dot(45f, 10f, 9f, Candy.sun)
}

@Composable
fun Ball(width: Dp, modifier: Modifier = Modifier) = Toy(width, 60f, 60f, modifier) {
    dot(30f, 30f, 27f, Candy.coral)
    shape("M30 3q-18 27 0 54q18-27 0-54z", Color(0xFFFFD23F))
    line("M4 24q26 14 52 0", Color.White, 6f)
}

@Composable
fun Rattle(width: Dp, modifier: Modifier = Modifier) = Toy(width, 60f, 92f, modifier) {
    box(25f, 42f, 10f, 34f, 5f, Candy.leaf)
    drawCircle(Candy.leaf, 9f, Offset(30f, 80f), style = Stroke(5f))
    dot(30f, 26f, 23f, Candy.grape); dot(21f, 20f, 5f, Color(0xFFFFD23F))
    dot(39f, 22f, 5f, Color(0xFFFF8FB1)); dot(30f, 36f, 5f, Color.White)
}

@Composable
fun Balloon(width: Dp, color: Color, modifier: Modifier = Modifier) = Toy(width, 40f, 80f, modifier) {
    oval(20f, 22f, 18f, 21f, color); oval(13f, 14f, 4f, 7f, Color(0x73FFFFFF))
    shape("M20 43l-4 6h8z", color); line("M20 49q-8 12 0 28", color, 1.5f)
}
