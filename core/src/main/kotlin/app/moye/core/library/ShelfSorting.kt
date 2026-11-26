package app.moye.core.library

import app.moye.core.settings.ShelfSortMode
import java.text.Collator
import java.util.Locale

fun sortShelfBooks(
    books: List<BookRecord>,
    mode: ShelfSortMode,
    customOrder: List<String>,
): List<BookRecord> = when (mode) {
    ShelfSortMode.RECENT -> books.sortedWith(
        compareByDescending<BookRecord> { it.lastReadAtEpochMs }
            .thenByDescending { it.importedAtEpochMs },
    )
    ShelfSortMode.TITLE -> {
        val collator = Collator.getInstance(Locale.SIMPLIFIED_CHINESE).apply {
            strength = Collator.PRIMARY
        }
        books.sortedWith { first, second ->
            collator.compare(first.title, second.title).takeIf { it != 0 }
                ?: first.id.compareTo(second.id)
        }
    }
    ShelfSortMode.CUSTOM -> {
        val order = customOrder.withIndex().associate { it.value to it.index }
        books.sortedWith(
            compareBy<BookRecord> { order[it.id] ?: Int.MAX_VALUE }
                .thenByDescending { it.importedAtEpochMs },
        )
    }
}
