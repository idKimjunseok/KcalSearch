# GsonExtension.skipDeserializeNull() reflects into Gson's private fields by
# literal name (constructorConstructor, fieldNamingStrategy, excluder,
# jsonAdapterFactory, factories) to swap in a null-skipping type adapter
# factory. R8 must keep these field names intact or the lookup throws
# NoSuchFieldException at runtime — the class itself may still be renamed.
-keepclassmembers class com.google.gson.Gson {
    com.google.gson.internal.ConstructorConstructor constructorConstructor;
    com.google.gson.FieldNamingStrategy fieldNamingStrategy;
    com.google.gson.internal.Excluder excluder;
    com.google.gson.internal.bind.JsonAdapterAnnotationTypeAdapterFactory jsonAdapterFactory;
    java.util.List factories;
}

# Retrofit resolves a suspend function's response type by reading the generic
# signature of its synthetic Continuation<? super T> parameter and casting it
# to ParameterizedType. R8 strips that generic signature unless the
# Continuation interface and the Retrofit API interface's methods are kept,
# which throws "java.lang.Class cannot be cast to java.lang.reflect.ParameterizedType"
# at the first suspend API call in release builds.
-keepattributes Signature,InnerClasses,EnclosingMethod
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-if interface * { @retrofit2.http.* public *** *(...); }
-keep,allowobfuscation,allowshrinking class <3>
