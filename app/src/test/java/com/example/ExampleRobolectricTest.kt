package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.test.core.app.ApplicationProvider
import com.example.firebase.findActivity
import com.example.firebase.formatAuthError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `verify app name and firebase oauth configuration resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("QuizMaster Pro", context.getString(R.string.app_name))

    val webClientId = context.getString(R.string.default_web_client_id)
    assertTrue("default_web_client_id must not be blank", webClientId.isNotBlank())
    assertTrue(
      "default_web_client_id must be a Google OAuth web client ID",
      webClientId.endsWith(".apps.googleusercontent.com")
    )

    val firestoreDbId = context.getString(R.string.firestore_database_id)
    assertTrue("firestore_database_id must not be blank", firestoreDbId.isNotBlank())
  }

  @Test
  fun `findActivity unwraps nested ContextWrappers safely`() {
    val activity = Robolectric.buildActivity(Activity::class.java).get()
    val wrapped = ContextWrapper(ContextWrapper(activity))
    assertEquals(activity, wrapped.findActivity())

    val appContext = ApplicationProvider.getApplicationContext<Context>()
    assertNull(appContext.findActivity())
  }

  @Test
  fun `formatAuthError produces clear messages for credential failures`() {
    val noCredMsg = formatAuthError(NoCredentialException("No credentials"))
    assertTrue(noCredMsg.contains("Google account", ignoreCase = true))

    val providerMsg = formatAuthError(GetCredentialProviderConfigurationException("Provider missing"))
    assertTrue(providerMsg.contains("Google Play Services", ignoreCase = true))
  }
}
