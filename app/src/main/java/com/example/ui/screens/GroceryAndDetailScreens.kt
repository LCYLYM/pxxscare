package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PxxCatalogData
import com.example.model.GroceryItem
import com.example.model.JumpscareType
import com.example.model.PosterVisualType
import com.example.model.PromoChannelType
import com.example.model.PxxProduct
import com.example.model.SubScreen
import com.example.ui.components.ProductPosterCanvas
import com.example.ui.theme.PxxBgGray
import com.example.ui.theme.PxxCardWhite
import com.example.ui.theme.PxxDivider
import com.example.ui.theme.PxxGroceryGreen
import com.example.ui.theme.PxxOrange
import com.example.ui.theme.PxxRed
import com.example.ui.theme.PxxTextMuted
import com.example.ui.theme.PxxTextPrimary
import kotlinx.coroutines.delay

// ============================================================================
// 1. 夕夕买菜 · 次日16:00自提（幸福里7栋B2冷柜实景 + 红马甲歪脖突脸 + 自提热敏凭条）
// ============================================================================

@Composable
fun GroceryScreen(
    anomalyStage: Int,
    distanceMeters: Int,
    cart: Map<String, Int>,
    deviceTail: String,
    onAddCart: (String) -> Unit,
    onRemoveCart: (String) -> Unit,
    onSubmitOrder: () -> Unit,
    onTriggerLockerScare: (JumpscareType, String) -> Unit,
    onShareGrocery: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableStateOf("今日爆款") }
    var showLockerPhotoModal by remember { mutableStateOf(false) }
    var showReceiptModal by remember { mutableStateOf(false) }

    val itemsToShow = remember(selectedTab) {
        if (selectedTab == "今日爆款") {
            PxxCatalogData.groceryItems
        } else {
            PxxCatalogData.groceryItems.filter { it.tabCategory == selectedTab }
        }
    }

    val totalCount = cart.values.sum()
    val totalPrice = cart.entries.sumOf { (id, count) ->
        val price = PxxCatalogData.groceryItems.find { it.id == id }?.price ?: 0.0
        price * count
    }

    val useEerieCopy = anomalyStage >= 2 || selectedTab == "23:00尾货清仓"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PxxBgGray)
    ) {
        // 顶部绿色次日自提头栏
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (useEerieCopy) Color(0xFF1E3524) else PxxGroceryGreen)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("grocery_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
                }
                Text(
                    text = "夕夕买菜 · 次日16点自提",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black
                )
                IconButton(onClick = onShareGrocery) {
                    Icon(Icons.Outlined.Share, contentDescription = "邀请邻居凑单", tint = Color.White)
                }
            }

            // 自提点地址卡（距离随进入次数逼近 18m -> 9m -> 3m -> 0m）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = PxxGroceryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "自提点：幸福里7栋地下B2消防门旁3号冷柜",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PxxTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (distanceMeters == 0) {
                            "团长：李秀兰 · 距您 0 米（冷柜已贴近您门外）"
                        } else {
                            "团长：李秀兰 · 距您 ${distanceMeters} 米 · 满0.01元免配送费"
                        },
                        fontSize = 11.5.sp,
                        color = if (distanceMeters <= 3) PxxRed else Color(0xFF666666)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE8F5E9))
                        .border(1.dp, PxxGroceryGreen, RoundedCornerShape(6.dp))
                        .testTag("grocery_locker_photo_btn")
                        .clickable { showLockerPhotoModal = true }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "冷柜实景图",
                        color = PxxGroceryGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 买菜分类栏
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(PxxCatalogData.groceryTabs) { tab ->
                val active = tab == selectedTab
                val isNightTab = tab == "23:00尾货清仓"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            when {
                                active && isNightTab -> PxxRed
                                active -> PxxGroceryGreen
                                else -> Color(0xFFF2F2F2)
                            }
                        )
                        .clickable { selectedTab = tab }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (active) Color.White else Color(0xFF333333),
                        fontSize = 12.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        // 买菜列表
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(itemsToShow) { item ->
                GroceryRowCard(
                    item = item,
                    useEerieCopy = useEerieCopy,
                    quantity = cart[item.id] ?: 0,
                    onAdd = { onAddCart(item.id) },
                    onRemove = { onRemoveCart(item.id) }
                )
            }
        }

        // 底部购物车结算栏
        Surface(color = Color.White, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("合计 ", fontSize = 13.sp, color = PxxTextPrimary)
                        Text(
                            text = "¥${"%.2f".format(totalPrice)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = PxxRed
                        )
                    }
                    Text(
                        text = if (totalCount == 0) "选1件即可预约明日16:00自提" else "已选 $totalCount 件 · 存入B2车库3号柜",
                        fontSize = 11.sp,
                        color = PxxTextMuted
                    )
                }

                Button(
                    onClick = {
                        if (totalCount == 0) {
                            onAddCart(itemsToShow.first().id)
                        }
                        onSubmitOrder()
                        showReceiptModal = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("grocery_checkout_btn")
                ) {
                    Text(
                        text = if (totalCount == 0) "一键凑单自提" else "立即锁单自提($totalCount)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // 自提点B2冷柜门头照查看器（点击放大看红马甲背影触发歪脖突脸！）
    if (showLockerPhotoModal) {
        var zoomedIn by remember { mutableStateOf(false) }
        LaunchedEffect(zoomedIn) {
            if (zoomedIn) {
                delay(1050L)
                showLockerPhotoModal = false
                onTriggerLockerScare(
                    JumpscareType.COLD_LOCKER_LEADER,
                    "过了四点零四分，谁让你往冰柜后面看的？"
                )
            }
        }
        Dialog(onDismissRequest = { showLockerPhotoModal = false }) {
            Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFF171A18)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "自提点引导图：幸福里7栋地下B2拐角",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clipToBounds()
                            .background(Color(0xFF0E1512))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = if (zoomedIn) 2.1f else 1f
                                    scaleY = if (zoomedIn) 2.1f else 1f
                                    translationX = if (zoomedIn) -90f else 0f
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            // 昏黄车库顶灯条
                            drawRoundRect(Color(0xFFD4C97E), Offset(w * 0.28f, h * 0.08f), Size(w * 0.42f, 8f))
                            // 水泥立柱 B2-07
                            drawRect(Color(0xFF282F2C), Offset(w * 0.08f, 0f), Size(w * 0.16f, h))
                            // 3号白色卧式大冰柜
                            drawRoundRect(
                                color = Color(0xFFCFD8DC),
                                topLeft = Offset(w * 0.26f, h * 0.48f),
                                size = Size(w * 0.44f, h * 0.36f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            // 冰柜顶上整齐摆着的一双黑布鞋
                            drawOval(Color(0xFF111111), Offset(w * 0.40f, h * 0.44f), Size(18f, 9f))
                            drawOval(Color(0xFF111111), Offset(w * 0.47f, h * 0.44f), Size(18f, 9f))
                            // 墙角背对镜头站立的红马甲女人（无脚后跟悬空感）
                            drawRoundRect(
                                color = Color(0xFF9E1915),
                                topLeft = Offset(w * 0.74f, h * 0.39f),
                                size = Size(w * 0.14f, h * 0.30f),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawCircle(Color(0xFF141414), radius = w * 0.052f, center = Offset(w * 0.81f, h * 0.32f))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "取件指引：出电梯左转消防通道旁即见3号冰柜。若夜间看到穿红马甲人员背对冰柜站立，请自行核对尾号取袋，切勿搭话。",
                        color = Color(0xFFB0BEC5),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showLockerPhotoModal = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF37474F)),
                            modifier = Modifier.weight(1f)
                        ) { Text("知道了", fontSize = 12.5.sp) }
                        Button(
                            onClick = { zoomedIn = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                            modifier = Modifier.weight(1.3f)
                        ) { Text("放大看墙角红马甲", fontSize = 12.5.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }

    // 热敏纸自提码凭条弹窗
    if (showReceiptModal) {
        Dialog(onDismissRequest = { showReceiptModal = false }) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFFF6F3EB),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "=== 夕夕买菜 · 热敏自提凭条 ===",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1A1A1A)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "自提编号：#44-$deviceTail\n存放柜号：幸福里7栋B2拐角 3号冷柜\n开放时段：明日 16:00 - 16:04",
                        fontSize = 12.5.sp,
                        color = Color(0xFF222222),
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color(0xFFCCCCCC))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "邻里自提留存须知：\n1. 3号柜顶上摆着的那双黑布鞋非赠品，拿菜时切勿碰歪鞋尖朝向。\n2. 若袋底垫有绿纸印【天地通宝】找零券，请留回冰柜内，切勿揣入衣兜带回家。\n3. 过了16:04若听见背后有人喊您手机号后四位 $deviceTail，头也别回直接走步梯上楼。",
                        fontSize = 11.5.sp,
                        color = Color(0xFF5D1916),
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showReceiptModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF212121)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("收好凭条（已同步至我的订单）", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun GroceryRowCard(
    item: GroceryItem,
    useEerieCopy: Boolean,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 左侧生鲜示意图块
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (useEerieCopy) Color(0xFF231D1D) else Color(0xFFF3F7F2)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(48.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRoundRect(
                        color = if (useEerieCopy) Color(0xFF8B1E1A) else PxxGroceryGreen,
                        topLeft = Offset(w * 0.15f, h * 0.22f),
                        size = Size(w * 0.70f, h * 0.56f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    if (useEerieCopy) {
                        // 系着的红头绳细线
                        drawLine(Color(0xFFFF2A22), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 4f)
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(topStart = 8.dp, bottomEnd = 6.dp))
                        .background(PxxRed)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(item.tagText, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (useEerieCopy) item.anomalyName else item.normalName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PxxTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.spec,
                    fontSize = 11.5.sp,
                    color = PxxTextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("¥${item.price}", color = PxxRed, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "¥${item.originalPrice}",
                            color = PxxTextMuted,
                            fontSize = 11.sp,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (quantity > 0) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, PxxRed, CircleShape)
                                    .clickable(onClick = onRemove),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("-", color = PxxRed, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = quantity.toString(),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(PxxRed)
                                .clickable(onClick = onAdd)
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (quantity == 0) "加入菜篮" else "+1",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(if (useEerieCopy) Color(0xFFFFF3F0) else Color(0xFFF7F8F7))
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = if (useEerieCopy) item.anomalyNeighborNote else item.neighborNote,
                fontSize = 11.5.sp,
                color = if (useEerieCopy) Color(0xFF8A1C17) else Color(0xFF555555),
                lineHeight = 16.sp
            )
        }
    }
}

// ============================================================================
// 2. 商品详情页（含主图/实拍买家晒图2.6倍放大镜验看突脸 + 贴吧风网友热评盖楼 + 秒成团）
// ============================================================================

@Composable
fun ProductDetailScreen(
    productId: String,
    anomalyStage: Int,
    deviceTail: String,
    timerText: String,
    onOpenChat: (String) -> Unit,
    onShareProduct: (PxxProduct) -> Unit,
    onBuyerPhotoZoomScare: (JumpscareType) -> Unit,
    onGroupBuyMatched: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val product = remember(productId) {
        PxxCatalogData.products.find { it.id == productId } ?: PxxCatalogData.products.first()
    }
    var mediaTab by remember { mutableIntStateOf(0) } // 0: 商品主图, 1: 买家晒图(实拍)
    var photoZoomed by remember { mutableStateOf(false) }
    var selectedSkuIdx by remember { mutableIntStateOf(0) }
    var showMatchedDialog by remember { mutableStateOf(false) }

    // 买家晒图放大凝视 1.35 秒后触发高反差反光/镜面突脸！
    LaunchedEffect(mediaTab, photoZoomed) {
        if (mediaTab == 1 && photoZoomed) {
            delay(1350L)
            photoZoomed = false
            onBuyerPhotoZoomScare(product.buyerPhotoJumpscare)
        }
    }

    val allSkus = remember(product, anomalyStage) {
        if (anomalyStage >= 1) product.skuOptions + product.anomalySkuOption else product.skuOptions
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PxxBgGray)
    ) {
        // 顶栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "商品主图",
                    color = if (mediaTab == 0) PxxRed else PxxTextPrimary,
                    fontWeight = if (mediaTab == 0) FontWeight.ExtraBold else FontWeight.Normal,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { mediaTab = 0; photoZoomed = false }
                )
                Text(
                    text = "买家晒图(1)",
                    color = if (mediaTab == 1) PxxRed else PxxTextPrimary,
                    fontWeight = if (mediaTab == 1) FontWeight.ExtraBold else FontWeight.Normal,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .testTag("detail_buyer_photo_tab")
                        .clickable { mediaTab = 1 }
                )
            }
            IconButton(onClick = { onShareProduct(product) }) {
                Icon(Icons.Outlined.Share, contentDescription = "分享拼单口令")
            }
        }

        LazyColumn(modifier = Modifier.weight(1f)) {
            // 主图 或 实拍买家晒图画布
            item {
                if (mediaTab == 0) {
                    Box {
                        ProductPosterCanvas(product = product, anomalyStage = anomalyStage)
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xAA000000))
                                .clickable { mediaTab = 1 }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("点此看买家实拍晒图 >", color = Color.White, fontSize = 11.sp)
                        }
                    }
                } else {
                    BuyerRawPhotoCanvas(
                        product = product,
                        zoomed = photoZoomed,
                        onToggleZoom = { photoZoomed = !photoZoomed }
                    )
                }
            }

            // 价格红条横幅
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(PxxRed, Color(0xFFFF512F))))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("拼单价 ¥", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(product.priceText, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "¥${product.originalPriceText}",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(product.discountLabel, color = Color(0xFFFFEB3B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("距结束 $timerText", color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            // 商品标题与规格选择
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (anomalyStage >= 2) product.anomalyTitle else product.normalTitle,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = PxxTextPrimary,
                        lineHeight = 21.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("选择款式规格：", fontSize = 12.sp, color = PxxTextMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    allSkus.forEachIndexed { idx, sku ->
                        val active = idx == selectedSkuIdx
                        val isEerieSku = sku == product.anomalySkuOption
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (active) Color(0xFFFFF2F1) else Color(0xFFF6F6F6))
                                .border(
                                    width = 1.dp,
                                    color = if (active) PxxRed else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { selectedSkuIdx = idx }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = sku,
                                fontSize = 12.5.sp,
                                color = if (isEerieSku || active) PxxRed else PxxTextPrimary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 正在拼单栏（点击秒匹配同栋0米拼友）
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "2人在拼单，可直接参与（0.2秒极速成团）",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PxxTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.groupBuyPartnerName,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PxxTextPrimary
                            )
                            Text(
                                text = "还差 1 人拼成 · 剩余 $timerText",
                                fontSize = 11.5.sp,
                                color = PxxRed
                            )
                        }
                        Button(
                            onClick = {
                                showMatchedDialog = true
                                onGroupBuyMatched("已与【${product.groupBuyPartnerName}】锁单成功")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("join_group_buy_btn")
                        ) {
                            Text("去拼单", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 商品评价与贴吧风网友热评追评楼层（无任何AI旁白，纯买家原话+网友放大发现异常）
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "商品评价（好评率 99.4%）",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = PxxTextPrimary
                        )
                        Text(
                            text = "点上方【买家晒图】验看原图",
                            fontSize = 11.5.sp,
                            color = PxxRed,
                            modifier = Modifier.clickable { mediaTab = 1 }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    product.reviews.forEachIndexed { idx, rev ->
                        if (idx > 0) {
                            HorizontalDivider(color = PxxDivider, modifier = Modifier.padding(vertical = 10.dp))
                        }
                        Text(
                            text = "${rev.userName}   ${rev.specText}",
                            fontSize = 12.sp,
                            color = PxxTextMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rev.normalContent,
                            fontSize = 13.5.sp,
                            color = PxxTextPrimary,
                            lineHeight = 19.sp
                        )
                        if (rev.appendDaysLater != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = rev.appendDaysLater,
                                fontSize = 13.sp,
                                color = Color(0xFFB71C1C),
                                fontWeight = FontWeight.Medium,
                                lineHeight = 19.sp
                            )
                        }
                        if (rev.netizenReplies.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF7F7F8))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "晒图评论区（共 ${rev.netizenReplies.size * 19} 条回复）",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF666666)
                                )
                                rev.netizenReplies.forEach { reply ->
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (reply.isLateNightAuthorReply) "${reply.author} · 03:44回复" else reply.author,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (reply.isLateNightAuthorReply) PxxRed else Color(0xFF444444)
                                            )
                                            Text(
                                                text = "赞 ${reply.likes}",
                                                fontSize = 10.5.sp,
                                                color = PxxTextMuted
                                            )
                                        }
                                        Text(
                                            text = reply.text,
                                            fontSize = 12.5.sp,
                                            color = if (reply.isLateNightAuthorReply) Color(0xFF6E110D) else Color(0xFF262626),
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // 底部拼夕夕标志性双色购买栏：客服 | 分享口令 | 单独购买(浅红) | 发起拼单(正红)
        Surface(color = Color.White, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(54.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .width(58.dp)
                        .clickable { onOpenChat("thread_charger") },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("客服", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                    Text("在线", fontSize = 9.5.sp, color = PxxGroceryGreen)
                }
                Column(
                    modifier = Modifier
                        .width(62.dp)
                        .clickable { onShareProduct(product) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("夕口令", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF444444))
                    Text("拉友拼", fontSize = 9.5.sp, color = PxxOrange)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(Color(0xFFF5ABA7))
                        .clickable { showMatchedDialog = true },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("¥${product.originalPriceText}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("单独购买", color = Color.White, fontSize = 11.5.sp)
                }
                Column(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxSize()
                        .background(PxxRed)
                        .testTag("bottom_launch_groupbuy_btn")
                        .clickable { showMatchedDialog = true },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("¥${product.priceText}", color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.Black)
                    Text(
                        text = if (anomalyStage >= 3) "按手印成团" else "发起拼单",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showMatchedDialog) {
        Dialog(onDismissRequest = { showMatchedDialog = false }) {
            Surface(shape = RoundedCornerShape(14.dp), color = Color.White) {
                Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("拼单极速匹配成功（耗时 0.18秒）", color = PxxRed, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "拼团对象：${product.groupBuyPartnerName}\n收货核验尾号：$deviceTail（免密先用后付）\n\n温馨提示：两人成团订单一旦匹配不可中途撤单。若今晚凌晨听见门口放包裹声，请等脚步声下完楼梯再开门。",
                        fontSize = 12.5.sp,
                        color = Color(0xFF2B2B2B),
                        lineHeight = 19.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showMatchedDialog = false },
                            modifier = Modifier.weight(1f)
                        ) { Text("知道了") }
                        Button(
                            onClick = {
                                showMatchedDialog = false
                                onShareProduct(product)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                            modifier = Modifier.weight(1.3f)
                        ) { Text("发夕口令拉朋友顶替", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

/**
 * 真实买家晒图画布（绝不用文字旁白解释恐怖点，而是直接把反光黑影/镜中垂手人/门缝四根白手指画在图里供玩家放大发现！）
 */
@Composable
private fun BuyerRawPhotoCanvas(
    product: PxxProduct,
    zoomed: Boolean,
    onToggleZoom: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF121315))) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clipToBounds()
                .clickable(onClick = onToggleZoom)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = if (zoomed) 2.35f else 1f
                        scaleY = if (zoomed) 2.35f else 1f
                        translationY = if (zoomed) -65f else 0f
                    }
            ) {
                val w = size.width
                val h = size.height
                // 昏暗出租屋室内环境底色
                drawRect(Brush.verticalGradient(listOf(Color(0xFF1F2124), Color(0xFF131517))))

                when (product.posterType) {
                    PosterVisualType.WOOD_MIRROR, PosterVisualType.CAT_SHAMPOO -> {
                        // 卧室/浴室镜框：外面举着白手机的手 vs 镜子里双手下垂歪头的人影
                        drawRoundRect(
                            color = Color(0xFF5D3D26),
                            topLeft = Offset(w * 0.25f, h * 0.14f),
                            size = Size(w * 0.50f, h * 0.72f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        drawRect(
                            color = Color(0xFF28333A),
                            topLeft = Offset(w * 0.28f, h * 0.17f),
                            size = Size(w * 0.44f, h * 0.66f)
                        )
                        // 镜中人影（头歪向一侧，两手笔直垂在身体两侧，没拿手机！）
                        drawCircle(Color(0xFFB8B4A8), radius = w * 0.062f, center = Offset(w * 0.52f, h * 0.38f))
                        drawCircle(Color(0xFF090909), radius = 3.8f, center = Offset(w * 0.50f, h * 0.37f))
                        drawCircle(Color(0xFF090909), radius = 3.8f, center = Offset(w * 0.54f, h * 0.38f))
                        drawRoundRect(Color(0xFF14181B), Offset(w * 0.43f, h * 0.45f), Size(w * 0.18f, h * 0.32f))
                        // 镜外前景：买家举着白色手机的右手虚影
                        drawRoundRect(Color(0xFFE0E0E0), Offset(w * 0.66f, h * 0.64f), Size(w * 0.12f, h * 0.20f), CornerRadius(8f, 8f))
                    }

                    PosterVisualType.DOOR_SEAL_STRIP -> {
                        // 夜间卧室门底地板缝：左半截贴了密封条，右半截门缝底下塞进四根苍白手指尖
                        drawRect(Color(0xFF3E322B), Offset(0f, 0f), Size(w, h * 0.62f))
                        drawRect(Color(0xFF1A1715), Offset(0f, h * 0.62f), Size(w, h * 0.04f))
                        drawRect(Color(0xFF544941), Offset(0f, h * 0.66f), Size(w, h * 0.34f))
                        // 左半截贴好的灰褐密封条
                        drawRect(Color(0xFF7D7268), Offset(0f, h * 0.59f), Size(w * 0.54f, h * 0.06f))
                        // 右半截未贴门缝下探出的4根惨白指尖
                        for (i in 0..3) {
                            drawOval(
                                color = Color(0xFFDAD5CA),
                                topLeft = Offset(w * (0.64f + i * 0.052f), h * 0.625f),
                                size = Size(w * 0.036f, h * 0.062f)
                            )
                        }
                    }

                    else -> {
                        // 亮面48V充电器外壳反光：蹲在买家后背的全黑眼珠人影
                        drawRoundRect(
                            color = Color(0xFF14171A),
                            topLeft = Offset(w * 0.20f, h * 0.32f),
                            size = Size(w * 0.60f, h * 0.38f),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        drawCircle(PxxRed, radius = 7f, center = Offset(w * 0.68f, h * 0.40f))
                        // 塑料亮面高光反射区里的两张脸（前排模糊头顶 + 后背紧贴的惨白半张脸）
                        drawCircle(Color(0x33FFFFFF), radius = w * 0.08f, center = Offset(w * 0.45f, h * 0.54f))
                        drawCircle(Color(0x88D2CEC2), radius = w * 0.065f, center = Offset(w * 0.53f, h * 0.47f))
                        drawCircle(Color(0xFF070707), radius = 4.2f, center = Offset(w * 0.51f, h * 0.46f))
                        drawCircle(Color(0xFF070707), radius = 4.2f, center = Offset(w * 0.55f, h * 0.46f))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC000000))
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (zoomed) "正在放大凝视细节..." else "点击放大 2.4x 看原图细节",
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
        }
        Text(
            text = "买家原帖配文：「${product.buyerRawCaption}」",
            color = Color(0xFFD0D0D0),
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

// ============================================================================
// 3. 限时秒杀 / 9块9特卖 / 百亿补贴 频道页、充值中心与搜索页
// ============================================================================

@Composable
fun PromoChannelScreen(
    channelType: PromoChannelType,
    anomalyStage: Int,
    timerText: String,
    onOpenProduct: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(PxxBgGray)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PxxRed)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
            }
            Column {
                Text(channelType.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                Text("${channelType.subtitle} · 本场剩余 $timerText", color = Color(0xFFFFE082), fontSize = 11.sp)
            }
        }

        LazyColumn(contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PxxCatalogData.products) { p ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PxxCardWhite)
                        .clickable { onOpenProduct(p.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(92.dp).clip(RoundedCornerShape(6.dp))) {
                        ProductPosterCanvas(product = p, anomalyStage = anomalyStage)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (anomalyStage >= 2) p.anomalyTitle else p.normalTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (anomalyStage >= 2) p.anomalySoldText else p.soldCountText,
                            fontSize = 11.5.sp,
                            color = PxxRed
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("¥${p.priceText}", color = PxxRed, fontSize = 19.sp, fontWeight = FontWeight.Black)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(PxxRed)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text("马上抢", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RechargeScreen(
    deviceTail: String,
    anomalyStage: Int,
    onRechargeAction: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var phoneInput by remember { mutableStateOf("138****$deviceTail") }
    val tiers = if (anomalyStage >= 2) {
        listOf("续缴1晚门禁阳火" to "售价 ¥0.01", "替402室代缴电费" to "售价 ¥4.04", "买断子时敲门免打扰" to "仅限生辰抵扣")
    } else {
        listOf("10元话费" to "售价 ¥9.85", "50元话费" to "售价 ¥49.20", "100元慢充" to "售价 ¥96.50")
    }

    Column(modifier = Modifier.fillMaxSize().background(PxxBgGray)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
            }
            Text("充值中心", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                Text(
                    text = if (anomalyStage >= 2) "当前绑定户号（幸福里7栋在册）" else "默认充值号码（自动识别本机）",
                    fontSize = 12.sp,
                    color = PxxTextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
                tiers.forEach { (title, sub) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, PxxRed, RoundedCornerShape(8.dp))
                            .clickable { onRechargeAction("已为 $phoneInput 提交【$title】，凌晨03:44生效") }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        Text(sub, color = PxxRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    query: String,
    anomalyStage: Int,
    onQueryChange: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenGrocery: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val hotTags = listOf("台铃充电器", "9块9全身镜", "幸福里402", "李秀兰", "门缝密封条", "红布条")
    val matched = remember(query) {
        if (query.isBlank()) PxxCatalogData.products
        else PxxCatalogData.products.filter {
            it.normalTitle.contains(query, ignoreCase = true) ||
                it.anomalyTitle.contains(query, ignoreCase = true) ||
                query.contains("402") || query.contains("幸福里")
        }.ifEmpty { PxxCatalogData.products }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White).windowInsetsPadding(WindowInsets.statusBars)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("搜商品或幸福里门牌号", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("search_input_field")
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(hotTags) { tag ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFF3F3F3))
                        .clickable {
                            onQueryChange(tag)
                            if (tag == "李秀兰") onOpenGrocery()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(tag, fontSize = 12.sp, color = Color(0xFF333333))
                }
            }
        }
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(matched) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF9F9F9))
                        .clickable { onOpenProduct(item.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (anomalyStage >= 1 || query.contains("幸福里")) item.anomalyTitle else item.normalTitle,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("拼单价 ¥${item.priceText} · ${item.soldCountText}", fontSize = 12.sp, color = PxxRed)
                    }
                }
            }
        }
    }
}
