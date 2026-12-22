
package com.example.sakanak.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sakanak.R
import com.example.sakanak.ui.theme.SakanakTheme

@Composable
fun SakanakLogoHeader(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "SAKANAK Logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun SakanakLogoHeaderPreview() {
    SakanakTheme {
        SakanakLogoHeader(
            modifier = Modifier.size(width = 160.dp, height = 80.dp)
        )
    }
}
