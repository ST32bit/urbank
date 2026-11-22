package com.mebanking.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mebanking.app.data.local.dao.AccountDao
import com.mebanking.app.data.local.dao.BillDao
import com.mebanking.app.data.local.dao.BranchDao
import com.mebanking.app.data.local.dao.ChatIntentDao
import com.mebanking.app.data.local.dao.ExternalBankDao
import com.mebanking.app.data.local.dao.OtpCodeDao
import com.mebanking.app.data.local.dao.TransactionDao
import com.mebanking.app.data.local.dao.UserDao
import com.mebanking.app.data.local.dao.lifestyle.CinemaDao
import com.mebanking.app.data.local.dao.lifestyle.FlightDao
import com.mebanking.app.data.local.dao.lifestyle.HotelDao
import com.mebanking.app.data.local.dao.lifestyle.ShopDao
import com.mebanking.app.data.local.entity.AccountEntity
import com.mebanking.app.data.local.entity.BillEntity
import com.mebanking.app.data.local.entity.BranchEntity
import com.mebanking.app.data.local.entity.ChatIntentEntity
import com.mebanking.app.data.local.entity.ExternalBankEntity
import com.mebanking.app.data.local.entity.OtpCodeEntity
import com.mebanking.app.data.local.entity.TransactionEntity
import com.mebanking.app.data.local.entity.UserEntity
import com.mebanking.app.data.local.entity.lifestyle.CinemaBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.CinemaEntity
import com.mebanking.app.data.local.entity.lifestyle.FlightBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.FlightEntity
import com.mebanking.app.data.local.entity.lifestyle.HotelBookingEntity
import com.mebanking.app.data.local.entity.lifestyle.HotelEntity
import com.mebanking.app.data.local.entity.lifestyle.MovieEntity
import com.mebanking.app.data.local.entity.lifestyle.OrderEntity
import com.mebanking.app.data.local.entity.lifestyle.OrderItemEntity
import com.mebanking.app.data.local.entity.lifestyle.ProductEntity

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
    ],
    version = 3,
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
    abstract fun flightDao(): FlightDao
    abstract fun hotelDao(): HotelDao
    abstract fun cinemaDao(): CinemaDao
    abstract fun shopDao(): ShopDao

    companion object {
        const val DATABASE_NAME = "mebanking.db"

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
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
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
