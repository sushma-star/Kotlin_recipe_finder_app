package com.example.recipepractice.core.di.neywork


/** Every TheMealDB endpoint used by the app, in one place. */
object ApiEndpoints {
    const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

    const val SEARCH = "search.php"       // ?s=
    const val LOOKUP = "lookup.php"       // ?i=
    const val CATEGORIES = "categories.php"
    const val LIST = "list.php"           // ?a=list
    const val FILTER = "filter.php"       // ?c= or ?a=

    const val QUERY_SEARCH = "s"
    const val QUERY_ID = "i"
    const val QUERY_CATEGORY = "c"
    const val QUERY_AREA = "a"
    const val LIST_ALL = "list"

    const val YOUTUBE_THUMBNAIL = "https://img.youtube.com/vi/%s/hqdefault.jpg"
}