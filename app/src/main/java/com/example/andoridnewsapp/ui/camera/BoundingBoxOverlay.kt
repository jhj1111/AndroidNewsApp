package com.example.andoridnewsapp.ui.camera

import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toComposeRect
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun BoundingBoxOverlay(boundingBoxes: List<Rect>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        boundingBoxes.forEach { rect ->
            drawRect(
                color = Color.Red,
                topLeft = rect.toComposeRect().topLeft,
                size = rect.toComposeRect().size,
                style = Stroke(width = 2f)
            )
        }
    }
}
