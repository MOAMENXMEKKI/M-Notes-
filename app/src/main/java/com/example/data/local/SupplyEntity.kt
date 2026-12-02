package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "supplies")
data class SupplyEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val note: String = "",
  val imagePath: String? = null,
  val isArrived: Boolean = false,
  val sortOrder: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
)
