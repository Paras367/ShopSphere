package com.example.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.ShopSphereLogo
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.viewmodel.AuthFormState

@Composable
fun WelcomeScreen(
  onSignInClick: () -> Unit,
  onSignUpClick: () -> Unit,
  onContinueGuest: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(DeepNavy, Color(0xFF102A5E), MaterialTheme.colorScheme.background)
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .verticalScroll(rememberScrollState())
          .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.height(24.dp))
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier.padding(bottom = 20.dp),
      ) {
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
          ShopSphereLogo()
        }
      }

      Text(
        text = "Curated Shopping,\nElevated.",
        style = MaterialTheme.typography.displaySmall,
        color = Color.White,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text =
          "Discover hand-picked electronics, minimalist fashion, footwear, and home studio essentials.",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.84f),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(28.dp))

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          WelcomeHighlightRow(
            icon = Icons.Rounded.ShoppingBag,
            title = "30+ Curated Essentials",
            subtitle = "Across 8 everyday lifestyle categories",
          )
          WelcomeHighlightRow(
            icon = Icons.Rounded.LocalShipping,
            title = "Free Delivery Over ₹999",
            subtitle = "Real-time order summary and tracking timeline",
          )
          WelcomeHighlightRow(
            icon = Icons.Rounded.Security,
            title = "Local Demo Account & Cart Sync",
            subtitle = "Saved securely on-device via Room & DataStore",
          )

          Spacer(modifier = Modifier.height(6.dp))

          Button(
            onClick = onSignInClick,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("welcome_login_btn"),
          ) {
            Text("Sign In", fontWeight = FontWeight.SemiBold)
          }

          OutlinedButton(
            onClick = onSignUpClick,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("welcome_signup_btn"),
          ) {
            Text("Create Account", fontWeight = FontWeight.SemiBold)
          }

          TextButton(
            onClick = onContinueGuest,
            modifier = Modifier.align(Alignment.CenterHorizontally).testTag("welcome_guest_btn"),
          ) {
            Text("Browse as Guest")
          }
        }
      }
    }
  }
}

@Composable
private fun WelcomeHighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.size(42.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(22.dp))
      }
    }
    Column {
      Text(text = title, style = MaterialTheme.typography.titleSmall)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
  formState: AuthFormState,
  onBack: () -> Unit,
  onLogin: (String, String) -> Unit,
  onNavigateSignUp: () -> Unit,
  onNavigateForgotPassword: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Sign In") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .align(Alignment.CenterHorizontally)
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(text = "Welcome back", style = MaterialTheme.typography.headlineMedium)
      Text(
        text = "Sign in with your ShopSphere demo account or use the quick demo fill below.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Demo Credentials", style = MaterialTheme.typography.labelLarge)
            Text(
              "demo@shopsphere.app / Shop@123",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          TextButton(
            onClick = {
              email = "demo@shopsphere.app"
              password = "Shop@123"
            },
            modifier = Modifier.testTag("fill_demo_credentials_btn"),
          ) {
            Text("Use Demo")
          }
        }
      }

      if (formState.errorMessage != null) {
        ErrorBanner(message = formState.errorMessage)
      }

      OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email Address") },
        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
        isError = formState.emailError != null,
        supportingText = formState.emailError?.let { msg -> { Text(msg) } },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
      )

      OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
              imageVector =
                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
              contentDescription = if (passwordVisible) "Hide password" else "Show password",
            )
          }
        },
        visualTransformation =
          if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        isError = formState.passwordError != null,
        supportingText = formState.passwordError?.let { msg -> { Text(msg) } },
        singleLine = true,
        keyboardOptions =
          KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
      )

      TextButton(
        onClick = onNavigateForgotPassword,
        modifier = Modifier.align(Alignment.End),
      ) {
        Text("Forgot Password?")
      }

      Button(
        onClick = { onLogin(email, password) },
        enabled = !formState.isLoading,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_submit_btn"),
      ) {
        if (formState.isLoading) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
          Text("Sign In", fontWeight = FontWeight.SemiBold)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("New to ShopSphere?", style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onNavigateSignUp) { Text("Create Account") }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
  formState: AuthFormState,
  onBack: () -> Unit,
  onSignUp: (String, String, String, String) -> Unit,
  onNavigateLogin: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var name by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var confirmVisible by remember { mutableStateOf(false) }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Create Account") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .align(Alignment.CenterHorizontally)
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(text = "Join ShopSphere", style = MaterialTheme.typography.headlineMedium)
      Text(
        text = "Create a local demo profile to sync orders, saved addresses, and preferences.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (formState.errorMessage != null) {
        ErrorBanner(message = formState.errorMessage)
      }

      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Full Name") },
        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
        isError = formState.nameError != null,
        supportingText = formState.nameError?.let { msg -> { Text(msg) } },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("signup_name_input"),
      )

      OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email Address") },
        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
        isError = formState.emailError != null,
        supportingText = formState.emailError?.let { msg -> { Text(msg) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("signup_email_input"),
      )

      OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
              if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
              contentDescription = "Toggle password visibility",
            )
          }
        },
        visualTransformation =
          if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        isError = formState.passwordError != null,
        supportingText = formState.passwordError?.let { msg -> { Text(msg) } },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("signup_password_input"),
      )

      OutlinedTextField(
        value = confirmPassword,
        onValueChange = { confirmPassword = it },
        label = { Text("Confirm Password") },
        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        trailingIcon = {
          IconButton(onClick = { confirmVisible = !confirmVisible }) {
            Icon(
              if (confirmVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
              contentDescription = "Toggle confirm password visibility",
            )
          }
        },
        visualTransformation =
          if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
        isError = formState.confirmPasswordError != null,
        supportingText = formState.confirmPasswordError?.let { msg -> { Text(msg) } },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("signup_confirm_input"),
      )

      Spacer(modifier = Modifier.height(6.dp))

      Button(
        onClick = { onSignUp(name, email, password, confirmPassword) },
        enabled = !formState.isLoading,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("signup_submit_btn"),
      ) {
        if (formState.isLoading) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
          Text("Create Account", fontWeight = FontWeight.SemiBold)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Already have an account?", style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onNavigateLogin) { Text("Sign In") }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
  formState: AuthFormState,
  onBack: () -> Unit,
  onSubmitReset: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var email by remember { mutableStateOf("") }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Reset Password") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .align(Alignment.CenterHorizontally)
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(text = "Forgot your password?", style = MaterialTheme.typography.headlineMedium)
      Text(
        text =
          "Enter your registered email address. In demo mode, ShopSphere verifies your account locally and simulates a reset link.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (formState.errorMessage != null) {
        ErrorBanner(message = formState.errorMessage)
      }
      if (formState.infoMessage != null) {
        Surface(shape = RoundedCornerShape(12.dp), color = EmeraldContainer) {
          Text(
            text = formState.infoMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = EmeraldSuccess,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
          )
        }
      }

      OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email Address") },
        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
        isError = formState.emailError != null,
        supportingText = formState.emailError?.let { msg -> { Text(msg) } },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Button(
        onClick = { onSubmitReset(email) },
        enabled = !formState.isLoading,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp),
      ) {
        Text("Send Reset Confirmation")
      }
    }
  }
}

@Composable
private fun ErrorBanner(message: String) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.errorContainer,
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.error,
      modifier = Modifier.fillMaxWidth().padding(12.dp),
    )
  }
}
