package store.schoolm.ohanyan.ui.settings

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import store.schoolm.ohanyan.SchoolApp
import store.schoolm.ohanyan.data.settings.AppTheme
import store.schoolm.ohanyan.data.settings.Language
import store.schoolm.ohanyan.ui.Panel
import store.schoolm.ohanyan.ui.Str
import store.schoolm.ohanyan.ui.Strings
import store.schoolm.ohanyan.ui.theme.colorScheme

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val settings = (app as SchoolApp).settings
    val language = settings.language
    val theme = settings.theme
    fun setLanguage(language: Language) = settings.setLanguage(language)
    fun setTheme(theme: AppTheme) = settings.setTheme(theme)
}

/** Each language is named in itself, so it can be found whatever the current one is. */
private fun Language.nativeName() = when (this) {
    Language.English -> "English"
    Language.Armenian -> "Հայերեն"
}

private fun AppTheme.label(strings: Strings) = when (this) {
    AppTheme.System -> strings.themeSystem
    AppTheme.Light -> strings.themeLight
    AppTheme.Dark -> strings.themeDark
    AppTheme.Solarized -> strings.themeSolarized
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, onAbout: () -> Unit, vm: SettingsViewModel = viewModel()) {
    val language by vm.language.collectAsStateWithLifecycle()
    val theme by vm.theme.collectAsStateWithLifecycle()
    val strings = Str

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Str.settings) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = Str.back)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OptionGroup(
                title = Str.language,
                options = Language.entries,
                current = language,
                label = { it.nativeName() },
                onSelect = vm::setLanguage,
            )
            Spacer(Modifier.height(12.dp))
            OptionGroup(
                title = Str.theme,
                options = AppTheme.entries,
                current = theme,
                label = { it.label(strings) },
                onSelect = vm::setTheme,
                leading = { ThemeSwatch(it) },
            )
            Spacer(Modifier.height(12.dp))
            Panel(Modifier.fillMaxWidth(), onClick = onAbout) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(Str.about, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
    }
}

/** A titled panel of mutually exclusive choices; the current one carries a check mark. */
@Composable
private fun <T> OptionGroup(
    title: String,
    options: List<T>,
    current: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    leading: (@Composable (T) -> Unit)? = null,
) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp),
    )
    Panel(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(option) }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leading != null) {
                    leading(option)
                    Spacer(Modifier.width(14.dp))
                }
                Text(label(option), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                if (option == current) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

/** The theme's background with a dot of its accent color. */
@Composable
private fun ThemeSwatch(theme: AppTheme) {
    val colors = theme.colorScheme()
    Box(
        Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(colors.background)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(colors.primary))
    }
}
