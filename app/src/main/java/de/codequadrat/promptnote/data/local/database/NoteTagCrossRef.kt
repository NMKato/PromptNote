/**
 * NoteTagCrossRef.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Verknüpfungstabelle für Many-to-Many Beziehung
 * zwischen Notizen und Tags.
 */

package de.codequadrat.promptnote.data.local.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// MARK: - NoteTagCrossRef
/**
 * Verknüpfungstabelle für die Many-to-Many Beziehung.
 *
 * Eine Notiz kann mehrere Tags haben.
 * Ein Tag kann mehreren Notizen zugeordnet sein.
 *
 * @property noteId ID der Notiz
 * @property tagId ID des Tags
 *
 * ForeignKeys mit CASCADE: Wenn eine Notiz oder ein Tag gelöscht wird,
 * werden auch die Verknüpfungen automatisch gelöscht.
 */
@Entity(
    tableName = "note_tag_cross_ref",
    primaryKeys = ["noteId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["noteId"]),
        Index(value = ["tagId"])
    ]
)
data class NoteTagCrossRef(
    val noteId: Long,
    val tagId: Long
)
