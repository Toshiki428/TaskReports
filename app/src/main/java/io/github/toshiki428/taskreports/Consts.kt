package io.github.toshiki428.taskreports

import android.content.Context
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

const val MODE_INSERT = 1
const val MODE_EDIT = 2

const val DATABASE_NAME = "task_reports.db"
const val DATABASE_VERSION = 1

const val BUNDLE_KEY_ID = "reportId"
const val BUNDLE_KEY_MODE = "mode"

const val BACKSTACK_ID_LIST = "ReportList"
const val BACKSTACK_ID_DETAIL = "ReportDetail"

const val PREFS_NAME = "ReportPrefsFile"
val Context.dataStore by preferencesDataStore(PREFS_NAME)
val PREFS_KEY_LIST_CATEGORY = intPreferencesKey("listCategory")
