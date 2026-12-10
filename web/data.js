// 拼夕夕静态网页端完整民俗目录与剧本 v2（与 Android APP 100% 同步，全量真实摄影与民俗异变图，全程零 Emoji）
window.PXX_DATA = {
  categories: ["推荐", "12.12提前优惠", "百货", "食品", "美妆", "数码", "生鲜", "家清"],

  hotSearchTags: ["台铃充电器", "9块9全身镜", "幸福里402", "李秀兰", "门缝密封条", "红布条"],

  liveTickerNormal: [
    "王** 3秒前拼单成功 · 省下 29.99 元",
    "李** 刚刚参与了【百亿补贴】免密拼单",
    "张** 12秒前砍成免单 · 已提现至零钱",
    "7栋住户 刚刚在夕夕买菜拼了 冷鲜五花肉"
  ],

  liveTickerEerie: [
    "幸福里402（空置） 刚刚在您门外发起拼单",
    "7栋B2三号冷柜 03:44 自动签收 61.5kg 生鲜件",
    "对门邻居 刚刚替您点开了 9块9老樟木穿衣镜",
    "衣柜内侧设备 距离 0.6米 · 正在等待您应单"
  ],

  promoStrips: {
    grocery: [
      { price: "16.99", img: "./assets/img/pxx_prod_seven_day_meal.jpg", prodId: "seven_day_meal", label: "7日简餐" },
      { price: "21.99", img: "./assets/img/pxx_prod_black_parka.jpg", prodId: "black_parka", label: "加厚棉服" },
      { price: "29.49", img: "./assets/img/pxx_prod_shoe_dryer.jpg", prodId: "shoe_dryer", label: "恒温烘鞋" },
      { price: "59.49", img: "./assets/img/pxx_prod_camo_parka.jpg", prodId: "black_parka", label: "防寒迷彩" }
    ],
    subsidy: [
      { price: "12.1", img: "./assets/img/pxx_prod_dental_tabs.jpg", prodId: "cat_shampoo", label: "洁牙片" },
      { price: "23.6", img: "./assets/img/pxx_prod_cat_shampoo.jpg", prodId: "cat_shampoo", label: "联名洗护" },
      { price: "54.4", img: "./assets/img/pxx_prod_charger_48v.jpg", prodId: "charger_48v", label: "快充电源" },
      { price: "13999", img: "./assets/img/pxx_prod_fold_phone.jpg", prodId: "fold_phone", label: "折叠旗舰" }
    ]
  },

  scareImages: {
    PEEPHOLE_FACE: "./assets/img/pxx_scare_peephole_face.jpg",
    COLD_LOCKER_LEADER: "./assets/img/pxx_scare_cold_locker_leader.jpg",
    MIRROR_DELAY_FACE: "./assets/img/pxx_scare_mirror_delay_face.jpg",
    CHARGER_SHELL_SHADOW: "./assets/img/pxx_scare_charger_shell_shadow.jpg",
    ORCHARD_HUAI_EYE: "./assets/img/pxx_scare_orchard_huai_eye.jpg",
    DOOR_GAP_FINGERS: "./assets/img/pxx_scare_door_gap_fingers.jpg",
    RED_THREAD_HAND: "./assets/img/pxx_scare_red_thread_hand.jpg"
  },

  sceneImages: {
    orchardDay: "./assets/img/pxx_orchard_day.jpg",
    orchardNight: "./assets/img/pxx_orchard_night_huai.jpg",
    slashNormal: "./assets/img/pxx_slash_banner_normal.jpg",
    slashEerie: "./assets/img/pxx_slash_banner_eerie.jpg",
    b2Locker: "./assets/img/pxx_scene_b2_locker.jpg",
    cameraScan: "./assets/img/pxx_scene_camera_scan.jpg"
  },

  products: [
    {
      id: "charger_48v",
      category: "数码",
      isBrand: false,
      normalTitle: "适用台铃电动车充电器48V60V石墨烯铅酸电池专用智能充满自停",
      anomalyTitle: "适用台铃电动车充电器48V（拆迁户车棚回收款·拔电常亮）",
      discountLabel: "限时9.5折",
      priceText: "29.01",
      originalPriceText: "59.00",
      soldCountText: "已抢96件",
      anomalySoldText: "同栋已拍97件",
      posterType: "CHARGER_48V",
      posterImg: "./assets/img/pxx_prod_charger_48v.jpg",
      buyerImg: "./assets/img/pxx_buyer_charger_48v.jpg",
      zoomOrigin: "58% 36%",
      chatThreadId: "thread_charger",
      posterHeadline: "适用于台铃电动车",
      posterSubPill: "48V石墨烯铅酸电池专用",
      posterFooter: "选购请确认原车电压与接口一致",
      anomalyPosterFooter: "拔断电源后若红灯仍亮请勿触碰外壳",
      posterBadge: "充满自停",
      anomalyBadge: "03:44常亮",
      skuOptions: ["48V20AH【智能充满自停】", "48V12AH【国标品字头】", "60V20AH【加粗纯铜线】"],
      anomalySkuOption: "幸福里7栋车棚遗留款【线长刚好够到您床头】",
      buyerRawCaption: "充电挺快的，昨晚插楼道里一宿就变绿灯了，就是亮面壳子摸着有点发潮。",
      jumpscare: "CHARGER_SHELL_SHADOW",
      scareWhisper: "你在看晒图壳子里的反光，反光里趴在后背的人也在看你",
      partner: "7栋B2车棚车主",
      reviews: [
        {
          user: "张***8",
          spec: "已购规格：48V20AH【智能充满自停】",
          normal: "接口严丝合缝，比楼下修车铺便宜一半，插上风扇声音也不大。",
          append: "7天后追评：邪门了，昨天电瓶车卖了把充电器拔下来塞抽屉里，半夜三点抽屉缝里一直透红光，拿出来看指示灯自己亮着，壳子还是温热的。",
          replies: [
            { author: "热心网友老周", likes: "1402", text: "楼主你快放大看你晒图里充电器塑料壳的反光！！你举手机拍照的时候，谁贴在你后脖梗子后面蹲着？？" },
            { author: "momo_992", likes: "893", text: "别吓我，他晒图背景明明是自家关着门的卧室，反光里后背那张脸眼珠子全是黑的……楼主快回个话！" },
            { author: "张***8（买家本人）", likes: "44", text: "看错了哈，家里就我自己，大家放心拍，点上面去拼单很快就能发货。", lateNight: true }
          ]
        },
        {
          user: "刘***顺",
          spec: "已购规格：48V12AH【国标品字头】",
          normal: "物流神速，晚上十一点半拍的，夜里两点多门口就有动静放地垫上了。",
          append: "次日追评：问了驿站说半夜根本没人派件，而且快递面单上寄件人电话怎么是我过世三年二叔的旧号？",
          replies: []
        }
      ]
    },
    {
      id: "cat_shampoo",
      category: "美妆",
      isBrand: true,
      normalTitle: "【罗小黑联名】舒蕾焗油洗发露改善毛躁发丝光泽持久留香套装",
      anomalyTitle: "【联名双瓶】舒蕾焗油洗发露（夜里关灯请把猫头瓶盖拧下朝墙）",
      discountLabel: "限时8.5折",
      priceText: "51.8",
      originalPriceText: "89.90",
      soldCountText: "已拼3687件",
      anomalySoldText: "已拼3688件",
      posterType: "CAT_SHAMPOO",
      posterImg: "./assets/img/pxx_prod_cat_shampoo.jpg",
      buyerImg: "./assets/img/pxx_buyer_cat_shampoo.jpg",
      zoomOrigin: "62% 36%",
      chatThreadId: "thread_official",
      posterHeadline: "罗小黑联名款",
      posterSubPill: "买2瓶赠 联名猫耳套头盖",
      posterFooter: "改善发丝光泽 · 枯燥烫染受损发质用",
      anomalyPosterFooter: "夜里关灯后请摘下双猫瓶盖面朝墙角",
      posterBadge: "持久留香",
      anomalyBadge: "镜中对视",
      skuOptions: ["焗油修护500ml*2瓶【赠猫耳套】", "水莲精油500ml*2瓶", "单瓶装500ml【无赠品】"],
      anomalySkuOption: "402退租浴室遗留半瓶装【压泵含长发】",
      buyerRawCaption: "瓶子摆洗手台太乖了，送的猫头套正好凑一对，洗完头发滑溜溜的。",
      jumpscare: "MIRROR_DELAY_FACE",
      scareWhisper: "冲泡沫闭着眼的时候千万别摸洗手台，镜子里的瓶盖正盯着你呢",
      partner: "402室合租女生",
      reviews: [
        {
          user: "林***猫",
          spec: "已购规格：焗油修护500ml*2瓶【赠猫耳套】",
          normal: "泡沫很绵密，香味能留两天，两只大眼睛摆在镜子前面看着心情都好。",
          append: "4天后追评：老辈人说家里浴室别摆成对带眼珠子的玩偶真没骗人……昨晚起夜没开灯，借着走廊光看见两只瓶盖脸冲着马桶这边，我明明是冲着镜子放的。",
          replies: [
            { author: "江南烟雨", likes: "2109", text: "姐妹你仔细看你第一张晒图的浴室镜子！！瓶盖正脸是朝左的，镜子里映出来的瓶盖怎么也是正脸朝外盯着你？！" },
            { author: "洗头不睁眼", likes: "765", text: "还有按压嘴那里！那一缕黑乎乎垂在瓶口的是头发丝吧？越按越往里缩？" },
            { author: "林***猫（买家本人）", likes: "19", text: "挺好用的，闭着眼冲泡沫的时候别回头就行，差一个人拼团来帮我点一下。", lateNight: true }
          ]
        }
      ]
    },
    {
      id: "wood_mirror",
      category: "百货",
      isBrand: false,
      normalTitle: "9块9特卖实木框全身穿衣镜卧室落地试衣镜租房宿舍防爆大镜子",
      anomalyTitle: "9块9清仓老樟木全身穿衣镜（背面墨字未擦净·忌正对床脚）",
      discountLabel: "9.9包邮",
      priceText: "9.9",
      originalPriceText: "39.90",
      soldCountText: "已抢9999+件",
      anomalySoldText: "旧宅拆出第44面",
      posterType: "WOOD_MIRROR",
      posterImg: "./assets/img/pxx_prod_wood_mirror.jpg",
      buyerImg: "./assets/img/pxx_buyer_wood_mirror.jpg",
      zoomOrigin: "50% 48%",
      chatThreadId: "thread_partner",
      posterHeadline: "高清防爆落地全身镜",
      posterSubPill: "破损包赔 · 挂立两用显高显瘦",
      posterFooter: "工厂直发打破底价 · 每ID限购1件",
      anomalyPosterFooter: "背板红纸压胜封条未揭 · 切忌正对床尾过夜",
      posterBadge: "破损包赔",
      anomalyBadge: "照骨旧镜",
      skuOptions: ["胡桃木色 150*40cm【落地支架】", "原木色 150*40cm【挂墙款】"],
      anomalySkuOption: "老城区拆迁房回收款【背板贴有红纸压胜】",
      buyerRawCaption: "九块九包邮到家还没碎，木框挺沉的，擦干净放床尾照全身刚好。",
      jumpscare: "MIRROR_DELAY_FACE",
      scareWhisper: "你举着手机拍照，镜子里那个人两只手都垂在裤缝边，拿手机的是谁？",
      partner: "幸福里102前租客",
      reviews: [
        {
          user: "孙***洁",
          spec: "已购规格：胡桃木色 150*40cm【落地支架】",
          normal: "性价比绝了，木头有股老樟木箱子的味儿，照人很亮堂。",
          append: "3天后追评：后背木板撕开快递胶带发现用朱砂写着一行小字，我奶看了一眼让我赶紧趁中午太阳大砸了扔十字路口，千万别放屋里过夜！！",
          replies: [
            { author: "风水木匠陈", likes: "3812", text: "姑娘快搬走！这叫照骨镜，老房子有人在屋里走了拿红纸封起来镇魂用的，哪个缺德二道贩子挂拼夕夕九块九卖了？！" },
            { author: "夜班保安", likes: "2450", text: "别光说木板了，你们看晒图！！楼主举着白手机对着镜子拍，镜子里那个人两只手是垂在大腿两边的，根本没拿手机！！" },
            { author: "孙***洁（买家本人）", likes: "88", text: "没碎，很好照，我已经住进去了，你们谁把我也拼回去吧。", lateNight: true }
          ]
        }
      ]
    },
    {
      id: "seven_day_meal",
      category: "食品",
      isBrand: true,
      normalTitle: "7日生活简餐全麦粗粮厚切吐司整箱营养早餐代餐轻食饱腹面包",
      anomalyTitle: "7日定量封口素食简餐（第7袋系红线·未满头七请勿提前撕封）",
      discountLabel: "限时7.8折",
      priceText: "16.99",
      originalPriceText: "32.90",
      soldCountText: "已拼1.4万件",
      anomalySoldText: "剩余袋数：1",
      posterType: "SEVEN_DAY_MEAL",
      posterImg: "./assets/img/pxx_prod_seven_day_meal.jpg",
      buyerImg: "./assets/img/pxx_buyer_seven_day_meal.jpg",
      zoomOrigin: "48% 60%",
      chatThreadId: "thread_official",
      posterHeadline: "7日生活简餐",
      posterSubPill: "独立分装 · 每天1袋科学配比",
      posterFooter: "0反式脂肪酸 · 早八通勤随手带走",
      anomalyPosterFooter: "第7袋红线封口内含生辰三角符 · 未到日子勿拆",
      posterBadge: "整箱7袋",
      anomalyBadge: "断头七粮",
      skuOptions: ["7日装整箱【印周一至周日】", "14日囤货装【两箱更划算】"],
      anomalySkuOption: "头七回门定量装【第7袋放筷子一双】",
      buyerRawCaption: "一箱七小袋标了天数，早上热一下挺省事的，就是第七袋摸着有点硬。",
      jumpscare: "RED_THREAD_HAND",
      scareWhisper: "前六袋都吃完了才想起来看日子？第七袋里封的是你的八字回门帖",
      partner: "同单元对门住户",
      reviews: [
        {
          user: "陈***琪",
          spec: "已购规格：7日装整箱【印周一至周日】",
          normal: "口感松软不干噎，独立小包装放工位抽屉刚好。",
          append: "6天后追评：吃到第六袋才发现包装袋背面生产日期印的是明天……把第七袋对着灯照了一下，里面封着一张叠成三角形的黄纸，上面写着我的生辰。",
          replies: [
            { author: "闽北阿婆", likes: "1120", text: "这是老家说的断头七日粮啊，一天吃一袋，吃完第七袋就该上路交差了，快吐出来去买把糯米熬水喝！" },
            { author: "打工人小李", likes: "540", text: "我靠我也买了同款，刚数了一下箱子里为什么有八袋？多出来那袋印着我的名字！" }
          ]
        }
      ]
    },
    {
      id: "black_parka",
      category: "百货",
      isBrand: false,
      normalTitle: "冬季加厚防风连帽棉服男中长款大码宽松保暖工装羽绒棉外套",
      anomalyTitle: "无标断码黑色连帽长棉服（袖口带土腥味·口袋留有前任门禁卡）",
      discountLabel: "限时6.5折",
      priceText: "21.99",
      originalPriceText: "68.00",
      soldCountText: "已抢629件",
      anomalySoldText: "尺码已贴合您肩宽",
      posterType: "BLACK_PARKA",
      posterImg: "./assets/img/pxx_prod_black_parka.jpg",
      buyerImg: "./assets/img/pxx_buyer_black_parka.jpg",
      zoomOrigin: "46% 24%",
      chatThreadId: "thread_partner",
      posterHeadline: "防寒加厚工装棉服",
      posterSubPill: "抗寒零下15度 · 宽松不挑身材",
      posterFooter: "尾货微瑕清仓 · 拍下秒发不挑码",
      anomalyPosterFooter: "夜里勿挂门后单钩 · 若见空帽鼓起切勿伸手去摸",
      posterBadge: "加厚防风",
      anomalyBadge: "改口旧衣",
      skuOptions: ["经典黑 XL【加厚保暖】", "经典黑 2XL【宽松大码】"],
      anomalySkuOption: "经典黑【按原穿戴者身高175定型】",
      buyerRawCaption: "二十出头还要啥自行车，挂门后挺厚实，下楼拿买菜自提穿正好。",
      jumpscare: "RED_THREAD_HAND",
      scareWhisper: "挂钩只勾着领口，把帽子撑得圆鼓鼓那颗后脑勺正贴着你卧室门呢",
      partner: "地下通道夜归人",
      reviews: [
        {
          user: "刘***强",
          spec: "已购规格：经典黑 2XL【宽松大码】",
          normal: "拉链顺滑，就是刚拆包有股潮湿泥土味，阳台晾了两天好多了。",
          append: "5天后追评：左兜内衬破了个口子，从夹层里摸出一张揉烂的幸福里买菜小票和半截剪下来的指甲，这衣服到底从哪收来的尾货？？",
          replies: [
            { author: "干洗店老马", likes: "1940", text: "干我们这行一眼就认得出来，领口内侧剪标加袖口反折缝死，这是殡仪馆附近清出来的寿衣外穿改口货啊兄弟！" },
            { author: "睡不着数羊", likes: "1305", text: "你们看楼主挂在门背后的照片！明明挂钩只勾着领口，帽子怎么自己撑得圆鼓鼓的像有个后脑勺塞在里面？！" }
          ]
        }
      ]
    },
    {
      id: "shoe_dryer",
      category: "家清",
      isBrand: false,
      normalTitle: "家用智能恒温烘鞋器除臭杀菌干鞋机可伸缩折叠定时断电暖鞋器",
      anomalyTitle: "玄关定时双管暖鞋器（半夜若有湿布鞋自行套上请勿拔电源）",
      discountLabel: "限时8.8折",
      priceText: "29.49",
      originalPriceText: "49.90",
      soldCountText: "已拼2105件",
      anomalySoldText: "玄关烘烤中",
      posterType: "SHOE_DRYER",
      posterImg: "./assets/img/pxx_prod_shoe_dryer.jpg",
      buyerImg: "./assets/img/pxx_buyer_shoe_dryer.jpg",
      zoomOrigin: "46% 58%",
      chatThreadId: "thread_grocery_leader",
      posterHeadline: "双核紫光恒温烘鞋",
      posterSubPill: "120分钟定时 · 宿舍家用低功率",
      posterFooter: "立体热风循环 · 告别阴雨潮湿",
      anomalyPosterFooter: "鞋尖朝内叫引客入门 · 烘着湿布鞋时切勿低头看床底",
      posterBadge: "紫光净味",
      anomalyBadge: "引客暖脚",
      skuOptions: ["旗舰定时款【紫光净味】", "基础直插款【恒温55度】"],
      anomalySkuOption: "玄关守夜款【附43码黑布单鞋一双】",
      buyerRawCaption: "梅雨天救星，放门口地垫上烘两小时鞋子干干爽爽。",
      jumpscare: "COLD_LOCKER_LEADER",
      scareWhisper: "B2冰柜顶上那双黑布鞋湿透了，借你家门口暖鞋器烤烤脚就进屋",
      partner: "7栋步梯间住户",
      reviews: [
        {
          user: "周***宇",
          spec: "已购规格：旗舰定时款【紫光净味】",
          normal: "升温挺快，而且不伤鞋面，折叠起来收纳不占地方。",
          append: "2天后追评：独居三年了，昨晚明明空着插头没放鞋，早上醒来发现两个支架上套着一双湿透的老式圆口黑布鞋，鞋尖冲着我卧室门，地板上一串泥脚印走到我床边就没了。",
          replies: [
            { author: "北方老猎户", likes: "2680", text: "鞋尖朝内叫引客入门！千万别用手直接拿，昨晚有东西顺着热乎气进你屋上床了，你往床底下看了没？" }
          ]
        }
      ]
    },
    {
      id: "fold_phone",
      category: "数码",
      isBrand: true,
      normalTitle: "【百亿补贴】新款超薄折叠屏智能手机5G全网通超清影像全国联保",
      anomalyTitle: "【百亿补贴】免激活折叠手机（相册已存满您昨晚入睡后的俯拍照）",
      discountLabel: "官方补贴",
      priceText: "13999",
      originalPriceText: "15999",
      soldCountText: "已补412件",
      anomalySoldText: "本机IMEI已置换",
      posterType: "FOLD_PHONE",
      posterImg: "./assets/img/pxx_prod_fold_phone.jpg",
      buyerImg: "./assets/img/pxx_buyer_fold_phone.jpg",
      zoomOrigin: "50% 54%",
      chatThreadId: "thread_charger",
      posterHeadline: "百亿补贴 · 正品险",
      posterSubPill: "顺丰包邮 · 假一赔十",
      posterFooter: "全新原封激活后不支持无理由退换",
      anomalyPosterFooter: "最近删除相册含14段03:44天花板机位俯拍录像",
      posterBadge: "官方原封",
      anomalyBadge: "吊灯机位",
      skuOptions: ["曜石黑 16GB+512GB【官方原封】", "冷翠绿 16GB+1TB【含碎屏险】"],
      anomalySkuOption: "同城急送置换机【默认绑定您当前指纹】",
      buyerRawCaption: "安全下车！外屏折痕几乎看不见，刚开机还没插卡呢。",
      jumpscare: "PEEPHOLE_FACE",
      scareWhisper: "你家天花板没装监控，昨晚三点四十趴在吊灯上给你拍俯拍照的是谁？",
      partner: "本机上一任机主",
      reviews: [
        {
          user: "赵***鸣",
          spec: "已购规格：曜石黑 16GB+512GB【官方原封】",
          normal: "对过三码合一了，补贴下来省了快两千，真香。",
          append: "当晚追评：不对劲，全新未激活的机子点开相册回收站，里面有14段凌晨三点从我家天花板吊灯位置往下拍我睡觉的视频！！我家根本没装监控！！",
          replies: []
        }
      ]
    },
    {
      id: "door_seal",
      category: "家清",
      isBrand: false,
      normalTitle: "入户门底密封条防风隔音挡风条门缝隔光遮光贴卧室静音防虫胶条",
      anomalyTitle: "老小区入户门缝死封条（贴上后门外谁喊您名字都别开门）",
      discountLabel: "限时5.2折",
      priceText: "3.8",
      originalPriceText: "12.80",
      soldCountText: "已拼4404件",
      anomalySoldText: "门外已站立47分钟",
      posterType: "DOOR_SEAL_STRIP",
      posterImg: "./assets/img/pxx_prod_door_seal.jpg",
      buyerImg: "./assets/img/pxx_buyer_door_seal.jpg",
      zoomOrigin: "68% 62%",
      chatThreadId: "thread_official",
      posterHeadline: "一贴即静 · 严丝合缝",
      posterSubPill: "阻隔走廊杂音 · 遮挡门底漏光",
      posterFooter: "自带强力背胶 · 裁剪方便不伤门",
      anomalyPosterFooter: "若走廊声控灯整夜常亮 · 切勿低头查看未贴完的门缝",
      posterBadge: "买1发2",
      anomalyBadge: "门外常亮",
      skuOptions: ["加厚灰褐色 1米装【买1发2】", "加厚纯黑色 1米装【强力背胶】"],
      anomalySkuOption: "朱砂背胶款【封死门底2厘米阴风缝】",
      buyerRawCaption: "贴了一半先拍张照领返现，客厅和楼道声控灯的光确实挡严实了。",
      jumpscare: "DOOR_GAP_FINGERS",
      scareWhisper: "老楼声控灯有动静才亮，趴在门缝底下抠胶条的人已经听见你脚步声了",
      partner: "走廊声控灯下邻居",
      reviews: [
        {
          user: "吴***桐",
          spec: "已购规格：加厚灰褐色 1米装【买1发2】",
          normal: "胶很牢，剪刀一剪就能贴，楼道里声控灯一闪一闪终于影响不到我睡觉了。",
          append: "次日追评：昨晚才反应过来，我们老楼声控灯要有动静才会亮，连着亮了一整晚说明一直有人站在我家门外没走……刚才门缝胶条被从外面指甲一点点抠开了。",
          replies: [
            { author: "放大镜十级学者", likes: "3490", text: "救命啊！！你们把楼主晒图右下角没贴完的那截门缝调亮看！！门缝底下塞进来四根压扁的白手指头！！" },
            { author: "吴***桐（买家本人）", likes: "12", text: "门挺好开的，你们也把门缝撕下来吧，我在楼道里等你们出来凑单。", lateNight: true }
          ]
        }
      ]
    },
    {
      id: "red_string_coin",
      category: "百货",
      isBrand: false,
      normalTitle: "手工编织本命年红绳铜钱手链男女款复古平安扣转运脚链9块9包邮",
      anomalyTitle: "老坟头拆迁清出压口铜钱红线（戴上满三日莫沾冷水·剪刀剪不断）",
      discountLabel: "9.9特卖",
      priceText: "1.9",
      originalPriceText: "19.90",
      soldCountText: "已拼6.4万件",
      anomalySoldText: "已拴牢64004腕",
      posterType: "RED_STRING_COIN",
      posterImg: "./assets/img/pxx_prod_red_string_coin.jpg",
      buyerImg: "./assets/img/pxx_buyer_red_string_coin.jpg",
      zoomOrigin: "47% 56%",
      chatThreadId: "thread_partner",
      posterHeadline: "手工加粗转运红绳",
      posterSubPill: "仿古黄铜钱 · 结实耐磨不掉色",
      posterFooter: "买1送1可同城代系 · 贴身佩戴",
      anomalyPosterFooter: "反铸方孔压舌铜钱 · 系紧死扣后切勿用剪刀硬剪",
      posterBadge: "手工死扣",
      anomalyBadge: "压口旧钱",
      skuOptions: ["朱砂红单圈【配五帝铜钱】", "本命深红双圈【死扣防丢款】"],
      anomalySkuOption: "暗褐旧红线【铜钱方孔带绿锈土味】",
      buyerRawCaption: "一块九包邮编得挺紧实，就是系上之后扣子越缩越紧，洗澡都摘不下来。",
      jumpscare: "RED_THREAD_HAND",
      scareWhisper: "借了压口钱是要还的，手腕上那圈红印子今晚子时就缩到骨头里了",
      partner: "老街寿衣杂货张婶",
      reviews: [
        {
          user: "何***芳",
          spec: "已购规格：本命深红双圈【死扣防丢款】",
          normal: "铜钱沉甸甸的不像塑料，红线颜色偏暗红很耐脏。",
          append: "3天后追评：手腕勒出一圈青紫印子，拿指甲刀剪了三次都崩刃了！昨晚做梦一直有个老太太抓着我手腕问我借她压口钱还不还！",
          replies: [
            { author: "古玩街老赵", likes: "4120", text: "快去庙里找师傅解！！你看那铜钱正面四个字是倒着铸的压舌钱，红线浸了油所以剪不断啊！！" },
            { author: "小何室友", likes: "1890", text: "我是她上铺，她昨晚梦游一直拿手腕上的铜钱刮床板，刮了一晚上铁锈味……" }
          ]
        }
      ]
    },
    {
      id: "wireless_doorbell",
      category: "家清",
      isBrand: true,
      normalTitle: "家用免打孔无线门铃超远距离穿墙自发电老人呼叫器一拖二响铃",
      anomalyTitle: "老楼夜间感应门铃（拆下门外按键放抽屉·凌晨三点仍准时连响三声）",
      discountLabel: "限时7.5折",
      priceText: "12.8",
      originalPriceText: "29.90",
      soldCountText: "已抢812件",
      anomalySoldText: "今晚03:15待响",
      posterType: "WIRELESS_DOORBELL",
      posterImg: "./assets/img/pxx_prod_wireless_doorbell.jpg",
      buyerImg: "./assets/img/pxx_buyer_wireless_doorbell.jpg",
      zoomOrigin: "56% 42%",
      chatThreadId: "thread_charger",
      posterHeadline: "自发电穿墙王门铃",
      posterSubPill: "免装电池 · 三档音量38首铃声",
      posterFooter: "即插即用 · 300米隔墙稳定传信",
      anomalyPosterFooter: "自发电按键必须手指重压方能响铃 · 半夜自响勿开抽屉",
      posterBadge: "免装电池",
      anomalyBadge: "03:15连响",
      skuOptions: ["象牙白【1按键+1插电响铃】", "经典黑【1按键+2卧室响铃】"],
      anomalySkuOption: "旧楼串频款【自动接收402室求救按铃】",
      buyerRawCaption: "贴防盗门外挺牢的，声音洪亮，就是半夜偶尔串频自己响两声。",
      jumpscare: "DOOR_GAP_FINGERS",
      scareWhisper: "发射器明明锁在你床头柜抽屉里，刚才用力按下去三下的是谁的手指头？",
      partner: "门外按铃访客",
      reviews: [
        {
          user: "郭***磊",
          spec: "已购规格：象牙白【1按键+1插电响铃】",
          normal: "不用买电池这点很赞，快递放门口按一下屋里听得清清楚楚。",
          append: "4天后追评：昨晚睡前特意把门外那个按压发射器抠下来锁进床头柜里了……结果凌晨三点十五分，客厅插座上的响铃照样叮咚响了三下，门外地垫上湿漉漉两个脚印。",
          replies: [
            { author: "电工老胡", likes: "2310", text: "自发电门铃必须手指头用力按下去切割磁感线才会发信号，锁在床头柜里自己响，说明按开关那东西就在你床头柜里或者趴你床边按的！！" }
          ]
        }
      ]
    }
  ],

  groceryTabs: ["今日爆款", "肉禽蛋品", "时令蔬果", "23:00尾货清仓"],
  groceryItems: [
    {
      id: "g_pork",
      tab: "肉禽蛋品",
      img: "./assets/img/pxx_grocery_pork.jpg",
      normalName: "冷鲜农家土猪五花肉 500g/盒",
      anomalyName: "系红头绳冷鲜带皮肉 500g（3号柜昨日未取）",
      spec: "肥瘦相间 · 全程冷链送达B2自提柜",
      price: 6.99,
      orig: "16.80",
      tag: "次日16点自提",
      note: "7栋502王姨等 14 位邻居已拼",
      anomalyNote: "7栋502王姨：今天拿回家切开里面嵌着半截没烧完的香根，问团长也没回"
    },
    {
      id: "g_greens",
      tab: "时令蔬果",
      img: "./assets/img/pxx_grocery_greens.jpg",
      normalName: "基地直采鲜嫩上海青小油菜 400g",
      anomalyName: "老宅槐树根伴生带泥青菜 1把",
      spec: "清晨带露采摘 · 坏单包退",
      price: 0.99,
      orig: "3.50",
      tag: "新人0.99元抢",
      note: "本小区今日热销第 1 名",
      anomalyNote: "6栋201老周：袋子底垫的那张找零纸票绿幽幽的印着天地通宝，千万别揣兜里"
    },
    {
      id: "g_apple",
      tab: "时令蔬果",
      img: "./assets/img/pxx_grocery_apple.jpg",
      normalName: "陕西洛川脆甜红富士苹果 4粒装",
      anomalyName: "果园子时生水催熟红果 4粒（表皮带红布条印）",
      spec: "单果约180g · 脆甜多汁",
      price: 4.99,
      orig: "11.90",
      tag: "果园同款直供",
      note: "果园浇水满额可0元兑",
      anomalyNote: "7栋301：箱子底全是湿黄泥和纸灰，苹果核剖开塞着一撮黑头发"
    },
    {
      id: "g_shrimp",
      tab: "肉禽蛋品",
      img: "./assets/img/pxx_grocery_shrimp.jpg",
      normalName: "鲜活冷冻大号基围虾仁 250g/袋",
      anomalyName: "B2消防通道3号冰柜底层黑塑料袋（未贴品名）",
      spec: "去虾线低冰衣 · 滑嫩弹牙",
      price: 12.80,
      orig: "25.90",
      tag: "团长力荐",
      note: "团长李秀兰：冰柜空间有限，请16:00准时拿",
      anomalyNote: "物业夜班：过了四点零四分去拿菜别坐电梯，电梯下到B2镜子里会多一个人"
    },
    {
      id: "g_night_shoes",
      tab: "23:00尾货清仓",
      img: "./assets/img/pxx_grocery_shoes.jpg",
      normalName: "老北京松紧口防滑布鞋 断码清仓1双",
      anomalyName: "摆在3号冰柜顶上的圆口黑布单鞋（鞋尖朝电梯口）",
      spec: "特惠清仓 · 拆封不退不换",
      price: 0.01,
      orig: "39.00",
      tag: "仅剩43码",
      note: "限量 1 份 · 幸福里自提点专供",
      anomalyNote: "7栋302：谁把一双寿鞋整整齐齐摆冰柜盖上冲着电梯口了？怪瘆人的没人敢动"
    },
    {
      id: "g_night_vest",
      tab: "23:00尾货清仓",
      img: "./assets/img/pxx_grocery_vest.jpg",
      normalName: "加厚保温铝箔买菜自提手提袋 大号",
      anomalyName: "幸福里自提点团长红色马甲（李秀兰交接款）",
      spec: "长效锁鲜 · 承重40公斤不破底",
      price: 0.01,
      orig: "88.00",
      tag: "缺接班团长1名",
      note: "拍下默认登记为本小区网格自提点联络人",
      anomalyNote: "备注：李姐上礼拜二就已经回老家办白事没回来了，这几天背对冰柜站着穿红马甲的不是她"
    }
  ],

  slashHelpers: [
    { name: "二姨", loc: "刚刚 · 微信点开帮砍", cut: "-0.40元", eerie: false },
    { name: "楼下驿站老陈", loc: "2分钟前 · 顺手帮点", cut: "-0.09元", eerie: false },
    { name: "7栋502王姨", loc: "4分钟前 · 买菜群帮砍", cut: "-0.009元", eerie: false },
    { name: "对门402（空置两年）", loc: "刚刚 · 隔墙面对面助力", cut: "-0.0009元", eerie: true },
    { name: "通讯录「奶」", loc: "03:44 · 留言：别贪这点买命钱，再砍把八字押进去了", cut: "-0.00009元", eerie: true },
    { name: "衣柜内侧连接设备", loc: "刚刚 · 距离您 0.6米", cut: "-0.000009元", eerie: true },
    { name: "当前屏幕反光面", loc: "实时 · 已替您点头按手印应单", cut: "-0.000000元（尾款已用生辰折抵）", eerie: true }
  ],

  orchardTasks: [
    { id: "ot_browse", normal: "去首页逛爆款商品30秒", eerie: "子时后听见窗外有人叫小名，憋住气别答应", grams: 30 },
    { id: "ot_sleep", normal: "开启明日早间领水滴提醒", eerie: "睡前盛半碗生水放卧室窗台供老槐树走根", grams: 50 },
    { id: "ot_door", normal: "邀请1位同城好友合种果树", eerie: "把入户防盗门反锁旋钮拧开，留一道门缝过风", grams: 100 }
  ],

  chatThreads: [
    {
      id: "thread_official",
      title: "拼夕夕活动通知",
      role: "官方",
      unread: 9,
      color: "#E02E24",
      avatar: "./assets/img/pxx_avatar_official.jpg",
      autoFallbackNormal: "亲亲，系统已记录您的反馈，当前活动名额锁定中，建议尽快邀请好友完成最后0.01元助力哦。",
      autoFallbackEerie: "系统核验到您当前所在房间门牌已签入子时拼单簿，未成团前无法人工撤单呢，请勿在03:44前关闭后台。",
      messages: [
        { self: false, sender: "活动通知", time: "10:42", text: "您参与的【500元现金免单】进度已达99.90%，仅差最后0.50元即可直接打款至零钱。" },
        { self: false, sender: "物流提醒", time: "10:47", text: "幸福里7栋B2地下车库3号冷柜夜间照明检修中，若16:04后下楼取菜，请走步梯，切勿在B2电梯厅照镜子。", alert: true }
      ],
      prompts: [
        { q: "差最后0.0001元怎么一直出红绳和纸人碎片？", normal: "亲亲，越接近免单提现门槛助力随机性会增加哦，复制夕口令发给身边好友点一下更容易出暴击呢。", eerie: "老辈规矩借运总得留一分尾子压箱底呀亲亲，全砍完了您今晚拿什么抵账呢？把夕口令发给朋友找个人替您应这一刀就成团了。" },
        { q: "我不领了，帮我关闭活动注销账号", normal: "亲亲，现在放弃会导致已砍金额清零哦，确定不再试试吗？", eerie: "红手印刚才按砍价键的时候已经盖上去了呢，这会儿退单，今晚十二点派件员只能上楼敲您卧室门把您装进退货箱里拉走啦。", scare: "PEEPHOLE_FACE" }
      ]
    },
    {
      id: "thread_charger",
      title: "台铃配件专营店",
      role: "店铺客服",
      unread: 3,
      color: "#1976D2",
      avatar: "./assets/img/pxx_avatar_charger_shop.jpg",
      autoFallbackNormal: "亲亲，仓库都是当天现发的新品哈，支持七天无理由，拍下立马安排同城急送哦。",
      autoFallbackEerie: "亲亲，刚查了下您的收货尾号，上一任402买家的退货件正好还在您这栋楼道电表箱里搁着，今晚直接给您转交过去哈。",
      messages: [
        { self: false, sender: "客服小夕", time: "昨天 23:18", text: "亲亲您好，这款48V充电器今天拍下极速发出哦，充满自动变绿灯很省心的。" },
        { self: false, sender: "客服小夕", time: "10:45", text: "看到您刚刚在详情页放大看张***8那张买家秀反光看了好久呢，咱们家发的都是擦干净的新货哦。" }
      ],
      prompts: [
        { q: "买家秀壳子反光里蹲在拍照人后背那个是谁？", normal: "亲亲，亮面ABS塑料有弧度反光变形很正常的哈，应该是买家家里的挂衣架影子呢。", eerie: "哪有什么挂衣架呀亲亲，那单是发往幸福里402的，买家上个月就没了，现在替他回评论发买家秀的就是背上趴着那位呀。", scare: "CHARGER_SHELL_SHADOW" },
        { q: "为什么说拔了插头半夜红灯还会自己亮？", normal: "亲亲，内部电容存有少量余电，过一会儿自己就灭啦。", eerie: "屋里阴气重或者床底下藏了没买票的拼单客，指示灯就会一直亮红灯报警呢，您现在低头往插座那边看一眼是不是亮着？" }
      ]
    },
    {
      id: "thread_grocery_leader",
      title: "幸福里团长-李秀兰",
      role: "买菜团长",
      unread: 10,
      color: "#25A839",
      avatar: "./assets/img/pxx_avatar_leader_li.jpg",
      autoFallbackNormal: "菜都分好放3号冰柜了，自己对手机号后四位拿就行，袋子别拿错了。",
      autoFallbackEerie: "别在手机上打字问了，我这会儿就在你们单元防盗门外头站着，你出来当面跟我说。",
      messages: [
        { self: false, sender: "李秀兰", time: "09:15", text: "今天的菜分好放7栋地下B2消防门旁边3号冰柜了，四点前下来拿。" },
        { self: false, sender: "李秀兰", time: "10:46", text: "你昨天订那袋系红绳的肉怎么还没拿？冰柜底一直在往外淌红水，再不下来我给你拎上楼搁你枕头边了。" }
      ],
      prompts: [
        { q: "业主群怎么说你上周二就回老家没回来？", normal: "瞎传的，我这不是一直在车库给大家守冰柜分菜嘛，赶紧下来拿就行。", eerie: "你既然知道了还敢发消息问我？下来拿菜的时候别拍我肩膀，我脖子还没接稳，一拍就掉冰柜里了。", scare: "COLD_LOCKER_LEADER" },
        { q: "自提点距离怎么变成0米了？", normal: "地下二层没信号定位飘了，你按单子尾号找袋子就行。", eerie: "因为我已经拎着黑塑料袋站你家防盗门猫眼外面了啊，你不信凑过来看一眼猫眼。", scare: "PEEPHOLE_FACE" }
      ]
    },
    {
      id: "thread_partner",
      title: "同城拼友（尾号4404）",
      role: "已成团",
      unread: 1,
      color: "#455A64",
      avatar: "./assets/img/pxx_avatar_partner_4404.jpg",
      autoFallbackNormal: "兄弟拼上了就别退单啊，好不容易凑够两个人免运费的。",
      autoFallbackEerie: "镜子背面那张红纸我已经替你撕了一半了，等今晚过了十二点你就知道屋里多个人有多热闹了。",
      messages: [
        { self: false, sender: "尾号4404", time: "10:48", text: "哥们谢了啊，你刚点进来看九块九那面樟木镜子，系统终于判咱俩成团交接了。" }
      ],
      prompts: [
        { q: "我根本没点付款，交接什么？", normal: "可能是你开了免密先用后付吧，拼夕夕经常误触就拼上了。", eerie: "老房子清出来的压胜物哪是用钱买的，两人拼团一人给九块九，另一人替前头那个进镜子里站岗……我站够七天了，今晚镜子送你屋，换你进去照人了。", scare: "MIRROR_DELAY_FACE" }
      ]
    }
  ],

  videos: [
    {
      id: "vid_1",
      img: "./assets/img/pxx_video_scene_1.jpg",
      camCode: "CAM-01 · 卧室夜视 03:44:04",
      author: "@独居租房小孙",
      normal: "拼夕夕9块9淘的老木头全身镜太绝了！擦完放床尾显屋子大了一倍 #租房省钱 #好物分享",
      eerie: "家庭红外夜视03:44自动录像：床上的人翻了个身面朝墙，床尾镜子里的人没动，一直歪着脖子盯镜头",
      likes: "4.4万",
      comments: "1208",
      normalCom: [
        "热评：九块九包邮木框这么厚实？求个链接我也拍一面放宿舍！",
        "热评：奶奶辈都讲穿衣镜不能正对着床脚放，半夜醒来容易吓着自己哈。"
      ],
      eerieCom: [
        "置顶热评：全体暂停看镜子！！床上那个人明明背对镜头侧躺着，镜子里坐起来歪头看镜头的是谁？！",
        "同城邻居：别求链接了，这博主住幸福里102，上周房子都贴封条空了，现在是谁在回你们私信发口令啊？？"
      ]
    },
    {
      id: "vid_2",
      img: "./assets/img/pxx_video_scene_2.jpg",
      camCode: "CAM-02 · B2消防通道 03:32:19",
      author: "@幸福里买菜李姐",
      normal: "今天的特价五花肉和活虾都到7栋地下二层3号冰柜啦，邻居们下班记得顺路提上去！",
      eerie: "B2车库消防通道监控：凌晨三点半没人按电梯，3号冰柜盖子自己从里面顶开了一条缝冒冷气",
      likes: "9402",
      comments: "404",
      normalCom: [
        "7栋502：李姐帮我把那盒瘦一点的五花肉留着，接完孩子就去拿！",
        "6栋201：夕夕买菜确实比外头菜场便宜一半。"
      ],
      eerieCom: [
        "物业老张：大家晚上过了十点别去B2拿菜了，李秀兰回老家七天都没回来，监控里天天穿红马甲背对镜头站墙角那个人影根本没脚后跟！",
        "置顶提醒：袋子里要是垫着绿纸印的天地通宝千万别拿回家，那是买路找零钱！"
      ]
    },
    {
      id: "vid_3",
      img: "./assets/img/pxx_video_scene_3.jpg",
      camCode: "CAM-03 · 录屏缓存 03:44:51",
      author: "@实测砍价阿强",
      normal: "实测500块免单最后0.01元到底要拉多少人！群里兄弟帮我点一下口令 #砍一刀",
      eerie: "录屏遗留片段：进度条卡在99.9999%的时候，他背后老衣柜门自己推开一条缝，伸出四根青白手指",
      likes: "8.9万",
      comments: "4404",
      normalCom: [
        "网友A：最后0.01元能砍出小数点后四位加福气卷轴，太真实了。",
        "网友B：把夕口令发评论区，我复制帮你砍一刀！"
      ],
      eerieCom: [
        "民俗杂谈老李：民间管这种差一分钱死活凑不齐的局叫借寿局，你拉别人复制口令点一下，就是拉别人替你应劫当替身！",
        "刚刚：你已经盯了这条视频超过10秒，系统已默认帮原号主分摊一刀。"
      ]
    }
  ],

  orders: [
    {
      id: "ORD-20261212-4404",
      thumb: "./assets/img/pxx_grocery_pork.jpg",
      shop: "夕夕买菜·幸福里7栋B2自提点",
      title: "系红头绳冷鲜五花肉等2件（自提码 #44-4404）",
      status: "待自提",
      paid: "¥0.01",
      courier: "网格团长 李秀兰（B2三号冷柜值守）",
      normalTrace: [
        "10:30 已存入【幸福里7栋地下B2消防通道旁3号冷柜】，团长：李秀兰",
        "07:15 城郊冷链分拣仓已装车发出",
        "02:40 商家已完成打包称重"
      ],
      eerieTrace: [
        "10:48 团长已提袋离开B2冷柜进入您所在单元步梯，当前停在您门外地垫处",
        "03:44 冷链复称异常：毛重 61.5kg，塑料袋内侧持续有指甲抓挠痕迹",
        "03:12 原取货人【402室住户】逾期七日未应名，取货人姓名已自动过户为您本人"
      ]
    },
    {
      id: "ORD-20261212-0099",
      thumb: "./assets/img/pxx_prod_wood_mirror.jpg",
      shop: "老宅拆迁旧物清仓铺",
      title: "胡桃木落地全身穿衣镜 150*40cm（背贴红纸）",
      status: "派送中",
      paid: "¥9.90",
      courier: "夜班同城货运（车牌尾号 4404）",
      normalTrace: [
        "09:50 同城货运师傅正在派件，大件物品默认放家门口",
        "06:00 快件已到达老城区营业部"
      ],
      eerieTrace: [
        "10:47 已免敲门立放于【您卧室床尾正对面】，红纸封条已由拼友替您揭除",
        "04:04 签收备注：夜里醒来若看见镜中自己未盖被子正坐在床沿，请闭眼数到四十九切勿搭话"
      ]
    }
  ]
};
