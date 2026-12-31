package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.sample.SampleCatalogData
import com.example.model.PaymentMethod
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shopSphereDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "shopsphere_prefs")

class ShopSpherePreferences(private val context: Context) {

  private object Keys {
    val LOGGED_IN_EMAIL = stringPreferencesKey("logged_in_email")
    val SELECTED_LOCATION = stringPreferencesKey("selected_location")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    val PREFERRED_PAYMENT = stringPreferencesKey("preferred_payment")
    val HAS_COMPLETED_WELCOME = booleanPreferencesKey("has_completed_welcome")
  }

  val loggedInEmail: Flow<String?> =
    context.shopSphereDataStore.data.map { prefs -> prefs[Keys.LOGGED_IN_EMAIL] }

  val selectedLocation: Flow<String> =
    context.shopSphereDataStore.data.map { prefs ->
      prefs[Keys.SELECTED_LOCATION] ?: SampleCatalogData.deliveryLocations.first()
    }

  val notificationsEnabled: Flow<Boolean> =
    context.shopSphereDataStore.data.map { prefs -> prefs[Keys.NOTIFICATIONS_ENABLED] ?: true }

  val preferredPaymentMethod: Flow<PaymentMethod> =
    context.shopSphereDataStore.data.map { prefs ->
      val saved = prefs[Keys.PREFERRED_PAYMENT]
      PaymentMethod.entries.firstOrNull { it.name == saved } ?: PaymentMethod.UPI_DEMO
    }

  val hasCompletedWelcome: Flow<Boolean> =
    context.shopSphereDataStore.data.map { prefs -> prefs[Keys.HAS_COMPLETED_WELCOME] ?: false }

  suspend fun setLoggedInEmail(email: String?) {
    context.shopSphereDataStore.edit { prefs ->
      if (email == null) {
        prefs.remove(Keys.LOGGED_IN_EMAIL)
      } else {
        prefs[Keys.LOGGED_IN_EMAIL] = email
      }
      prefs[Keys.HAS_COMPLETED_WELCOME] = true
    }
  }

  suspend fun setHasCompletedWelcome(completed: Boolean) {
    context.shopSphereDataStore.edit { prefs -> prefs[Keys.HAS_COMPLETED_WELCOME] = completed }
  }

  suspend fun setSelectedLocation(location: String) {
    context.shopSphereDataStore.edit { prefs -> prefs[Keys.SELECTED_LOCATION] = location }
  }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.shopSphereDataStore.edit { prefs -> prefs[Keys.NOTIFICATIONS_ENABLED] = enabled }
  }

  suspend fun setPreferredPaymentMethod(method: PaymentMethod) {
    context.shopSphereDataStore.edit { prefs -> prefs[Keys.PREFERRED_PAYMENT] = method.name }
  }
}
