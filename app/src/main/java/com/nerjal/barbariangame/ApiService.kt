package com.nerjal.barbariangame

import retrofit2.Response
import retrofit2.http.*

@Suppress("unused")
interface ApiService {
    @GET("avatars")
    suspend fun getAvatars(): Response<List<Avatar>>

    @GET("my_fights")
    suspend fun getMyFights(): Response<List<Fight>>

    @GET("get_fight")
    suspend fun getFight(@Query("id") id: Int): Response<Fight>

    @GET("get_barbarian")
    suspend fun getBarbarian(@Query("id") id: Int): Response<Barbarian>

    @GET("get_my_barbarian")
    suspend fun getMyBarbarian(): Response<Barbarian>

    @GET("leaderboard")
    suspend fun getLeaderboard(): Response<List<Barbarian>>

    @POST("register")
    // the server returns no JSON body; use Void so the kotlinx converter isn't required to serialize Void
    suspend fun register(@Body body: Map<String, String>): Response<Void>


    @FormUrlEncoded
    @POST("login")
    suspend fun login(@Field("username") username: String, @Field("password") password: String): Response<TokenHolder>

    @POST
    suspend fun logout(): Response<Void>

    @FormUrlEncoded
    @POST("crate_or_reset_barbarian")
    suspend fun createOrResetBarbarian(@Field("name") name: String, @Field("avatar_id") avatarId: Int): Response<Void>

    @FormUrlEncoded
    @POST("spend_skill_points")
    suspend fun spendSkillPoints(
        @Field("attack") attack: Int, @Field("defense") defense: Int,
        @Field("accuracy") accuracy: Int, @Field("evasion") evasion: Int): Response<Void>

    @POST("fight")
    suspend fun fight(): Response<FightOutcome>
}
