package pages

import androidx.compose.runtime.Composable
abstract class Page {
    abstract val pageName : String
    @Composable
    abstract fun display()
}