package tw.dh46.compose.wordle.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 *  Created by danielhuang on 2025/3/7
 */
@Composable
fun SettingsSwitchItem(
    title: String,
    subTitle: String?,
    isChecked: Boolean,
    onCheckedChanged: (Boolean) -> Unit
) {
    Row(modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 18.sp,modifier = Modifier.fillMaxWidth())
            subTitle?.let {
                Text(text = subTitle, modifier = Modifier.fillMaxWidth())
            }
        }
        Switch(isChecked, onCheckedChange = { onCheckedChanged(it) })
    }

}

@Preview(showBackground = true)
@Composable
fun SettingsSwitchItemPreview() {
    SettingsSwitchItem("Title", "SubTitle", true) {

    }
}