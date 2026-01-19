/**
 * TagRepository.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Repository Interface für Tags.
 * Definiert alle Tag-Operationen die das ViewModel benötigt.
 */

package de.codequadrat.promptnote.data.repository

import de.codequadrat.promptnote.domain.model.Tag
import kotlinx.coroutines.flow.Flow

// MARK: - TagRepository Interface
/**
 * Repository Interface für Tag-Operationen.
 */
interface TagRepository {
    
    // MARK: - Read Operations (Flows)
    
    /**
     * Holt alle Tags, sortiert nach Name.
     */
    fun getAllTags(): Flow<List<Tag>>
    
    /**
     * Sucht Tags nach Name.
     */
    fun searchTags(query: String): Flow<List<Tag>>
    
    /**
     * Holt einen Tag anhand der ID.
     */
    suspend fun getTagById(tagId: Long): Tag?
    
    /**
     * Holt einen Tag anhand des Namens.
     */
    suspend fun getTagByName(name: String): Tag?
    
    /**
     * Holt die beliebtesten Tags (nach Verwendungshäufigkeit).
     */
    fun getPopularTags(limit: Int = 10): Flow<List<Tag>>
    
    /**
     * Zählt alle Tags.
     */
    fun getTagCount(): Flow<Int>
    
    // MARK: - Write Operations (Suspend)
    
    /**
     * Erstellt einen neuen Tag.
     * @return Die ID des erstellten Tags
     */
    suspend fun createTag(name: String): Long
    
    /**
     * Erstellt einen Tag falls er nicht existiert, oder gibt die ID des existierenden zurück.
     * @return Die ID des Tags (neu oder existierend)
     */
    suspend fun getOrCreateTag(name: String): Long
    
    /**
     * Aktualisiert einen Tag.
     */
    suspend fun updateTag(tag: Tag)
    
    /**
     * Löscht einen Tag.
     * Entfernt auch alle Verknüpfungen zu Notizen.
     */
    suspend fun deleteTag(tagId: Long)
    
    /**
     * Löscht unbenutzte Tags (ohne Notiz-Verknüpfungen).
     */
    suspend fun deleteUnusedTags()
}
