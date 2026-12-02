package com.urbank.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.urbank.app.data.local.dao.AccountDao
import com.urbank.app.data.local.dao.BankCardDao
import com.urbank.app.data.local.dao.BeneficiaryDao
import com.urbank.app.data.local.dao.BillDao
import com.urbank.app.data.local.dao.BranchDao
import com.urbank.app.data.local.dao.ChatIntentDao
import com.urbank.app.data.local.dao.ExternalBankDao
import com.urbank.app.data.local.dao.LoyaltyDao
import com.urbank.app.data.local.dao.NotificationDao
import com.urbank.app.data.local.dao.OtpCodeDao
import com.urbank.app.data.local.dao.SavingsDao
import com.urbank.app.data.local.dao.ScheduledTransferDao
import com.urbank.app.data.local.dao.SecurityDao
import com.urbank.app.data.local.dao.SplitBillDao
import com.urbank.app.data.local.dao.TransactionDao
import com.urbank.app.data.local.dao.UserDao
import com.urbank.app.data.local.dao.WealthDao
import com.urbank.app.data.local.dao.lifestyle.CinemaDao
import com.urbank.app.data.local.dao.lifestyle.FlightDao
import com.urbank.app.data.local.dao.lifestyle.HotelDao
import com.urbank.app.data.local.dao.lifestyle.ShopDao
import com.urbank.app.data.local.entity.AccountEntity
import com.urbank.app.data.local.entity.BankCardEntity
import com.urbank.app.data.local.entity.BeneficiaryEntity
import com.urbank.app.data.local.entity.BillEntity
import com.urbank.app.data.local.entity.BranchEntity
import com.urbank.app.data.local.entity.ChatIntentEntity
import com.urbank.app.data.local.entity.CounterWithdrawalEntity
import com.urbank.app.data.local.entity.ExternalBankEntity
import com.urbank.app.data.local.entity.LimitChangeRequestEntity
import com.urbank.app.data.local.entity.LoginAuditLogEntity
import com.urbank.app.data.local.entity.LoyaltyProfileEntity
import com.urbank.app.data.local.entity.NotificationEntity
import com.urbank.app.data.local.entity.OfficerSupportRequestEntity
import com.urbank.app.data.local.entity.OtpCodeEntity
import com.urbank.app.data.local.entity.PointTransactionEntity
import com.urbank.app.data.local.entity.RedeemedVoucherEntity
import com.urbank.app.data.local.entity.SavingsGoalEntity
import com.urbank.app.data.local.entity.ScheduledTransferEntity
import com.urbank.app.data.local.entity.SecurityProfileEntity
import com.urbank.app.data.local.entity.SplitBillGroupEntity
import com.urbank.app.data.local.entity.SplitParticipantEntity
import com.urbank.app.data.local.entity.TermDepositEntity
import com.urbank.app.data.local.entity.TransactionEntity
import com.urbank.app.data.local.entity.TrustedDeviceEntity
import com.urbank.app.data.local.entity.UserEntity
import com.urbank.app.data.local.entity.WealthHoldingEntity
import com.urbank.app.data.local.entity.lifestyle.CinemaBookingEntity
import com.urbank.app.data.local.entity.lifestyle.CinemaEntity
import com.urbank.app.data.local.entity.lifestyle.FlightBookingEntity
import com.urbank.app.data.local.entity.lifestyle.FlightEntity
import com.urbank.app.data.local.entity.lifestyle.HotelBookingEntity
import com.urbank.app.data.local.entity.lifestyle.HotelEntity
import com.urbank.app.data.local.entity.lifestyle.MovieEntity
import com.urbank.app.data.local.entity.lifestyle.OrderEntity
import com.urbank.app.data.local.entity.lifestyle.OrderItemEntity
import com.urbank.app.data.local.entity.lifestyle.ProductEntity

@Database(
    entities = [
        UserEntity::class,
        AccountEntity::class,
        TransactionEntity::class,
        OtpCodeEntity::class,
        BillEntity::class,
        ExternalBankEntity::class,
        BranchEntity::class,
        ChatIntentEntity::class,
        FlightEntity::class,
        FlightBookingEntity::class,
        HotelEntity::class,
        HotelBookingEntity::class,
        MovieEntity::class,
        CinemaEntity::class,
        CinemaBookingEntity::class,
        ProductEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        BeneficiaryEntity::class,
        BankCardEntity::class,
        NotificationEntity::class,
        SavingsGoalEntity::class,
        TermDepositEntity::class,
        WealthHoldingEntity::class,
        LoyaltyProfileEntity::class,
        RedeemedVoucherEntity::class,
        PointTransactionEntity::class,
        SecurityProfileEntity::class,
        TrustedDeviceEntity::class,
        LoginAuditLogEntity::class,
        LimitChangeRequestEntity::class,
        CounterWithdrawalEntity::class,
        OfficerSupportRequestEntity::class,
        ScheduledTransferEntity::class,
        SplitBillGroupEntity::class,
        SplitParticipantEntity::class,
    ],
    version = 6,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao
    abstract fun otpCodeDao(): OtpCodeDao
    abstract fun billDao(): BillDao
    abstract fun externalBankDao(): ExternalBankDao
    abstract fun branchDao(): BranchDao
    abstract fun chatIntentDao(): ChatIntentDao
    abstract fun beneficiaryDao(): BeneficiaryDao
    abstract fun bankCardDao(): BankCardDao
    abstract fun notificationDao(): NotificationDao
    abstract fun savingsDao(): SavingsDao
    abstract fun wealthDao(): WealthDao
    abstract fun loyaltyDao(): LoyaltyDao
    abstract fun securityDao(): SecurityDao
    abstract fun scheduledTransferDao(): ScheduledTransferDao
    abstract fun splitBillDao(): SplitBillDao

    suspend fun <R> runInTransactionSuspend(block: suspend () -> R): R =
        withTransaction { block() }
    abstract fun flightDao(): FlightDao
    abstract fun hotelDao(): HotelDao
    abstract fun cinemaDao(): CinemaDao
    abstract fun shopDao(): ShopDao

    companion object {
        const val DATABASE_NAME = "urbank.db"

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN idempotency_key TEXT DEFAULT NULL")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_transactions_idempotency_key ON transactions(idempotency_key)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS flights (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        flight_number TEXT NOT NULL,
                        airline TEXT NOT NULL,
                        departure_city TEXT NOT NULL,
                        arrival_city TEXT NOT NULL,
                        departure_time TEXT NOT NULL,
                        arrival_time TEXT NOT NULL,
                        price INTEGER NOT NULL,
                        total_seats INTEGER NOT NULL,
                        available_seats INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS flight_bookings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        user_id INTEGER NOT NULL,
                        flight_id INTEGER NOT NULL,
                        passenger_name TEXT NOT NULL,
                        seat_number TEXT NOT NULL,
                        total_amount INTEGER NOT NULL,
                        booking_code TEXT NOT NULL,
                        status TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                        FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_flight_bookings_user_id ON flight_bookings(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_flight_bookings_flight_id ON flight_bookings(flight_id)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_flight_bookings_booking_code ON flight_bookings(booking_code)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS hotels (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        city TEXT NOT NULL,
                        address TEXT NOT NULL,
                        star_rating REAL NOT NULL,
                        price_per_night INTEGER NOT NULL,
                        amenities TEXT NOT NULL,
                        description TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS hotel_bookings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        user_id INTEGER NOT NULL,
                        hotel_id INTEGER NOT NULL,
                        guest_name TEXT NOT NULL,
                        room_type TEXT NOT NULL,
                        check_in_date TEXT NOT NULL,
                        check_out_date TEXT NOT NULL,
                        nights INTEGER NOT NULL,
                        total_amount INTEGER NOT NULL,
                        booking_code TEXT NOT NULL,
                        status TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                        FOREIGN KEY (hotel_id) REFERENCES hotels(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_hotel_bookings_user_id ON hotel_bookings(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_hotel_bookings_hotel_id ON hotel_bookings(hotel_id)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_hotel_bookings_booking_code ON hotel_bookings(booking_code)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS movies (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        genre TEXT NOT NULL,
                        duration_minutes INTEGER NOT NULL,
                        poster_emoji TEXT NOT NULL,
                        rating REAL NOT NULL,
                        release_status TEXT NOT NULL,
                        description TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cinemas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        address TEXT NOT NULL,
                        showtimes TEXT NOT NULL,
                        price_per_seat INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cinema_bookings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        user_id INTEGER NOT NULL,
                        movie_id INTEGER NOT NULL,
                        cinema_id INTEGER NOT NULL,
                        movie_title TEXT NOT NULL,
                        cinema_name TEXT NOT NULL,
                        showtime TEXT NOT NULL,
                        seats TEXT NOT NULL,
                        total_amount INTEGER NOT NULL,
                        booking_code TEXT NOT NULL,
                        status TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                        FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
                        FOREIGN KEY (cinema_id) REFERENCES cinemas(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cinema_bookings_user_id ON cinema_bookings(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cinema_bookings_movie_id ON cinema_bookings(movie_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cinema_bookings_cinema_id ON cinema_bookings(cinema_id)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_cinema_bookings_booking_code ON cinema_bookings(booking_code)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS products (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        price INTEGER NOT NULL,
                        emoji TEXT NOT NULL,
                        description TEXT NOT NULL,
                        stock INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS orders (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        user_id INTEGER NOT NULL,
                        total_amount INTEGER NOT NULL,
                        shipping_address TEXT NOT NULL,
                        contact_phone TEXT NOT NULL,
                        item_count INTEGER NOT NULL,
                        order_code TEXT NOT NULL,
                        status TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_orders_user_id ON orders(user_id)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_orders_order_code ON orders(order_code)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS order_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        order_id INTEGER NOT NULL,
                        product_id INTEGER NOT NULL,
                        product_name TEXT NOT NULL,
                        unit_price INTEGER NOT NULL,
                        quantity INTEGER NOT NULL,
                        total_price INTEGER NOT NULL,
                        FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                        FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_order_items_order_id ON order_items(order_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_order_items_product_id ON order_items(product_id)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS beneficiaries (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        account_number TEXT NOT NULL,
                        recipient_name TEXT NOT NULL,
                        nickname TEXT NOT NULL,
                        bank_name TEXT NOT NULL,
                        bank_bin TEXT NOT NULL,
                        avatar_emoji TEXT NOT NULL,
                        is_favorite INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_beneficiaries_user_id ON beneficiaries(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS bank_cards (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        user_id INTEGER NOT NULL,
                        account_id INTEGER NOT NULL,
                        card_number TEXT NOT NULL,
                        card_holder_name TEXT NOT NULL,
                        expiry_date TEXT NOT NULL,
                        cvv TEXT NOT NULL,
                        card_type TEXT NOT NULL,
                        is_locked INTEGER NOT NULL,
                        is_online_payment_enabled INTEGER NOT NULL,
                        is_international_payment_enabled INTEGER NOT NULL,
                        daily_limit INTEGER NOT NULL,
                        start_gradient_hex INTEGER NOT NULL,
                        end_gradient_hex INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bank_cards_user_id ON bank_cards(user_id)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_bank_cards_account_id ON bank_cards(account_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notifications (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        user_id INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        message TEXT NOT NULL,
                        type TEXT NOT NULL,
                        amount_change INTEGER,
                        timestamp INTEGER NOT NULL,
                        is_read INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_notifications_user_id ON notifications(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS savings_goals (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        target_amount INTEGER NOT NULL,
                        current_amount INTEGER NOT NULL,
                        category_icon TEXT NOT NULL,
                        target_date INTEGER NOT NULL,
                        interest_rate REAL NOT NULL,
                        created_at INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_savings_goals_user_id ON savings_goals(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS term_deposits (
                        id TEXT NOT NULL,
                        deposit_number TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        source_account_id INTEGER NOT NULL,
                        principal_amount INTEGER NOT NULL,
                        term_months INTEGER NOT NULL,
                        interest_rate REAL NOT NULL,
                        start_date INTEGER NOT NULL,
                        maturity_date INTEGER NOT NULL,
                        rollover_option TEXT NOT NULL,
                        status TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_term_deposits_user_id ON term_deposits(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS wealth_holdings (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        product_id TEXT NOT NULL,
                        product_name TEXT NOT NULL,
                        ticker TEXT NOT NULL,
                        category TEXT NOT NULL,
                        invested_amount INTEGER NOT NULL,
                        current_value INTEGER NOT NULL,
                        expected_annual_return REAL NOT NULL,
                        purchased_at INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_wealth_holdings_user_id ON wealth_holdings(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS loyalty_profiles (
                        user_id INTEGER NOT NULL,
                        points_balance INTEGER NOT NULL,
                        total_points_earned INTEGER NOT NULL,
                        tier TEXT NOT NULL,
                        PRIMARY KEY(user_id)
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS redeemed_vouchers (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        voucher_id TEXT NOT NULL,
                        title TEXT NOT NULL,
                        brand TEXT NOT NULL,
                        code TEXT NOT NULL,
                        category TEXT NOT NULL,
                        value_vnd INTEGER NOT NULL,
                        redeemed_at INTEGER NOT NULL,
                        expires_at INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_redeemed_vouchers_user_id ON redeemed_vouchers(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS point_transactions (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        type TEXT NOT NULL,
                        points INTEGER NOT NULL,
                        description TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_point_transactions_user_id ON point_transactions(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS security_profiles (
                        user_id INTEGER NOT NULL,
                        per_transaction_limit INTEGER NOT NULL,
                        daily_transfer_limit INTEGER NOT NULL,
                        daily_bill_limit INTEGER NOT NULL,
                        daily_spent_today INTEGER NOT NULL,
                        prev_per_transaction_limit INTEGER,
                        prev_daily_transfer_limit INTEGER,
                        prev_daily_bill_limit INTEGER,
                        biometric_login_enabled INTEGER NOT NULL,
                        biometric_transaction_enabled INTEGER NOT NULL,
                        smart_otp_enabled INTEGER NOT NULL,
                        smart_otp_pin_length INTEGER NOT NULL,
                        smart_otp_pin_hash TEXT,
                        account_alias TEXT,
                        is_emergency_locked INTEGER NOT NULL,
                        privacy_shield_enabled INTEGER NOT NULL,
                        monthly_budget_vnd INTEGER NOT NULL,
                        PRIMARY KEY(user_id)
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS trusted_devices (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        device_name TEXT NOT NULL,
                        os_version TEXT NOT NULL,
                        ip_address TEXT NOT NULL,
                        location TEXT NOT NULL,
                        last_active INTEGER NOT NULL,
                        is_current_device INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_trusted_devices_user_id ON trusted_devices(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS login_audit_logs (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        device_name TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        location TEXT NOT NULL,
                        ip_address TEXT NOT NULL,
                        is_success INTEGER NOT NULL,
                        failure_reason TEXT,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_login_audit_logs_user_id ON login_audit_logs(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS scheduled_transfers (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        recipient_name TEXT NOT NULL,
                        to_account_number TEXT NOT NULL,
                        bank_name TEXT NOT NULL,
                        amount_vnd INTEGER NOT NULL,
                        frequency TEXT NOT NULL,
                        execution_day_label TEXT NOT NULL,
                        next_run_date_label TEXT NOT NULL,
                        is_active INTEGER NOT NULL,
                        execution_count INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_scheduled_transfers_user_id ON scheduled_transfers(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS split_bill_groups (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        total_amount_vnd INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        split_mode TEXT NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_split_bill_groups_user_id ON split_bill_groups(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS split_participants (
                        id TEXT NOT NULL,
                        group_id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        account_number TEXT,
                        avatar_emoji TEXT NOT NULL,
                        amount_vnd INTEGER NOT NULL,
                        is_paid INTEGER NOT NULL,
                        is_current_user INTEGER NOT NULL,
                        PRIMARY KEY(id),
                        FOREIGN KEY(group_id) REFERENCES split_bill_groups(id) ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_split_participants_group_id ON split_participants(group_id)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE security_profiles ADD COLUMN last_lock_action_at_millis INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS limit_change_requests (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        username TEXT NOT NULL,
                        full_name TEXT NOT NULL,
                        requested_per_tx_limit INTEGER NOT NULL,
                        requested_daily_transfer_limit INTEGER NOT NULL,
                        requested_daily_bill_limit INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        reviewer_note TEXT,
                        created_at INTEGER NOT NULL,
                        reviewed_at INTEGER,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_limit_change_requests_user_id ON limit_change_requests(user_id)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS counter_withdrawals (
                        ticket_code TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        account_id INTEGER NOT NULL,
                        account_number TEXT NOT NULL,
                        customer_name TEXT NOT NULL,
                        branch_name TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        status TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        dispensed_at INTEGER,
                        PRIMARY KEY(ticket_code)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_counter_withdrawals_user_id ON counter_withdrawals(user_id)")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN cccd TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN date_of_birth TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN is_login_locked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE users SET cccd = '079200012345', date_of_birth = '15/05/1995' WHERE username = 'customer1' AND cccd = ''")
                db.execSQL("UPDATE users SET cccd = '079090054321', date_of_birth = '10/10/1990' WHERE username = 'officer1' AND cccd = ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS officer_support_requests (
                        id TEXT NOT NULL,
                        user_id INTEGER NOT NULL,
                        username TEXT NOT NULL,
                        full_name TEXT NOT NULL,
                        request_type TEXT NOT NULL,
                        message TEXT NOT NULL,
                        status TEXT NOT NULL,
                        officer_reply TEXT,
                        created_at INTEGER NOT NULL,
                        reviewed_at INTEGER,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_officer_support_requests_user_id ON officer_support_requests(user_id)")
            }
        }

        val DATABASE_CALLBACK = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Enforce SQLite-level invariant triggers for non-negative balances and positive amounts
                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS trigger_account_balance_non_negative_insert
                    BEFORE INSERT ON accounts
                    FOR EACH ROW
                    WHEN NEW.balance < 0
                    BEGIN
                        SELECT RAISE(ABORT, 'Account balance cannot be negative');
                    END;
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS trigger_account_balance_non_negative_update
                    BEFORE UPDATE OF balance ON accounts
                    FOR EACH ROW
                    WHEN NEW.balance < 0
                    BEGIN
                        SELECT RAISE(ABORT, 'Account balance cannot be negative');
                    END;
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS trigger_transaction_amount_positive_insert
                    BEFORE INSERT ON transactions
                    FOR EACH ROW
                    WHEN NEW.amount <= 0
                    BEGIN
                        SELECT RAISE(ABORT, 'Transaction amount must be strictly positive');
                    END;
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TRIGGER IF NOT EXISTS trigger_bill_amount_positive_insert
                    BEFORE INSERT ON bills
                    FOR EACH ROW
                    WHEN NEW.amount <= 0
                    BEGIN
                        SELECT RAISE(ABORT, 'Bill amount must be strictly positive');
                    END;
                    """.trimIndent()
                )
            }
        }

        fun buildDatabase(context: Context, databaseName: String = DATABASE_NAME): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                databaseName,
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .addCallback(DATABASE_CALLBACK)
                .build()
        }

        fun buildInMemoryDatabase(context: Context): AppDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
            )
                .addCallback(DATABASE_CALLBACK)
                .allowMainThreadQueries()
                .build()
        }
    }
}
