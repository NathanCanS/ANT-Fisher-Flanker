package com.example.fisherflanker

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TaskDataManager {
    private const val PREFS_NAME = "FisherFlankerPrefs"
    private const val KEY_RESULTS = "task_results"
    private const val KEY_APLICADOR = "aplicador"
    private const val KEY_TABLET = "tablet"
    private const val KEY_ESCUELA = "escuela"
    private const val KEY_PARTICIPANTE = "participante"
    private const val KEY_GRADO = "grado"
    private const val KEY_GRUPO = "grupo"
    private const val KEY_SUBJECT_NUMBER = "subject_number"
    private const val KEY_TEST_NUMBER = "test_number"

    fun saveResults(context: Context, results: List<TaskResult>, subjectNumber: String = "", testNumber: String = "") {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val gson = Gson()
        val json = gson.toJson(results)

        // Get first result to extract common data
        val firstResult = results.firstOrNull()

        prefs.edit()
            .putString(KEY_RESULTS, json)
            .putString(KEY_APLICADOR, firstResult?.aplicador ?: "")
            .putString(KEY_TABLET, firstResult?.tablet ?: "")
            .putString(KEY_ESCUELA, firstResult?.escuela ?: "")
            .putString(KEY_PARTICIPANTE, firstResult?.participante ?: "")
            .putString(KEY_GRADO, firstResult?.grado ?: "")
            .putString(KEY_GRUPO, firstResult?.grupo ?: "")
            .putString(KEY_SUBJECT_NUMBER, subjectNumber)
            .putString(KEY_TEST_NUMBER, testNumber)
            .apply()
    }

    fun getResults(context: Context): List<TaskResult> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_RESULTS, null) ?: return emptyList()
        val gson = Gson()
        val type = object : TypeToken<List<TaskResult>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getAplicador(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_APLICADOR, "") ?: ""
    }

    fun getTablet(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_TABLET, "") ?: ""
    }

    fun getEscuela(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ESCUELA, "") ?: ""
    }

    fun getParticipante(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_PARTICIPANTE, "") ?: ""
    }

    fun getGrado(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_GRADO, "") ?: ""
    }

    fun getGrupo(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_GRUPO, "") ?: ""
    }

    fun getSubjectNumber(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_SUBJECT_NUMBER, "000") ?: "000"
    }

    fun getTestNumber(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_TEST_NUMBER, "0") ?: "0"
    }

    fun clearResults(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(KEY_RESULTS)
            .remove(KEY_APLICADOR)
            .remove(KEY_TABLET)
            .remove(KEY_ESCUELA)
            .remove(KEY_PARTICIPANTE)
            .remove(KEY_GRADO)
            .remove(KEY_GRUPO)
            .remove(KEY_SUBJECT_NUMBER)
            .remove(KEY_TEST_NUMBER)
            .apply()
    }
}