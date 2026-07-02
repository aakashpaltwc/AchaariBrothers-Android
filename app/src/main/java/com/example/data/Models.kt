package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- ROOM ENTITIES ---

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val quantity: Int,
    val weightOption: String,
    val isSavedForLater: Boolean = false
)

@Entity(tableName = "favorite_items")
data class FavoriteItem(
    @PrimaryKey val productId: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val timestamp: Long,
    val totalAmount: Double,
    val itemsSummary: String,
    val status: String, // "Order Placed", "Shipped", "Out for Delivery", "Delivered"
    val customerName: String,
    val address: String,
    val phone: String,
    val paymentMethod: String,
    val userEmail: String? = null,
    val deliveryDate: String = "",
    val deliveryTimeSlot: String = "",
    val deliveryInstructions: String = "",
    val gstNumber: String = "",
    val isExpress: Boolean = false
)

@Entity(tableName = "saved_addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val alias: String, // "Home", "Work", "Other"
    val fullName: String,
    val phone: String,
    val addressLine: String,
    val pincode: String,
    val isDefault: Boolean = false,
    val userEmail: String? = null // Associated with logged-in user, optional
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val name: String,
    val phone: String,
    val address: String,
    val passwordHash: String,
    val profilePicUrl: String? = null
)

// --- MEMORY DATA MODEL FOR APP STORE ---

data class Product(
    val id: String,
    val name: String,
    val category: String, // "Pickles", "Ghee", "Jaggery", "Vinegar"
    val basePrice: Double, // price for the first/lowest weight option
    val description: String,
    val ingredients: List<String>,
    val spiciness: Int, // 0 (not spicy) to 5 (extremely fiery)
    val rating: Double,
    val reviewsCount: Int,
    val weightOptions: List<String>,
    val priceMultipliers: List<Double>,
    val texture: String, // "Chunky", "Granular", "Smooth", "Fiery & Thick"
    val highlights: List<String> // e.g. ["100% Organic", "Traditional Sun-Dried", "Pure Cow Milk"]
)

object ProductCatalog {
    val products = listOf(
        // --- PICKLES CATEGORY ---
        Product(
            id = "p_mango",
            name = "Traditional Mango Pickle (Aam ka Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "Our signature recipe passed down through generations. Made with raw green Ramkela mangoes, hand-cut, sun-dried, and steeped in cold-pressed mustard oil with dry-roasted whole spices like mustard, fennel, fenugreek, and bishop's weed (ajwain). Rich, tangy, and deeply aromatic.",
            ingredients = listOf("Raw Ramkela Mangoes", "Cold-Pressed Mustard Oil", "Fennel Seeds", "Mustard Seeds", "Fenugreek Seeds", "Turmeric Powder", "Asafoetida (Hing)", "Salt"),
            spiciness = 3,
            rating = 4.9,
            reviewsCount = 1438,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Chunky & Juicy",
            highlights = listOf("Authentic Sun-Matured", "Traditional Family Recipe", "No Preservatives")
        ),
        Product(
            id = "p_lemon",
            name = "Sweet & Sour Sun-Cured Lemon Pickle (Nimbu ka Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "An oil-free, gut-friendly classic. Selected yellow lemons are quartered, cured with rock salt, sugar, black salt, and warm spices, and then sun-aged for 45 days. It develops a gorgeous dark caramel coat with a beautiful sweet, sour, and mildly spiced profile.",
            ingredients = listOf("Fresh Yellow Lemons", "Rock Salt", "Black Salt", "Sugar", "Carom Seeds (Ajwain)", "Garam Masala", "Black Pepper"),
            spiciness = 1,
            rating = 4.7,
            reviewsCount = 760,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Soft & Oil-Free Syrupy",
            highlights = listOf("Zero Oil Added", "Great for Digestion", "Aged in Sunlight")
        ),
        Product(
            id = "p_garlic",
            name = "Bold Garlic Cloves Pickle (Lahsun ka Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "Juicy, whole peeled mountain garlic cloves infused in warm mustard oil with fenugreek, mustard powder, and asafoetida. The cloves soften over time and lose their raw bite, turning into buttery, savory flavor bombs with a warm garlic kick.",
            ingredients = listOf("Peeled Garlic Cloves", "Mustard Oil", "Mustard Powder", "Fenugreek Seeds", "Red Chilli Powder", "Asafoetida", "Salt"),
            spiciness = 3,
            rating = 4.8,
            reviewsCount = 840,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Buttery Garlic Cloves",
            highlights = listOf("Heart-Healthy Garlic", "Mild Pungency", "Immunity Booster")
        ),
        Product(
            id = "p_green_chilli",
            name = "Spicy Green Chilli Pickle (Hari Mirch ka Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "Fiery, fresh-cut green chillies slit down the middle and tightly stuffed with an aromatic coarse blend of roasted split mustard seeds, fennel, and lemon juice. A spicy, tangy bite that elevates the simplest Dal-Chawal or Paratha.",
            ingredients = listOf("Fresh Green Chillies", "Mustard Oil", "Fennel Seeds", "Yellow Mustard Seeds", "Amchur (Dry Mango Powder)", "Lemon Juice", "Asafoetida", "Salt"),
            spiciness = 5,
            rating = 4.8,
            reviewsCount = 920,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Fiery & Slit",
            highlights = listOf("High Spiciness", "Tangy Mustard Flavor", "Fresh Daily Batches")
        ),
        Product(
            id = "p_red_chilli",
            name = "Stuffed Banarasi Red Chilli Pickle (Lal Mirch ka Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "A royal delicacy from Banaras. Premium thick red hot chillies are hollowed out and stuffed with a rich, tangy, and spicy masala made of dry mango powder, fennel, fenugreek, and coriander, submerged in mustard oil.",
            ingredients = listOf("Thick Red Chillies", "Mustard Oil", "Dry Mango Powder (Amchur)", "Mustard Powder", "Fennel", "Fenugreek", "Coriander", "Salt", "Spices"),
            spiciness = 4,
            rating = 4.9,
            reviewsCount = 1204,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Thick & Soft Stuffed",
            highlights = listOf("Stuffed by Hand", "Rich Tangy Filling", "Gourmet Specialty")
        ),
        Product(
            id = "p_carrot",
            name = "Sweet & Spicy Carrot Pickle (Gajar ka Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "Crispy red carrots sliced and pickled with premium spices, lemon juice, and a splash of pure mustard oil. Naturally preserved in the warm North Indian sun.",
            ingredients = listOf("Red Carrots", "Mustard Oil", "Lemon Juice", "Fennel", "Mustard Seeds", "Salt", "Traditional Spices"),
            spiciness = 2,
            rating = 4.7,
            reviewsCount = 412,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Crispy & Spiced",
            highlights = listOf("100% Natural Carrots", "Aromatic Spices", "No Preservatives")
        ),
        Product(
            id = "p_mix_veg",
            name = "Premium Mix Vegetable Pickle (Mix Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "An exquisite medley of carrots, cauliflower, green chillies, ginger, and turnips in a rich mustard and fenugreek marinade. Packed with multiple authentic flavors in every crunchy bite.",
            ingredients = listOf("Carrots", "Cauliflower", "Green Chillies", "Turnips", "Ginger", "Mustard Oil", "Fenugreek Seeds", "Salt", "Spices"),
            spiciness = 3,
            rating = 4.8,
            reviewsCount = 680,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Crunchy & Assorted",
            highlights = listOf("Multi-Veg Goodness", "Traditional Sun-Dried", "Balanced Heat")
        ),
        Product(
            id = "p_redish",
            name = "Tangy Redish Pickle (Mooli ka Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "Sun-matured white radish pieces infused with turmeric, yellow mustard seeds, split fenugreek, and cold-pressed mustard oil. Adds an outstanding punchy crunch to every simple home meal.",
            ingredients = listOf("Fresh White Radish", "Cold-pressed Mustard Oil", "Yellow Mustard Seeds", "Turmeric Powder", "Hing", "Salt"),
            spiciness = 2,
            rating = 4.6,
            reviewsCount = 310,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Crispy & Zesty",
            highlights = listOf("Fresh Farm Radish", "Perfect Crunch", "Traditional Spicing")
        ),
        Product(
            id = "p_karela",
            name = "Bitter-Sweet Karela Pickle (Bitter Gourd Achaar)",
            category = "Pickles",
            basePrice = 199.0,
            description = "An incredibly wholesome recipe designed to make bitter gourd exceptionally delicious. Crispy karela chips are salted to reduce excess bitterness, then sun-cooked with tangy dry mango powder (amchur), fennel, and mustard oil.",
            ingredients = listOf("Fresh Bitter Gourd", "Mustard Oil", "Dry Mango Powder", "Fennel Seeds", "Cumin Seeds", "Turmeric", "Salt"),
            spiciness = 2,
            rating = 4.8,
            reviewsCount = 485,
            weightOptions = listOf("75g", "175g", "450g", "900g"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0, 999.0 / 199.0),
            texture = "Crispy & Spiced Blocks",
            highlights = listOf("Extremely Wholesome", "Uniquely De-bittered", "Great for Daily Wellness")
        ),

        // --- GHEE CATEGORY ---
        Product(
            id = "p_cow_ghee",
            name = "Pure Vedic Cow Desi Ghee",
            category = "Ghee",
            basePrice = 349.0,
            description = "Golden, aromatic cow ghee sourced from grass-fed cows. Prepared traditionally to ensure an rich, grainy texture and divine aroma. An essential element of ancient Vedic food science.",
            ingredients = listOf("Pure Cow Milk Fat"),
            spiciness = 0,
            rating = 4.9,
            reviewsCount = 1250,
            weightOptions = listOf("250ml", "500ml", "1L"),
            priceMultipliers = listOf(1.0, 549.0 / 349.0, 999.0 / 349.0),
            texture = "Danedar (Richly Granular)",
            highlights = listOf("Golden Granular", "Ancient Recipe", "Improves Digestion")
        ),
        Product(
            id = "p_buffalo_ghee",
            name = "Organic Pure Buffalo Desi Ghee",
            category = "Ghee",
            basePrice = 349.0,
            description = "Rich, thick, white granular ghee prepared from pure milk cream of grass-fed buffaloes. Uniquely flavorful with a heavy nourishing texture, ideal for making laddoos, rotis, and deep-basting.",
            ingredients = listOf("Pure Buffalo Milk Fat"),
            spiciness = 0,
            rating = 4.8,
            reviewsCount = 890,
            weightOptions = listOf("250ml", "500ml", "1L"),
            priceMultipliers = listOf(1.0, 549.0 / 349.0, 999.0 / 349.0),
            texture = "Thick Granular Creamy",
            highlights = listOf("Rich & High Fat", "Perfect for Baking & Sweets", "Nourishing Fat Profile")
        ),
        Product(
            id = "p_gaon_ghee",
            name = "Traditional Gaon ka Desi Ghee (Bilona Churned)",
            category = "Ghee",
            basePrice = 349.0,
            description = "Sourced directly from village-reared cows and prepared by Bilona churning of fresh hand-matured curd. Slowly hand-clarified over slow wooden firewood fires to retain classic village taste.",
            ingredients = listOf("Village Cow Curd Butter Fat"),
            spiciness = 0,
            rating = 5.0,
            reviewsCount = 1680,
            weightOptions = listOf("250ml", "500ml", "1L"),
            priceMultipliers = listOf(1.0, 549.0 / 349.0, 999.0 / 349.0),
            texture = "Aromatic & Granular",
            highlights = listOf("Authentic Bilona Churned", "Pure Firewood Heating", "Divine Village Aroma")
        ),

        // --- VINEGAR CATEGORY ---
        Product(
            id = "p_vinegar_sugarcane",
            name = "Pure Sugarcane Vinegar (Sirka)",
            category = "Vinegar",
            basePrice = 499.0,
            description = "Traditionally fermented juice of organic sugarcanes. Unfiltered, unpasteurized, and aged in wooden casks. Perfect as a souring agent for traditional pickle making, curries, and home recipes.",
            ingredients = listOf("Fermented Sugarcane Juice", "Mother of Vinegar"),
            spiciness = 0,
            rating = 4.7,
            reviewsCount = 280,
            weightOptions = listOf("1kg"),
            priceMultipliers = listOf(1.0),
            texture = "Liquid & Tangy",
            highlights = listOf("Naturally Fermented", "Unfiltered with Mother", "Zero Added Colors")
        ),
        Product(
            id = "p_vinegar_jamun",
            name = "Pure Jamun Vinegar (Black Plum Sirka)",
            category = "Vinegar",
            basePrice = 799.0,
            description = "Finely brewed from premium black plum (Jamun) pulp. This ancient traditional vinegar is exceptionally rich in antioxidants and widely known for regulating blood sugar and promoting digestion.",
            ingredients = listOf("Pure Jamun Fruit Juice", "Mother of Vinegar"),
            spiciness = 0,
            rating = 4.9,
            reviewsCount = 520,
            weightOptions = listOf("1kg"),
            priceMultipliers = listOf(1.0),
            texture = "Rich Liquid & Fruit Infused",
            highlights = listOf("Premium Himalayan Jamuns", "Highly Wholesome", "Traditional Cask Aged")
        ),

        // --- JAGGERY CATEGORY ---
        Product(
            id = "p_jaggery_organic",
            name = "Organic Desi Jaggery (Gur Blocks)",
            category = "Jaggery",
            basePrice = 199.0,
            description = "Pure, unrefined jaggery made from boiled organic sugarcane juice without any clarifying chemicals or sulfur. Rich in natural iron and essential minerals. A wholesome sugar substitute.",
            ingredients = listOf("Organic Sugarcane Juice"),
            spiciness = 0,
            rating = 4.8,
            reviewsCount = 740,
            weightOptions = listOf("250g", "500g", "1kg"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0),
            texture = "Solid & Melt-in-mouth",
            highlights = listOf("Chemical & Sulfur Free", "Rich in Natural Iron", "Handmade in Rural India")
        ),
        Product(
            id = "p_jaggery_masala",
            name = "Spiced Masala Jaggery (with Ginger & Fennel)",
            category = "Jaggery",
            basePrice = 199.0,
            description = "Handmade unrefined jaggery cubes infused with crushed dry ginger (sonth), green cardamom, black pepper, and fennel seeds. An exceptional post-meal treat that aids digestion and warms the throat.",
            ingredients = listOf("Organic Sugarcane Juice", "Dry Ginger Powder", "Green Cardamom", "Black Pepper", "Fennel Seeds"),
            spiciness = 1,
            rating = 4.9,
            reviewsCount = 910,
            weightOptions = listOf("250g", "500g", "1kg"),
            priceMultipliers = listOf(1.0, 299.0 / 199.0, 499.0 / 199.0),
            texture = "Soft & Spiced Blocks",
            highlights = listOf("Infused with Ayurvedic Spices", "Improves Digestion", "Delicious Daily Treat")
        )
    )

    fun getProductById(id: String): Product? {
        return products.find { it.id == id }
    }
}

data class CustomerReview(
    val id: String,
    val productId: String,
    val userName: String,
    val rating: Int,
    val title: String,
    val reviewText: String,
    val date: String,
    val verifiedPurchase: Boolean = true,
    val imageUrls: List<String> = emptyList(),
    val helpfulCount: Int = 0,
    val isHelpfulClicked: Boolean = false
)

data class DeliveryInfo(
    val pincode: String,
    val isAvailable: Boolean,
    val estimatedDays: Int,
    val codAvailable: Boolean,
    val shippingCharge: Double,
    val freeShippingThreshold: Double = 500.0,
    val message: String? = null
)


