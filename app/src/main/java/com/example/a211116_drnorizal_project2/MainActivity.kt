
package com.example.a211116_drnorizal_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.a211116_drnorizal_project2.navigation.LetsLearnNavigation
import com.example.a211116_drnorizal_project2.ui.theme.A211116_drnorizal_project2Theme
import com.example.a211116_drnorizal_project2.viewmodel.LetsLearnViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LetsLearnViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            A211116_drnorizal_project2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LetsLearnNavigation(viewModel = viewModel)
                }
            }
        }
    }
}
