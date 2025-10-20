package io.github.nonsomroop.biometrickeyinvalidate.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.nonsomroop.biometrickeyinvalidate.R

@Composable
fun HomeScreen(
    onNavigateToBasic: () -> Unit,
    onNavigateToKeystore: () -> Unit
) {
    val sections = listOf(
        HomeSection.Basic(onNavigateToBasic),
        HomeSection.Keystore(onNavigateToKeystore)
    )
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.home_description),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(sections) { section ->
            FeatureCard(section)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_steps_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    StepItem(number = 1, text = stringResource(R.string.home_step_one))
                    StepItem(number = 2, text = stringResource(R.string.home_step_two))
                    StepItem(number = 3, text = stringResource(R.string.home_step_three))
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(section: HomeSection) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(section.title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(section.description),
                style = MaterialTheme.typography.bodyMedium
            )
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            OutlinedButton(
                modifier = Modifier.align(Alignment.End),
                onClick = section.onClick
            ) {
                Text(text = stringResource(section.buttonText))
            }
        }
    }
}

@Composable
private fun StepItem(number: Int, text: String) {
    Column {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private sealed class HomeSection(
    val title: Int,
    val description: Int,
    val buttonText: Int,
    val onClick: () -> Unit
) {
    class Basic(onClick: () -> Unit) : HomeSection(
        title = R.string.home_basic_title,
        description = R.string.home_basic_description,
        buttonText = R.string.home_basic_button,
        onClick = onClick
    )

    class Keystore(onClick: () -> Unit) : HomeSection(
        title = R.string.home_keystore_title,
        description = R.string.home_keystore_description,
        buttonText = R.string.home_keystore_button,
        onClick = onClick
    )
}
