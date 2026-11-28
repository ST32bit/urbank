package com.mebanking.app.ui.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Unified Lucide-inspired linear icon set for ME Banking HomeScreen.
 * Every icon shares an exact 1.75px stroke weight, round caps/joins, and 24dp viewport
 * so the grid, quick actions, transactions, and lifestyle cards stay visually cohesive.
 */
object MEBankingIcons {

    private const val STROKE_WIDTH = 1.75f

    private fun buildLucideIcon(
        name: String,
        vararg paths: String,
    ): ImageVector {
        val builder = ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        paths.forEach { pathData ->
            val nodes = PathParser().parsePathString(pathData).toNodes()
            builder.addPath(
                pathData = nodes,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = STROKE_WIDTH,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return builder.build()
    }

    // ── Quick Actions (4) ────────────────────────────────────────────────────
    val Transfer: ImageVector by lazy {
        buildLucideIcon(
            "LucideTransfer",
            "M8 3 L4 7 L8 11",
            "M4 7 H20",
            "M16 21 L20 17 L16 13",
            "M20 17 H4",
        )
    }

    val QrCode: ImageVector by lazy {
        buildLucideIcon(
            "LucideQrCode",
            "M4 3 H8 A1 1 0 0 1 9 4 V8 A1 1 0 0 1 8 9 H4 A1 1 0 0 1 3 8 V4 A1 1 0 0 1 4 3 Z",
            "M16 3 H20 A1 1 0 0 1 21 4 V8 A1 1 0 0 1 20 9 H16 A1 1 0 0 1 15 8 V4 A1 1 0 0 1 16 3 Z",
            "M4 15 H8 A1 1 0 0 1 9 16 V20 A1 1 0 0 1 8 21 H4 A1 1 0 0 1 3 20 V16 A1 1 0 0 1 4 15 Z",
            "M15 15 H17 V17 H15 Z",
            "M20 15 V17",
            "M15 21 H17",
            "M19 19 H21 V21",
        )
    }

    val Deposit: ImageVector by lazy {
        buildLucideIcon(
            "LucideDeposit",
            "M12 4 V15",
            "M7 10 L12 15 L17 10",
            "M5 20 H19",
        )
    }

    val Statement: ImageVector by lazy {
        buildLucideIcon(
            "LucideStatement",
            "M4 2 V22 L6 21 L8 22 L10 21 L12 22 L14 21 L16 22 L18 21 L20 22 V2 L18 3 L16 2 L14 3 L12 2 L10 3 L8 2 L6 3 Z",
            "M8 8 H16",
            "M8 12 H16",
            "M8 16 H13",
        )
    }

    // ── Service Grid (12) ────────────────────────────────────────────────────
    val Banknote: ImageVector by lazy {
        buildLucideIcon(
            "LucideBanknote",
            "M4 6 H20 A2 2 0 0 1 22 8 V16 A2 2 0 0 1 20 18 H4 A2 2 0 0 1 2 16 V8 A2 2 0 0 1 4 6 Z",
            "M14.5 12 A2.5 2.5 0 1 1 9.5 12 A2.5 2.5 0 1 1 14.5 12 Z",
            "M6 12 H6.01",
            "M18 12 H18.01",
        )
    }

    val Zap: ImageVector by lazy {
        buildLucideIcon(
            "LucideZap",
            "M13 2 L4 14 H11 L10 22 L20 10 H13 L14 2 Z",
        )
    }

    val Savings: ImageVector by lazy {
        buildLucideIcon(
            "LucideSavings",
            "M19 5 C17.5 5 16.2 6.4 16 7 C12.5 5.5 5 6.7 5 12 C5 13.8 5 15 7 16.5 V20 H11 V18 H14 V20 H18 V16 C19 15.5 19.7 15 20 14 H22 V10 H20 C20 9 19.5 8.5 19 8 V5 Z",
            "M2 9 V10 C2 11.1 2.9 12 4 12 H5",
            "M16 11 H16.01",
        )
    }

    val CreditCard: ImageVector by lazy {
        buildLucideIcon(
            "LucideCreditCard",
            "M4 5 H20 A2 2 0 0 1 22 7 V17 A2 2 0 0 1 20 19 H4 A2 2 0 0 1 2 17 V7 A2 2 0 0 1 4 5 Z",
            "M2 10 H22",
            "M6 15 H10",
        )
    }

    val Analytics: ImageVector by lazy {
        buildLucideIcon(
            "LucideAnalytics",
            "M3 3 V19 A2 2 0 0 0 5 21 H21",
            "M18 17 V9",
            "M13 17 V5",
            "M8 17 V14",
        )
    }

    val Gift: ImageVector by lazy {
        buildLucideIcon(
            "LucideGift",
            "M20 12 V20 A1 1 0 0 1 19 21 H5 A1 1 0 0 1 4 20 V12",
            "M3 8 H21 V12 H3 Z",
            "M12 8 V21",
            "M12 8 H7.5 A2.5 2.5 0 0 1 7.5 3 C11 3 12 8 12 8 Z",
            "M12 8 H16.5 A2.5 2.5 0 0 0 16.5 3 C13 3 12 8 12 8 Z",
        )
    }

    val Users: ImageVector by lazy {
        buildLucideIcon(
            "LucideUsers",
            "M16 21 V19 A4 4 0 0 0 12 15 H6 A4 4 0 0 0 2 19 V21",
            "M13 7 A4 4 0 1 1 5 7 A4 4 0 1 1 13 7 Z",
            "M22 21 V19 A4 4 0 0 0 19 15.13",
            "M16 3.13 A4 4 0 0 1 16 10.88",
        )
    }

    val Calculator: ImageVector by lazy {
        buildLucideIcon(
            "LucideCalculator",
            "M6 2 H18 A2 2 0 0 1 20 4 V20 A2 2 0 0 1 18 22 H6 A2 2 0 0 1 4 20 V4 A2 2 0 0 1 6 2 Z",
            "M8 6 H16",
            "M16 14 V18",
            "M8 10 H8.01",
            "M12 10 H12.01",
            "M16 10 H16.01",
            "M8 14 H8.01",
            "M12 14 H12.01",
            "M8 18 H8.01",
            "M12 18 H12.01",
        )
    }

    val CurrencyExchange: ImageVector by lazy {
        buildLucideIcon(
            "LucideCurrency",
            "M21 12 A9 9 0 1 1 3 12 A9 9 0 1 1 21 12 Z",
            "M15.5 9.2 H10.5 A1.8 1.8 0 0 0 10.5 12.8 H13.5 A1.8 1.8 0 0 1 13.5 16.4 H8.5",
            "M12 7 V18.2",
        )
    }

    val Split: ImageVector by lazy {
        buildLucideIcon(
            "LucideSplit",
            "M16 3 H21 V8",
            "M8 3 H3 V8",
            "M12 22 V13.7 A4 4 0 0 0 10.83 10.83 L3 3",
            "M15 9 L21 3",
        )
    }

    val CalendarClock: ImageVector by lazy {
        buildLucideIcon(
            "LucideCalendarClock",
            "M21 8 V6 A2 2 0 0 0 19 4 H5 A2 2 0 0 0 3 6 V19 A2 2 0 0 0 5 21 H9",
            "M16 2 V6",
            "M8 2 V6",
            "M3 10 H9",
            "M22 16 A5.5 5.5 0 1 1 11 16 A5.5 5.5 0 1 1 22 16 Z",
            "M16.5 13.8 V16 L18 17",
        )
    }

    val MapPin: ImageVector by lazy {
        buildLucideIcon(
            "LucideMapPin",
            "M20 10 C20 15 14.5 20.2 12.6 21.8 A1 1 0 0 1 11.4 21.8 C9.5 20.2 4 15 4 10 A8 8 0 0 1 20 10 Z",
            "M15 10 A3 3 0 1 1 9 10 A3 3 0 1 1 15 10 Z",
        )
    }

    // ── Transactions & Lifestyle (Unified 1.75px) ────────────────────────────
    val Coffee: ImageVector by lazy {
        buildLucideIcon(
            "LucideCoffee",
            "M17 8 H18 A4 4 0 0 1 18 16 H17",
            "M3 8 H17 V17 A4 4 0 0 1 13 21 H7 A4 4 0 0 1 3 17 Z",
            "M6 2 V4",
            "M10 2 V4",
            "M14 2 V4",
        )
    }

    val Car: ImageVector by lazy {
        buildLucideIcon(
            "LucideCar",
            "M19 17 H21 A1 1 0 0 0 22 16 V13 A2 2 0 0 0 20.5 11.1 L19 10.5 L16.7 6.3 A2 2 0 0 0 15 5 H9 A2 2 0 0 0 7.3 6.3 L5 10.5 L3.5 11.1 A2 2 0 0 0 2 13 V16 A1 1 0 0 0 3 17 H5",
            "M9 17 A2 2 0 1 1 5 17 A2 2 0 1 1 9 17 Z",
            "M19 17 A2 2 0 1 1 15 17 A2 2 0 1 1 19 17 Z",
            "M9 17 H15",
            "M5 10.5 H19",
        )
    }

    val Diamond: ImageVector by lazy {
        buildLucideIcon(
            "LucideDiamond",
            "M6 3 H18 L22 9 L12 21 L2 9 Z",
            "M2 9 H22",
            "M12 21 L8 9 L10 3",
            "M12 21 L16 9 L14 3",
        )
    }

    val ShieldCheck: ImageVector by lazy {
        buildLucideIcon(
            "LucideShieldCheck",
            "M12 22 C12 22 20 18 20 12 V5 L12 2 L4 5 V12 C4 18 12 22 12 22 Z",
            "M9 12 L11 14 L15 10",
        )
    }

    val Sparkles: ImageVector by lazy {
        buildLucideIcon(
            "LucideSparkles",
            "M12 3 L13.8 8.2 L19 10 L13.8 11.8 L12 17 L10.2 11.8 L5 10 L10.2 8.2 Z",
            "M19 16 V20",
            "M17 18 H21",
        )
    }

    val Plane: ImageVector by lazy {
        buildLucideIcon(
            "LucidePlane",
            "M2 22 H22",
            "M13 6 L20.5 10.5 L19 13 L11 9.5 L7 13 L5 12 L7.5 8 L4 5 L6 4 L10.5 6.5 L15 3 L17 4 Z",
        )
    }

    val Hotel: ImageVector by lazy {
        buildLucideIcon(
            "LucideHotel",
            "M4 21 V4 A1 1 0 0 1 5 3 H19 A1 1 0 0 1 20 4 V21",
            "M2 21 H22",
            "M9 7 H10",
            "M14 7 H15",
            "M9 11 H10",
            "M14 11 H15",
            "M10 21 V16 H14 V21",
        )
    }

    val Film: ImageVector by lazy {
        buildLucideIcon(
            "LucideFilm",
            "M4 3 H20 A1 1 0 0 1 21 4 V20 A1 1 0 0 1 20 21 H4 A1 1 0 0 1 3 20 V4 A1 1 0 0 1 4 3 Z",
            "M7 3 V21",
            "M17 3 V21",
            "M3 7.5 H7",
            "M3 12 H21",
            "M3 16.5 H7",
            "M17 7.5 H21",
            "M17 16.5 H21",
        )
    }

    val ShoppingBag: ImageVector by lazy {
        buildLucideIcon(
            "LucideShoppingBag",
            "M6 2 L3 6 V20 A2 2 0 0 0 5 22 H19 A2 2 0 0 0 21 20 V6 L18 2 Z",
            "M3 6 H21",
            "M16 10 A4 4 0 0 1 8 10",
        )
    }

    val Sliders: ImageVector by lazy {
        buildLucideIcon(
            "LucideSliders",
            "M4 21 V14",
            "M4 10 V3",
            "M12 21 V12",
            "M12 8 V3",
            "M20 21 V16",
            "M20 12 V3",
            "M2 14 H6",
            "M10 8 H14",
            "M18 16 H22",
        )
    }

    // ── Header Actions (Search & Bell) ───────────────────────────────────────
    val Search: ImageVector by lazy {
        buildLucideIcon(
            "LucideSearch",
            "M19 11 A8 8 0 1 1 3 11 A8 8 0 1 1 19 11 Z",
            "M21 21 L16.65 16.65",
        )
    }

    val Bell: ImageVector by lazy {
        buildLucideIcon(
            "LucideBell",
            "M6 8 A6 6 0 0 1 18 8 C18 15 21 17 21 17 H3 C3 17 6 15 6 8 Z",
            "M10.3 21 A1.94 1.94 0 0 0 13.7 21",
        )
    }

    val LayoutGrid: ImageVector by lazy {
        buildLucideIcon(
            "LucideLayoutGrid",
            "M4 3 H9 A1 1 0 0 1 10 4 V9 A1 1 0 0 1 9 10 H4 A1 1 0 0 1 3 9 V4 A1 1 0 0 1 4 3 Z",
            "M15 3 H20 A1 1 0 0 1 21 4 V9 A1 1 0 0 1 20 10 H15 A1 1 0 0 1 14 9 V4 A1 1 0 0 1 15 3 Z",
            "M15 14 H20 A1 1 0 0 1 21 15 V20 A1 1 0 0 1 20 21 H15 A1 1 0 0 1 14 20 V15 A1 1 0 0 1 15 14 Z",
            "M4 14 H9 A1 1 0 0 1 10 15 V20 A1 1 0 0 1 9 21 H4 A1 1 0 0 1 3 20 V15 A1 1 0 0 1 4 14 Z",
        )
    }

    val Copy: ImageVector by lazy {
        buildLucideIcon(
            "LucideCopy",
            "M10 8 H20 A2 2 0 0 1 22 10 V20 A2 2 0 0 1 20 22 H10 A2 2 0 0 1 8 20 V10 A2 2 0 0 1 10 8 Z",
            "M4 16 C2.9 16 2 15.1 2 14 V4 C2 2.9 2.9 2 4 2 H14 C15.1 2 16 2.9 16 4",
        )
    }

    val Eye: ImageVector by lazy {
        buildLucideIcon(
            "LucideEye",
            "M2 12 C4.5 7 8 5 12 5 C16 5 19.5 7 22 12 C19.5 17 16 19 12 19 C8 19 4.5 17 2 12 Z",
            "M15 12 A3 3 0 1 1 9 12 A3 3 0 1 1 15 12 Z",
        )
    }

    val EyeOff: ImageVector by lazy {
        buildLucideIcon(
            "LucideEyeOff",
            "M17.94 17.94 A10.07 10.07 0 0 1 12 19 C8 19 4.5 17 2 12 C3.2 9.6 4.9 7.8 6.9 6.6",
            "M9.9 5.2 A9.12 9.12 0 0 1 12 5 C16 5 19.5 7 22 12 C21.2 13.6 20.1 15 18.8 16.1",
            "M14.12 14.12 A3 3 0 0 1 9.88 9.88",
            "M2 2 L22 22",
        )
    }

    val Home: ImageVector by lazy {
        buildLucideIcon(
            "LucideHome",
            "M3 9 L12 2 L21 9 V20 A2 2 0 0 1 19 22 H5 A2 2 0 0 1 3 20 Z",
            "M9 22 V12 H15 V22",
        )
    }

    val User: ImageVector by lazy {
        buildLucideIcon(
            "LucideUser",
            "M19 21 V19 A4 4 0 0 0 15 15 H9 A4 4 0 0 0 5 19 V21",
            "M16 7 A4 4 0 1 1 8 7 A4 4 0 1 1 16 7 Z",
        )
    }

    val Landmark: ImageVector by lazy {
        buildLucideIcon(
            "LucideLandmark",
            "M3 22 H21",
            "M6 18 V11",
            "M10 18 V11",
            "M14 18 V11",
            "M18 18 V11",
            "M12 2 L20 7 H4 Z",
        )
    }

    val MoreHoriz: ImageVector by lazy {
        buildLucideIcon(
            "LucideMoreHoriz",
            "M13 12 A1 1 0 1 1 11 12 A1 1 0 1 1 13 12 Z",
            "M20 12 A1 1 0 1 1 18 12 A1 1 0 1 1 20 12 Z",
            "M6 12 A1 1 0 1 1 4 12 A1 1 0 1 1 6 12 Z",
        )
    }

    val Target: ImageVector by lazy {
        buildLucideIcon(
            "LucideTarget",
            "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 Z",
            "M18 12 A6 6 0 1 1 6 12 A6 6 0 1 1 18 12 Z",
            "M14 12 A2 2 0 1 1 10 12 A2 2 0 1 1 14 12 Z",
        )
    }

    val Smartphone: ImageVector by lazy {
        buildLucideIcon(
            "LucideSmartphone",
            "M7 2 H17 A2 2 0 0 1 19 4 V20 A2 2 0 0 1 17 22 H7 A2 2 0 0 1 5 20 V4 A2 2 0 0 1 7 2 Z",
            "M12 18 H12.01",
        )
    }

    val Laptop: ImageVector by lazy {
        buildLucideIcon(
            "LucideLaptop",
            "M20 16 V7 A2 2 0 0 0 18 5 H6 A2 2 0 0 0 4 7 V16 M2 20 H22",
        )
    }

    val GraduationCap: ImageVector by lazy {
        buildLucideIcon(
            "LucideGraduationCap",
            "M22 10 V15 M2 10 L12 5 L22 10 L12 15 Z",
            "M6 12 V17 C9 20 15 20 18 17 V12",
        )
    }

    val Lock: ImageVector by lazy {
        buildLucideIcon(
            "LucideLock",
            "M7 11 V7 A5 5 0 0 1 17 7 V11",
            "M5 11 H19 A2 2 0 0 1 21 13 V20 A2 2 0 0 1 19 22 H5 A2 2 0 0 1 3 20 V13 A2 2 0 0 1 5 11 Z",
        )
    }

    val LockOpen: ImageVector by lazy {
        buildLucideIcon(
            "LucideLockOpen",
            "M7 11 V7 A5 5 0 0 1 16.9 6",
            "M5 11 H19 A2 2 0 0 1 21 13 V20 A2 2 0 0 1 19 22 H5 A2 2 0 0 1 3 20 V13 A2 2 0 0 1 5 11 Z",
        )
    }

    val Globe: ImageVector by lazy {
        buildLucideIcon(
            "LucideGlobe",
            "M22 12 A10 10 0 1 1 2 12 A10 10 0 1 1 22 12 Z",
            "M2 12 H22",
            "M12 2 A14.5 14.5 0 0 0 12 22 A14.5 14.5 0 0 0 12 2 Z",
        )
    }

    val KeyRound: ImageVector by lazy {
        buildLucideIcon(
            "LucideKeyRound",
            "M2 18 V22 H6 L12.5 15.5 A5.5 5.5 0 1 0 8.5 11.5 L2 18 Z",
            "M17 7 A1 1 0 1 1 15 7 A1 1 0 1 1 17 7 Z",
        )
    }

    val ChevronRight: ImageVector by lazy {
        buildLucideIcon(
            "LucideChevronRight",
            "M9 18 L15 12 L9 6",
        )
    }

    val Phone: ImageVector by lazy {
        buildLucideIcon(
            "LucidePhone",
            "M22 16.92 V19.92 A2 2 0 0 1 19.82 21.92 A19.79 19.79 0 0 1 11.19 18.85 A19.5 19.5 0 0 1 5.19 12.85 A19.79 19.79 0 0 1 2.12 4.18 A2 2 0 0 1 4.11 2 H7.11 A2 2 0 0 1 9.11 3.72 C9.24 4.68 9.47 5.62 9.81 6.53 A2 2 0 0 1 9.36 8.64 L8.09 9.91 A16 16 0 0 0 14.09 15.91 L15.36 14.64 A2 2 0 0 1 17.47 14.19 C18.38 14.53 19.32 14.76 20.28 14.89 A2 2 0 0 1 22 16.92 Z",
        )
    }

    val QrCodeScan: ImageVector by lazy {
        buildLucideIcon(
            "LucideQrCodeScan",
            "M3 7 V5 A2 2 0 0 1 5 3 H7",
            "M17 3 H19 A2 2 0 0 1 21 5 V7",
            "M21 17 V19 A2 2 0 0 1 19 21 H17",
            "M7 21 H5 A2 2 0 0 1 3 19 V17",
            "M7 7 H10 V10 H7 Z",
            "M14 7 H17 V10 H14 Z",
            "M7 14 H10 V17 H7 Z",
            "M14 14 H17 V17",
            "M3 12 H21",
        )
    }
}
