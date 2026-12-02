package com.example.recipepractice

import android.app.Application
import com.example.recipepractice.core.di.di.AppContainer

class RecipeFinderApp : Application(){
   lateinit var container: AppContainer
   private set

   override fun onCreate() {
       super.onCreate()
       container= AppContainer(this)
   }
}