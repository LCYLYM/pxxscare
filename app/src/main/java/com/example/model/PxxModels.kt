package com.example.model

import androidx.annotation.DrawableRes

enum class BottomTab {
    HOME,
    VIDEO,
    COUPON,
    CHAT,
    PROFILE
}

sealed interface SubScreen {
    data object None : SubScreen
    data class ProductDetail(val productId: String) : SubScreen
    data object SlashFree : SubScreen
    data object Orchard : SubScreen
    data object Grocery : SubScreen
    data class PromoChannel(val channelType: PromoChannelType) : SubScreen
    data object Recharge : SubScreen
    data class ChatDetail(val threadId: String, val contextProductId: String? = null) : SubScreen
    data object Search : SubScreen
    data class OrderLogistics(val orderId: String) : SubScreen
}

enum class PromoChannelType(val title: String, val subtitle: String) {
    FLASH_SALE("限时秒杀", "整点开抢 · 拍下锁单不退"),
    NINE_NINE("9块9特卖", "打破底价 · 老宅清仓旧货"),
    SUBSIDY("百亿补贴", "官方补贴 · 假一赔十")
}

enum class PosterVisualType {
    CHARGER_48V,
    CAT_SHAMPOO,
    SEVEN_DAY_MEAL,
    BLACK_PARKA,
    SHOE_DRYER,
    FOLD_PHONE,
    WOOD_MIRROR,
    DOOR_SEAL_STRIP,
    RED_STRING_COIN,
    WIRELESS_DOORBELL
}

enum class JumpscareType {
    PEEPHOLE_FACE,
    COLD_LOCKER_LEADER,
    MIRROR_DELAY_FACE,
    ORCHARD_HUAI_EYE,
    CHARGER_SHELL_SHADOW,
    DOOR_GAP_FINGERS,
    RED_THREAD_HAND
}

data class BuyerReplyComment(
    val author: String,
    val likes: String,
    val text: String,
    val isLateNightAuthorReply: Boolean = false
)

data class ProductReview(
    val userName: String,
    val specText: String,
    val normalContent: String,
    val appendDaysLater: String? = null,
    val netizenReplies: List<BuyerReplyComment> = emptyList()
)

data class PxxProduct(
    val id: String,
    val category: String,
    val isBrand: Boolean,
    val normalTitle: String,
    val anomalyTitle: String,
    val discountLabel: String,
    val priceText: String,
    val originalPriceText: String,
    val soldCountText: String,
    val anomalySoldText: String,
    val posterType: PosterVisualType,
    @DrawableRes val posterResId: Int,
    @DrawableRes val buyerPhotoResId: Int,
    val zoomOriginX: Float,
    val zoomOriginY: Float,
    val chatThreadId: String,
    val posterHeadline: String,
    val posterSubPill: String,
    val posterFooter: String,
    val anomalyPosterFooter: String,
    val posterBadge: String,
    val anomalyBadge: String,
    val skuOptions: List<String>,
    val anomalySkuOption: String,
    val buyerRawCaption: String,
    val buyerPhotoJumpscare: JumpscareType,
    val scareWhisper: String,
    val groupBuyPartnerName: String,
    val reviews: List<ProductReview>
)

data class GroceryItem(
    val id: String,
    val tabCategory: String,
    @DrawableRes val imageResId: Int,
    val normalName: String,
    val anomalyName: String,
    val spec: String,
    val price: Double,
    val originalPrice: String,
    val tagText: String,
    val neighborNote: String,
    val anomalyNeighborNote: String
)

data class SlashHelperRecord(
    val helperName: String,
    val timeAndLocation: String,
    val cutAmountText: String,
    val isAnomalous: Boolean
)

data class OrchardTask(
    val id: String,
    val normalTitle: String,
    val anomalyTitle: String,
    val rewardGrams: Int,
    val completed: Boolean = false
)

data class ChatMessage(
    val id: String,
    val fromSelf: Boolean,
    val senderLabel: String,
    val content: String,
    val timestamp: String,
    val isSystemAlert: Boolean = false
)

data class ChatThread(
    val id: String,
    val title: String,
    val roleTag: String,
    val unreadCount: Int,
    val avatarSeed: Int,
    @DrawableRes val avatarResId: Int,
    val autoFallbackNormal: String,
    val autoFallbackEerie: String,
    val initialMessages: List<ChatMessage>,
    val quickPrompts: List<QuickReplyScript>
)

data class QuickReplyScript(
    val userText: String,
    val normalReply: String,
    val anomalyReply: String,
    val triggerJumpscareOnHighAnomaly: JumpscareType? = null
)

data class OrderRecord(
    val id: String,
    @DrawableRes val thumbResId: Int,
    val shopName: String,
    val itemTitle: String,
    val statusLabel: String,
    val pricePaid: String,
    val courierText: String,
    val normalTrace: List<String>,
    val anomalyTrace: List<String>
)

data class VideoFeedItem(
    val id: String,
    @DrawableRes val imageResId: Int,
    val camCode: String,
    val authorName: String,
    val title: String,
    val anomalyTitle: String,
    val likeCount: String,
    val commentCount: String,
    val sceneIndex: Int,
    val topComments: List<String>,
    val anomalyComments: List<String>
)

data class ActiveJumpscare(
    val type: JumpscareType,
    val flashWhisper: String
)
