package com.mmlab.sudofun.domain.solver // حزمة المحلّل

/** أدوات أقنعة البتات: البت (d-1) يعني أن الرقم d مرشّح. */
object Bits {
    /** قناع رقم واحد. */
    fun bit(d: Int): Int = 1 shl (d - 1) // إزاحة
    /** هل الرقم موجود في القناع؟ */
    fun has(mask: Int, d: Int): Boolean = mask and bit(d) != 0 // الفحص
    /** عدد الأرقام في القناع. */
    fun count(mask: Int): Int = Integer.bitCount(mask) // العد
    /** الرقم الوحيد في قناع ذي بت واحد. */
    fun single(mask: Int): Int = Integer.numberOfTrailingZeros(mask) + 1 // موضع البت
    /** قائمة الأرقام في القناع تصاعديًا. */
    fun digits(mask: Int): List<Int> { // التحويل
        val out = ArrayList<Int>(9) // القائمة
        var m = mask // نسخة
        while (m != 0) { val low = m and -m; out += Integer.numberOfTrailingZeros(low) + 1; m = m xor low } // أصغر بت كل مرة
        return out // النتيجة
    }
    /** قناع من قائمة أرقام. */
    fun of(ds: Iterable<Int>): Int = ds.fold(0) { m, d -> m or bit(d) } // الدمج
}
