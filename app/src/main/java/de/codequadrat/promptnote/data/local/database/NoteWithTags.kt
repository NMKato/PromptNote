/**
 * NoteWithTags.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Relation-Klasse für Notiz mit zugehörigen Tags.
 * Wird von Room für JOIN-Queries verwendet.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

// MARK: - NoteWithTags
/**
 * Relation-Klasse die eine Notiz mit allen zugehörigen Tags enthält.
 *
 * @property note Die Notiz-Entity
 * @property tags Liste aller Tags die dieser Notiz zugeordnet sind
 */
data class NoteWithTags(
    @Embedded
    val note: NoteEntity,
    
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteTagCrossRef::class,
            parentColumn = "noteId",
            entityColumn = "tagId"
        )
    )
    val tags: List<TagEntity>
)
