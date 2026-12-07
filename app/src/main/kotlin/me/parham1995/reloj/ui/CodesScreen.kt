package me.parham1995.reloj.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Card
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.CircularProgressIndicatorDefaults
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.lazy.rememberTransformationSpec
import androidx.wear.compose.material3.lazy.transformedHeight
import kotlinx.coroutines.delay
import me.parham1995.reloj.R
import me.parham1995.reloj.totp.Account
import me.parham1995.reloj.totp.Totp

/** The accounts, each with its code and a ring that empties until the code changes. */
@Composable
fun CodesScreen(
    accounts: List<Account>,
    asked: Boolean?,
    onAskPhone: () -> Unit,
) {
    val generators =
        remember(accounts) {
            accounts.mapNotNull { account ->
                Totp.parse(account.uri)?.let { account to it }
            }
        }
    val now = rememberNow()
    val listState = rememberTransformingLazyColumnState()
    val spec = rememberTransformationSpec()

    ScreenScaffold(
        scrollState = listState,
        edgeButton = {
            EdgeButton(onClick = onAskPhone) { Text(stringResource(R.string.ask_phone)) }
        },
    ) { contentPadding ->
        TransformingLazyColumn(state = listState, contentPadding = contentPadding) {
            item {
                ListHeader(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, spec),
                    transformation = SurfaceTransformation(spec),
                ) { Text(stringResource(R.string.codes)) }
            }
            if (generators.isEmpty() || asked != null) {
                item {
                    val message =
                        when (asked) {
                            true -> R.string.asked
                            false -> R.string.phone_unreachable
                            null -> R.string.empty
                        }
                    Text(
                        text = stringResource(message),
                        modifier = Modifier.fillMaxWidth().transformedHeight(this, spec),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            items(generators, key = { (account, _) -> account.name }) { (account, totp) ->
                Card(
                    modifier = Modifier.fillMaxWidth().transformedHeight(this, spec),
                    transformation = SurfaceTransformation(spec),
                ) {
                    CodeRow(account.name, totp, now)
                }
            }
        }
    }
}

@Composable
private fun CodeRow(
    name: String,
    totp: Totp,
    now: Long,
) {
    val secondsLeft = totp.secondsRemaining(now)
    val secondsLabel = pluralStringResource(R.plurals.seconds_left, secondsLeft.toInt(), secondsLeft.toInt())
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = Totp.group(totp.code(now)), style = MaterialTheme.typography.numeralSmall)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp).semantics { contentDescription = secondsLabel },
        ) {
            CircularProgressIndicator(
                progress = { totp.fractionRemaining(now) },
                strokeWidth = CircularProgressIndicatorDefaults.smallStrokeWidth,
            )
            Text(text = secondsLeft.toString(), style = MaterialTheme.typography.labelSmall)
        }
    }
}

/** The wall clock, moved on at every whole second. */
@Composable
private fun rememberNow(): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(MILLIS_PER_SECOND - System.currentTimeMillis() % MILLIS_PER_SECOND)
            now = System.currentTimeMillis()
        }
    }
    return now
}

private const val MILLIS_PER_SECOND = 1000L

@Preview(device = "id:wearos_large_round", showSystemUi = true)
@Composable
private fun CodesScreenPreview() {
    MaterialTheme {
        CodesScreen(
            accounts =
                listOf(
                    Account("example.org/alice", "otpauth://totp/Example:alice?secret=JBSWY3DPEHPK3PXP"),
                    Account("example.net/bob", "otpauth://totp/bob?secret=KRSXG5A&digits=8"),
                ),
            asked = null,
            onAskPhone = {},
        )
    }
}
