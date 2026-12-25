package com.example.data

object TomsoSeedData {
    private const val HOUR = 3_600_000L
    private const val DAY = 24 * HOUR
    private val now = System.currentTimeMillis()

    val categories = listOf(
        CategoryEntity("cat_matunda", "Matunda", "Fruits", "fruits", 1),
        CategoryEntity("cat_mboga", "Mboga", "Vegetables", "vegetables", 2),
        CategoryEntity("cat_nafaka", "Nafaka", "Grains", "grains", 3),
        CategoryEntity("cat_mahindi", "Mahindi", "Maize", "maize", 4),
        CategoryEntity("cat_mchele", "Mpunga na mchele", "Rice", "rice", 5),
        CategoryEntity("cat_maharage", "Maharage", "Beans", "beans", 6),
        CategoryEntity("cat_viazi", "Viazi", "Potatoes", "potatoes", 7),
        CategoryEntity("cat_vitunguu", "Vitunguu", "Onions", "onions", 8),
        CategoryEntity("cat_nyanya", "Nyanya", "Tomatoes", "tomatoes", 9),
        CategoryEntity("cat_mifugo", "Bidhaa za mifugo", "Livestock", "livestock", 10),
        CategoryEntity("cat_sindikwa", "Vyakula vilivyosindikwa", "Processed", "processed", 11),
        CategoryEntity("cat_nyingine", "Bidhaa nyingine za kilimo", "Other Farm", "other", 12),
    )

    val users = listOf(
        // 5 Demo Customers
        UserEntity("cust_1", "Amina Juma (DEMO)", "+255 754 110 201", "amina.demo@tomso.tz", UserRoles.CUSTOMER, "Dar es Salaam", verificationStatus = "VERIFIED", createdAt = now - 30 * DAY),
        UserEntity("cust_2", "Baraka Mwamba (DEMO)", "+255 713 220 302", "baraka.demo@tomso.tz", UserRoles.CUSTOMER, "Arusha", verificationStatus = "VERIFIED", createdAt = now - 25 * DAY),
        UserEntity("cust_3", "Neema Kikwete (DEMO)", "+255 784 330 403", "neema.demo@tomso.tz", UserRoles.CUSTOMER, "Mwanza", verificationStatus = "VERIFIED", createdAt = now - 20 * DAY),
        UserEntity("cust_4", "Josephat Mushi (DEMO)", "+255 765 440 504", "josephat.demo@tomso.tz", UserRoles.CUSTOMER, "Dodoma", verificationStatus = "VERIFIED", createdAt = now - 12 * DAY),
        UserEntity("cust_5", "Halima Hassan (DEMO)", "+255 688 550 605", "halima.demo@tomso.tz", UserRoles.CUSTOMER, "Zanzibar", verificationStatus = "VERIFIED", createdAt = now - 5 * DAY),

        // 5 Demo Sellers (Farmers & Suppliers)
        UserEntity("sell_1", "Shamba la Kijani (DEMO)", "+255 755 601 001", "kijani.demo@tomso.tz", UserRoles.FARMER, "Morogoro", "Shamba la Kijani Farms", "Farmer Cooperative", "VERIFIED", 4.9, 4_850_000L, createdAt = now - 60 * DAY),
        UserEntity("sell_2", "Kyela Rice Growers (DEMO)", "+255 714 602 002", "kyela.demo@tomso.tz", UserRoles.FARMER, "Mbeya", "Kyela Super Rice Ltd", "Rice Producer", "VERIFIED", 4.9, 7_200_000L, createdAt = now - 55 * DAY),
        UserEntity("sell_3", "Meru Fresh Harvest (DEMO)", "+255 785 603 003", "meru.demo@tomso.tz", UserRoles.SUPPLIER, "Arusha", "Meru Fresh Suppliers", "Wholesaler", "VERIFIED", 4.7, 3_640_000L, createdAt = now - 45 * DAY),
        UserEntity("sell_4", "Iringa Agro Hub (DEMO)", "+255 766 604 004", "iringa.demo@tomso.tz", UserRoles.SUPPLIER, "Iringa", "Iringa Highlands Agro", "Aggregator", "VERIFIED", 4.8, 5_120_000L, createdAt = now - 40 * DAY),
        UserEntity("sell_5", "Singida Honey & Oil (DEMO)", "+255 689 605 005", "singida.demo@tomso.tz", UserRoles.SUPPLIER, "Singida", "Singida Pure Agro", "Processor", "PENDING", 4.6, 1_450_000L, createdAt = now - 2 * DAY),

        // 2 Demo Delivery Agents
        UserEntity("del_1", "Musa Salum (DEMO)", "+255 752 800 101", "musa.delivery@tomso.tz", UserRoles.DELIVERY_AGENT, "Dar es Salaam", "TOMSO Fleet DSM", "Van & Bike", "VERIFIED", 4.8, createdAt = now - 50 * DAY),
        UserEntity("del_2", "Daniel Lema (DEMO)", "+255 712 800 202", "daniel.delivery@tomso.tz", UserRoles.DELIVERY_AGENT, "Arusha", "Northern Cargo TZ", "Pickup Truck", "VERIFIED", 4.7, createdAt = now - 42 * DAY),

        // 1 Demo Admin
        UserEntity("admin_1", "Msimamizi TOMSO (DEMO)", "+255 700 900 001", "admin.demo@tomso.tz", UserRoles.ADMIN, "Dar es Salaam", "TOMSO HQ", "Platform Admin", "VERIFIED", 5.0, createdAt = now - 90 * DAY),
    )

    val products = listOf(
        ProductEntity(
            id = "p_1", nameSw = "Mchele wa Kyela Grade 1", nameEn = "Kyela Fragrant Rice Grade 1",
            descriptionSw = "Mchele halisi wenye harufu nzuri kutoka mabonde ya Kyela, Mbeya. Umechambuliwa vizuri bila mawe.",
            descriptionEn = "Authentic aromatic long-grain rice harvested from Kyela valleys, Mbeya. Triple-cleaned and stone-free.",
            categoryId = "cat_mchele", sellerId = "sell_2", sellerName = "Kyela Rice Growers", sellerRegion = "Mbeya",
            priceTzs = 3400, originalPriceTzs = 3900, unit = "kg", stockQty = 850, imageKey = "grains",
            harvestSeason = "Mei - Julai", isSeasonal = true, isFeatured = true, isPopular = true, isRecommended = true,
            isSpecialOffer = true, rating = 4.9, soldCount = 412, deliveryEstimate = "Saa 24 - 48", createdAt = now - 20 * DAY
        ),
        ProductEntity(
            id = "p_2", nameSw = "Nyanya Mbivu za Shamba", nameEn = "Fresh Farm Plum Tomatoes",
            descriptionSw = "Nyanya nyekundu zilizokomaa shambani kutoka Morogoro, bora kwa mchuzi na matumizi ya nyumbani au migahawa.",
            descriptionEn = "Vine-ripened red plum tomatoes from Morogoro, ideal for sauces, kitchens, and restaurants.",
            categoryId = "cat_nyanya", sellerId = "sell_1", sellerName = "Shamba la Kijani", sellerRegion = "Morogoro",
            priceTzs = 28000, originalPriceTzs = 32000, unit = "kreti", stockQty = 95, imageKey = "produce",
            isFeatured = true, isPopular = true, isSpecialOffer = true, rating = 4.8, soldCount = 290, deliveryEstimate = "Siku hiyo hiyo", createdAt = now - 19 * DAY
        ),
        ProductEntity(
            id = "p_3", nameSw = "Maharage Mekundu ya Soya", nameEn = "Red Kidney Beans (Soya)",
            descriptionSw = "Maharage laini yanayoiva haraka kutoka nyanda za juu Iringa. Yanafaa kwa familia na jumla.",
            descriptionEn = "Fast-cooking red kidney beans from the Iringa highlands. Great for households and wholesale.",
            categoryId = "cat_maharage", sellerId = "sell_4", sellerName = "Iringa Agro Hub", sellerRegion = "Iringa",
            priceTzs = 3200, unit = "kg", stockQty = 1200, imageKey = "grains",
            harvestSeason = "Juni - Agosti", isSeasonal = true, isFeatured = true, isRecommended = true,
            rating = 4.8, soldCount = 340, deliveryEstimate = "Saa 24 - 48", createdAt = now - 18 * DAY
        ),
        ProductEntity(
            id = "p_4", nameSw = "Mahindi Makavu ya Gunia", nameEn = "Dried White Maize Sack",
            descriptionSw = "Mahindi safi yaliyokaushwa kwa kiwango sahihi cha unyevu, bora kwa unga wa ugali au hifadhi ya msimu.",
            descriptionEn = "Clean sun-dried white maize at optimal moisture level, ideal for sembe milling or bulk storage.",
            categoryId = "cat_mahindi", sellerId = "sell_4", sellerName = "Iringa Agro Hub", sellerRegion = "Iringa",
            priceTzs = 92000, originalPriceTzs = 105000, unit = "gunia (100kg)", stockQty = 140, imageKey = "grains",
            harvestSeason = "Julai - Septemba", isSeasonal = true, isPopular = true, isSpecialOffer = true,
            rating = 4.7, soldCount = 198, deliveryEstimate = "Siku 2 - 4", createdAt = now - 17 * DAY
        ),
        ProductEntity(
            id = "p_5", nameSw = "Parachichi za Hass Njombe", nameEn = "Njombe Hass Avocados",
            descriptionSw = "Parachichi zenye mafuta mengi na ladha tamu kutoka mashamba ya Njombe na Iringa.",
            descriptionEn = "Creamy, export-grade Hass avocados freshly picked from cool highland orchards.",
            categoryId = "cat_matunda", sellerId = "sell_4", sellerName = "Iringa Agro Hub", sellerRegion = "Njombe",
            priceTzs = 4500, unit = "kg", stockQty = 320, imageKey = "produce",
            isFeatured = true, isRecommended = true, rating = 4.9, soldCount = 264, deliveryEstimate = "Saa 24", createdAt = now - 16 * DAY
        ),
        ProductEntity(
            id = "p_6", nameSw = "Vitunguu Maji Vyekundu Mang'ola", nameEn = "Mang'ola Red Onions",
            descriptionSw = "Vitunguu vikavu vyenye harufu kali na uwezo wa kukaa muda mrefu kutoka Mang'ola, Karatu.",
            descriptionEn = "Cured pungent red onions with long shelf life directly from Mang'ola farms, Arusha.",
            categoryId = "cat_vitunguu", sellerId = "sell_3", sellerName = "Meru Fresh Harvest", sellerRegion = "Arusha",
            priceTzs = 2900, unit = "kg", stockQty = 640, imageKey = "produce",
            isPopular = true, isRecommended = true, rating = 4.7, soldCount = 315, deliveryEstimate = "Saa 24 - 48", createdAt = now - 15 * DAY
        ),
        ProductEntity(
            id = "p_7", nameSw = "Viazi Mviringo vya Mbeya", nameEn = "Mbeya Highland Potatoes",
            descriptionSw = "Viazi vikubwa visivyovunjika kwa chipsi, supu na vyakula vya kienyeji.",
            descriptionEn = "Firm, clean highland potatoes perfect for frying, boiling, and restaurant kitchens.",
            categoryId = "cat_viazi", sellerId = "sell_2", sellerName = "Kyela Rice Growers", sellerRegion = "Mbeya",
            priceTzs = 1800, unit = "kg", stockQty = 900, imageKey = "dairy",
            isPopular = true, rating = 4.6, soldCount = 248, deliveryEstimate = "Siku 1 - 2", createdAt = now - 14 * DAY
        ),
        ProductEntity(
            id = "p_8", nameSw = "Asali Halisi ya Singida", nameEn = "Pure Raw Singida Honey",
            descriptionSw = "Asali safi isiyochanganywa kutoka misitu ya nyuki Singida. Inafaa kwa chai na tiba asili.",
            descriptionEn = "Unfiltered raw golden forest honey from Singida beekeepers. Naturally rich and aromatic.",
            categoryId = "cat_sindikwa", sellerId = "sell_5", sellerName = "Singida Honey & Oil", sellerRegion = "Singida",
            priceTzs = 18000, originalPriceTzs = 21000, unit = "lita", stockQty = 75, imageKey = "dairy",
            isFeatured = true, isSpecialOffer = true, rating = 4.9, soldCount = 175, deliveryEstimate = "Saa 24 - 48", createdAt = now - 13 * DAY
        ),
        ProductEntity(
            id = "p_9", nameSw = "Mayai ya Kienyeji (Trei)", nameEn = "Free-Range Farm Eggs (Tray)",
            descriptionSw = "Mayai 30 freshi ya kuku wa kienyeji waliolishwa vyakula vya asili.",
            descriptionEn = "Tray of 30 fresh brown eggs from free-range hens fed on natural grain.",
            categoryId = "cat_mifugo", sellerId = "sell_1", sellerName = "Shamba la Kijani", sellerRegion = "Morogoro",
            priceTzs = 14500, unit = "trei (30)", stockQty = 110, imageKey = "dairy",
            isPopular = true, isRecommended = true, rating = 4.8, soldCount = 380, deliveryEstimate = "Siku hiyo hiyo", createdAt = now - 12 * DAY
        ),
        ProductEntity(
            id = "p_10", nameSw = "Mafuta ya Alizeti Safi", nameEn = "Cold-Pressed Sunflower Oil",
            descriptionSw = "Mafuta bora ya alizeti yaliyokamuliwa bila kemikali kutoka Singida.",
            descriptionEn = "Pure cold-pressed Tanzanian sunflower cooking oil, zero cholesterol and unrefined.",
            categoryId = "cat_sindikwa", sellerId = "sell_5", sellerName = "Singida Honey & Oil", sellerRegion = "Singida",
            priceTzs = 7500, unit = "lita", stockQty = 260, imageKey = "dairy",
            isRecommended = true, rating = 4.7, soldCount = 210, deliveryEstimate = "Saa 24 - 48", createdAt = now - 11 * DAY
        ),
        ProductEntity(
            id = "p_11", nameSw = "Mchicha na Sukuma Wiki Freshi", nameEn = "Organic Spinach & Kale Bundle",
            descriptionSw = "Mboga za majani zilizochumwa asubuhi kutoka Morogoro bila dawa kali.",
            descriptionEn = "Morning-harvested leafy spinach and kale bunches grown with minimal organic inputs.",
            categoryId = "cat_mboga", sellerId = "sell_1", sellerName = "Shamba la Kijani", sellerRegion = "Morogoro",
            priceTzs = 1000, unit = "fungu", stockQty = 250, imageKey = "produce",
            isPopular = true, rating = 4.8, soldCount = 520, deliveryEstimate = "Siku hiyo hiyo", createdAt = now - 10 * DAY
        ),
        ProductEntity(
            id = "p_12", nameSw = "Maembe Matamu ya Dodo", nameEn = "Sweet Dodo Mangoes",
            descriptionSw = "Maembe mabivu matamu kutoka Pwani na Morogoro, bora kwa juisi na kula freshi.",
            descriptionEn = "Juicy sun-ripened Dodo mangoes from Pwani & Morogoro orchards.",
            categoryId = "cat_matunda", sellerId = "sell_1", sellerName = "Shamba la Kijani", sellerRegion = "Morogoro",
            priceTzs = 3500, originalPriceTzs = 4200, unit = "kg", stockQty = 180, imageKey = "produce",
            isSpecialOffer = true, rating = 4.9, soldCount = 190, deliveryEstimate = "Saa 24", createdAt = now - 9 * DAY
        ),
        ProductEntity(
            id = "p_13", nameSw = "Ulezi Safi wa Dodoma", nameEn = "Dodoma Finger Millet",
            descriptionSw = "Ulezi bora kwa uji wa lishe wa watoto na familia kutoka mashamba ya Dodoma.",
            descriptionEn = "Nutritious whole finger millet cleaned and ready for porridge flour.",
            categoryId = "cat_nafaka", sellerId = "sell_4", sellerName = "Iringa Agro Hub", sellerRegion = "Dodoma",
            priceTzs = 3800, unit = "kg", stockQty = 400, imageKey = "grains",
            harvestSeason = "Mei - Julai", isSeasonal = true, rating = 4.7, soldCount = 132, deliveryEstimate = "Siku 1 - 2", createdAt = now - 8 * DAY
        ),
        ProductEntity(
            id = "p_14", nameSw = "Mtama Mwekundu (Gunia)", nameEn = "Red Sorghum Sack (50kg)",
            descriptionSw = "Mtama bora wa msimu kwa wafanyabiashara na viwanda vya vinywaji au unga.",
            descriptionEn = "Bulk red sorghum sacks for flour mills, wholesalers, and institutional buyers.",
            categoryId = "cat_nafaka", sellerId = "sell_4", sellerName = "Iringa Agro Hub", sellerRegion = "Dodoma",
            priceTzs = 64000, unit = "gunia (50kg)", stockQty = 65, imageKey = "grains",
            harvestSeason = "Juni - Agosti", isSeasonal = true, rating = 4.6, soldCount = 88, deliveryEstimate = "Siku 2 - 4", createdAt = now - 7 * DAY
        ),
        ProductEntity(
            id = "p_15", nameSw = "Maziwa Freshi ya Ng'ombe", nameEn = "Fresh Whole Farm Milk",
            descriptionSw = "Maziwa halisi ya asubuhi kutoka wafugaji wa Meru, Arusha.",
            descriptionEn = "Pure chilled morning cow milk from verified smallholder dairy farms in Meru.",
            categoryId = "cat_mifugo", sellerId = "sell_3", sellerName = "Meru Fresh Harvest", sellerRegion = "Arusha",
            priceTzs = 2200, unit = "lita", stockQty = 140, imageKey = "dairy",
            rating = 4.8, soldCount = 276, deliveryEstimate = "Siku hiyo hiyo", createdAt = now - 6 * DAY
        ),
        ProductEntity(
            id = "p_16", nameSw = "Karoti Freshi za Arusha", nameEn = "Crisp Arusha Carrots",
            descriptionSw = "Karoti tamu zenye rangi nzuri ya machungwa kutoka mashamba ya Meru.",
            descriptionEn = "Sweet crunchy highland carrots freshly washed and graded.",
            categoryId = "cat_mboga", sellerId = "sell_3", sellerName = "Meru Fresh Harvest", sellerRegion = "Arusha",
            priceTzs = 2400, unit = "kg", stockQty = 310, imageKey = "produce",
            rating = 4.7, soldCount = 165, deliveryEstimate = "Saa 24", createdAt = now - 5 * DAY
        ),
        ProductEntity(
            id = "p_17", nameSw = "Ndizi Bukoba / Matoke", nameEn = "Green Matoke Cooking Bananas",
            descriptionSw = "Ndizi mbichi za kupika zenye ladha halisi ya nyumbani kutoka Kagera.",
            descriptionEn = "Hearty green cooking bananas (matoke) shipped fresh in full bunches.",
            categoryId = "cat_matunda", sellerId = "sell_2", sellerName = "Kyela Rice Growers", sellerRegion = "Kagera",
            priceTzs = 22000, unit = "mkungu", stockQty = 55, imageKey = "produce",
            isFeatured = true, rating = 4.8, soldCount = 142, deliveryEstimate = "Siku 1 - 2", createdAt = now - 4 * DAY
        ),
        ProductEntity(
            id = "p_18", nameSw = "Viazi Vitamu vya Njano", nameEn = "Orange-Fleshed Sweet Potatoes",
            descriptionSw = "Viazi vitamu vyenye vitamini A nyingi, bora kwa kifungua kinywa.",
            descriptionEn = "Naturally sweet orange-fleshed potatoes rich in Vitamin A.",
            categoryId = "cat_viazi", sellerId = "sell_1", sellerName = "Shamba la Kijani", sellerRegion = "Pwani",
            priceTzs = 2000, unit = "kg", stockQty = 290, imageKey = "dairy",
            rating = 4.6, soldCount = 120, deliveryEstimate = "Saa 24", createdAt = now - 3 * DAY
        ),
        ProductEntity(
            id = "p_19", nameSw = "Vitunguu Saumu vya Iringa", nameEn = "Iringa Farm Garlic",
            descriptionSw = "Vitunguu saumu vikali na vikavu kwa mapishi ya kila siku.",
            descriptionEn = "Aromatic cured garlic bulbs from highland farms.",
            categoryId = "cat_vitunguu", sellerId = "sell_4", sellerName = "Iringa Agro Hub", sellerRegion = "Iringa",
            priceTzs = 9500, unit = "kg", stockQty = 160, imageKey = "produce",
            rating = 4.8, soldCount = 110, deliveryEstimate = "Saa 24 - 48", createdAt = now - 2 * DAY
        ),
        ProductEntity(
            id = "p_20", nameSw = "Unga wa Sembe Bora", nameEn = "Fortified Maize Flour (Sembe)",
            descriptionSw = "Unga mweupe safi wa ugali uliosagwa kutoka mahindi bora ya Iringa.",
            descriptionEn = "Clean fine maize meal milled from graded white maize in 5kg bags.",
            categoryId = "cat_sindikwa", sellerId = "sell_2", sellerName = "Kyela Rice Growers", sellerRegion = "Mbeya",
            priceTzs = 8500, unit = "mfuko (5kg)", stockQty = 220, imageKey = "grains",
            isRecommended = true, rating = 4.7, soldCount = 295, deliveryEstimate = "Saa 24", createdAt = now - 36 * HOUR
        ),
        ProductEntity(
            id = "p_21", nameSw = "Mpunga wa Jumla (Tani)", nameEn = "Paddy Rice Bulk (Tonne)",
            descriptionSw = "Mpunga wa kuweka oda mapema moja kwa moja kutoka wakulima wa Kyela.",
            descriptionEn = "Bulk paddy rice pre-order contract directly from Kyela farmer groups.",
            categoryId = "cat_mchele", sellerId = "sell_2", sellerName = "Kyela Rice Growers", sellerRegion = "Mbeya",
            priceTzs = 1_650_000, unit = "tani", stockQty = 18, imageKey = "grains",
            harvestSeason = "Mei - Agosti", isSeasonal = true, rating = 4.9, soldCount = 26, deliveryEstimate = "Siku 5 - 10", createdAt = now - 24 * HOUR
        ),
        ProductEntity(
            id = "p_22", nameSw = "Pilipili Hoho Rangi Zote", nameEn = "Mixed Bell Peppers",
            descriptionSw = "Hoho za kijani, nyekundu na njano zilizokomaa vizuri kutoka Arusha.",
            descriptionEn = "Crisp greenhouse-grown green, red, and yellow bell peppers.",
            categoryId = "cat_mboga", sellerId = "sell_3", sellerName = "Meru Fresh Harvest", sellerRegion = "Arusha",
            priceTzs = 5500, unit = "kg", stockQty = 90, imageKey = "produce",
            rating = 4.8, soldCount = 84, deliveryEstimate = "Saa 24", createdAt = now - 18 * HOUR
        ),
        ProductEntity(
            id = "p_23", nameSw = "Tangawizi Mbichi ya Kigoma", nameEn = "Fresh Highland Ginger",
            descriptionSw = "Tangawizi yenye harufu kali na maji mengi kwa chai, juisi na viungo.",
            descriptionEn = "Pungent fresh ginger root harvested for kitchens and juice processors.",
            categoryId = "cat_nyingine", sellerId = "sell_1", sellerName = "Shamba la Kijani", sellerRegion = "Tanga",
            priceTzs = 6500, unit = "kg", stockQty = 140, imageKey = "dairy",
            rating = 4.7, soldCount = 92, deliveryEstimate = "Saa 24 - 48", createdAt = now - 12 * HOUR
        ),
        ProductEntity(
            id = "p_24", nameSw = "Karanga Mbichi za Mwanza", nameEn = "Raw Shelled Groundnuts",
            descriptionSw = "Karanga safi kwa ajili ya siagi ya karanga, mchuzi au kukaanga.",
            descriptionEn = "Cleaned raw shelled groundnuts suitable for peanut butter and stews.",
            categoryId = "cat_nyingine", sellerId = "sell_4", sellerName = "Iringa Agro Hub", sellerRegion = "Mwanza",
            priceTzs = 4800, unit = "kg", stockQty = 310, imageKey = "grains",
            harvestSeason = "Aprili - Juni", isSeasonal = true, rating = 4.8, soldCount = 156, deliveryEstimate = "Siku 1 - 3", createdAt = now - 6 * HOUR
        ),
    )

    val orders = listOf(
        OrderEntity("ord_1", "TMS-1001", "INSTANT", "cust_1", "Amina Juma (DEMO)", "+255 754 110 201", "sell_2", "Kyela Rice Growers", "Dar es Salaam", "Kinondoni", "Msasani", "Mtaa wa Mwai Kibaki, Nyumba 14", "Piga simu ukifika getini", DeliveryOptions.HOME, "del_1", "Musa Salum (DEMO)", PaymentMethods.MPESA, "TEST_VERIFIED", "TEST-MP-90211", OrderWorkflow.IN_TRANSIT, "5x Mchele wa Kyela, 2x Unga wa Sembe", 34000, 5000, 2550, 39000, createdAt = now - 2 * DAY),
        OrderEntity("ord_2", "TMS-1002", "INSTANT", "cust_1", "Amina Juma (DEMO)", "+255 754 110 201", "sell_1", "Shamba la Kijani", "Dar es Salaam", "Ilala", "Upanga", "Barabara ya Ali Hassan Mwinyi", "Weka mapokezi", DeliveryOptions.OFFICE, "del_1", "Musa Salum (DEMO)", PaymentMethods.MIXX, "TEST_VERIFIED", "TEST-MX-88120", OrderWorkflow.DELIVERED, "1x Nyanya Kreti, 2x Mayai Trei", 57000, 4500, 4275, 61500, createdAt = now - 4 * DAY),
        OrderEntity("ord_3", "TMS-1003", "INSTANT", "cust_2", "Baraka Mwamba (DEMO)", "+255 713 220 302", "sell_3", "Meru Fresh Harvest", "Arusha", "Arusha Mjini", "Sekei", "Karibu na Hospitali ya AICC", "Asubuhi mapema", DeliveryOptions.HOME, "del_2", "Daniel Lema (DEMO)", PaymentMethods.AIRTEL, "TEST_VERIFIED", "TEST-AM-77314", OrderWorkflow.ASSIGNED, "10x Vitunguu Maji, 5x Karoti", 41000, 5000, 3075, 46000, createdAt = now - 1 * DAY),
        OrderEntity("ord_4", "TMS-1004", "SEASONAL", "cust_3", "Neema Kikwete (DEMO)", "+255 784 330 403", "sell_4", "Iringa Agro Hub", "Mwanza", "Nyamagana", "Pamba", "Ghala la Pamba Soko Kuu", "Usafiri wa lori", DeliveryOptions.HARVEST, "", "", PaymentMethods.BANK, "TEST_VERIFIED", "TEST-BK-66421", OrderWorkflow.PAYMENT_VERIFIED, "5x Mahindi Gunia (100kg)", 460000, 35000, 34500, 495000, createdAt = now - 6 * DAY),
        OrderEntity("ord_5", "TMS-1005", "INSTANT", "cust_4", "Josephat Mushi (DEMO)", "+255 765 440 504", "sell_4", "Iringa Agro Hub", "Dodoma", "Dodoma Mjini", "Makulu", "Chuo Kikuu Block B", "Pitia kituo cha kuchukulia", DeliveryOptions.PICKUP, "", "", PaymentMethods.MPESA, "TEST_VERIFIED", "TEST-MP-55910", OrderWorkflow.COMPLETED, "8x Maharage Mekundu, 4x Ulezi", 40800, 0, 3060, 40800, createdAt = now - 8 * DAY),
        OrderEntity("ord_6", "TMS-1006", "INSTANT", "cust_5", "Halima Hassan (DEMO)", "+255 688 550 605", "sell_5", "Singida Honey & Oil", "Zanzibar", "Mjini Magharibi", "Stone Town", "Kenyatta Road", "Funga vizuri chupa", DeliveryOptions.HOME, "", "", PaymentMethods.TIGO, "TEST_PENDING", "TEST-TP-44812", OrderWorkflow.RECEIVED, "2x Asali Singida, 3x Mafuta ya Alizeti", 58500, 5000, 4388, 63500, createdAt = now - 6 * HOUR),
        OrderEntity("ord_7", "TMS-1007", "SUBSCRIPTION", "cust_1", "Amina Juma (DEMO)", "+255 754 110 201", "sell_1", "Shamba la Kijani", "Dar es Salaam", "Kinondoni", "Mikocheni B", "Kwa Nyerere Road", "Kila Jumamosi asubuhi", DeliveryOptions.HOME, "del_1", "Musa Salum (DEMO)", PaymentMethods.MPESA, "TEST_VERIFIED", "TEST-MP-33720", OrderWorkflow.PREPARED, "Kikapu cha Wiki: Mboga + Mayai + Nyanya", 42000, 5000, 3150, 47000, createdAt = now - 3 * DAY),
        OrderEntity("ord_8", "TMS-1008", "INSTANT", "cust_2", "Baraka Mwamba (DEMO)", "+255 713 220 302", "sell_4", "Iringa Agro Hub", "Arusha", "Meru", "Usa River", "Mtaa wa Maji ya Chai", "Jumla ya hoteli", DeliveryOptions.WHOLESALE, "del_2", "Daniel Lema (DEMO)", PaymentMethods.BANK, "TEST_VERIFIED", "TEST-BK-22633", OrderWorkflow.COMPLETED, "20x Parachichi Hass, 15x Viazi", 117000, 18000, 8775, 135000, createdAt = now - 10 * DAY),
        OrderEntity("ord_9", "TMS-1009", "INSTANT", "cust_3", "Neema Kikwete (DEMO)", "+255 784 330 403", "sell_2", "Kyela Rice Growers", "Mwanza", "Ilemela", "Kirumba", "Karibu na Soko la Samaki", "Piga simu dakika 15 kabla", DeliveryOptions.HOME, "", "", PaymentMethods.MIXX, "TEST_VERIFIED", "TEST-MX-11544", OrderWorkflow.SELLER_CONFIRMED, "10x Mchele wa Kyela Grade 1", 34000, 5000, 2550, 39000, createdAt = now - 14 * HOUR),
        OrderEntity("ord_10", "TMS-1010", "INSTANT", "cust_4", "Josephat Mushi (DEMO)", "+255 765 440 504", "sell_3", "Meru Fresh Harvest", "Dodoma", "Dodoma Mjini", "Kisasa", "Nyumba 8, Kitalu C", "Ofisi ya familia", DeliveryOptions.HOME, "", "", PaymentMethods.AIRTEL, "TEST_VERIFIED", "TEST-AM-10455", OrderWorkflow.COMPLETED, "6x Maziwa Freshi, 4x Karoti, 2x Hoho", 33800, 5000, 2535, 38800, createdAt = now - 12 * DAY),
    )

    val subscriptions = listOf(
        SubscriptionEntity("sub_1", "cust_1", "Amina Juma (DEMO)", "Kikapu cha Familia (Wiki)", "Mchicha 4 fungu, Nyanya 3kg, Mayai 1 trei, Vitunguu 2kg", "WEEKLY", "2027-01-02", "Dar es Salaam", 38000, PaymentMethods.MPESA, "ACTIVE", "TEST-SUB-801", createdAt = now - 14 * DAY),
        SubscriptionEntity("sub_2", "cust_1", "Amina Juma (DEMO)", "Nafaka za Mwezi", "Mchele Kyela 10kg, Maharage 5kg, Sembe 10kg", "MONTHLY", "2027-01-15", "Dar es Salaam", 67000, PaymentMethods.MIXX, "ACTIVE", "TEST-SUB-802", createdAt = now - 30 * DAY),
        SubscriptionEntity("sub_3", "cust_2", "Baraka Mwamba (DEMO)", "Maziwa na Matunda", "Maziwa 6L, Parachichi 3kg, Maembe 3kg", "WEEKLY", "2027-01-04", "Arusha", 37200, PaymentMethods.AIRTEL, "PAUSED", "TEST-SUB-803", createdAt = now - 21 * DAY),
    )

    val seasonalOrders = listOf(
        SeasonalOrderEntity("sea_1", "MSV-2027-01", "cust_1", "Amina Juma (DEMO)", "sell_2", "Kyela Rice Growers", "Mpunga / Mchele wa Kyela", "Mbeya", "500 kg (Magunia 5)", "2027-06-15", 1_550_000L, 465_000L, "DEPOSIT_30", "DEPOSIT_TEST_PAID", createdAt = now - 10 * DAY),
        SeasonalOrderEntity("sea_2", "MSV-2027-02", "cust_3", "Neema Kikwete (DEMO)", "sell_4", "Iringa Agro Hub", "Mahindi Makavu", "Iringa", "Tani 2", "2027-07-20", 1_760_000L, 1_760_000L, "FULL", "HARVESTING", createdAt = now - 18 * DAY),
        SeasonalOrderEntity("sea_3", "MSV-2027-03", "cust_2", "Baraka Mwamba (DEMO)", "sell_4", "Iringa Agro Hub", "Maharage Mekundu", "Iringa", "300 kg (Magunia 3)", "2027-06-30", 870_000L, 261_000L, "DEPOSIT_30", "CONTRACT_PENDING", createdAt = now - 4 * DAY),
    )

    val reviews = listOf(
        ReviewEntity("rev_1", "p_1", "Amina Juma", 5, "Mchele wa Kyela unanukia vizuri sana na hauna mawe!", now - 5 * DAY),
        ReviewEntity("rev_2", "p_2", "Baraka Mwamba", 5, "Nyanya zimefika zikiwa freshi kabisa bila kupasuka.", now - 3 * DAY),
        ReviewEntity("rev_3", "p_3", "Josephat Mushi", 4, "Maharage yanaiva haraka na bei ni nzuri sana.", now - 7 * DAY),
        ReviewEntity("rev_4", "p_8", "Halima Hassan", 5, "Asali ya Singida ni halisi, nitaiagiza tena.", now - 2 * DAY),
    )

    val tickets = listOf(
        SupportTicketEntity("tkt_1", "cust_1", "Amina Juma (DEMO)", "Muda wa kufikisha oda TMS-1001", "Je, dereva atafika kabla ya saa 10 jioni?", "OPEN", now - 4 * HOUR),
        SupportTicketEntity("tkt_2", "sell_5", "Singida Honey & Oil (DEMO)", "Idhini ya akaunti ya muuzaji", "Nimetuma taarifa za biashara, naomba idhini ya kuuza.", "OPEN", now - 1 * DAY),
        SupportTicketEntity("tkt_3", "cust_2", "Baraka Mwamba (DEMO)", "Kusitisha mpango wa wiki", "Nimesitisha mpango wa maziwa kwa muda wa wiki moja.", "RESOLVED", now - 6 * DAY),
    )

    val notifications = listOf(
        NotificationEntity("ntf_1", "Ofa ya Msimu!", "Seasonal Offer!", "Punguzo la 13% kwa Mchele wa Kyela na Mahindi ya Gunia wiki hii.", "Save 13% on Kyela Rice and Bulk Maize sacks this week.", false, now - 3 * HOUR),
        NotificationEntity("ntf_2", "Oda TMS-1001 iko njiani", "Order TMS-1001 in transit", "Musa Salum (DEMO) amechukua mzigo wako Dar es Salaam.", "Musa Salum (DEMO) has picked up your delivery in Dar es Salaam.", false, now - 8 * HOUR),
        NotificationEntity("ntf_3", "Hali ya Demo", "Demo Mode Active", "Data zote zinahifadhiwa kwenye simu (Room SQLite). Hakuna malipo halisi.", "All data is stored locally in Room SQLite. No real payments are processed.", true, now - 1 * DAY),
    )

    val withdrawals = listOf(
        WithdrawalRequestEntity("wd_1", "sell_2", "Kyela Rice Growers (DEMO)", 450_000L, PaymentMethods.MPESA, "+255 714 602 002", "PENDING", now - 1 * DAY),
        WithdrawalRequestEntity("wd_2", "sell_1", "Shamba la Kijani (DEMO)", 280_000L, PaymentMethods.BANK, "CRDB 0152XXXX99", "APPROVED", now - 5 * DAY),
    )
}
