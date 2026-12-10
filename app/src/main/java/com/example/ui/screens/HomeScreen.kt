package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PxxCatalogData
import com.example.model.JumpscareType
import com.example.model.PromoChannelType
import com.example.model.PxxProduct
import com.example.model.SubScreen
import com.example.ui.components.LightningBoltBadge
import com.example.ui.components.MiniStripProductThumb
import com.example.ui.components.ProductPosterCanvas
import com.example.ui.components.QuickEntryIconFlashSale
import com.example.ui.components.QuickEntryIconNineNine
import com.example.ui.components.QuickEntryIconOrchard
import com.example.ui.components.QuickEntryIconRecharge
import com.example.ui.components.QuickEntryIconSlashFree
import com.example.ui.theme.PxxBgGray
import com.example.ui.theme.PxxCardWhite
import com.example.ui.theme.PxxGroceryGreen
import com.example.ui.theme.PxxOrange
import com.example.ui.theme.PxxPromoMagenta
import com.example.ui.theme.PxxRed
import com.example.ui.theme.PxxSearchBg
import com.example.ui.theme.PxxSubsidyGold
import com.example.ui.theme.PxxTextMuted
import com.example.ui.theme.PxxTextPrimary

@Composable
fun HomeScreen(
    selectedCategory: String,
    anomalyStage: Int,
    formatFlashTimer: (Int) -> String,
    onSelectCategory: (String) -> Unit,
    onOpenSubScreen: (SubScreen) -> Unit,
    onTriggerCameraScare: (JumpscareType, String) -> Unit
) {
    var showCameraScanModal by remember { mutableStateOf(false) }

    val filteredProducts = remember(selectedCategory) {
        if (selectedCategory == "推荐" || selectedCategory == "12.12提前优惠") {
            PxxCatalogData.products
        } else {
            val sub = PxxCatalogData.products.filter { it.category == selectedCategory }
            sub.ifEmpty { PxxCatalogData.products }
        }
    }

    val productRows = remember(filteredProducts) { filteredProducts.chunked(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PxxBgGray)
    ) {
        // 顶部白色搜索栏 + 横向分类Tab（严格1:1复刻参考截图）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PxxCardWhite)
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // 搜索框胶囊
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .height(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PxxSearchBg)
                    .testTag("home_search_bar")
                    .clickable { onOpenSubScreen(SubScreen.Search) }
                    .padding(horizontal = 12.dp)
            ) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "搜索商品",
                        tint = PxxTextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (anomalyStage >= 3) "幸福里7栋未取件名单" else "台铃电动车充电器",
                        color = PxxTextMuted,
                        fontSize = 15.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .minimumInteractiveComponentSize()
                        .testTag("home_camera_scan_btn")
                        .clickable { showCameraScanModal = true },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = "拍照搜同款",
                        tint = PxxTextMuted,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // 顶部分类横向滚动栏：推荐 | 12.12提前优惠 | 百货 | 食品 | 美妆 | 数码 ...
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(PxxCatalogData.homeCategories) { cat ->
                    val isSelected = cat == selectedCategory
                    val isPromoCat = cat == "12.12提前优惠"
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onSelectCategory(cat) }
                            .padding(top = 4.dp)
                    ) {
                        Text(
                            text = if (anomalyStage >= 4 && isPromoCat) "子时清仓专场" else cat,
                            color = when {
                                isSelected || isPromoCat -> PxxRed
                                else -> PxxTextPrimary
                            },
                            fontSize = 15.5.sp,
                            fontWeight = if (isSelected || isPromoCat) FontWeight.ExtraBold else FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .width(26.dp)
                                .height(2.5.dp)
                                .background(if (isSelected) PxxRed else Color.Transparent)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFEEEEEE))
        }

        // 主体滚动流
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 14.dp)
        ) {
            // 1. 五大金刚区快捷入口
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PxxCardWhite)
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    QuickEntrySlot(
                        title = "限时秒杀",
                        testTag = "entry_flash_sale",
                        onClick = { onOpenSubScreen(SubScreen.PromoChannel(PromoChannelType.FLASH_SALE)) }
                    ) { QuickEntryIconFlashSale() }

                    QuickEntrySlot(
                        title = "充值中心",
                        testTag = "entry_recharge",
                        onClick = { onOpenSubScreen(SubScreen.Recharge) }
                    ) { QuickEntryIconRecharge() }

                    QuickEntrySlot(
                        title = if (anomalyStage >= 3) "老宅果园" else "夕夕果园",
                        testTag = "entry_orchard",
                        onClick = { onOpenSubScreen(SubScreen.Orchard) }
                    ) { QuickEntryIconOrchard(anomalyStage = anomalyStage) }

                    QuickEntrySlot(
                        title = "9块9特卖",
                        testTag = "entry_nine_nine",
                        onClick = { onOpenSubScreen(SubScreen.PromoChannel(PromoChannelType.NINE_NINE)) }
                    ) { QuickEntryIconNineNine() }

                    QuickEntrySlot(
                        title = "砍价免费拿",
                        testTag = "entry_slash_free",
                        onClick = { onOpenSubScreen(SubScreen.SlashFree) }
                    ) { QuickEntryIconSlashFree(anomalyStage = anomalyStage) }
                }
                Spacer(modifier = Modifier.height(7.dp))
            }

            // 2. 夕夕买菜 · 明天自提 横栏（1:1复刻参考图第1条带）
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PxxCardWhite)
                        .testTag("home_grocery_strip")
                        .clickable { onOpenSubScreen(SubScreen.Grocery) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.width(74.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFF6E5))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "低至\n8折",
                                color = PxxRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "夕夕买菜",
                            color = PxxTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LightningBoltBadge(tint = PxxGroceryGreen)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = if (anomalyStage >= 3) "B2夜提" else "明天自提",
                                color = PxxGroceryGreen,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val groceryPreviewPrices = listOf("16.99", "21.99", "29.49", "59.49")
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        groceryPreviewPrices.forEachIndexed { idx, price ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                MiniStripProductThumb(seed = idx, anomalyStage = anomalyStage)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "¥$price",
                                    color = PxxRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(7.dp))
            }

            // 3. 百亿补贴 · 官方补贴 横栏（1:1复刻参考图第2条带）
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PxxCardWhite)
                        .testTag("home_subsidy_strip")
                        .clickable { onOpenSubScreen(SubScreen.PromoChannel(PromoChannelType.SUBSIDY)) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.width(74.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFFFF0F5))
                                .border(1.dp, PxxPromoMagenta, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "疯狂\n12.12",
                                color = PxxPromoMagenta,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "百亿补贴",
                            color = PxxTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GoldShieldBadge()
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = if (anomalyStage >= 3) "旧物置换" else "官方补贴",
                                color = PxxSubsidyGold,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val subsidyPrices = listOf("12.1", "23.6", "54.4", "13999")
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        subsidyPrices.forEachIndexed { idx, price ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                MiniStripProductThumb(seed = idx + 4, anomalyStage = anomalyStage)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "¥$price",
                                    color = PxxRed,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // 4. 双列商品瀑布流（带实时 00:59:57.7 毫秒级跳表、黑底【品牌】标签、最后60分钟红字）
            items(productRows) { rowPair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val first = rowPair[0]
                    ProductWaterfallCard(
                        product = first,
                        anomalyStage = anomalyStage,
                        timerText = formatFlashTimer(0),
                        onClick = { onOpenSubScreen(SubScreen.ProductDetail(first.id)) },
                        modifier = Modifier.weight(1f)
                    )
                    if (rowPair.size > 1) {
                        val second = rowPair[1]
                        ProductWaterfallCard(
                            product = second,
                            anomalyStage = anomalyStage,
                            timerText = formatFlashTimer(1),
                            onClick = { onOpenSubScreen(SubScreen.ProductDetail(second.id)) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    // 拍照搜同款诡异取景框弹窗
    if (showCameraScanModal) {
        Dialog(onDismissRequest = { showCameraScanModal = false }) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF141618),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "夕夕拍照购 · 实时识物",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0A0D0C))
                            .border(1.dp, PxxRed, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            // 红色扫描准星框
                            drawLine(PxxRed, Offset(w * 0.12f, h * 0.48f), Offset(w * 0.88f, h * 0.48f), strokeWidth = 2f)
                            // 幽暗背景里的模糊肩头黑影
                            drawCircle(Color(0xFF232826), radius = w * 0.14f, center = Offset(w * 0.66f, h * 0.42f))
                            drawOval(
                                color = Color(0xFF1E2321),
                                topLeft = Offset(w * 0.48f, h * 0.54f),
                                size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.42f)
                            )
                        }
                        Text(
                            text = "已框选您右后方 0.4 米处立姿人形物\n匹配商品：《幸福里402未签收拼单替身》 ¥0.01",
                            color = Color(0xFFFFCDD2),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showCameraScanModal = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333639)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("关闭镜头", fontSize = 13.sp)
                        }
                        Button(
                            onClick = {
                                showCameraScanModal = false
                                onTriggerCameraScare(
                                    JumpscareType.PEEPHOLE_FACE,
                                    "别拿镜头往肩膀后头扫，被扫上就算你拍下了"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                            modifier = Modifier.weight(1.2f)
                        ) {
                            Text("对焦搜同款", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickEntrySlot(
    title: String,
    testTag: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
    ) {
        iconContent()
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = title,
            color = Color(0xFF333333),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun GoldShieldBadge() {
    Canvas(modifier = Modifier.size(12.dp)) {
        val w = size.width
        val h = size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w * 0.92f, h * 0.22f)
            lineTo(w * 0.80f, h * 0.72f)
            lineTo(w * 0.5f, h)
            lineTo(w * 0.20f, h * 0.72f)
            lineTo(w * 0.08f, h * 0.22f)
            close()
        }
        drawPath(shield, color = PxxSubsidyGold)
    }
}

@Composable
private fun ProductWaterfallCard(
    product: PxxProduct,
    anomalyStage: Int,
    timerText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTitle = if (anomalyStage >= 3) product.anomalyTitle else product.normalTitle
    val displaySold = if (anomalyStage >= 2) product.anomalySoldText else product.soldCountText

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(PxxCardWhite)
            .testTag("product_card_${product.id}")
            .clickable(onClick = onClick)
    ) {
        // 1:1 电商主图海报
        ProductPosterCanvas(product = product, anomalyStage = anomalyStage)

        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp)) {
            // 标题行（带黑底白字【品牌】角标）
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (product.isBrand) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF181818))
                            .padding(horizontal = 3.5.dp, vertical = 0.5.dp)
                    ) {
                        Text(
                            text = if (anomalyStage >= 4) "遗物" else "品牌",
                            color = Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = displayTitle,
                    color = PxxTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            // 橙红闪电限时折扣 + 00:59:57.7 毫秒跳字框（1:1复刻参考图）
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .border(0.8.dp, Color(0xFFFF6E26), RoundedCornerShape(3.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Brush.horizontalGradient(listOf(PxxOrange, PxxRed)))
                        .padding(horizontal = 4.dp, vertical = 1.5.dp)
                ) {
                    LightningBoltBadge(tint = Color(0xFFFFEB3B))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = product.discountLabel,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = timerText,
                    color = PxxRed,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 底行：最后60分钟 ¥29.01 已抢96件
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (anomalyStage >= 3) "子时截单" else "最后60分钟",
                    color = PxxRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "¥",
                    color = PxxRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
                Text(
                    text = product.priceText,
                    color = PxxRed,
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = displaySold,
                    color = PxxTextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }
        }
    }
}
