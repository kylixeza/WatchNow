package id.my.kylix.watchnow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.my.kylix.watchnow.navigation.WatchNowNavDisplay
import id.my.kylix.watchnow.theme.WatchNowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WatchNowTheme {
                WatchNowNavDisplay()
            }
        }
    }
}
