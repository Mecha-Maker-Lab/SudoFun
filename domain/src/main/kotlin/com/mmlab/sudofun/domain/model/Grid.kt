package com.mmlab.sudofun.domain.model // حزمة النماذج

/** نوع "البيت" (الوحدة التي يجب أن تحتوي كل الأرقام مرة واحدة). */
enum class HouseKind { ROW, COL, BOX, DIAG } // صف، عمود، مربع، قطر

/**
 * هندسة الشبكة: الحجم وأبعاد المربعات وهل القطران قيد إضافي.
 * كل الحسابات (البيوت والجيران) تُحسب مرة واحدة هنا وتُستخدم في المحلّل والمولّد والواجهة.
 * @param size عدد الصفوف = عدد الأعمدة = أكبر رقم.
 * @param boxRows عدد صفوف المربع. @param boxCols عدد أعمدة المربع.
 * @param diagonals هل يجب أن يحتوي القطران الرئيسيان على كل الأرقام (سودوكو X).
 */
class Grid private constructor(val size: Int, val boxRows: Int, val boxCols: Int, val diagonals: Boolean) {
    /** عدد الخلايا. */
    val cellCount: Int = size * size // مثل 81
    /** قناع كل الأرقام: البت d-1 يمثل الرقم d. */
    val allMask: Int = (1 shl size) - 1 // مثل 0b111111111
    /** خلايا كل بيت (صفوف ثم أعمدة ثم مربعات ثم أقطار). */
    val houses: List<IntArray> // القائمة
    /** نوع كل بيت. */
    val houseKinds: List<HouseKind> // الأنواع
    /** رقم البيت داخل نوعه (الصف 0، العمود 3...). */
    val houseOrdinal: IntArray // الترتيب
    /** البيوت التي تحتوي كل خلية. */
    val cellHouses: Array<IntArray> // لكل خلية
    /** جيران كل خلية (يشاركونها بيتًا واحدًا على الأقل). */
    val peers: Array<IntArray> // لكل خلية

    init {
        val hs = mutableListOf<IntArray>() // البيوت
        val kinds = mutableListOf<HouseKind>() // الأنواع
        val ords = mutableListOf<Int>() // الترتيب
        for (r in 0 until size) { hs += IntArray(size) { c -> r * size + c }; kinds += HouseKind.ROW; ords += r } // الصفوف
        for (c in 0 until size) { hs += IntArray(size) { r -> r * size + c }; kinds += HouseKind.COL; ords += c } // الأعمدة
        val boxesAcross = size / boxCols // عدد المربعات أفقيًا
        for (b in 0 until size) { // المربعات
            val br = (b / boxesAcross) * boxRows; val bc = (b % boxesAcross) * boxCols // زاوية المربع
            hs += IntArray(size) { i -> (br + i / boxCols) * size + bc + i % boxCols }; kinds += HouseKind.BOX; ords += b // خلايا المربع
        }
        if (diagonals) { // القطران
            hs += IntArray(size) { i -> i * size + i }; kinds += HouseKind.DIAG; ords += 0 // القطر الرئيسي (من أعلى اليسار)
            hs += IntArray(size) { i -> i * size + (size - 1 - i) }; kinds += HouseKind.DIAG; ords += 1 // القطر المعاكس
        }
        houses = hs; houseKinds = kinds; houseOrdinal = ords.toIntArray() // الحفظ
        cellHouses = Array(cellCount) { cell -> hs.indices.filter { h -> cell in hs[h] }.toIntArray() } // بيوت كل خلية
        peers = Array(cellCount) { cell -> cellHouses[cell].flatMap { h -> hs[h].toList() }.filter { it != cell }.distinct().sorted().toIntArray() } // الجيران
    }

    /** صف الخلية. */
    fun row(cell: Int): Int = cell / size // القسمة
    /** عمود الخلية. */
    fun col(cell: Int): Int = cell % size // الباقي
    /** رقم مربع الخلية. */
    fun box(cell: Int): Int = (row(cell) / boxRows) * (size / boxCols) + col(cell) / boxCols // الحساب
    /** هل الخليتان جارتان؟ */
    fun arePeers(a: Int, b: Int): Boolean = a != b && peers[a].binarySearch(b) >= 0 // البحث الثنائي (الجيران مرتبة)
    /** بيوت الخطوط فقط (صفوف وأعمدة) لتقنيات الأسماك مثل X-Wing. */
    fun lineHouses(kind: HouseKind): List<Int> = houses.indices.filter { houseKinds[it] == kind } // الفهارس

    companion object { // الشبكات المعرّفة مسبقًا
        /** الكلاسيكية 9×9. */
        val CLASSIC = Grid(9, 3, 3, false) // 9×9
        /** القطرية X 9×9. */
        val DIAGONAL = Grid(9, 3, 3, true) // مع القطرين
        /** الأطفال 4×4 (مربعات 2×2). */
        val KIDS4 = Grid(4, 2, 2, false) // 4×4
        /** الأطفال 6×6 (مربعات صفان × 3 أعمدة). */
        val KIDS6 = Grid(6, 2, 3, false) // 6×6
    }
}
