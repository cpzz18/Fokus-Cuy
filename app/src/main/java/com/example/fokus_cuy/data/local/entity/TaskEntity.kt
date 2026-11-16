package com.example.fokus_cuy.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

<<<<<<< Updated upstream
@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
=======
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "quadrant")
    val quadrant: String = "Q1",
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): TaskItem = TaskItem(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        quadrant = quadrant,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(task: TaskItem): TaskEntity = TaskEntity(
            id = task.id,
            title = task.title,
            description = task.description,
            isCompleted = task.isCompleted,
            quadrant = task.quadrant,
            createdAt = task.createdAt
>>>>>>> Stashed changes
        )
    ],
    indices = [
        Index(value = ["user_id", "scheduled_date", "is_completed"]),
        Index(value = ["user_id", "quadrant", "is_completed"])
    ]
)
data class TaskEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "user_id")
    val userId: String,
    val title: String,
    val quadrant: String,
    @ColumnInfo(name = "scheduled_date")
    val scheduledDate: String? = null,
    val source: String,
    @ColumnInfo(name = "source_file_name")
    val sourceFileName: String? = null,
    @ColumnInfo(name = "is_completed", defaultValue = "0")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null
)
