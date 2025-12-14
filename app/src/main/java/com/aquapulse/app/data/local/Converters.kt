package com.aquapulse.app.data.local

import androidx.room.TypeConverter
import com.aquapulse.app.data.model.Badge
import com.aquapulse.app.data.model.WaterIssueType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromWaterIssueTypeList(value: List<WaterIssueType>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toWaterIssueTypeList(value: String): List<WaterIssueType> {
        val listType = object : TypeToken<List<WaterIssueType>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromBadgeList(value: List<Badge>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toBadgeList(value: String): List<Badge> {
        val listType = object : TypeToken<List<Badge>>() {}.type
        return gson.fromJson(value, listType)
    }
}

