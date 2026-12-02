package io.github.naqoyqatsi.ohanyan.parent.ui.notifications

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import io.github.naqoyqatsi.ohanyan.parent.data.model.Child
import io.github.naqoyqatsi.ohanyan.parent.data.model.MergedNotification
import io.github.naqoyqatsi.ohanyan.parent.ui.Avatar
import io.github.naqoyqatsi.ohanyan.parent.ui.ErrorBox
import io.github.naqoyqatsi.ohanyan.parent.ui.HtmlText
import io.github.naqoyqatsi.ohanyan.parent.ui.LoadingBox
import io.github.naqoyqatsi.ohanyan.parent.ui.MessageBox
import io.github.naqoyqatsi.ohanyan.parent.ui.OfflineBanner
import io.github.naqoyqatsi.ohanyan.parent.ui.Panel
import io.github.naqoyqatsi.ohanyan.parent.ui.Str
import io.github.naqoyqatsi.ohanyan.parent.ui.UiState
import io.github.naqoyqatsi.ohanyan.parent.ui.shareText
import java.time.LocalDate

/**
 * The notification list's states as lazy-list items: loading, error, offline
 * banner, empty message or cards.
 */
fun LazyListScope.notificationItems(
    state: UiState<List<MergedNotification>>,
    read: Set<String>,
    children: List<Child>,
    onRetry: () -> Unit,
    onOpen: (String) -> Unit,
) {
    when (state) {
        UiState.Loading -> item { LoadingBox(Modifier.padding(vertical = 32.dp)) }
        is UiState.Error -> item { ErrorBox(Str.message(state.error), onRetry = onRetry) }
        is UiState.Success -> {
            state.offlineSince?.let { item { OfflineBanner(it) } }
            if (state.data.isEmpty()) {
                item { MessageBox(Icons.Outlined.Notifications, Str.noNotifications) }
            } else {
                items(state.data, key = { it.key }) { notification ->
                    NotificationCard(
                        notification,
                        unread = notification.key !in read,
                        children = notification.childIds.mapNotNull { id -> children.find { it.id == id } },
                        onOpen = { onOpen(notification.key) },
                    )
                }
            }
        }
    }
}

/**
 * A notification. Collapsed: the children it was sent to and the title, then
 * the date and issuer. Tapping expands it to the full text and a share button;
 * expanding counts as reading.
 */
@Composable
fun NotificationCard(
    notification: MergedNotification,
    unread: Boolean,
    children: List<Child>,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable(notification.key) { mutableStateOf(false) }
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val date = notification.date?.let { Str.dayMonth(it, LocalDate.now()) }
    val shareTitle = Str.shareNotification

    Panel(
        modifier.fillMaxWidth().animateContentSize(),
        onClick = {
            expanded = !expanded
            if (expanded) onOpen()
        },
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChildAvatars(children, unread)
                Spacer(Modifier.width(12.dp))
                Text(
                    notification.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (unread) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = if (expanded) Int.MAX_VALUE else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    date.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    notification.author,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            if (expanded) {
                HtmlText(notification.html, Modifier.fillMaxWidth().padding(top = 12.dp))
                TextButton(
                    onClick = { shareText(context, notification.shareText(date), shareTitle) },
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp),
                ) {
                    Icon(Icons.Outlined.Share, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(Str.share)
                }
            }
        }
    }
}

/** The children's avatars, overlapping when there are several, with a dot while [unread]. */
@Composable
private fun ChildAvatars(children: List<Child>, unread: Boolean) {
    val ring = MaterialTheme.colorScheme.surfaceContainerLow
    Box {
        Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
            children.ifEmpty { listOf(null) }.forEach { child ->
                // A ring in the card's color keeps overlapping avatars apart.
                Box(Modifier.clip(CircleShape).background(ring).padding(2.dp)) {
                    Avatar(child?.fullName.orEmpty(), size = 36.dp)
                }
            }
        }
        if (unread) {
            Box(
                Modifier.align(Alignment.TopEnd).size(12.dp).clip(CircleShape).background(ring).padding(2.dp)
                    .clip(CircleShape).background(MaterialTheme.colorScheme.primary),
            )
        }
    }
}

/** Title, date and issuer, then the text with its line breaks kept, for messengers. */
private fun MergedNotification.shareText(date: String?): String = buildString {
    append(title)
    listOfNotNull(date, author.ifBlank { null }).joinToString(" · ").ifEmpty { null }?.let { append('\n').append(it) }
    val text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT).toString()
        .replace("\u200b", "")
        .replace(Regex("[ \t\u00a0]+\n"), "\n")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()
    if (text.isNotEmpty()) append("\n\n").append(text)
}
