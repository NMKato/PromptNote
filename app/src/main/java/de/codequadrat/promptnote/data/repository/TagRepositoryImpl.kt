/**
 * TagRepositoryImpl.kt
 * PromptNote
 *
 * Created by Nikolas Kato on 19.01.26
 *
 * Beschreibung: Implementierung des TagRepository.
 * Verbindet Domain Models mit Room Entities.
 */

package de.codequadrat.promptnote.data.repository

import de.codequadrat.promptnote.data.local.database.TagDao
import de.codequadrat.promptnote.data.local.database.TagEntity
import de.codequadrat.promptnote.domain.model.Tag
import de.codequadrat.promptnote.domain.model.toLocalDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// MARK: - TagRepositoryImpl
/**
 * Implementierung des TagRepository.
 *
 * @property tagDao DAO für Tag-Operationen
 */
class TagRepositoryImpl(
    private val tagDao: TagDao
) : TagRepository {
    
    // MARK: - Read Operations
    
    override fun getAllTags(): Flow<List<Tag>> {
        return tagDao.getAllTags().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun searchTags(query: String): Flow<List<Tag>> {
        return tagDao.searchTags(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getTagById(tagId: Long): Tag? {
        return tagDao.getTagById(tagId)?.toDomain()
    }
    
    override suspend fun getTagByName(name: String): Tag? {
        return tagDao.getTagByName(name.trim().lowercase())?.toDomain()
    }
    
    override fun getPopularTags(limit: Int): Flow<List<Tag>> {
        return tagDao.getMostUsedTags(limit).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getTagCount(): Flow<Int> {
        return tagDao.getTagCount()
    }
    
    // MARK: - Write Operations
    
    override suspend fun createTag(name: String): Long {
        val normalizedName = name.trim().lowercase()
        
        // Prüfen ob Tag bereits existiert
        val existingTag = tagDao.getTagByName(normalizedName)
        if (existingTag != null) {
            return existingTag.id
        }
        
        // Neuen Tag erstellen
        return tagDao.insertTag(TagEntity(name = normalizedName))
    }
    
    override suspend fun getOrCreateTag(name: String): Long {
        return tagDao.insertOrGetTag(name.trim().lowercase())
    }
    
    override suspend fun updateTag(tag: Tag) {
        tagDao.updateTag(tag.toEntity())
    }
    
    override suspend fun deleteTag(tagId: Long) {
        // CrossRefs werden durch CASCADE automatisch gelöscht
        tagDao.deleteTagById(tagId)
    }
    
    override suspend fun deleteUnusedTags() {
        tagDao.deleteUnusedTags()
    }
}

// MARK: - Mapper Extensions

/**
 * Konvertiert TagEntity zu Tag (Domain).
 */
private fun TagEntity.toDomain(): Tag {
    return Tag(
        id = id,
        name = name,
        createdAt = createdAt.toLocalDateTime()
    )
}

/**
 * Konvertiert Tag (Domain) zu TagEntity.
 */
private fun Tag.toEntity(): TagEntity {
    return TagEntity(
        id = id,
        name = name.trim().lowercase(),
        createdAt = createdAt.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    )
}
