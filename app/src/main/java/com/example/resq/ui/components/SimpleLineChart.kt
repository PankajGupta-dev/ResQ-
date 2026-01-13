package com.example.resq.ui.components

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.resq.data.model.VitalRecord

@SuppressLint("DefaultLocale")
@Composable
fun SimpleLineChart(
    records: List<VitalRecord>,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF2196F3),
    showLabels: Boolean = true
) {
    if (records.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No data to display")
        }
        return
    }
    
    val values = records.map { it.value }
    val minValue = values.minOrNull() ?: 0.0
    val maxValue: Double = values.maxOrNull() ?: 100.0
    val range = maxValue - minValue
    val padding = range * 0.1 // 10% padding
    
    Column(modifier = modifier) {
        if (showLabels) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = String.format("%.1f", maxValue),
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
                Text(
                    text = String.format("%.1f", minValue),
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) { val width = size.width
            val height = size.height
            
            // Draw grid lines
            val gridColor = Color.Gray.copy(alpha = 0.3f)
            for (i in 0..4) {
                val y = height * i / 4
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y.toFloat()),
                    end = Offset(width, y.toFloat()),
                    strokeWidth = 1f
                )
            }
            
            // Draw line chart
            if (records.size > 1) {
                val path = Path()
                val stepX = width / (records.size - 1)
                
                records.forEachIndexed { index, record ->
                    val x = index * stepX
                    val normalizedValue = ((record.value - minValue + padding) / (range + 2 * padding))
                    val y: Float = (height * (1 - normalizedValue)).toFloat()
                    
                    if (index == 0) {
                        path.moveTo(x, y)
                    } else {
                        path.lineTo(x, y)
                    }
                }
                
                // Draw the line
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 3f)
                )
                
                // Draw points
                records.forEachIndexed { index, record ->
                    val x = index * stepX
                    val normalizedValue = ((record.value - minValue + padding) / (range + 2 * padding))
                    val y: Float = (height * (1 - normalizedValue)).toFloat()
                    
                    drawCircle(
                        color = color,
                        radius = 5f,
                        center = Offset(x, y)
                    )
                }
            } else if (records.size == 1) {
                // Single point
                val normalizedValue = ((records[0].value - minValue + padding) / (range + 2 * padding))
                val y: Float = (height * (1 - normalizedValue)).toFloat()
                drawCircle(
                    color = color,
                    radius = 8f,
                    center = Offset(width / 2, y)
                )
            }
        }
    }
}
