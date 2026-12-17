package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BoardSpecs
import com.example.ui.theme.ArenaOutline
import com.example.ui.theme.ArenaSlate
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.EnemyZoneBorder
import com.example.ui.theme.HextechCyan
import com.example.ui.theme.PlayerZoneBorder
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BoardSpecsDialog(
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ArenaSlate,
    titleContentColor = SovereignGold,
    textContentColor = TextPrimary,
    title = {
      Text(
        text = stringResource(R.string.action_board_specs),
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ArenaSurfaceElevated,
          border = BorderStroke(1.dp, ArenaOutline.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SpecRow(label = "Số cột chiến trường", value = "${BoardSpecs.COLUMNS} cột")
            SpecRow(label = "Số hàng mỗi bên", value = "${BoardSpecs.ROWS_PER_SIDE} hàng")
            SpecRow(label = "Số ô mỗi bên", value = "${BoardSpecs.CELLS_PER_SIDE} ô lục giác")
            SpecRow(
              label = "Tổng số ô chiến trường",
              value = "${BoardSpecs.TOTAL_BATTLEFIELD_CELLS} ô",
              highlightColor = SovereignGold,
            )
            HorizontalDivider(color = ArenaOutline.copy(alpha = 0.4f))
            SpecRow(
              label = "Hàng dự bị (Bench)",
              value = "${BoardSpecs.BENCH_SIZE} ô",
              highlightColor = HextechCyan,
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "• Nửa trên: Khu vực triển khai quân đối thủ (28 ô).",
            style = MaterialTheme.typography.bodyMedium,
            color = EnemyZoneBorder,
          )
          Text(
            text = "• Nửa dưới: Khu vực triển khai quân của bạn (28 ô).",
            style = MaterialTheme.typography.bodyMedium,
            color = PlayerZoneBorder,
          )
          Text(
            text = "• Mỗi ô là một lục giác cho phép đặt 1 đơn vị và tùy chỉnh cấp sao từ 1★ đến 4★.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Đã hiểu", color = HextechCyan, fontWeight = FontWeight.Bold)
      }
    },
  )
}

@Composable
private fun SpecRow(
  label: String,
  value: String,
  highlightColor: androidx.compose.ui.graphics.Color = TextPrimary,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      color = highlightColor,
      fontWeight = FontWeight.Bold,
    )
  }
}
