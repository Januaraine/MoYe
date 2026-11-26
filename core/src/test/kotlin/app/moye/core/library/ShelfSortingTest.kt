package app.moye.core.library

import app.moye.core.model.BookFormat
import app.moye.core.settings.ShelfSortMode
import kotlin.test.Test
import kotlin.test.assertEquals

class ShelfSortingTest {
    @Test
    fun recentSortUsesLastReadTimeBeforeImportTime() {
        val books = listOf(
            book("old", "Old", lastRead = 100, imported = 300),
            book("new", "New", lastRead = 200, imported = 100),
            book("unread", "Unread", imported = 500),
        )

        assertEquals(
            listOf("new", "old", "unread"),
            sortShelfBooks(books, ShelfSortMode.RECENT, emptyList()).map { it.id },
        )
    }

    @Test
    fun titleSortUsesChinesePinyinAndEnglishAlphabeticalOrder() {
        val books = listOf(
            book("x", "香蕉"),
            book("z", "Zebra"),
            book("p", "苹果"),
            book("b", "北京"),
            book("a", "Alpha"),
        )

        val sorted = sortShelfBooks(books, ShelfSortMode.TITLE, emptyList()).map { it.title }

        assertEquals(listOf("Alpha", "Zebra"), sorted.filter { it.first().isLetter() && it.first().code < 128 })
        assertEquals(listOf("北京", "苹果", "香蕉"), sorted.filter { it.first().code > 128 })
    }

    @Test
    fun customSortHonorsSavedOrderAndAppendsNewBooksByImportTime() {
        val books = listOf(
            book("a", "A", imported = 1),
            book("b", "B", imported = 3),
            book("c", "C", imported = 2),
        )

        assertEquals(
            listOf("c", "a", "b"),
            sortShelfBooks(books, ShelfSortMode.CUSTOM, listOf("c", "a")).map { it.id },
        )
    }

    private fun book(
        id: String,
        title: String,
        lastRead: Long = 0,
        imported: Long = 0,
    ) = BookRecord(
        id = id,
        title = title,
        format = BookFormat.TXT,
        relativePath = "$id/book.txt",
        lastReadAtEpochMs = lastRead,
        importedAtEpochMs = imported,
    )
}
