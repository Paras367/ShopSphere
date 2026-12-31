package com.example.data.sample

import com.example.R
import com.example.model.Address
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductReview
import com.example.model.ProductSectionTag
import com.example.model.PromoBanner

object SampleCatalogData {

  val deliveryLocations: List<String> =
    listOf(
      "Bengaluru 560001",
      "Mumbai 400001",
      "New Delhi 110001",
      "Hyderabad 500081",
      "Pune 411001",
      "Chennai 600001",
    )

  val promoBanners: List<PromoBanner> =
    listOf(
      PromoBanner(
        id = "banner_tech",
        title = "Next-Gen Audio & Wearables",
        subtitle = "Up to 35% off Studio ANC Headphones & Smartwatches",
        badge = "TECH DROP",
        targetCategory = ProductCategory.ELECTRONICS,
        imageRes = R.drawable.img_banner_tech_1795888052081,
      ),
      PromoBanner(
        id = "banner_fashion",
        title = "Minimalist Capsule Edit",
        subtitle = "Tailored essentials, leather bags & everyday sneakers",
        badge = "NEW SEASON",
        targetCategory = ProductCategory.FASHION,
        imageRes = R.drawable.img_banner_fashion_1795888051733,
      ),
      PromoBanner(
        id = "banner_home",
        title = "Elevate Your Living Space",
        subtitle = "Brewing gear, warm lighting & Scandinavian stoneware",
        badge = "HOME STUDIO",
        targetCategory = ProductCategory.HOME_KITCHEN,
        imageRes = R.drawable.img_banner_home_1795888053447,
      ),
    )

  val defaultAddresses: List<Address> =
    listOf(
      Address(
        id = "addr_1",
        fullName = "Aarav Sharma",
        phone = "+91 98765 43210",
        street = "42 Indiranagar 100 Feet Road, HAL 2nd Stage",
        city = "Bengaluru",
        state = "Karnataka",
        postalCode = "560038",
        label = "Home",
        isDefault = true,
      ),
      Address(
        id = "addr_2",
        fullName = "Aarav Sharma",
        phone = "+91 98765 43210",
        street = "Level 8, Prestige Trade Tower, Palace Road",
        city = "Bengaluru",
        state = "Karnataka",
        postalCode = "560001",
        label = "Work",
        isDefault = false,
      ),
    )

  private fun sampleReviews(productLabel: String): List<ProductReview> =
    listOf(
      ProductReview(
        id = "rev_1",
        authorName = "Rohan Mehta",
        rating = 5.0,
        comment = "Exceptional build quality on this $productLabel. Packaging and finish feel genuinely premium.",
        dateLabel = "2 days ago",
      ),
      ProductReview(
        id = "rev_2",
        authorName = "Ananya Verma",
        rating = 4.5,
        comment = "Exactly as pictured. Comfortable for daily use and arrived right on schedule.",
        dateLabel = "1 week ago",
      ),
      ProductReview(
        id = "rev_3",
        authorName = "Kabir Nair",
        rating = 4.0,
        comment = "Great value during the offer. Clean design and solid attention to detail.",
        dateLabel = "2 weeks ago",
      ),
    )

  val products: List<Product> =
    listOf(
      // --- ELECTRONICS (4) ---
      Product(
        id = "elec_01",
        name = "Aether ANC Pro Wireless Headphones",
        brand = "Aether Audio",
        description =
          "Hybrid active noise cancelling over-ear headphones with 40mm custom planar drivers, spatial audio calibration, and 45-hour USB-C fast-charge battery.",
        currentPrice = 8999,
        originalPrice = 12999,
        discountPercent = 31,
        rating = 4.8,
        reviewCount = 1240,
        category = ProductCategory.ELECTRONICS,
        imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1583394838336-acd977736f90?auto=format&fit=crop&w=800&q=80",
          ),
        inStock = true,
        stockCount = 24,
        availableColors = listOf("Midnight Navy", "Matte Black", "Silver Mist"),
        availableSizes = emptyList(),
        deliveryInfo = "Free express delivery by Tomorrow",
        specifications =
          mapOf(
            "Driver Size" to "40mm Dynamic Planar",
            "Battery Life" to "45 hrs (ANC On)",
            "Connectivity" to "Bluetooth 5.4 + Multipoint",
            "Weight" to "252 g",
          ),
        reviews = sampleReviews("headphones"),
        tags = setOf(ProductSectionTag.TRENDING, ProductSectionTag.BEST_SELLER),
        popularityScore = 98,
      ),
      Product(
        id = "elec_02",
        name = "PulseWatch Series S Smartwatch",
        brand = "ChronoTech",
        description =
          "AMOLED sapphire-glass fitness and wellness watch featuring dual-frequency GPS, ECG heart tracking, 7-day battery, and 5ATM swim resistance.",
        currentPrice = 14999,
        originalPrice = 19999,
        discountPercent = 25,
        rating = 4.7,
        reviewCount = 860,
        category = ProductCategory.ELECTRONICS,
        imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1546868871-7041f2a55e12?auto=format&fit=crop&w=800&q=80",
          ),
        inStock = true,
        stockCount = 15,
        availableColors = listOf("Graphite", "Deep Navy", "Titanium"),
        availableSizes = listOf("41mm", "45mm"),
        deliveryInfo = "Free express delivery in 1–2 days",
        specifications =
          mapOf(
            "Display" to "1.43\" LTPO AMOLED (1200 nits)",
            "Water Rating" to "5ATM / IP68",
            "Sensors" to "ECG, SpO2, Skin Temp, Dual GPS",
            "Battery" to "Up to 7 days",
          ),
        reviews = sampleReviews("smartwatch"),
        tags = setOf(ProductSectionTag.TRENDING, ProductSectionTag.RECOMMENDED),
        popularityScore = 95,
      ),
      Product(
        id = "elec_03",
        name = "KeyCraft 75% Tactile Mechanical Keyboard",
        brand = "KeyCraft",
        description =
          "Gasket-mounted aluminum wireless mechanical keyboard with hot-swappable tactile switches, PBT keycaps, and tri-mode Bluetooth/2.4GHz/USB-C connectivity.",
        currentPrice = 5499,
        originalPrice = 7999,
        discountPercent = 31,
        rating = 4.9,
        reviewCount = 532,
        category = ProductCategory.ELECTRONICS,
        imageUrl = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 19,
        availableColors = listOf("Slate Blue", "Chalk White"),
        availableSizes = emptyList(),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Layout" to "75% Compact (84 Keys)",
            "Switches" to "Hot-swappable Tactile Brown",
            "Frame" to "CNC Anodized Aluminum",
            "Battery" to "4000 mAh",
          ),
        reviews = sampleReviews("keyboard"),
        tags = setOf(ProductSectionTag.RECOMMENDED, ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 90,
      ),
      Product(
        id = "elec_04",
        name = "SonicSphere 360 Portable Bluetooth Speaker",
        brand = "Aether Audio",
        description =
          "360-degree omnidirectional acoustic speaker wrapped in acoustic weave fabric with IP67 waterproofing and 18-hour playtime.",
        currentPrice = 3999,
        originalPrice = 5999,
        discountPercent = 33,
        rating = 4.5,
        reviewCount = 410,
        category = ProductCategory.ELECTRONICS,
        imageUrl = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 34,
        availableColors = listOf("Cobalt", "Charcoal", "Sand"),
        availableSizes = emptyList(),
        deliveryInfo = "Free delivery by Tomorrow",
        specifications =
          mapOf(
            "Output" to "30W RMS Dual Passive Radiators",
            "Protection" to "IP67 Dust & Waterproof",
            "Charging" to "USB-C Fast Charge",
          ),
        reviews = sampleReviews("speaker"),
        tags = setOf(ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 82,
      ),

      // --- FASHION (4) ---
      Product(
        id = "fash_01",
        name = "Nordic Merino Wool Crewneck Sweater",
        brand = "Verve Studio",
        description =
          "Ultra-soft 100% extra-fine Australian Merino wool knit designed for breathable warmth, clean layering, and pill-resistant durability.",
        currentPrice = 2799,
        originalPrice = 4299,
        discountPercent = 35,
        rating = 4.7,
        reviewCount = 389,
        category = ProductCategory.FASHION,
        imageUrl = "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1576566588028-4147f3842f27?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 28,
        availableColors = listOf("Navy", "Oatmeal", "Charcoal"),
        availableSizes = listOf("S", "M", "L", "XL"),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Material" to "100% Extra-Fine Merino Wool",
            "Fit" to "Tailored Regular",
            "Care" to "Cold Wool Wash",
          ),
        reviews = sampleReviews("sweater"),
        tags = setOf(ProductSectionTag.TRENDING, ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 88,
      ),
      Product(
        id = "fash_02",
        name = "Structured Linen Relaxed Overshirt",
        brand = "Kora Apparel",
        description =
          "Breathable European flax linen overshirt with hidden placket buttons, crisp collar structure, and dual utility chest pockets.",
        currentPrice = 2199,
        originalPrice = 2999,
        discountPercent = 27,
        rating = 4.6,
        reviewCount = 275,
        category = ProductCategory.FASHION,
        imageUrl = "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 40,
        availableColors = listOf("Crisp White", "Sky Blue", "Olive"),
        availableSizes = listOf("S", "M", "L", "XL"),
        deliveryInfo = "Free delivery in 2–3 days",
        specifications =
          mapOf(
            "Fabric" to "100% European Flax Linen",
            "Weight" to "195 GSM Midweight",
            "Fit" to "Relaxed Modern",
          ),
        reviews = sampleReviews("linen overshirt"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 80,
      ),
      Product(
        id = "fash_03",
        name = "Apex Water-Repellent Trench Coat",
        brand = "Verve Studio",
        description =
          "Sleek all-weather minimalist coat crafted with PFC-free water-repellent organic cotton twill and breathable satin lining.",
        currentPrice = 5499,
        originalPrice = 7499,
        discountPercent = 27,
        rating = 4.8,
        reviewCount = 198,
        category = ProductCategory.FASHION,
        imageUrl = "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 12,
        availableColors = listOf("Stone Beige", "Deep Navy"),
        availableSizes = listOf("S", "M", "L", "XL"),
        deliveryInfo = "Free express delivery by Tomorrow",
        specifications =
          mapOf(
            "Shell" to "Organic Cotton Twill (Water-Repellent)",
            "Lining" to "Breathable Viscose Blend",
            "Closure" to "Concealed Horn Buttons",
          ),
        reviews = sampleReviews("trench coat"),
        tags = setOf(ProductSectionTag.BEST_SELLER),
        popularityScore = 86,
      ),
      Product(
        id = "fash_04",
        name = "Heavyweight Supima Cotton Tee (2-Pack)",
        brand = "Kora Apparel",
        description =
          "260 GSM Supima interlock cotton t-shirts engineered for zero shrinkage, clean drape, and lasting collar structure.",
        currentPrice = 1499,
        originalPrice = 1999,
        discountPercent = 25,
        rating = 4.5,
        reviewCount = 910,
        category = ProductCategory.FASHION,
        imageUrl = "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 65,
        availableColors = listOf("Black & White", "Navy & Grey"),
        availableSizes = listOf("S", "M", "L", "XL", "XXL"),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Fabric" to "100% Supima Cotton (260 GSM)",
            "Pack" to "Set of 2",
            "Neckline" to "Ribbed Crewneck",
          ),
        reviews = sampleReviews("cotton tee pack"),
        tags = setOf(ProductSectionTag.BEST_SELLER, ProductSectionTag.RECOMMENDED),
        popularityScore = 91,
      ),

      // --- SHOES (4) ---
      Product(
        id = "shoe_01",
        name = "Stratos CloudRun Marathon Sneakers",
        brand = "Stratos Athletics",
        description =
          "Responsive nitrogen-infused foam midsole paired with engineered breathable mesh upper for effortless road miles and all-day walking.",
        currentPrice = 4999,
        originalPrice = 6999,
        discountPercent = 29,
        rating = 4.8,
        reviewCount = 1120,
        category = ProductCategory.SHOES,
        imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80",
            "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=800&q=80",
          ),
        inStock = true,
        stockCount = 22,
        availableColors = listOf("Electric Blue", "Crimson Red", "Pure White"),
        availableSizes = listOf("UK 7", "UK 8", "UK 9", "UK 10", "UK 11"),
        deliveryInfo = "Free express delivery by Tomorrow",
        specifications =
          mapOf(
            "Drop" to "8 mm",
            "Weight" to "235 g (UK 8)",
            "Outsole" to "High-Abrasion Carbon Rubber",
          ),
        reviews = sampleReviews("running shoes"),
        tags = setOf(ProductSectionTag.TRENDING, ProductSectionTag.BEST_SELLER),
        popularityScore = 97,
      ),
      Product(
        id = "shoe_02",
        name = "Milano Full-Grain Leather Court Trainers",
        brand = "Verve Studio",
        description =
          "Hand-stitched Italian Nappa leather low-top court sneakers with OrthoLite cushioned footbeds and minimalist cupsole profile.",
        currentPrice = 4299,
        originalPrice = 5999,
        discountPercent = 28,
        rating = 4.7,
        reviewCount = 485,
        category = ProductCategory.SHOES,
        imageUrl = "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 18,
        availableColors = listOf("Chalk White", "Sand Suede", "Navy"),
        availableSizes = listOf("UK 6", "UK 7", "UK 8", "UK 9", "UK 10"),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Upper" to "Full-Grain Italian Leather",
            "Insole" to "OrthoLite Memory Foam",
            "Construction" to "Sidewall Stitched Cupsole",
          ),
        reviews = sampleReviews("court trainers"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 89,
      ),
      Product(
        id = "shoe_03",
        name = "TerraTrail GTX All-Terrain Hiking Boots",
        brand = "Stratos Athletics",
        description =
          "Waterproof membrane trail boots equipped with Vibram Megagrip lugs and ankle-stabilizing heel cradle for wet mountain terrain.",
        currentPrice = 6799,
        originalPrice = 8999,
        discountPercent = 24,
        rating = 4.6,
        reviewCount = 214,
        category = ProductCategory.SHOES,
        imageUrl = "https://images.unsplash.com/photo-1520639888713-7851133b1ed0?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1520639888713-7851133b1ed0?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 9,
        availableColors = listOf("Earth Brown", "Slate Black"),
        availableSizes = listOf("UK 7", "UK 8", "UK 9", "UK 10"),
        deliveryInfo = "Free delivery in 3 days",
        specifications =
          mapOf(
            "Membrane" to "Waterproof Breathable",
            "Grip" to "5mm Multi-Directional Lugs",
            "Toe Cap" to "Reinforced TPU Guard",
          ),
        reviews = sampleReviews("hiking boots"),
        tags = setOf(ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 76,
      ),
      Product(
        id = "shoe_04",
        name = "AeroSlide Recovery Cushioned Loafers",
        brand = "Kora Apparel",
        description =
          "Featherweight sculpted EVA recovery slip-ons designed with arch support for post-workout and indoor lounging comfort.",
        currentPrice = 1299,
        originalPrice = 1899,
        discountPercent = 32,
        rating = 4.4,
        reviewCount = 630,
        category = ProductCategory.SHOES,
        imageUrl = "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = false,
        stockCount = 0,
        availableColors = listOf("Cloud Grey", "Navy"),
        availableSizes = listOf("UK 7", "UK 8", "UK 9"),
        deliveryInfo = "Restocking soon — notify available",
        specifications =
          mapOf(
            "Material" to "Dual-Density Bio-EVA",
            "Weight" to "140 g",
            "Washable" to "Yes",
          ),
        reviews = sampleReviews("recovery slides"),
        tags = setOf(ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 71,
      ),

      // --- BEAUTY (4) ---
      Product(
        id = "beau_01",
        name = "Lumiere Vitamin C 15% + Ferulic Glow Serum",
        brand = "Botanica Lab",
        description =
          "Clinically stabilized L-Ascorbic Acid brightening serum with Ferulic Acid and Vitamin E to visibly reduce dark spots and boost radiance.",
        currentPrice = 1299,
        originalPrice = 1799,
        discountPercent = 28,
        rating = 4.8,
        reviewCount = 1540,
        category = ProductCategory.BEAUTY,
        imageUrl = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 50,
        availableColors = listOf("30ml Amber Dropper"),
        availableSizes = listOf("30 ml", "50 ml"),
        deliveryInfo = "Free delivery by Tomorrow",
        specifications =
          mapOf(
            "Key Actives" to "15% L-Ascorbic Acid, 0.5% Ferulic",
            "Skin Type" to "All Skin Types",
            "Formulation" to "Fragrance-Free & Vegan",
          ),
        reviews = sampleReviews("vitamin C serum"),
        tags = setOf(ProductSectionTag.BEST_SELLER, ProductSectionTag.TRENDING),
        popularityScore = 96,
      ),
      Product(
        id = "beau_02",
        name = "HydraBarrier Ceramide Gel-Cream Moisturizer",
        brand = "Botanica Lab",
        description =
          "Weightless 5-ceramide and hyaluronic acid barrier repair cream that locks in 72-hour hydration without clogging pores.",
        currentPrice = 949,
        originalPrice = 1299,
        discountPercent = 27,
        rating = 4.7,
        reviewCount = 870,
        category = ProductCategory.BEAUTY,
        imageUrl = "https://images.unsplash.com/photo-1556228720-195a672e8a03?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1556228720-195a672e8a03?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 42,
        availableColors = listOf("50ml Jar"),
        availableSizes = listOf("50 ml", "100 ml"),
        deliveryInfo = "Delivery in 2 days (Free over ₹999)",
        specifications =
          mapOf(
            "Key Actives" to "Ceramides NP/AP/EOP, Multi-HA",
            "Finish" to "Dewy Non-Greasy",
            "Dermatologist Tested" to "Yes",
          ),
        reviews = sampleReviews("moisturizer"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 87,
      ),
      Product(
        id = "beau_03",
        name = "Noir Oud & Bergamot Eau de Parfum",
        brand = "Maison Aura",
        description =
          "Long-lasting artisanal Eau de Parfum blending crisp Calabrian bergamot, smoked cedarwood, and warm amber musk.",
        currentPrice = 3499,
        originalPrice = 4999,
        discountPercent = 30,
        rating = 4.9,
        reviewCount = 312,
        category = ProductCategory.BEAUTY,
        imageUrl = "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1541643600914-78b084683601?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 14,
        availableColors = listOf("100ml Glass Flacon"),
        availableSizes = listOf("50 ml", "100 ml"),
        deliveryInfo = "Free express delivery by Tomorrow",
        specifications =
          mapOf(
            "Concentration" to "Eau de Parfum (22% Oil)",
            "Top Notes" to "Calabrian Bergamot, Cardamom",
            "Base Notes" to "Oud Wood, White Amber",
          ),
        reviews = sampleReviews("perfume"),
        tags = setOf(ProductSectionTag.TRENDING, ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 90,
      ),
      Product(
        id = "beau_04",
        name = "SunShield Invisible SPF 50+ PA++++ Fluid",
        brand = "Botanica Lab",
        description =
          "Zero white-cast broad-spectrum sunscreen fluid enriched with niacinamide and centella asiatica for humid weather comfort.",
        currentPrice = 699,
        originalPrice = 899,
        discountPercent = 22,
        rating = 4.6,
        reviewCount = 1090,
        category = ProductCategory.BEAUTY,
        imageUrl = "https://images.unsplash.com/photo-1571781926291-c477ebfd024b?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1571781926291-c477ebfd024b?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 80,
        availableColors = listOf("Invisible Finish"),
        availableSizes = listOf("50 g"),
        deliveryInfo = "Delivery in 2 days (Free over ₹999)",
        specifications =
          mapOf(
            "Protection" to "SPF 50+ PA++++ UVA/UVB",
            "Texture" to "Water-Light Milk",
            "White Cast" to "Zero",
          ),
        reviews = sampleReviews("sunscreen"),
        tags = setOf(ProductSectionTag.BEST_SELLER),
        popularityScore = 92,
      ),

      // --- HOME & KITCHEN (4) ---
      Product(
        id = "home_01",
        name = "BaristaCraft Matte Espresso & Pour-Over Kettle",
        brand = "NordicHome",
        description =
          "Precision gooseneck electric kettle with degree-by-degree PID temperature control, built-in brew stopwatch, and matte walnut accent handle.",
        currentPrice = 4499,
        originalPrice = 6299,
        discountPercent = 29,
        rating = 4.8,
        reviewCount = 460,
        category = ProductCategory.HOME_KITCHEN,
        imageUrl = "https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 16,
        availableColors = listOf("Matte Black", "Stone White"),
        availableSizes = listOf("900 ml"),
        deliveryInfo = "Free delivery by Tomorrow",
        specifications =
          mapOf(
            "Capacity" to "0.9 Liters (304 Stainless Steel)",
            "Power" to "1200W Quick Heat",
            "Temp Range" to "40°C – 100°C PID Control",
          ),
        reviews = sampleReviews("pour-over kettle"),
        tags = setOf(ProductSectionTag.TRENDING, ProductSectionTag.RECOMMENDED),
        popularityScore = 91,
      ),
      Product(
        id = "home_02",
        name = "Halo Architectural LED Desk Lamp",
        brand = "NordicHome",
        description =
          "Minimalist anodized aluminum task lamp featuring stepless dimming, 3 color temperature modes, and integrated Qi wireless charging base.",
        currentPrice = 2899,
        originalPrice = 3999,
        discountPercent = 28,
        rating = 4.7,
        reviewCount = 340,
        category = ProductCategory.HOME_KITCHEN,
        imageUrl = "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 27,
        availableColors = listOf("Charcoal", "Brushed Silver"),
        availableSizes = emptyList(),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "CRI Rating" to "95+ True Color",
            "Charging Pad" to "15W Qi Wireless",
            "Color Temp" to "2700K – 5000K",
          ),
        reviews = sampleReviews("desk lamp"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 84,
      ),
      Product(
        id = "home_03",
        name = "Kyoto Speckled Ceramic Dinnerware Set (12-Piece)",
        brand = "Clay & Co.",
        description =
          "Hand-glazed stoneware plates, pasta bowls, and mugs fired at high temperature for chip-resistant everyday dining.",
        currentPrice = 3299,
        originalPrice = 4999,
        discountPercent = 34,
        rating = 4.6,
        reviewCount = 290,
        category = ProductCategory.HOME_KITCHEN,
        imageUrl = "https://images.unsplash.com/photo-1610701596007-11502861dcfa?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1610701596007-11502861dcfa?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 11,
        availableColors = listOf("Warm Sand", "Mist Grey"),
        availableSizes = listOf("12-Piece Set"),
        deliveryInfo = "Free insured delivery in 2–3 days",
        specifications =
          mapOf(
            "Material" to "Kiln-Fired Stoneware",
            "Dishwasher & Microwave" to "Safe",
            "Includes" to "4 Dinner Plates, 4 Bowls, 4 Mugs",
          ),
        reviews = sampleReviews("ceramic dinnerware"),
        tags = setOf(ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 81,
      ),
      Product(
        id = "home_04",
        name = "PureAir HEPA-13 Smart Room Purifier",
        brand = "NordicHome",
        description =
          "Whisper-quiet 360-degree air purifier capturing 99.97% of dust, pollen, and allergens with real-time PM2.5 air quality ring.",
        currentPrice = 7999,
        originalPrice = 10999,
        discountPercent = 27,
        rating = 4.8,
        reviewCount = 615,
        category = ProductCategory.HOME_KITCHEN,
        imageUrl = "https://images.unsplash.com/photo-1585771724684-38269d6639fd?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1585771724684-38269d6639fd?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 13,
        availableColors = listOf("Glacier White"),
        availableSizes = listOf("Up to 450 sq.ft"),
        deliveryInfo = "Free delivery by Tomorrow",
        specifications =
          mapOf(
            "CADR" to "320 m³/h",
            "Filter" to "True HEPA H13 + Activated Carbon",
            "Noise Level" to "21 dB Sleep Mode",
          ),
        reviews = sampleReviews("air purifier"),
        tags = setOf(ProductSectionTag.BEST_SELLER),
        popularityScore = 89,
      ),

      // --- SPORTS (4) ---
      Product(
        id = "sprt_01",
        name = "AlignPro 6mm Natural Cork & Rubber Yoga Mat",
        brand = "ZenFlow",
        description =
          "High-density natural tree rubber base topped with antimicrobial cork grip surface that improves traction as you warm up.",
        currentPrice = 2499,
        originalPrice = 3499,
        discountPercent = 29,
        rating = 4.8,
        reviewCount = 520,
        category = ProductCategory.SPORTS,
        imageUrl = "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1601925260368-ae2f83cf8b7f?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 30,
        availableColors = listOf("Natural Cork", "Deep Navy"),
        availableSizes = listOf("183 x 66 cm"),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Thickness" to "6 mm Joint Cushion",
            "Material" to "FSC Cork + Natural Rubber",
            "Strap Included" to "Yes (Cotton Carry Sling)",
          ),
        reviews = sampleReviews("yoga mat"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 85,
      ),
      Product(
        id = "sprt_02",
        name = "HydroPeak Insulated Vacuum Flask (1L)",
        brand = "Stratos Athletics",
        description =
          "Double-wall copper-lined stainless steel bottle that keeps water ice-cold for 24 hours or coffee piping hot for 12 hours.",
        currentPrice = 1199,
        originalPrice = 1699,
        discountPercent = 29,
        rating = 4.7,
        reviewCount = 1380,
        category = ProductCategory.SPORTS,
        imageUrl = "https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 75,
        availableColors = listOf("Deep Navy", "Electric Blue", "Matte Black"),
        availableSizes = listOf("750 ml", "1000 ml"),
        deliveryInfo = "Free delivery by Tomorrow",
        specifications =
          mapOf(
            "Steel Grade" to "18/8 Food-Grade Stainless",
            "Insulation" to "24h Cold / 12h Hot",
            "BPA Free" to "100% Yes",
          ),
        reviews = sampleReviews("vacuum flask"),
        tags = setOf(ProductSectionTag.BEST_SELLER, ProductSectionTag.TRENDING),
        popularityScore = 94,
      ),
      Product(
        id = "sprt_03",
        name = "IronCore Adjustable Cast Dumbbell Pair (20 kg)",
        brand = "IronCore",
        description =
          "Space-saving quick-lock dumbbell set with knurled chrome grip handles and rubber-coated anti-roll plates for home strength training.",
        currentPrice = 4799,
        originalPrice = 6999,
        discountPercent = 31,
        rating = 4.6,
        reviewCount = 340,
        category = ProductCategory.SPORTS,
        imageUrl = "https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 8,
        availableColors = listOf("Matte Black"),
        availableSizes = listOf("20 kg Set"),
        deliveryInfo = "Free doorstep heavy delivery in 3 days",
        specifications =
          mapOf(
            "Total Weight" to "20 kg (2 x 10 kg)",
            "Grip" to "Anti-Slip Knurled Steel",
            "Locking" to "Dual Spinlock Collars",
          ),
        reviews = sampleReviews("dumbbell set"),
        tags = setOf(ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 79,
      ),
      Product(
        id = "sprt_04",
        name = "CarbonLite Pro Badminton Racket",
        brand = "Stratos Athletics",
        description =
          "High-modulus graphite isometric frame weighing just 82g for rapid net play, crisp smash repulsion, and minimal vibration.",
        currentPrice = 2699,
        originalPrice = 3799,
        discountPercent = 29,
        rating = 4.5,
        reviewCount = 264,
        category = ProductCategory.SPORTS,
        imageUrl = "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 21,
        availableColors = listOf("Electric Blue", "Neon Lime"),
        availableSizes = listOf("4U G5 (82g)"),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Frame" to "Japanese HM Carbon Graphite",
            "Max Tension" to "30 lbs",
            "Balance" to "Even Balance",
          ),
        reviews = sampleReviews("badminton racket"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 77,
      ),

      // --- ACCESSORIES (4) ---
      Product(
        id = "acc_01",
        name = "Nomad Tech Commuter Backpack 22L",
        brand = "Nomad Gear",
        description =
          "Weatherproof 1680D ballistic nylon everyday backpack with suspended 16-inch laptop vault, luggage pass-through, and quick-access RFID pocket.",
        currentPrice = 3799,
        originalPrice = 5299,
        discountPercent = 28,
        rating = 4.9,
        reviewCount = 740,
        category = ProductCategory.ACCESSORIES,
        imageUrl = "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 26,
        availableColors = listOf("Deep Navy", "Charcoal"),
        availableSizes = listOf("22L"),
        deliveryInfo = "Free express delivery by Tomorrow",
        specifications =
          mapOf(
            "Capacity" to "22 Liters",
            "Laptop Fit" to "Up to 16\"",
            "Zippers" to "YKK AquaGuard",
          ),
        reviews = sampleReviews("commuter backpack"),
        tags = setOf(ProductSectionTag.TRENDING, ProductSectionTag.BEST_SELLER),
        popularityScore = 95,
      ),
      Product(
        id = "acc_02",
        name = "Riviera Polarized Acetate Sunglasses",
        brand = "Verve Studio",
        description =
          "Hand-polished Mazzucchelli bio-acetate frames fitted with UV400 polarized CR-39 lenses to cut road and water glare.",
        currentPrice = 1999,
        originalPrice = 2999,
        discountPercent = 33,
        rating = 4.6,
        reviewCount = 315,
        category = ProductCategory.ACCESSORIES,
        imageUrl = "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1572635196237-14b3f281503f?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 38,
        availableColors = listOf("Tortoise Shell", "Jet Black"),
        availableSizes = listOf("Standard Fit"),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Lens" to "Polarized UV400 Anti-Reflective",
            "Frame" to "Hand-Finished Bio-Acetate",
            "Case" to "Collapsible Vegan Leather Case",
          ),
        reviews = sampleReviews("sunglasses"),
        tags = setOf(ProductSectionTag.SPECIAL_DISCOUNT),
        popularityScore = 83,
      ),
      Product(
        id = "acc_03",
        name = "Sienna Minimalist Leather Crossbody Bag",
        brand = "Kora Apparel",
        description =
          "Supple pebbled full-grain leather crossbody featuring brushed brass hardware, magnetic flap closure, and adjustable strap.",
        currentPrice = 3499,
        originalPrice = 4799,
        discountPercent = 27,
        rating = 4.8,
        reviewCount = 248,
        category = ProductCategory.ACCESSORIES,
        imageUrl = "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 17,
        availableColors = listOf("Taupe", "Espresso", "Black"),
        availableSizes = emptyList(),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Material" to "Pebbled Full-Grain Leather",
            "Dimensions" to "23 x 16 x 7 cm",
            "Pockets" to "2 Main + 1 Zippered Interior",
          ),
        reviews = sampleReviews("crossbody bag"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 88,
      ),
      Product(
        id = "acc_04",
        name = "SlimVault RFID MagSafe Leather Wallet",
        brand = "Nomad Gear",
        description =
          "Ultra-slim vegetable-tanned leather cardholder with integrated RFID shielding and quick-pull tab for up to 6 cards.",
        currentPrice = 1199,
        originalPrice = 1699,
        discountPercent = 29,
        rating = 4.6,
        reviewCount = 490,
        category = ProductCategory.ACCESSORIES,
        imageUrl = "https://images.unsplash.com/photo-1627123424574-724758594e93?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1627123424574-724758594e93?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 45,
        availableColors = listOf("Saddle Tan", "Midnight Navy"),
        availableSizes = emptyList(),
        deliveryInfo = "Free delivery by Tomorrow",
        specifications =
          mapOf(
            "Capacity" to "6 Cards + Folded Bills",
            "Protection" to "13.56 MHz RFID Blocking",
            "Thickness" to "8 mm",
          ),
        reviews = sampleReviews("leather wallet"),
        tags = setOf(ProductSectionTag.BEST_SELLER),
        popularityScore = 84,
      ),

      // --- BOOKS (4) ---
      Product(
        id = "book_01",
        name = "Atomic Habits (Hardcover Collector Edition)",
        brand = "Penguin Business",
        description =
          "James Clear's acclaimed guide to building lasting tiny habits and breaking bad routines through practical behavioral systems.",
        currentPrice = 599,
        originalPrice = 899,
        discountPercent = 33,
        rating = 4.9,
        reviewCount = 4210,
        category = ProductCategory.BOOKS,
        imageUrl = "https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 90,
        availableColors = listOf("Hardcover"),
        availableSizes = emptyList(),
        deliveryInfo = "Delivery by Tomorrow (Free over ₹999)",
        specifications =
          mapOf(
            "Format" to "Hardcover (320 Pages)",
            "Language" to "English",
            "Publisher" to "Penguin Random House",
          ),
        reviews = sampleReviews("book"),
        tags = setOf(ProductSectionTag.BEST_SELLER, ProductSectionTag.RECOMMENDED),
        popularityScore = 99,
      ),
      Product(
        id = "book_02",
        name = "The Design of Everyday Things",
        brand = "MIT Press",
        description =
          "Don Norman's essential classic on human-centered design, intuitive interfaces, affordances, and thoughtful product engineering.",
        currentPrice = 749,
        originalPrice = 999,
        discountPercent = 25,
        rating = 4.8,
        reviewCount = 1650,
        category = ProductCategory.BOOKS,
        imageUrl = "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1512820790803-83ca734da794?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 44,
        availableColors = listOf("Revised Paperback"),
        availableSizes = emptyList(),
        deliveryInfo = "Delivery in 2 days (Free over ₹999)",
        specifications =
          mapOf(
            "Format" to "Revised & Expanded Paperback",
            "Pages" to "368 Pages",
            "Author" to "Don Norman",
          ),
        reviews = sampleReviews("design book"),
        tags = setOf(ProductSectionTag.RECOMMENDED),
        popularityScore = 87,
      ),
      Product(
        id = "book_03",
        name = "Clean Architecture: Craftsmanship Guide",
        brand = "Pearson Tech",
        description =
          "Practical software architecture patterns for building testable, maintainable, and scalable mobile and backend applications.",
        currentPrice = 1099,
        originalPrice = 1499,
        discountPercent = 27,
        rating = 4.7,
        reviewCount = 980,
        category = ProductCategory.BOOKS,
        imageUrl = "https://images.unsplash.com/photo-1532012197267-da84d127e765?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1532012197267-da84d127e765?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 31,
        availableColors = listOf("Paperback"),
        availableSizes = emptyList(),
        deliveryInfo = "Free delivery in 2 days",
        specifications =
          mapOf(
            "Format" to "Paperback (432 Pages)",
            "Topic" to "Software Architecture",
            "Language" to "English",
          ),
        reviews = sampleReviews("architecture book"),
        tags = setOf(ProductSectionTag.TRENDING),
        popularityScore = 85,
      ),
      Product(
        id = "book_04",
        name = "The Psychology of Money (Deluxe Edition)",
        brand = "Jaico Editions",
        description =
          "Timeless lessons on wealth, patience, risk, and long-term compounding told through 19 crisp short stories by Morgan Housel.",
        currentPrice = 449,
        originalPrice = 699,
        discountPercent = 36,
        rating = 4.8,
        reviewCount = 3120,
        category = ProductCategory.BOOKS,
        imageUrl = "https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=800&q=80",
        galleryUrls =
          listOf(
            "https://images.unsplash.com/photo-1495446815901-a7297e633e8d?auto=format&fit=crop&w=800&q=80"
          ),
        inStock = true,
        stockCount = 72,
        availableColors = listOf("Deluxe Flexibound"),
        availableSizes = emptyList(),
        deliveryInfo = "Delivery in 2 days (Free over ₹999)",
        specifications =
          mapOf(
            "Format" to "Deluxe Flexibound (256 Pages)",
            "Author" to "Morgan Housel",
            "Language" to "English",
          ),
        reviews = sampleReviews("finance book"),
        tags = setOf(ProductSectionTag.SPECIAL_DISCOUNT, ProductSectionTag.BEST_SELLER),
        popularityScore = 93,
      ),
    )

  val allBrands: List<String> = products.map { it.brand }.distinct().sorted()
}
