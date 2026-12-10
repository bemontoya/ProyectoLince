package com.example.proyectolince.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map




private val Context.tourDataStore by preferencesDataStore(name = "tour_prefs")

class TourPreferences(private val context: Context) {


    private val claveVisto = booleanPreferencesKey("tour_visto")


    val tourVisto: Flow<Boolean> = context.tourDataStore.data.map { it[claveVisto] ?: false }


    suspend fun marcarVisto(visto: Boolean = true) {
        context.tourDataStore.edit { it[claveVisto] = visto }
    }
}