package com.mmlab.sudofun.ui.game // حزمة شاشة اللعب

import androidx.compose.foundation.background // الخلفية
import androidx.compose.foundation.clickable // النقر
import androidx.compose.foundation.layout.Box // صندوق
import androidx.compose.foundation.layout.BoxWithConstraints // صندوق بقياسات
import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Row // صف
import androidx.compose.foundation.layout.aspectRatio // النسبة
import androidx.compose.foundation.layout.fillMaxSize // ملء
import androidx.compose.foundation.layout.padding // الهوامش
import androidx.compose.foundation.layout.size // الحجم
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.CompositionLocalProvider // توفير قيمة
import androidx.compose.ui.Alignment // المحاذاة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.material3.MaterialTheme // السمة
import androidx.compose.foundation.layout.wrapContentSize // حجم المحتوى
import androidx.compose.ui.draw.drawWithContent // رسم فوق المحتوى
import androidx.compose.ui.geometry.Offset // نقطة
import androidx.compose.ui.graphics.Color // لون
import androidx.compose.ui.graphics.PathEffect // خط منقّط
import androidx.compose.ui.graphics.StrokeCap // نهاية الخط
import androidx.compose.ui.platform.LocalDensity // الكثافة
import androidx.compose.ui.platform.LocalLayoutDirection // الاتجاه
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.semantics.Role // الدور
import androidx.compose.ui.semantics.contentDescription // الوصف
import androidx.compose.ui.semantics.selected // محددة
import androidx.compose.ui.semantics.semantics // الدلالات
import androidx.compose.ui.platform.testTag // وسم الخلية
import androidx.compose.ui.semantics.testTagsAsResourceId // الوسوم كمعرّفات
import androidx.compose.ui.text.font.FontWeight // سماكة الخط
import androidx.compose.ui.text.style.TextDecoration // تسطير
import androidx.compose.ui.unit.LayoutDirection // الاتجاه
import androidx.compose.ui.unit.dp // الوحدات
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.component.boardFrame // إطار السمة
import com.mmlab.sudofun.designsystem.theme.Spacing // المسافات
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import com.mmlab.sudofun.domain.model.Cage // القفص
import com.mmlab.sudofun.domain.model.Grid // الشبكة
import com.mmlab.sudofun.domain.solver.Bits // البتات
import com.mmlab.sudofun.ui.common.KidsSymbol // صور الأطفال
import com.mmlab.sudofun.ui.common.Names // الأسماء

/** ما تعرضه اللوحة (من جولة أو درس). */
data class BoardModel(
    val grid: Grid, // الشبكة
    val values: List<Int>, // القيم
    val givens: List<Int>, // المعطاة
    val notes: List<Int>, // الملاحظات
    val wrong: Set<Int> = emptySet(), // الخاطئة (مع الفحص الفوري)
    val conflicts: Set<Int> = emptySet(), // المتعارضة
    val cages: List<Cage> = emptyList(), // أقفاص Killer
    val pictures: Boolean = false, // صور الأطفال
)

/** تظليل التلميح أو الدرس. @param area خلايا البيوت المعنية. @param pattern خلايا النمط. @param target الخلية الهدف. */
data class BoardHighlight(val area: Set<Int> = emptySet(), val pattern: Set<Int> = emptySet(), val target: Int = -1) // التظليل

/**
 * لوحة السودوكو: خلايا دلالية منفصلة لقارئ الشاشة (81 في الكلاسيكي)، دائمًا من اليسار لليمين،
 * مع خطوط المربعات والأقفاص المنقطة والقطرين، وتظليل الصف والعمود والمربع والرقم نفسه.
 */
/** وسم خلايا اللوحة: يصل إلى أدوات الوصول كمعرّف موارد لتمييز الخلايا. */
const val CELL_TAG = "board_cell" // الوسم

@Composable
fun Board(model: BoardModel, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, highlight: BoardHighlight = BoardHighlight(), sameDigit: Int = 0, enabled: Boolean = true) { // اللوحة
    val c = Sudo.colors // الألوان
    val g = model.grid; val n = g.size // الشبكة
    val density = LocalDensity.current // الكثافة
    val digitFocus = if (sameDigit > 0) sameDigit else model.values.getOrElse(selected) { 0 } // الرقم المظلّل
    val peers = if (selected >= 0) g.peers[selected].toHashSet() else emptySet() // الجيران
    val cageOf = IntArray(n * n) { -1 }.also { a -> model.cages.forEachIndexed { k, cg -> cg.cells.forEach { a[it] = k } } } // قفص كل خلية
    val labelCell = model.cages.map { it.cells.min() }.toSet() // خلية رقم المجموع (أعلى اليسار)
    val desc = stringResource(R.string.cd_board) // الوصف
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { // اللوحة دائمًا LTR
        BoxWithConstraints(modifier.aspectRatio(1f).boardFrame(c, with(density) { 10.dp.toPx() }).padding(2.dp).semantics { contentDescription = desc; testTagsAsResourceId = true }) { // القياس (الوسوم تظهر كمعرّفات لأدوات الوصول والاختبار)
            val cellDp = maxWidth / n // حجم الخلية
            val cellPx = with(density) { cellDp.toPx() } // بالبكسل
            val valueSp = with(density) { (cellPx * if (n <= 6) 0.5f else 0.56f).toSp() } // حجم الرقم
            val noteSp = with(density) { (cellPx * 0.22f).toSp() } // حجم الملاحظة
            val sumSp = with(density) { (cellPx * 0.2f).toSp() } // حجم مجموع القفص
            Column(Modifier.fillMaxSize().background(c.surface).drawWithContent { // الخطوط فوق الخلايا
                drawContent() // الخلايا
                val thin = 1.dp.toPx(); val thick = Spacing.borderThick.toPx() // السماكات
                for (i in 1 until n) { // الخطوط الداخلية
                    val boxV = i % g.boxCols == 0; val boxH = i % g.boxRows == 0 // حدود المربعات
                    drawLine(if (boxV) c.ink else c.border, Offset(i * cellPx, 0f), Offset(i * cellPx, size.height), if (boxV) thick else thin) // عمودي
                    drawLine(if (boxH) c.ink else c.border, Offset(0f, i * cellPx), Offset(size.width, i * cellPx), if (boxH) thick else thin) // أفقي
                }
                if (g.diagonals) { // القطران
                    val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())) // التنقيط
                    drawLine(c.accent.copy(alpha = 0.55f), Offset(0f, 0f), Offset(size.width, size.height), 1.5.dp.toPx(), pathEffect = dash) // القطر الرئيسي
                    drawLine(c.accent.copy(alpha = 0.55f), Offset(size.width, 0f), Offset(0f, size.height), 1.5.dp.toPx(), pathEffect = dash) // القطر الآخر
                }
                if (model.cages.isNotEmpty()) { // الأقفاص المنقطة
                    val inset = cellPx * 0.08f; val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())) // الإزاحة والتنقيط
                    for (cell in 0 until n * n) { // كل خلية
                        val k = cageOf[cell]; if (k < 0) continue // بلا قفص
                        val r = cell / n; val col = cell % n; val x0 = col * cellPx; val y0 = r * cellPx // الموضع
                        fun same(rr: Int, cc: Int) = rr in 0 until n && cc in 0 until n && cageOf[rr * n + cc] == k // نفس القفص؟
                        val l = x0 + if (same(r, col - 1)) 0f else inset; val rt = x0 + cellPx - if (same(r, col + 1)) 0f else inset // الحدود الأفقية
                        val t = y0 + if (same(r - 1, col)) 0f else inset; val b = y0 + cellPx - if (same(r + 1, col)) 0f else inset // الحدود العمودية
                        val w = 1.dp.toPx() // السماكة
                        if (!same(r - 1, col)) drawLine(c.ink, Offset(l, t), Offset(rt, t), w, pathEffect = dash) // الأعلى
                        if (!same(r + 1, col)) drawLine(c.ink, Offset(l, b), Offset(rt, b), w, pathEffect = dash) // الأسفل
                        if (!same(r, col - 1)) drawLine(c.ink, Offset(l, t), Offset(l, b), w, pathEffect = dash) // اليسار
                        if (!same(r, col + 1)) drawLine(c.ink, Offset(rt, t), Offset(rt, b), w, pathEffect = dash) // اليمين
                    }
                }
                drawRect(c.ink, style = androidx.compose.ui.graphics.drawscope.Stroke(thick * 1.4f)) // الإطار الخارجي
                if (highlight.target >= 0) { // الخلية الهدف: إطار منقط بلون مميّز
                    val r = highlight.target / n; val col = highlight.target % n // الموضع
                    drawRect(c.accent, Offset(col * cellPx + 2.dp.toPx(), r * cellPx + 2.dp.toPx()), androidx.compose.ui.geometry.Size(cellPx - 4.dp.toPx(), cellPx - 4.dp.toPx()), style = androidx.compose.ui.graphics.drawscope.Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx())), cap = StrokeCap.Round)) // الإطار
                }
            }) {
                for (r in 0 until n) Row { // الصفوف
                    for (col in 0 until n) { // الأعمدة
                        val i = r * n + col // الفهرس
                        Cell(i, r, col, model, cellDp, valueSp, noteSp, sumSp, selected == i, i in peers, digitFocus != 0 && model.values[i] == digitFocus, i in highlight.area, i in highlight.pattern, if (i in labelCell) model.cages[cageOf[i]].sum else 0, enabled) { onSelect(i) } // الخلية
                    }
                }
            }
        }
    }
}

/** خلية واحدة مع وصفها الدلالي. */
@Composable
private fun Cell(i: Int, r: Int, col: Int, m: BoardModel, cellDp: androidx.compose.ui.unit.Dp, valueSp: androidx.compose.ui.unit.TextUnit, noteSp: androidx.compose.ui.unit.TextUnit, sumSp: androidx.compose.ui.unit.TextUnit, isSel: Boolean, isPeer: Boolean, isSame: Boolean, inArea: Boolean, inPattern: Boolean, cageSum: Int, enabled: Boolean, onClick: () -> Unit) { // الخلية
    val c = Sudo.colors // الألوان
    val v = m.values[i]; val given = m.givens[i] != 0; val wrong = i in m.wrong; val conflict = i in m.conflicts // الحالة
    val bg = when { isSel -> c.accentSoft; inPattern -> c.accentSoft; inArea -> c.peer; isSame -> c.accentSoft; isPeer -> c.peer; else -> Color.Transparent } // الخلفية
    val parts = mutableListOf(stringResource(R.string.cd_cell, r + 1, col + 1)) // أجزاء الوصف
    if (v != 0) parts += if (m.pictures) stringResource(Names.kidsPicture(v)) else v.toString() else parts += stringResource(R.string.cd_cell_empty) // القيمة
    if (given) parts += stringResource(R.string.cd_cell_given) // معطاة
    if (wrong) parts += stringResource(R.string.cd_cell_wrong) else if (conflict) parts += stringResource(R.string.cd_cell_conflict) // خطأ
    if (v == 0 && m.notes[i] != 0) parts += stringResource(R.string.cd_cell_notes, Bits.digits(m.notes[i]).joinToString(" ")) // الملاحظات
    if (cageSum > 0) parts += stringResource(R.string.cd_cage, cageSum) // مجموع القفص
    val label = parts.joinToString(", ") // الوصف الكامل
    Box(Modifier.size(cellDp).background(bg).then(if (isSel) Modifier.drawWithContent { drawContent(); drawRect(c.accent, style = androidx.compose.ui.graphics.drawscope.Stroke(2.5.dp.toPx())) } else Modifier) // الخلفية وإطار التحديد (شكل لا لون فقط)
        .then(if (enabled) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier).semantics(mergeDescendants = true) { contentDescription = label; selected = isSel }.testTag(CELL_TAG), contentAlignment = Alignment.Center) { // النقر (فقط في اللوحة التفاعلية) والدلالات
        if (cageSum > 0) Text(cageSum.toString(), style = tightText(sumSp), color = c.ink, fontWeight = FontWeight.Medium, softWrap = false, modifier = Modifier.align(Alignment.TopStart).padding(start = 3.dp, top = 3.dp)) // مجموع القفص
        if (v != 0) { // رقم أو صورة
            val color = when { wrong || conflict -> c.error; given -> c.ink; else -> c.accent } // اللون
            if (m.pictures) KidsSymbol(v, Modifier.fillMaxSize().padding(cellDp * 0.12f)) // صورة
            else Text(v.toString(), fontSize = valueSp, color = color, fontWeight = if (given) FontWeight.Bold else FontWeight.Medium, textDecoration = if (wrong || conflict) TextDecoration.Underline else null) // الرقم (مسطّر عند الخطأ: لا لون وحده)
            if (wrong || conflict) Text("✕", color = c.error, fontSize = noteSp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 2.dp)) // علامة الخطأ: شكل واضح في كل السمات (القرمزي الياباني قريب من لون الخطأ)
        } else if (m.notes[i] != 0) Notes(m.notes[i], m.grid, noteSp, m.pictures, cageSum > 0) // الملاحظات
    }
}

/** الملاحظات في شبكة صغيرة بحسب أبعاد المربع. */
@Composable
private fun Notes(mask: Int, g: Grid, sp: androidx.compose.ui.unit.TextUnit, pictures: Boolean, shifted: Boolean) { // الملاحظات
    val c = Sudo.colors // الألوان
    val cols = g.boxCols; val rows = (g.size + cols - 1) / cols // الشبكة الصغيرة
    Column(Modifier.fillMaxSize().padding(top = if (shifted) 6.dp else 1.dp, start = 1.dp, end = 1.dp, bottom = 1.dp)) { // العمود
        for (r in 0 until rows) Row(Modifier.weight(1f)) { // الصفوف
            for (cc in 0 until cols) { // الأعمدة
                val d = r * cols + cc + 1 // الرقم
                Box(Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) { // الخانة
                    if (d <= g.size && Bits.has(mask, d)) { if (pictures) KidsSymbol(d, Modifier.fillMaxSize().padding(2.dp)) else Text(d.toString(), style = tightText(sp), color = c.inkMuted, softWrap = false, modifier = Modifier.wrapContentSize(unbounded = true)) } // الملاحظة (سطر ضيق حتى لا يُقص الرقم)
                }
            }
        }
    }
}

/** نص صغير بسطر بارتفاع الخط نفسه: خط Plex العربي له ارتفاع سطر كبير يقص الأرقام الصغيرة داخل الخلايا. */
@Composable
private fun tightText(size: androidx.compose.ui.unit.TextUnit) = MaterialTheme.typography.bodySmall.copy( // نمط السمة (خط Plex) بسطر ضيق
    fontSize = size, lineHeight = size, // السطر بقدر الخط
    platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false), // بلا حشو
    lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center, androidx.compose.ui.text.style.LineHeightStyle.Trim.Both), // توسيط
)
