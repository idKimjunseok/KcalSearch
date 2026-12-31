package com.black.gson

import com.google.gson.FieldNamingStrategy
import com.google.gson.Gson
import com.google.gson.TypeAdapterFactory
import com.google.gson.internal.ConstructorConstructor
import com.google.gson.internal.Excluder
import com.google.gson.internal.bind.JsonAdapterAnnotationTypeAdapterFactory
import com.google.gson.internal.bind.ReflectiveTypeAdapterFactory
import com.google.gson.internal.bind.SkipNullReflectiveTypeAdapterFactory

fun Gson.skipDeserializeNull(): Gson {
    val constructorConstructor: ConstructorConstructor = get("constructorConstructor")
    val fieldNamingStrategy: FieldNamingStrategy = get("fieldNamingStrategy")
    val excluder: Excluder = get("excluder")
    val jsonAdapterFactory: JsonAdapterAnnotationTypeAdapterFactory = get("jsonAdapterFactory")

    val skipNullReflectiveTypeAdapterFactory = SkipNullReflectiveTypeAdapterFactory(
        constructorConstructor,
        fieldNamingStrategy,
        excluder,
        jsonAdapterFactory
    )

    val factories: List<TypeAdapterFactory> = get("factories")
    val newFactories = factories.filter { it !is ReflectiveTypeAdapterFactory } +
        skipNullReflectiveTypeAdapterFactory

    set("factories", newFactories)

    return this
}

private fun <T> Any.get(fieldName: String): T {
    val field = javaClass.getDeclaredField(fieldName)
    if (!field.isAccessible) {
        field.isAccessible = true
    }
    return field.get(this) as T
}

private fun Any.set(fieldName: String, obj: Any) {
    val field = javaClass.getDeclaredField(fieldName)
    if (!field.isAccessible) {
        field.isAccessible = true
    }
    field.set(this, obj)
}
