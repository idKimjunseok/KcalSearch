# Retrofit needs generic signatures to deserialize List<T> response bodies.
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.black.kcalsearch.data.api.** { *; }

# Gson instantiates these classes via reflection at runtime, so R8 must not
# remove, merge, or rename the class itself — only the @SerializedName fields
# need to be explicitly listed to stay safe from member-level shrinking.
-keep class com.black.kcalsearch.data.model.** {
    @com.google.gson.annotations.SerializedName <fields>;
}
