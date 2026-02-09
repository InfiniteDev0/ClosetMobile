package com.closet.feature.auth

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.closet.R
import com.closet.core.network.rememberIsOffline
import com.closet.core.theme.AgrandirFamily
import com.closet.core.theme.ClosetBlack
import com.closet.core.theme.ClosetGray600
import com.closet.core.theme.ClosetWhite
import com.closet.core.theme.OutfitFamily
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

/**
 * Auth screen — PURE UI. All logic lives in AuthViewModel. This composable only renders state and
 * forwards events.
 *
 * On success, call onSignedIn(user) and handle redirection in the caller (e.g., MainActivity)
 */
@Composable
fun AuthScreen(
        onSignedIn: (com.closet.domain.model.User) -> Unit,
        viewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val isOffline by rememberIsOffline()
    val state = viewModel.uiState

    val googleSignInClient = rememberGoogleSignInClient(context)
    val launcher =
            rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                android.util.Log.d("AuthScreen", "Launcher result: ${result.resultCode}")
                if (result.resultCode != Activity.RESULT_OK) {
                    viewModel.onGoogleSignInCancelled()
                    return@rememberLauncherForActivityResult
                }
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(ApiException::class.java)
                    android.util.Log.d(
                            "AuthScreen",
                            "Google account: ${account?.email}, idToken: ${account?.idToken != null}"
                    )
                    viewModel.signInWithGoogle(account?.idToken, onSignedIn)
                } catch (e: ApiException) {
                    android.util.Log.e(
                            "AuthScreen",
                            "Google sign-in exception: ${e.localizedMessage}",
                            e
                    )
                    viewModel.signInWithGoogle(null, onSignedIn)
                }
            }

    Column(modifier = Modifier.background(ClosetWhite).fillMaxSize()) {
        // ── Top image section ──
        Image(
                painter = painterResource(id = R.drawable.closet),
                contentDescription = null,
                modifier =
                        Modifier.fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
                contentScale = ContentScale.Crop // ensures the image scales nicely
        )

        // ── Middle section: logo + tagline + button + link ──
        Column(
                modifier =
                        Modifier.fillMaxWidth()
                                .padding(
                                        horizontal = 24.dp,
                                        vertical = 16.dp
                                ), // add vertical spacing
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp) // consistent spacing
        ) {
            Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = null,
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp))
            )

            Text(
                    text = "Smarter outfits, every day.",
                    fontFamily = AgrandirFamily,
                    color = ClosetGray600,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp
            )
            Text(
                    text = "Organize and manage your clothes effortlessly.",
                    fontFamily = OutfitFamily,
                    color = ClosetGray600,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
            )

            if (state.error.isNotBlank()) {
                Text(
                        text = state.error,
                        modifier =
                                Modifier.fillMaxWidth()
                                        .background(ClosetGray600, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                        fontSize = 12.sp,
                        color = ClosetWhite
                )
            }

            Button(
                    onClick = {
                        android.util.Log.d("AuthScreen", "Button clicked, offline: $isOffline")
                        if (viewModel.startGoogleSignIn(isOffline)) {
                            launcher.launch(googleSignInClient.signInIntent)
                        }
                    },
                    enabled = !state.loading,
                    colors =
                            ButtonDefaults.buttonColors(
                                    containerColor = ClosetBlack,
                                    contentColor = ClosetWhite,
                                    disabledContainerColor =
                                            ClosetBlack, // Keep black when disabled/loading
                                    disabledContentColor = ClosetWhite
                            ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                AsyncImage(
                        model =
                                "https://www.google.com/images/branding/googleg/1x/googleg_standard_color_48dp.png",
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(12.dp))
                Text(
                        text = if (state.loading) "Signing in..." else "Sign in with Google",
                        fontFamily = OutfitFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                )
            }

            Text(
                    text = "continue another way",
                    fontFamily = AgrandirFamily,
                    color = ClosetBlack,
                    fontWeight = FontWeight.Bold,
                    textDecoration = TextDecoration.Underline,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f)) // pushes disclaimer to bottom

        // ── Bottom section: terms and privacy ──
        Text(
                text =
                        buildAnnotatedString {
                            append("By continuing you agree to Closet's ")
                            withStyle(
                                    style =
                                            SpanStyle(
                                                    color = ClosetBlack,
                                                    fontWeight = FontWeight.Bold,
                                                    textDecoration = TextDecoration.Underline
                                            )
                            ) { append("Terms of Use") }
                            append(", Read our ")
                            withStyle(
                                    style =
                                            SpanStyle(
                                                    color = ClosetBlack,
                                                    fontWeight = FontWeight.Bold,
                                                    textDecoration = TextDecoration.Underline
                                            )
                            ) { append("Privacy Policy") }
                        },
                fontFamily = OutfitFamily,
                color = ClosetGray600,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp)
        )
    }
}

@Composable
private fun rememberGoogleSignInClient(context: Context): GoogleSignInClient {
    return remember(context) {
        val options =
                GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(context.getString(R.string.default_web_client_id))
                        .requestEmail()
                        .build()
        GoogleSignIn.getClient(context, options)
    }
}
