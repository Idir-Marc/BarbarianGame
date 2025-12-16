package arias.devnomadenatif.barbariangame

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
    suspend fun getMyBarbarian(): Response<Barbarian?>

    @GET("leaderboard")
    suspend fun getLeaderboard(): Response<List<SmallBarbarian>>

    @POST("register")
    // the server returns no JSON body; use Void so the kotlinx converter isn't required to serialize Void
    suspend fun register(@Body body: AuthBody): Response<Void>

    @POST("login")
    suspend fun login(@Body body: AuthBody): Response<TokenHolder>

    @POST("logout")
    suspend fun logout(): Response<Void>

    @POST("create_or_reset_barbarian")
    suspend fun createOrResetBarbarian(@Body body: BarbarianBody): Response<Void>

    @POST("spend_skill_points")
    suspend fun spendSkillPoints(@Body body: SkillPointsBody): Response<Void>

    @POST("fight")
    suspend fun fight(): Response<FightOutcome>
}
