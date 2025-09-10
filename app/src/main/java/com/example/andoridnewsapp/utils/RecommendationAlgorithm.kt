package com.example.andoridnewsapp.utils

import com.example.andoridnewsapp.data.local.entry.Product
import com.example.andoridnewsapp.data.local.entry.ProductScore
import com.example.andoridnewsapp.data.local.entry.UserInteraction
import com.example.andoridnewsapp.data.local.entry.UserPreference
import java.util.Date

class RecommendationAlgorithm (
    private val preferences: List<UserPreference>,
    private val userInteractions: List<UserInteraction>,
    private val userId: String
    ) {

        companion object {
            // 각 요소별 가중치
            private const val CATEGORY_WEIGHT = 0.25f
            private const val BRAND_WEIGHT = 0.20f
            private const val PRICE_WEIGHT = 0.15f
            private const val INTERACTION_WEIGHT = 0.25f
            private const val POPULARITY_WEIGHT = 0.10f
            private const val RECENCY_WEIGHT = 0.05f

            // 카테고리 계층별 가중치
            private const val CATEGORY1_WEIGHT = 0.4f
            private const val CATEGORY2_WEIGHT = 0.3f
            private const val CATEGORY3_WEIGHT = 0.2f
            private const val CATEGORY4_WEIGHT = 0.1f
        }

        fun calculateProductScores(products: List<Product>): List<ProductScore> {
            return products.map { product ->
                val score = calculateIndividualScore(product)
                val reasons = generateRecommendationReasons(product, score)
                ProductScore(product, score, reasons)
            }.sortedByDescending { it.score }
        }

        private fun calculateIndividualScore(product: Product): Float {
            var totalScore = 0f

            // 1. 카테고리 선호도 점수
            totalScore += calculateCategoryScore(product) * CATEGORY_WEIGHT

            // 2. 브랜드/제조사 선호도 점수
            totalScore += calculateBrandScore(product) * BRAND_WEIGHT

            // 3. 가격 선호도 점수
            totalScore += calculatePriceScore(product) * PRICE_WEIGHT

            // 4. 사용자 상호작용 점수
            totalScore += calculateInteractionScore(product) * INTERACTION_WEIGHT

            // 5. 상품 인기도 점수
            totalScore += calculatePopularityScore(product) * POPULARITY_WEIGHT

            // 6. 최신성 점수
            totalScore += calculateRecencyScore(product) * RECENCY_WEIGHT

            return totalScore.coerceIn(0f, 1f)
        }

        private fun calculateCategoryScore(product: Product): Float {
            val matchingPrefs = preferences.filter { pref ->
                pref.preferenceType == "LIKE" &&
                        (pref.category1 == product.category1 ||
                                pref.category2 == product.category2 ||
                                pref.category3 == product.category3 ||
                                pref.category4 == product.category4)
            }

            if (matchingPrefs.isEmpty()) return 0.5f // 중립

            var score = 0f
            var totalWeight = 0f

            matchingPrefs.forEach { pref ->
                val prefWeight = (6 - pref.priorityLevel) / 5f // priority 1 = 1.0, priority 5 = 0.2
                val categoryMatchScore = when {
                    pref.category1 == product.category1 && pref.category1 != null -> CATEGORY1_WEIGHT
                    pref.category2 == product.category2 && pref.category2 != null -> CATEGORY2_WEIGHT
                    pref.category3 == product.category3 && pref.category3 != null -> CATEGORY3_WEIGHT
                    pref.category4 == product.category4 && pref.category4 != null -> CATEGORY4_WEIGHT
                    else -> 0f
                }

                val adjustedScore = categoryMatchScore * prefWeight * (1f + pref.successRate)
                score += adjustedScore
                totalWeight += prefWeight
            }

            return if (totalWeight > 0) (score / totalWeight).coerceIn(0f, 1f) else 0.5f
        }

        private fun calculateBrandScore(product: Product): Float {
            val brandPrefs = preferences.filter { it.brand != null }
            if (brandPrefs.isEmpty()) return 0.5f

            val matchingPref = brandPrefs.find {
                it.brand?.equals(product.brand, ignoreCase = true) == true ||
                        it.maker?.equals(product.maker, ignoreCase = true) == true
            }

            return matchingPref?.let { pref ->
                val baseScore = when (pref.preferenceType) {
                    "LIKE" -> 0.8f
                    "DISLIKE" -> 0.2f
                    else -> 0.5f
                }
                val priorityMultiplier = (6 - pref.priorityLevel) / 5f
                val successMultiplier = 1f + pref.successRate

                (baseScore * priorityMultiplier * successMultiplier).coerceIn(0f, 1f)
            } ?: 0.5f
        }

        private fun calculatePriceScore(product: Product): Float {
            val pricePrefs = preferences.filter {
                it.minPrice != null || it.maxPrice != null
            }
            if (pricePrefs.isEmpty()) return 0.5f

            val productPrice = if (product.lprice > 0) product.lprice else product.hprice

            val matchingPrefs = pricePrefs.filter { pref ->
                val minOk = pref.minPrice?.let { productPrice >= it } ?: true
                val maxOk = pref.maxPrice?.let { productPrice <= it } ?: true
                minOk && maxOk
            }

            if (matchingPrefs.isEmpty()) {
                // 가격대가 맞지 않는 경우, 얼마나 벗어났는지에 따라 점수 조정
                val closestPref = pricePrefs.minByOrNull { pref ->
                    val minDiff = pref.minPrice?.let { maxOf(0, it - productPrice) } ?: 0
                    val maxDiff = pref.maxPrice?.let { maxOf(0, productPrice - it) } ?: 0
                    minDiff + maxDiff
                }

                return closestPref?.let {
                    val deviation = calculatePriceDeviation(productPrice, it)
                    maxOf(0.1f, 0.5f - deviation)
                } ?: 0.5f
            }

            return matchingPrefs.maxOfOrNull { pref ->
                val priorityWeight = (6 - pref.priorityLevel) / 5f
                0.7f * priorityWeight * (1f + pref.successRate)
            }?.coerceIn(0f, 1f) ?: 0.5f
        }

        private fun calculatePriceDeviation(productPrice: Int, pref: UserPreference): Float {
            val minPrice = pref.minPrice ?: 0
            val maxPrice = pref.maxPrice ?: Int.MAX_VALUE
            val rangeSize = maxPrice - minPrice

            return when {
                productPrice < minPrice -> (minPrice - productPrice).toFloat() / rangeSize
                productPrice > maxPrice -> (productPrice - maxPrice).toFloat() / rangeSize
                else -> 0f
            }.coerceAtMost(0.4f) // 최대 0.4 감점
        }

        private fun calculateInteractionScore(product: Product): Float {
            val productInteractions = userInteractions.filter { it.productId == product.productId }
            if (productInteractions.isEmpty()) return 0.5f

            val totalWeight = productInteractions.sumOf { it.interactionWeight }
            val recentInteractions = productInteractions.filter {
                it.interactionTime.after(Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000)) // 30일 내
            }

            val baseScore = minOf(1f, totalWeight / 10f) // 가중치 합 10을 최고점으로
            val recencyBonus = if (recentInteractions.isNotEmpty()) 0.1f else 0f

            return (baseScore + recencyBonus).coerceIn(0f, 1f)
        }

        private fun calculatePopularityScore(product: Product): Float {
            // viewCount를 기반으로 인기도 계산
            return when {
                product.viewCount >= 1000 -> 1f
                product.viewCount >= 500 -> 0.8f
                product.viewCount >= 100 -> 0.6f
                product.viewCount >= 50 -> 0.4f
                else -> 0.2f
            }
        }

        private fun calculateRecencyScore(product: Product): Float {
            val daysSinceUpdate = (System.currentTimeMillis() - product.updatedAt.time) / (24 * 60 * 60 * 1000)
            return when {
                daysSinceUpdate <= 1 -> 1f
                daysSinceUpdate <= 7 -> 0.8f
                daysSinceUpdate <= 30 -> 0.6f
                daysSinceUpdate <= 90 -> 0.4f
                else -> 0.2f
            }
        }

        private fun generateRecommendationReasons(product: Product, score: Float): List<String> {
            val reasons = mutableListOf<String>()

            // 카테고리 매칭
            preferences.filter { pref ->
                pref.preferenceType == "LIKE" &&
                        (pref.category1 == product.category1 || pref.category2 == product.category2)
            }.forEach { reasons.add("선호하는 카테고리와 일치") }

            // 브랜드 매칭
            preferences.find {
                it.brand?.equals(product.brand, ignoreCase = true) == true
            }?.let { reasons.add("선호하는 브랜드 상품") }

            // 가격대 매칭
            val productPrice = if (product.lprice > 0) product.lprice else product.hprice
            preferences.find { pref ->
                val minOk = pref.minPrice?.let { productPrice >= it } ?: true
                val maxOk = pref.maxPrice?.let { productPrice <= it } ?: true
                minOk && maxOk
            }?.let { reasons.add("적절한 가격대") }

            // 인기 상품
            if (product.viewCount >= 100) {
                reasons.add("인기 상품")
            }

            // 높은 점수
            if (score >= 0.7f) {
                reasons.add("높은 추천 점수")
            }

            return reasons.ifEmpty { listOf("일반 추천") }
        }
}