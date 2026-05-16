package com.khuslah.admin.model

import com.google.gson.annotations.SerializedName

/**
 * Unified outbound payload sent to the n8n webhook for every command.
 * Fields that are not relevant for a specific command should be passed as empty strings.
 */
data class AdminCommandRequest(
    @SerializedName("admin_secret")  val adminSecret: String,
    @SerializedName("target_phone")  val targetPhone: String   = "",
    @SerializedName("command_type")  val commandType: String,
    @SerializedName("payload_text")  val payloadText: String   = "",
    @SerializedName("duration")      val duration:    String   = "",
)

/**
 * Minimal inbound response — n8n typically returns {"success": true/false, "message": "..."}
 */
data class AdminCommandResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String  = "",
)

/** Convenience command-type constants aligned with the spec. */
object CommandType {
    const val GLOBAL_PAUSE    = "global_pause"
    const val GLOBAL_RESUME   = "global_resume"
    const val GLOBAL_RESET    = "global_reset"
    const val GLOBAL_DIRECTIVE        = "global_directive"
    const val GLOBAL_CLEAR_DIRECTIVES = "global_clear_directives"
    const val PAUSE           = "pause"
    const val RESUME          = "resume"
    const val RESET           = "reset"
    const val DIRECTIVE       = "directive"
    const val DIRECT_REPLY    = "direct_reply"
    const val ADD_AGREEMENT   = "add_agreement"
}
