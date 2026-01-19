/**
 * TagWithNotes.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Room Relation für Tag mit zugehörigen Notizen.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

// MARK: - TagWithNotes
/**
 * Kombination aus Tag und zugehörigen Notizen.
 * Wird für Room @Relation Queries verwendet.
 *
 * @property tag Der Tag
 * @property notes Liste der verknüpften Notizen
 */
data class TagWithNotes(
    @Embedded
    val tag: TagEntity,
    
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteTagCrossRef::class,
            parentColumn = "tagId",
            entityColumn = "noteId"
        )
    )
    val notes: List<NoteEntity>
)
