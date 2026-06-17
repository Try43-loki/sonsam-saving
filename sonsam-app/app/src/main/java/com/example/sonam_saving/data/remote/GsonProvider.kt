package com.example.sonam_saving.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import java.lang.reflect.Type
import java.time.Instant
import java.time.LocalDate

/**
 * Shared Gson with java.time adapters. Gson has no built-in support for Instant/LocalDate,
 * so without these every model carrying a date (createdAt, transaction date) fails to parse.
 * BigDecimal is handled natively by Gson, even when the JSON value is a string ("20.00").
 */
object GsonProvider {

    val gson: Gson = GsonBuilder()
        .registerTypeAdapter(Instant::class.java, InstantAdapter)
        .registerTypeAdapter(LocalDate::class.java, LocalDateAdapter)
        .create()

    private object InstantAdapter : JsonDeserializer<Instant>, JsonSerializer<Instant> {
        override fun deserialize(json: JsonElement?, type: Type?, ctx: JsonDeserializationContext?): Instant? =
            json?.asString?.takeIf { it.isNotBlank() }?.let { Instant.parse(it) }

        override fun serialize(src: Instant?, type: Type?, ctx: JsonSerializationContext?): JsonElement =
            JsonPrimitive(src?.toString())
    }

    private object LocalDateAdapter : JsonDeserializer<LocalDate>, JsonSerializer<LocalDate> {
        override fun deserialize(json: JsonElement?, type: Type?, ctx: JsonDeserializationContext?): LocalDate? =
            json?.asString?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it) }

        override fun serialize(src: LocalDate?, type: Type?, ctx: JsonSerializationContext?): JsonElement =
            JsonPrimitive(src?.toString())
    }
}
