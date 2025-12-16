package arias.devnomadenatif.barbariangame

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Serializer
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.text.SimpleDateFormat
import java.util.Date

@OptIn(ExperimentalSerializationApi::class)
@Serializer(forClass = Date::class)
object DateSerializer {
    private val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss"
    )

    override fun deserialize(decoder: Decoder): Date = format.parse(decoder.decodeString())?:Date()

    override fun serialize(encoder: Encoder, value: Date) {
        encoder.encodeString(format.format(value))
    }
}

@Serializable
data class TokenHolder(val token: String) /// ease of parsing login request responses

@Serializable
data class Avatar(
    val id: Int, @SerialName("image_path") val uri: String
)

@Serializable
data class FightRound(
    val round: Int, val actor: Int, val target: Int, val hit: Boolean, val damage: Int,
    @SerialName("hp_target_after") val hpTargetAfterRound: Int
)

@Serializable
data class FightLog(
    @SerialName("attacker_id") val attackerId: Int, @SerialName("defender_id") val defenderId: Int,
    @SerialName("winner_id") val winnerId: Int, val rounds: List<FightRound>
)

@Serializable
data class Fight(
    val id: Int, @SerialName("attacker_id") val attackerId: Int,
    @SerialName("defender_id") val defenderId: Int, @SerialName("winner_id") val winnerId: Int,
    @Serializable(with = DateSerializer::class) @SerialName("created_at") val createdAt: Date,
    @SerialName("exp_attacker") val expAttacker: Int, @SerialName("exp_defender") val expDefender: Int,
    val log: FightLog
)

@Serializable
data class Barbarian(
    val id: Int, val name: String, @SerialName("avatar_id") val avatarId: Int, val love: Int, val exp: Int,
    @SerialName("skill_points") val skillPoints: Int, val attack: Int, val defense: Int, val accuracy: Int,
    val evasion: Int, @SerialName("hp_max") val hpMax: Int,
    @Serializable(with = DateSerializer::class) @SerialName("created_at") val createdAt: Date,
    @Serializable(with = DateSerializer::class) @SerialName("last_fight_at") val lastFightAt: Date?
)

@Serializable
data class SmallBarbarian(
    val id: Int, val name: String, @SerialName("avatar_id") val avatarId: Int, val love: Int, val exp: Int,
    val attack: Int, val defense: Int, val accuracy: Int, val evasion: Int
)

@Serializable
data class FightOutcome(
    val opponent: Barbarian, @SerialName("winner_id") val winnerId: Int,
    @SerialName("exp_gain") val expGain: Int, val log: FightLog
)

@Serializable
data class AuthBody(val username: String, val password: String)

@Serializable
data class BarbarianBody(val name: String, @SerialName("avatar_id") val avatarId: Int)

@Serializable
data class SkillPointsBody(val attack: Int, val defense: Int, val accuracy: Int, val evasion: Int)

@Serializable
data class UserProfile(
    val barbarianName: String?,
    val username: String,
    val pwd: String,
    var level: Int,
    var exp: Int,
    var lastKnownFight: Int,
    var lastKnownFightTime: Long
)