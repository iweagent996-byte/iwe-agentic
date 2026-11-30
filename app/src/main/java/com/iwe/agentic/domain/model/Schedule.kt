package com.iwe.agentic.domain.model

data class Schedule(
    val id: String,
    val businessId: String,
    val taskType: TaskType,
    val executionHour: Int,
    val executionMinute: Int,
    val platform: Platform,
    val targetAccount: String? = null,
    val isActive: Boolean = true,
    val lastExecutedAt: Long? = null,
    val nextExecutionAt: Long? = null,
    val config: ScheduleConfig = ScheduleConfig(),
    val createdAt: Long = System.currentTimeMillis()
)

enum class TaskType {
    TIKTOK_FEED_POST,
    TIKTOK_STORY_POST,
    INSTAGRAM_FEED_POST,
    INSTAGRAM_STORY_POST,
    FACEBOOK_FEED_POST,
    FACEBOOK_STORY_POST,
    WHATSAPP_STATUS,
    WHATSAPP_REPLY,
    MULTI_PLATFORM_POST
}

enum class Platform {
    TIKTOK,
    INSTAGRAM,
    FACEBOOK,
    WHATSAPP,
    TELEGRAM
}

data class ScheduleConfig(
    val photos: List<String> = emptyList(),
    val useAICaption: Boolean = true,
    val manualCaption: String? = null,
    val captionTone: CaptionTone = CaptionTone.CASUAL,
    val useAIHashtag: Boolean = true,
    val businessDescription: String? = null,
    val businessType: String? = null,
    val postType: PostType = PostType.SINGLE
)

enum class CaptionTone {
    CASUAL,
    FORMAL,
    PROMOTIONAL,
    STORYTELLING
}

enum class PostType {
    SINGLE,
    SLIDE,
    VIDEO
}