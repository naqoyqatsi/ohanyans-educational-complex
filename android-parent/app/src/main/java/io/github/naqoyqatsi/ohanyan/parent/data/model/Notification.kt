package io.github.naqoyqatsi.ohanyan.parent.data.model

import kotlinx.serialization.Serializable
import java.security.MessageDigest
import java.time.LocalDate

/**
 * One item of GET /api/{lang}/notification. `subTitle` is "author, yyyy-MM-dd"
 * and `description` is an HTML fragment. Every recipient gets their own copy
 * with its own id, so a class-wide notice arrives once per child.
 */
@Serializable
data class NotificationDto(
    val id: Long = 0,
    val title: String = "",
    val subTitle: String = "",
    val description: String = "",
    val isRead: Boolean = false,
)

/** A notification as shown: identical copies across children folded into one. */
data class MergedNotification(
    /** Hash of the content; equal for copies sent to different children. */
    val key: String,
    val title: String,
    val author: String,
    val date: LocalDate?,
    val html: String,
    /** The children it was sent to, in the parent's list order. */
    val childIds: List<String>,
)

/** Folds identical notifications of several children into one, newest first. */
fun mergeNotifications(perChild: List<Pair<String, List<NotificationDto>>>): List<MergedNotification> {
    class Group(val first: NotificationDto, val childIds: MutableList<String>, var maxId: Long)

    val groups = LinkedHashMap<String, Group>()
    perChild.forEach { (childId, items) ->
        items.forEach { item ->
            val group = groups.getOrPut(item.contentKey()) { Group(item, mutableListOf(), item.id) }
            if (childId !in group.childIds) group.childIds += childId
            group.maxId = maxOf(group.maxId, item.id)
        }
    }
    return groups.entries
        .sortedWith(compareByDescending<Map.Entry<String, Group>> { it.value.first.date() }.thenByDescending { it.value.maxId })
        .map { (key, group) ->
            val item = group.first
            MergedNotification(key, item.title.trim(), item.author(), item.date(), item.description, group.childIds)
        }
}

/** The author part of `subTitle`: everything before the trailing date, if there is one. */
private fun NotificationDto.author(): String =
    if (date() != null) subTitle.substringBeforeLast(",").trim() else subTitle.trim()

private fun NotificationDto.date(): LocalDate? =
    runCatching { LocalDate.parse(subTitle.substringAfterLast(",").trim()) }.getOrNull()

/**
 * SHA-256 of title, subtitle and text with markup and spacing normalized, so
 * copies that differ only in HTML formatting still match. The subtitle carries
 * the date, which keeps the same text sent on different days apart.
 */
private fun NotificationDto.contentKey(): String {
    val text = listOf(title, subTitle, description).joinToString("\n") { it.plainText() }
    val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
    return digest.joinToString("") { "%02x".format(it) }
}

private val Tag = Regex("<[^>]*>")
private val Spaces = Regex("\\s+")

private fun String.plainText(): String =
    replace(Tag, " ")
        .replace("&nbsp;", " ")
        .replace("​", "")
        .replace(Spaces, " ")
        .trim()
