package com.example

import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.firebase.formatAuthError
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `formatAuthError returns actionable messages for credential failures`() {
    val noCredMsg = formatAuthError(NoCredentialException("No credentials"))
    assertTrue(noCredMsg.contains("Google account", ignoreCase = true))

    val providerMsg = formatAuthError(GetCredentialProviderConfigurationException("Missing provider"))
    assertTrue(providerMsg.contains("Google Play Services", ignoreCase = true))

    val genericMsg = formatAuthError(IllegalStateException("Unexpected error"))
    assertEquals("Unexpected error", genericMsg)
  }
}
