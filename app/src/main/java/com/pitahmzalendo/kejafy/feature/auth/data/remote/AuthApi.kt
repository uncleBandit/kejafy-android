package com.pitahmzalendo.kejafy.feature.auth.data.remote

import com.pitahmzalendo.kejafy.feature.auth.data.remote.dto.AuthUserDto
import com.pitahmzalendo.kejafy.feature.auth.data.remote.dto.GoogleSignInRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    /** Trades a Google ID token for a backend session cookie. */
    @POST("api/v1/auth/google")
    suspend fun signInWithGoogle(@Body request: GoogleSignInRequestDto): AuthUserDto

    @GET("api/v1/auth/me")
    suspend fun getMe(): AuthUserDto

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<Unit>
}
