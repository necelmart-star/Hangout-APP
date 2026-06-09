package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HangoutRepository(private val hangoutDao: HangoutDao) {

    val allHangouts: Flow<List<HangoutEntity>> = hangoutDao.getAllHangouts()

    suspend fun getHangoutById(id: Int): Flow<HangoutEntity?> = hangoutDao.getHangoutById(id)

    suspend fun insert(hangout: HangoutEntity) = withContext(Dispatchers.IO) {
        hangoutDao.insert(hangout)
    }

    suspend fun update(hangout: HangoutEntity) = withContext(Dispatchers.IO) {
        hangoutDao.update(hangout)
    }

    suspend fun delete(hangout: HangoutEntity) = withContext(Dispatchers.IO) {
        hangoutDao.delete(hangout)
    }

    suspend fun toggleJoin(hangout: HangoutEntity) = withContext(Dispatchers.IO) {
        val nextJoined = !hangout.isJoined
        val nextCount = if (nextJoined) {
            (hangout.participantsCurrent + 1).coerceAtMost(hangout.participantsMax)
        } else {
            (hangout.participantsCurrent - 1).coerceAtLeast(0)
        }
        hangoutDao.update(
            hangout.copy(
                isJoined = nextJoined,
                participantsCurrent = nextCount
            )
        )
    }

    suspend fun prepopulateIfNeeded() = withContext(Dispatchers.IO) {
        val current = hangoutDao.getAllHangouts().first()
        if (current.isEmpty()) {
            val defaults = listOf(
                HangoutEntity(
                    id = 1,
                    title = "Coffee in Paris",
                    location = "Paris, FR",
                    countryCode = "FR",
                    description = "A cinematic, cozy Parisian cafe terrace at dusk, with warm amber lighting reflecting off polished wooden tables and the soft silhouette of the Eiffel Tower.",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuARDSYvWCQG3R0-8Kv6TEE8VMxE4l9S88lvbKh-7rSkw8oIoLqPbyJjGAdMgIycpDdmgwr6-6lsZrtSTgGOFwq8ehwCjmm7J07LP6IdphCdOWAuLC0QCv2RmjFJdIwhCiemGO1xh4HKaQiGbHGyUcs2c8k6XjiaQlafGEg9pncGmVWNtRBxf3YSYNjv_Y6jwHPnCJ7XSX68UvdlXOCs7a51C7-j4CoB6ftuMqgRZN77hRSSbaZcf7EV6H4EkCn1HkmQ8vkKIC7maL8",
                    iconName = "coffee",
                    participantsMax = 20,
                    participantsCurrent = 12,
                    timeAgo = "12 joined",
                    isTrending = true,
                    hostName = "Amélie",
                    hostAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDERgYDx_-ZORYhATnmnJ-QlTenAwsflVxTqvIf9WGnzFtVB4DecUITAKWJ8iZIzGr_W53fdjIE8zzueLepXGc9ZcnZwHnUjte9GKgszZ33mH3oT75oJ_mqWtcNtd7GYJ9llIoCsrDtBLMMQKPv-HkaIuxc8Z-tZN48PRkf-8Q1KEzrVHwh_3dMWohH1kESYyqJdbEGdQ8mQSMxTOYmmO5MihVLkZYzj7sRbNUpYKhCeQ-5oFT3zSWz-VDHrlZbP0Ituhhg9csBwZQ"
                ),
                HangoutEntity(
                    id = 2,
                    title = "Coding Session Tokyo",
                    location = "Tokyo, JP",
                    countryCode = "JP",
                    description = "A modern, neon-lit coding hub in the heart of Tokyo, featuring sleek ergonomic furniture and multiple high-resolution monitors.",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDjtfK2dZ55UN1EPYUZO_FZCV5qHjamrxsCNxHnqEaXyGhoaqpGdP94zKrwiAE_SpEA4UXUBw8HEny3s_TZC-Mvs8bJnxg1Jv0uItrb1sWQtC78xM_LIluXCSJFZ_tTn_qdENs3SvjSRXbmu5zaVYXk4z7Wq3ZIfWXDIaBMGNr7cZIPxkZW7MZKfhZgfD3Pl-5nTygXOzdSefpJYqiaXJQK9k-rqbE1aPaCnkhlw61XRiauCigBaRZS3JSYD1QnOyVRtrUpbFXR9TE",
                    iconName = "code",
                    participantsMax = 15,
                    participantsCurrent = 8,
                    timeAgo = "8 joined",
                    isTrending = true,
                    hostName = "Hiroto",
                    hostAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBo2WudZmF1P_v9vAOLVF91F1SQVLVwtH3ooIcy6LKIlaRkSKxlAS9lZSeHEMtmrx1FZZqbRLyxEiFR8IyJtdbB-fJWwBlyz2ZS20YR5Q7gptetFpljCmC1Uiq5JIZmGX8Gux5QfBEwqINt4VcbMdsJ_FnMPx--jGg-Pn1Qz05CcQNPGNNuAdJ2HYijMICr53FMrAFm0sCkxs3rE3I4NJVUT4wQnOqZfqW7mLxJ7zwiTdFirDVTGnQ_e7e4xtVfhtcNmgTkGhO7QdI"
                ),
                HangoutEntity(
                    id = 3,
                    title = "Morning Yoga Bali",
                    location = "Bali, ID",
                    countryCode = "ID",
                    description = "A vibrant outdoor yoga retreat in Bali, set against a backdrop of lush green palm trees and a shimmering turquoise infinity pool.",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDt3pX59hHR4kh6LxOs1CcILmlz_XrTJ1h5rS1_loBbKMO6uBOGN6bEKJQZWSQPETHPtizLFDismNd2mWkje_JFAsB_orwVBKVYajGf7LJz1nGZSkri0-sevPa1Y_yi87jsa1H-R592uNAmd2Y4oASm5mzPVPPBPTZJn24E9m77oByie0ymBkxglPOzH-uYoR4F9xLLgoRIxoZ0DFDWAVC5IauUWxwHyOhw1be-uKzbJ1dSLWMrOta1WDTWGPhPmuTCk6zdtxd_Bvk",
                    iconName = "self_improvement",
                    participantsMax = 30,
                    participantsCurrent = 25,
                    timeAgo = "25 joined",
                    isTrending = true,
                    hostName = "Ketut",
                    hostAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDERgYDx_-ZORYhATnmnJ-QlTenAwsflVxTqvIf9WGnzFtVB4DecUITAKWJ8iZIzGr_W53fdjIE8zzueLepXGc9ZcnZwHnUjte9GKgszZ33mH3oT75oJ_mqWtcNtd7GYJ9llIoCsrDtBLMMQKPv-HkaIuxc8Z-tZN48PRkf-8Q1KEzrVHwh_3dMWohH1kESYyqJdbEGdQ8mQSMxTOYmmO5MihVLkZYzj7sRbNUpYKhCeQ-5oFT3zSWz-VDHrlZbP0Ituhhg9csBwZQ"
                ),
                HangoutEntity(
                    id = 4,
                    title = "Beach Volley",
                    location = "Barcelona, ES",
                    countryCode = "ES",
                    description = "Friendly match at Barceloneta beach. All levels welcome! We have the net and balls.",
                    imageUrl = "",
                    iconName = "sports_volleyball",
                    participantsMax = 10,
                    participantsCurrent = 6,
                    timeAgo = "2h ago",
                    isTrending = false,
                    hostName = "Lucas",
                    hostAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBo2WudZmF1P_v9vAOLVF91F1SQVLVwtH3ooIcy6LKIlaRkSKxlAS9lZSeHEMtmrx1FZZqbRLyxEiFR8IyJtdbB-fJWwBlyz2ZS20YR5Q7gptetFpljCmC1Uiq5JIZmGX8Gux5QfBEwqINt4VcbMdsJ_FnMPx--jGg-Pn1Qz05CcQNPGNNuAdJ2HYijMICr53FMrAFm0sCkxs3rE3I4NJVUT4wQnOqZfqW7mLxJ7zwiTdFirDVTGnQ_e7e4xtVfhtcNmgTkGhO7QdI"
                ),
                HangoutEntity(
                    id = 5,
                    title = "Wine Tasting",
                    location = "Florence, IT",
                    countryCode = "IT",
                    description = "Exploring small vineyard selections in the heart of Santo Spirito. Limited to 5 people for intimacy and deep tasting conversations.",
                    imageUrl = "",
                    iconName = "wine_bar",
                    participantsMax = 5,
                    participantsCurrent = 3,
                    timeAgo = "45m ago",
                    isTrending = false,
                    hostName = "Elena",
                    hostAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuDERgYDx_-ZORYhATnmnJ-QlTenAwsflVxTqvIf9WGnzFtVB4DecUITAKWJ8iZIzGr_W53fdjIE8zzueLepXGc9ZcnZwHnUjte9GKgszZ33mH3oT75oJ_mqWtcNtd7GYJ9llIoCsrDtBLMMQKPv-HkaIuxc8Z-tZN48PRkf-8Q1KEzrVHwh_3dMWohH1kESYyqJdbEGdQ8mQSMxTOYmmO5MihVLkZYzj7sRbNUpYKhCeQ-5oFT3zSWz-VDHrlZbP0Ituhhg9csBwZQ"
                ),
                HangoutEntity(
                    id = 6,
                    title = "Art Festival Meetup",
                    location = "NYC Central Park, US",
                    countryCode = "US",
                    description = "NYC Central Park. Let's explore the installations together! Community art festival happening in a sunny public square. People of diverse backgrounds are interacting around large-scale canvas installations.",
                    imageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBKmyy2yGwTuNETA1DD-lHiYko86GYZdYQxeT556QH0AHxE5ZeF57JXzKLsZ1zv5NOnKf932lmCYHAV7O71n4JSOUOkbU-sqjioIsQFBxqjW22UImIgU-Zs33ssTgZFOIBZyPFiG1KSir3KiQsCuT5HC87YZIz4br5Mm2ID5yz-yZCq75UvMFaDYKlXq_rXL6v_vgpZWZHHrQztY8OE0xLyntyVcuRn8nG5YVZblQan0s8yBXZn8vsG7Z6_8hnRu1-pY1bUsTMyimE",
                    iconName = "star",
                    participantsMax = 12,
                    participantsCurrent = 8,
                    timeAgo = "New",
                    isTrending = false,
                    hostName = "Jordan",
                    hostAvatarUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuBo2WudZmF1P_v9vAOLVF91F1SQVLVwtH3ooIcy6LKIlaRkSKxlAS9lZSeHEMtmrx1FZZqbRLyxEiFR8IyJtdbB-fJWwBlyz2ZS20YR5Q7gptetFpljCmC1Uiq5JIZmGX8Gux5QfBEwqINt4VcbMdsJ_FnMPx--jGg-Pn1Qz05CcQNPGNNuAdJ2HYijMICr53FMrAFm0sCkxs3rE3I4NJVUT4wQnOqZfqW7mLxJ7zwiTdFirDVTGnQ_e7e4xtVfhtcNmgTkGhO7QdI"
                )
            )
            hangoutDao.insertAll(defaults)
        }
    }
}
