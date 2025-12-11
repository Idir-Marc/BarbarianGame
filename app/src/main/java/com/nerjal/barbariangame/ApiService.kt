package com.nerjal.barbariangame

import retrofit2.Response
import retrofit2.http.*

@Suppress("unused")
interface ApiService {
    @GET("avatars")
    suspend fun getAvatars(
        @Header("Authorization") token: String,
    ): List<Avatar>

    @GET("my_fights")
    suspend fun getMyFights(
        @Header("Authorization") token: String,
    ): List<Fight>

    @GET("get_fight")
    suspend fun getFight(
        @Header("Authorization") token: String,
        @Query("id") id: Int
    ): Fight

    @GET("get_barbarian")
    suspend fun getBarbarian(
        @Header("Authorization") token: String,
        @Query("id") id: Int
    ): Barbarian

    @GET("get_my_barbarian")
    suspend fun getMyBarbarian(
        @Header("Authorization") token: String,
    ): Barbarian

    @GET("leaderboard")
    suspend fun getLeaderboard(
        @Header("Authorization") token: String,
    ): List<Barbarian>

    @FormUrlEncoded
    @POST("register")
    // we need the response status in order to know what
    suspend fun register(@Field("username") username: String, @Field("password") password: String): Response<Any>

    @FormUrlEncoded
    @POST("login")
    suspend fun login(@Field("username") username: String, @Field("password") password: String): TokenHolder

    @POST
    suspend fun logout(): Response<Any>

    @FormUrlEncoded
    @POST("crate_or_reset_barbarian")
    suspend fun createOrResetBarbarian(@Field("name") name: String, @Field("avatar_id") avatarId: Int): Response<Any>

    @FormUrlEncoded
    @POST("spend_skill_points")
    suspend fun spendSkillPoints(
        @Field("attack") attack: Int, @Field("defense") defense: Int,
        @Field("accuracy") accuracy: Int, @Field("evasion") evasion: Int): Response<Any>

    @POST("fight")
    suspend fun fight(): FightOutcome
}
