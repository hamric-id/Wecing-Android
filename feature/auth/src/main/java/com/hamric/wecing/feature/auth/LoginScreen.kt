package com.hamric.wecing.feature.auth

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    logoResId: Int,
    googleWebClientId: String,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.restoreSessionOnce()
    }

    val startGoogleSignIn: () -> Unit = {
        if (activity == null) {
            viewModel.onGoogleSignInFailed("Unable to launch sign-in from this context")
        } else {
            scope.launch {
                viewModel.onGoogleSignInStarted()
                CredentialManagerGoogleProvider(serverClientId = googleWebClientId)
                    .requestGoogleIdToken(activity)
                    .onSuccess { idToken -> viewModel.onGoogleIdTokenReceived(idToken) }
                    .onFailure { error ->
                        viewModel.onGoogleSignInFailed(error.message ?: "Sign-in interrupted")
                    }
            }
        }
    }

    LoginContent(
        uiState = uiState,
        logoResId = logoResId,
        onSignIn = startGoogleSignIn,
        onSignOut = viewModel::signOut,
        modifier = modifier
    )
}

@Composable
fun LoginContent(
    uiState: AuthUiState,
    logoResId: Int,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtitle = when (uiState) {
        is AuthUiState.Authenticated -> "Home Screen"
        is AuthUiState.Failed -> "Sign-in interrupted"
        else -> "Sign in to Enter"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0A0D), Color.Black)
                )
            )
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(logoResId),
                    contentDescription = "WECING",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.widthIn(max = 240.dp)
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            AuthCard(
                state = uiState,
                onSignIn = onSignIn,
                onSignOut = onSignOut,
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Copyright ©2026 Hamric",
                color = Color.White.copy(alpha = 0.42f),
                fontSize = 11.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun AuthCard(
    state: AuthUiState,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaceFill = Color.White.copy(alpha = 0.05f)
    val surfaceBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))

    when (state) {
        AuthUiState.Idle -> {
            Button(
                onClick = onSignIn,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                modifier = modifier.height(52.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Login with Google",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        AuthUiState.Loading -> {
            Surface(
                color = surfaceFill,
                border = surfaceBorder,
                shape = RoundedCornerShape(18.dp),
                modifier = modifier
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(vertical = 28.dp, horizontal = 18.dp)
                ) {
                    CircularProgressIndicator(color = Color.White)
                    Text(
                        text = "Verifying account…",
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }

        is AuthUiState.Authenticated -> {
            Surface(
                color = surfaceFill,
                border = surfaceBorder,
                shape = RoundedCornerShape(18.dp),
                modifier = modifier
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AsyncImage(
                            model = state.user.avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = state.user.displayName ?: "Wecinger",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.user.email,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.08f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Sign Out", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        is AuthUiState.Failed -> {
            Surface(
                color = surfaceFill,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                shape = RoundedCornerShape(18.dp),
                modifier = modifier
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = state.message,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onSignIn,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Try Again", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun LoginIdlePreview() {
    LoginContent(
        uiState = AuthUiState.Idle,
        logoResId = android.R.drawable.ic_menu_gallery,
        onSignIn = {},
        onSignOut = {}
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun LoginAuthenticatedPreview() {
    LoginContent(
        uiState = AuthUiState.Authenticated(
            user = AuthUserUi(
                displayName = "Muhammad Hamzah Robbani",
                email = "mhamzahr@gmail.com",
                avatarUrl = null
            )
        ),
        logoResId = android.R.drawable.ic_menu_gallery,
        onSignIn = {},
        onSignOut = {}
    )
}