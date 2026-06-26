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
