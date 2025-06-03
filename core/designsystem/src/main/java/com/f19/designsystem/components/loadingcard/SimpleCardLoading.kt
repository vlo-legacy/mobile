import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SimpleCardLoading(
    title: String,
    modifier: Modifier = Modifier,
    progressColor: Color = Color(0xFF25D366) // WhatsApp green
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(140.dp)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = progressColor,
                strokeWidth = 5.dp,
                trackColor = Color(0xFFE0E0E0)
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF3D3D3D),
                    fontSize = 16.sp
                ),
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
