package com.urbank.app.data.local.seed

import com.urbank.app.data.local.AppDatabase
import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.local.entity.BillEntity
import com.urbank.app.data.local.entity.BranchEntity
import com.urbank.app.data.local.entity.ChatIntentEntity
import com.urbank.app.data.local.entity.ExternalBankEntity
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.data.local.entity.lifestyle.CinemaEntity
import com.urbank.app.data.local.entity.lifestyle.FlightEntity
import com.urbank.app.data.local.entity.lifestyle.HotelEntity
import com.urbank.app.data.local.entity.lifestyle.MovieEntity
import com.urbank.app.data.local.entity.lifestyle.ProductEntity
import com.urbank.app.data.local.security.PasswordHasher
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.model.BillStatus
import com.urbank.app.domain.model.BillType
import com.urbank.app.domain.model.Role

/**
 * Idempotent database seeder for populating initial offline demo data and test fixtures.
 *
 * Security Notice:
 * All pre-populated users, accounts and bills are demo fixtures for the offline
 * course build. They are intentionally seeded with public demo credentials and
 * MUST NOT be shipped as production customer data. Passwords are stored as
 * PBKDF2WithHmacSHA256 hashes (never plaintext); see [PasswordHasher].
 */
object DatabaseSeeder {

    object TestFixtures {
        const val CUSTOMER_ID = 1L
        const val OFFICER_ID = 2L
        const val CUSTOMER_USERNAME = "customer1"
        const val OFFICER_USERNAME = "officer1"
        const val TEST_PASSWORD = "Password@123"

        val customerPasswordHash: String by lazy {
            PasswordHasher.hashPassword(TEST_PASSWORD)
        }

        val officerPasswordHash: String by lazy {
            PasswordHasher.hashPassword(TEST_PASSWORD)
        }

        fun initialUsers(): List<UserEntity> = listOf(
            UserEntity(
                id = CUSTOMER_ID,
                username = CUSTOMER_USERNAME,
                passwordHash = customerPasswordHash,
                fullName = "Phạm Minh Quân",
                email = "quan.pham@urbanking.vn",
                phone = "0901234567",
                role = Role.CUSTOMER,
                kycVerified = true,
                cccd = "079200012345",
                dateOfBirth = "15/05/1995",
                createdAt = 1700000000000L,
            ),
            UserEntity(
                id = OFFICER_ID,
                username = OFFICER_USERNAME,
                passwordHash = officerPasswordHash,
                fullName = "Trần Thị Cán Bộ",
                email = "canbo.tran@urbanking.vn",
                phone = "0987654321",
                role = Role.OFFICER,
                kycVerified = true,
                cccd = "079090054321",
                dateOfBirth = "10/10/1990",
                createdAt = 1700000000000L,
            ),
        )

        fun initialAccounts(): List<AccountEntity> = listOf(
            AccountEntity(
                id = 1L,
                userId = CUSTOMER_ID,
                accountNumber = "100123456789",
                accountType = AccountType.CHECKING,
                balance = 50_000_000L, // 50,000,000 VND
                currency = "VND",
                interestRate = 0.0,
                status = "ACTIVE",
                createdAt = 1700000000000L,
            ),
            AccountEntity(
                id = 2L,
                userId = CUSTOMER_ID,
                accountNumber = "200123456789",
                accountType = AccountType.SAVING,
                balance = 100_000_000L, // 100,000,000 VND
                currency = "VND",
                interestRate = 5.8,
                status = "ACTIVE",
                createdAt = 1700000000000L,
            ),
            AccountEntity(
                id = 3L,
                userId = CUSTOMER_ID,
                accountNumber = "300123456789",
                accountType = AccountType.MORTGAGE,
                balance = 0L,
                currency = "VND",
                interestRate = 8.5,
                status = "ACTIVE",
                loanAmount = 500_000_000L,
                monthlyPayment = 15_000_000L,
                payCycle = "MONTHLY",
                createdAt = 1700000000000L,
            ),
        )

        fun initialExternalBanks(): List<ExternalBankEntity> = listOf(
            ExternalBankEntity(
                id = 1L,
                bankCode = "VCB",
                bankName = "Ngân hàng TMCP Ngoại thương Việt Nam",
                shortName = "Vietcombank",
                bin = "970436",
                isSupported = true,
            ),
            ExternalBankEntity(
                id = 2L,
                bankCode = "BIDV",
                bankName = "Ngân hàng TMCP Đầu tư và Phát triển Việt Nam",
                shortName = "BIDV",
                bin = "970418",
                isSupported = true,
            ),
            ExternalBankEntity(
                id = 3L,
                bankCode = "CTG",
                bankName = "Ngân hàng TMCP Công thương Việt Nam",
                shortName = "VietinBank",
                bin = "970415",
                isSupported = true,
            ),
            ExternalBankEntity(
                id = 4L,
                bankCode = "TCB",
                bankName = "Ngân hàng TMCP Kỹ thương Việt Nam",
                shortName = "Techcombank",
                bin = "970407",
                isSupported = true,
            ),
            ExternalBankEntity(
                id = 5L,
                bankCode = "MB",
                bankName = "Ngân hàng TMCP Quân đội",
                shortName = "MBBank",
                bin = "970422",
                isSupported = true,
            ),
        )

        fun initialBranches(): List<BranchEntity> = listOf(
            BranchEntity(
                id = 1L,
                name = "Chi nhánh Quận 1 - Hội Sở",
                address = "123 Đường Lê Lợi, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh",
                latitude = 10.7769,
                longitude = 106.7009,
                phone = "02838221234",
                openingHours = "08:00 - 17:00 (T2 - T6)",
                hasAtm = true,
            ),
            BranchEntity(
                id = 2L,
                name = "Chi nhánh Quận 7 - Tân Phong",
                address = "19 Đường Nguyễn Hữu Thọ, Phường Tân Phong, Quận 7, TP. Hồ Chí Minh",
                latitude = 10.7326,
                longitude = 106.6992,
                phone = "02837751234",
                openingHours = "08:00 - 17:00 (T2 - T6)",
                hasAtm = true,
            ),
            BranchEntity(
                id = 3L,
                name = "ATM Chợ Bến Thành",
                address = "Cửa Nam Chợ Bến Thành, Quận 1, TP. Hồ Chí Minh",
                latitude = 10.7725,
                longitude = 106.6980,
                phone = "19001234",
                openingHours = "24/7",
                hasAtm = true,
            ),
        )

        fun initialBills(): List<BillEntity> = listOf(
            BillEntity(
                id = 1L,
                userId = CUSTOMER_ID,
                provider = "EVN HCMC",
                billType = BillType.ELECTRICITY,
                amount = 1_250_000L,
                dueDate = 1796169600000L,
                status = BillStatus.UNPAID,
                paidAt = null,
            ),
            BillEntity(
                id = 2L,
                userId = CUSTOMER_ID,
                provider = "SAWACO",
                billType = BillType.WATER,
                amount = 180_000L,
                dueDate = 1796169600000L,
                status = BillStatus.UNPAID,
                paidAt = null,
            ),
            BillEntity(
                id = 3L,
                userId = CUSTOMER_ID,
                provider = "VNPT Telecom",
                billType = BillType.INTERNET,
                amount = 330_000L,
                dueDate = 1795564800000L,
                status = BillStatus.PAID,
                paidAt = 1795478400000L,
            ),
        )

        fun initialChatIntents(): List<ChatIntentEntity> = listOf(
            ChatIntentEntity(
                id = 1L,
                intentCode = "transfer_money",
                patterns = listOf("chuyển tiền", "bắn tiền", "chuyển khoản", "transfer", "gui tien", "chuyen tien", "napas"),
                responseTemplate = "Bạn có thể chuyển tiền qua cổng Napas 24/7 đến UrBank (bắt buộc 12 chữ số) và các ngân hàng liên kết, tối thiểu trên 2.000 đồng. Giao dịch > 10.000.000 đ cần quét gương mặt & Smart OTP; <= 10.000.000 đ dùng vân tay (hoặc mã PIN nếu chưa bật vân tay) và Smart OTP.",
                targetScreen = "transfer",
                priority = 10,
            ),
            ChatIntentEntity(
                id = 2L,
                intentCode = "pay_bills",
                patterns = listOf("thanh toán hóa đơn", "đóng tiền điện", "đóng tiền nước", "nạp cước", "bill", "hóa đơn", "hoa don", "tiền điện", "tiền nước", "nạp tiền điện thoại", "thanh toán"),
                responseTemplate = "UrBank hỗ trợ thanh toán hóa đơn điện, nước, internet và nạp tiền điện thoại (bắt buộc SĐT 10 số). Các giao dịch này đều được tích điểm Ur-Rewards!",
                targetScreen = "bills",
                priority = 9,
            ),
            ChatIntentEntity(
                id = 3L,
                intentCode = "check_balance",
                patterns = listOf("số dư", "kiểm tra số dư", "tài khoản còn bao nhiêu", "balance", "xem tien", "so du", "tài khoản"),
                responseTemplate = "Bạn có thể kiểm tra số dư chi tiết của từng tài khoản thanh toán và tiết kiệm ngay trên trang chủ.",
                targetScreen = "home",
                priority = 8,
            ),
            ChatIntentEntity(
                id = 4L,
                intentCode = "nearest_atm",
                patterns = listOf("cây atm gần nhất", "tìm atm", "chi nhánh ở đâu", "branch", "dia diem", "rút tiền", "rut tien", "atm", "chi nhánh", "chi nhanh"),
                responseTemplate = "Mở bản đồ GPS UrBank để định vị các chi nhánh/ATM lân cận kèm chỉ đường đi bộ ngắn nhất. Rút tiền ATM tự động đối soát, còn rút tiền tại quầy sẽ tạo phiếu để Giao dịch viên xác nhận chi tiền.",
                targetScreen = "branches",
                priority = 7,
            ),
            ChatIntentEntity(
                id = 5L,
                intentCode = "book_flight",
                patterns = listOf("đặt vé máy bay", "mua vé máy bay", "flight", "vé bay", "bay hà nội", "bay đà nẵng", "chuyến bay"),
                responseTemplate = "UrBank hỗ trợ tìm kiếm và đặt vé máy bay nội địa Vietnam Airlines, Vietjet, Bamboo kèm tích điểm Ur-Rewards.",
                targetScreen = "flights",
                priority = 8,
            ),
            ChatIntentEntity(
                id = 6L,
                intentCode = "book_hotel",
                patterns = listOf("đặt khách sạn", "tìm khách sạn", "hotel", "thuê phòng", "nghỉ dưỡng", "đặt phòng", "khach san"),
                responseTemplate = "Tìm kiếm và đặt phòng khách sạn tại TP.HCM, Đà Lạt, Nha Trang, Phú Quốc, Hà Nội trực tiếp trên UrBank.",
                targetScreen = "hotels",
                priority = 8,
            ),
            ChatIntentEntity(
                id = 7L,
                intentCode = "book_cinema",
                patterns = listOf("vé xem phim", "mua vé xem phim", "cinema", "chiếu phim", "rạp phim", "phim rạp", "xem phim", "mua vé phim"),
                responseTemplate = "Chọn phim, cụm rạp và chọn ghế ngồi liên tiếp (không để trống 1 ghế đơn lẻ) ngay tại mục Đặt vé xem phim UrBank.",
                targetScreen = "cinema",
                priority = 8,
            ),
            ChatIntentEntity(
                id = 8L,
                intentCode = "shop_ecommerce",
                patterns = listOf("mua sắm", "shopping", "cửa hàng", "shop", "mua điện thoại", "mua laptop", "tai nghe", "đồ công nghệ"),
                responseTemplate = "Khám phá gian hàng thiết bị công nghệ và thanh toán an toàn bằng tài khoản UrBank (có kiểm soát trạng thái thanh toán trực tuyến trên thẻ).",
                targetScreen = "shop",
                priority = 8,
            ),
        )

        fun initialFlights(): List<FlightEntity> = listOf(
            FlightEntity(
                id = 1L,
                flightNumber = "VN128",
                airline = "Vietnam Airlines",
                departureCity = "TP. Hồ Chí Minh (SGN)",
                arrivalCity = "Hà Nội (HAN)",
                departureTime = "07:30",
                arrivalTime = "09:40",
                price = 1_850_000L,
                totalSeats = 60,
                availableSeats = 42,
            ),
            FlightEntity(
                id = 2L,
                flightNumber = "VJ152",
                airline = "Vietjet Air",
                departureCity = "TP. Hồ Chí Minh (SGN)",
                arrivalCity = "Hà Nội (HAN)",
                departureTime = "11:15",
                arrivalTime = "13:25",
                price = 1_250_000L,
                totalSeats = 60,
                availableSeats = 28,
            ),
            FlightEntity(
                id = 3L,
                flightNumber = "QH204",
                airline = "Bamboo Airways",
                departureCity = "TP. Hồ Chí Minh (SGN)",
                arrivalCity = "Đà Nẵng (DAD)",
                departureTime = "08:45",
                arrivalTime = "10:05",
                price = 1_120_000L,
                totalSeats = 60,
                availableSeats = 51,
            ),
            FlightEntity(
                id = 4L,
                flightNumber = "VN1360",
                airline = "Vietnam Airlines",
                departureCity = "TP. Hồ Chí Minh (SGN)",
                arrivalCity = "Nha Trang (CXR)",
                departureTime = "14:00",
                arrivalTime = "15:05",
                price = 980_000L,
                totalSeats = 60,
                availableSeats = 35,
            ),
            FlightEntity(
                id = 5L,
                flightNumber = "VJ326",
                airline = "Vietjet Air",
                departureCity = "TP. Hồ Chí Minh (SGN)",
                arrivalCity = "Phú Quốc (PQC)",
                departureTime = "09:20",
                arrivalTime = "10:20",
                price = 850_000L,
                totalSeats = 60,
                availableSeats = 19,
            ),
            // International test route: booking this flight requires international payment enabled.
            FlightEntity(
                id = 6L,
                flightNumber = "SQ183",
                airline = "Singapore Airlines",
                departureCity = "TP. Hồ Chí Minh (SGN)",
                arrivalCity = "Singapore (SIN)",
                departureTime = "16:10",
                arrivalTime = "19:05",
                price = 4_250_000L,
                totalSeats = 60,
                availableSeats = 24,
            ),
        )

        fun initialHotels(): List<HotelEntity> = listOf(
            HotelEntity(
                id = 1L,
                name = "Saigon Grand Luxury Hotel",
                city = "TP. Hồ Chí Minh",
                address = "Số 8 Đồng Khởi, Quận 1, TP. Hồ Chí Minh",
                starRating = 5.0,
                pricePerNight = 2_800_000L,
                amenities = "Bể bơi vô cực, Buffet sáng 5 sao, Spa & Gym, Wifi tốc độ cao",
                description = "Khách sạn sang trọng tọa lạc tại trung tâm Quận 1 với tầm nhìn sông Sài Gòn.",
            ),
            HotelEntity(
                id = 2L,
                name = "Dalat Palace Heritage Hotel",
                city = "Đà Lạt",
                address = "Số 2 Trần Phú, Phường 3, Đà Lạt, Lâm Đồng",
                starRating = 4.8,
                pricePerNight = 1_950_000L,
                amenities = "Khu vườn kiểu Pháp, Bữa sáng phong phú, Sân tennis, Trà chiều",
                description = "Biệt thự cổ phong cách Pháp cổ kính hướng trọn view Hồ Xuân Hương mộng mơ.",
            ),
            HotelEntity(
                id = 3L,
                name = "Nha Trang Horizon Beach Resort",
                city = "Nha Trang",
                address = "102 Trần Phú, Phường Lộc Thọ, TP. Nha Trang",
                starRating = 4.7,
                pricePerNight = 1_650_000L,
                amenities = "Bãi biển riêng, Hồ bơi tầng thượng, Nhà hàng hải sản, Quầy Bar",
                description = "Khu nghỉ dưỡng mặt biển cao cấp với toàn bộ phòng hướng biển tuyệt đẹp.",
            ),
            HotelEntity(
                id = 4L,
                name = "Sunset Sanato Resort & Villas",
                city = "Phú Quốc",
                address = "Bắc Bãi Trường, Dương Tơ, TP. Phú Quốc",
                starRating = 4.6,
                pricePerNight = 2_200_000L,
                amenities = "View hoàng hôn nổi tiếng, Bể bơi gia đình, Xe đưa đón sân bay",
                description = "Điểm ngắm hoàng hôn đẹp nhất đảo ngọc Phú Quốc với kiến trúc villa hiện đại.",
            ),
            HotelEntity(
                id = 5L,
                name = "Hanoi Opera Metropole Suites",
                city = "Hà Nội",
                address = "15 Ngô Quyền, Quận Hoàn Kiếm, Hà Nội",
                starRating = 5.0,
                pricePerNight = 3_500_000L,
                amenities = "Phục vụ 24/7, Nhà hàng Pháp ẩm thực Michelin, Bể bơi bốn mùa",
                description = "Biểu tượng khách sạn di sản lâu đời ngay cạnh Nhà hát Lớn Hà Nội.",
            ),
        )

        fun initialMovies(): List<MovieEntity> = listOf(
            MovieEntity(
                id = 1L,
                title = "Avengers: Secret Wars",
                genre = "Hành động / Viễn tưởng",
                durationMinutes = 155,
                posterEmoji = "🦸‍♂️",
                rating = 9.2,
                releaseStatus = "NOW_SHOWING",
                description = "Trận chiến đỉnh cao đa vũ trụ của các siêu anh hùng Marvel.",
            ),
            MovieEntity(
                id = 2L,
                title = "Interstellar 2: Beyond",
                genre = "Khoa học viễn tưởng",
                durationMinutes = 168,
                posterEmoji = "🚀",
                rating = 9.4,
                releaseStatus = "NOW_SHOWING",
                description = "Hành trình thám hiểm không gian vượt qua các hố đen và chiều không gian mới.",
            ),
            MovieEntity(
                id = 3L,
                title = "Mai: Ký Ức Thành Phố",
                genre = "Tâm lý / Tình cảm",
                durationMinutes = 130,
                posterEmoji = "🌆",
                rating = 8.6,
                releaseStatus = "NOW_SHOWING",
                description = "Bộ phim tình cảm sâu sắc về số phận con người và tình yêu nơi đô thị phồn hoa.",
            ),
            MovieEntity(
                id = 4L,
                title = "Dune: Messiah Part III",
                genre = "Sử thi / Viễn tưởng",
                durationMinutes = 160,
                posterEmoji = "🏜️",
                rating = 9.0,
                releaseStatus = "NOW_SHOWING",
                description = "Hồi kết hùng tráng của Paul Atreides trên hành tinh cát Arrakis.",
            ),
            MovieEntity(
                id = 5L,
                title = "Kung Fu Panda 5: Long Thần Giới",
                genre = "Hoạt hình / Hài hước",
                durationMinutes = 100,
                posterEmoji = "🐼",
                rating = 8.4,
                releaseStatus = "COMING_SOON",
                description = "Gấu Po trở lại với hành trình bảo vệ sự yên bình của thế giới linh hồn.",
            ),
        )

        fun initialCinemas(): List<CinemaEntity> = listOf(
            CinemaEntity(
                id = 1L,
                name = "CGV Landmark 81 IMAX",
                address = "Tầng B1, TTTM Vincom Landmark 81, Bình Thạnh, TP.HCM",
                showtimes = "09:30, 12:45, 15:30, 18:45, 21:30",
                pricePerSeat = 140_000L,
            ),
            CinemaEntity(
                id = 2L,
                name = "Galaxy Cinema Nguyễn Du",
                address = "116 Nguyễn Du, Quận 1, TP.HCM",
                showtimes = "10:00, 13:15, 16:30, 19:45, 22:15",
                pricePerSeat = 95_000L,
            ),
            CinemaEntity(
                id = 3L,
                name = "BHD Star Cineplex Bitexco",
                address = "Tầng 3 & 4 Tòa nhà Bitexco, Quận 1, TP.HCM",
                showtimes = "11:00, 14:00, 17:15, 20:30",
                pricePerSeat = 110_000L,
            ),
        )

        fun initialProducts(): List<ProductEntity> = listOf(
            ProductEntity(
                id = 1L,
                name = "iPhone 16 Pro Max 256GB Titanium",
                category = "Smartphone",
                price = 34_990_000L,
                emoji = "📱",
                description = "Chip A18 Pro 3nm, khung viền Titanium siêu bền, nút Camera Control thế hệ mới.",
                stock = 50,
            ),
            ProductEntity(
                id = 2L,
                name = "Samsung Galaxy S24 Ultra 512GB",
                category = "Smartphone",
                price = 31_490_000L,
                emoji = "📱",
                description = "Galaxy AI thông minh, bút S-Pen tích hợp, màn hình phẳng chống chói Dynamic AMOLED 2X.",
                stock = 45,
            ),
            ProductEntity(
                id = 3L,
                name = "MacBook Pro 14 M3 Pro (18GB/512GB)",
                category = "Laptop",
                price = 49_990_000L,
                emoji = "💻",
                description = "Hiệu năng đồ họa đỉnh cao với chip M3 Pro, màn hình Liquid Retina XDR 120Hz.",
                stock = 25,
            ),
            ProductEntity(
                id = 4L,
                name = "Dell XPS 13 Plus 9320 Core i7",
                category = "Laptop",
                price = 38_500_000L,
                emoji = "💻",
                description = "Thiết kế tương lai viền vô cực siêu mỏng nhẹ, bàn phím liền mạch và touchpad tàng hình.",
                stock = 30,
            ),
            ProductEntity(
                id = 5L,
                name = "AirPods Pro 2 MagSafe USB-C",
                category = "Audio",
                price = 5_990_000L,
                emoji = "🎧",
                description = "Chống ồn chủ động gấp 2 lần, Adaptive Audio tự động thích ứng môi trường.",
                stock = 80,
            ),
            ProductEntity(
                id = 6L,
                name = "Sony WH-1000XM5 Noise Canceling",
                category = "Audio",
                price = 7_490_000L,
                emoji = "🎧",
                description = "Tai nghe chụp tai chống ồn hàng đầu thế giới với bộ xử lý V1 + QN1 cao cấp.",
                stock = 40,
            ),
            ProductEntity(
                id = 7L,
                name = "iPad Air 11 M2 128GB Wifi",
                category = "Tablet",
                price = 16_490_000L,
                emoji = "📋",
                description = "Sức mạnh từ chip Apple M2, hỗ trợ Apple Pencil Pro thế hệ mới nhất.",
                stock = 60,
            ),
        )
    }

    /**
     * Seeds initial fixtures into the database idempotently.
     * Uses fixed IDs and INSERT OR IGNORE so running multiple times causes no duplicates,
     * no constraint violations, and no overwriting of modified user balances.
     */
    suspend fun seed(db: AppDatabase) {
        db.userDao().insertAll(TestFixtures.initialUsers())
        db.userDao().getByUsername(TestFixtures.CUSTOMER_USERNAME)?.let { existing ->
            val needsNameFix = existing.fullName.equals("Nguyễn Văn Khách", ignoreCase = true)
            val needsEmailFix = existing.email.equals("khach.nguyen@example.com", ignoreCase = true) ||
                existing.email.contains("mebank", ignoreCase = true) ||
                existing.email.equals("quan.pham@urbank.vn", ignoreCase = true)
            val needsCccdFix = existing.cccd.isBlank()
            val needsDobFix = existing.dateOfBirth.isBlank()
            if (needsNameFix || needsEmailFix || needsCccdFix || needsDobFix) {
                db.userDao().update(
                    existing.copy(
                        fullName = if (needsNameFix) "Phạm Minh Quân" else existing.fullName,
                        email = if (needsEmailFix) "quan.pham@urbanking.vn" else existing.email,
                        cccd = if (needsCccdFix) "079200012345" else existing.cccd,
                        dateOfBirth = if (needsDobFix) "15/05/1995" else existing.dateOfBirth,
                    ),
                )
            }
        }
        db.userDao().getByUsername(TestFixtures.OFFICER_USERNAME)?.let { officer ->
            val needsOfficerEmail = officer.email.contains("mebank", ignoreCase = true) ||
                officer.email.equals("canbo.tran@urbank.vn", ignoreCase = true)
            val needsOfficerCccd = officer.cccd.isBlank()
            val needsOfficerDob = officer.dateOfBirth.isBlank()
            if (needsOfficerEmail || needsOfficerCccd || needsOfficerDob) {
                db.userDao().update(
                    officer.copy(
                        email = if (needsOfficerEmail) "canbo.tran@urbanking.vn" else officer.email,
                        cccd = if (needsOfficerCccd) "079090054321" else officer.cccd,
                        dateOfBirth = if (needsOfficerDob) "10/10/1990" else officer.dateOfBirth,
                    ),
                )
            }
        }
        db.accountDao().insertAll(TestFixtures.initialAccounts())
        db.externalBankDao().insertAll(TestFixtures.initialExternalBanks())
        db.branchDao().insertAll(TestFixtures.initialBranches())
        db.billDao().insertAll(TestFixtures.initialBills())
        db.chatIntentDao().insertAll(TestFixtures.initialChatIntents())

        // Lifestyle ecosystem fixtures
        db.flightDao().insertFlights(TestFixtures.initialFlights())
        db.hotelDao().insertHotels(TestFixtures.initialHotels())
        db.cinemaDao().insertMovies(TestFixtures.initialMovies())
        db.cinemaDao().insertCinemas(TestFixtures.initialCinemas())
        db.shopDao().insertProducts(TestFixtures.initialProducts())
    }
}
