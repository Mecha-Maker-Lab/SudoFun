package com.mmlab.sudofun.data // حزمة البيانات

import android.content.Context // السياق
import androidx.datastore.core.CorruptionException // ملف تالف
import androidx.datastore.core.DataStore // المخزن
import androidx.datastore.core.DataStoreFactory // مصنع المخازن
import androidx.datastore.core.Serializer // المحوّل
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler // معالج التلف
import com.mmlab.sudofun.domain.game.GameState // حالة اللعبة
import com.mmlab.sudofun.domain.model.Puzzle // اللغز
import com.mmlab.sudofun.domain.progress.Achievement // الإنجازات
import com.mmlab.sudofun.domain.progress.StatsBook // الإحصاءات
import kotlinx.coroutines.CoroutineScope // النطاق
import kotlinx.coroutines.Dispatchers // الخيوط
import kotlinx.coroutines.SupervisorJob // مهمة مستقلة
import kotlinx.serialization.KSerializer // محوّل النوع
import kotlinx.serialization.Serializable // JSON
import kotlinx.serialization.SerializationException // خطأ التحويل
import kotlinx.serialization.json.Json // JSON
import java.io.File // الملف
import java.io.InputStream // الإدخال
import java.io.OutputStream // الإخراج

/** التقدم: الإحصاءات والأرشيف والتحدي اليومي والإنجازات. */
@Serializable
data class ProgressData(
    val stats: StatsBook = StatsBook(), // الإحصاءات
    val archiveSolved: Set<String> = emptySet(), // معرّفات ألغاز الأرشيف المحلولة
    val dailyDone: Set<String> = emptySet(), // أيام التحدي المحلولة (YYYY-MM-DD)
    val achievements: Set<Achievement> = emptySet(), // الشارات
)

/** الألعاب المحفوظة: لعبة واحدة لكل "خانة" (نمط/مستوى أو معرّف لغز). */
@Serializable
data class SavedGames(val games: Map<String, GameState> = emptyMap(), val last: String? = null) // الألعاب وآخر خانة

/** مخزون الألغاز المولّدة مسبقًا في الخلفية (لكل نمط ومستوى). */
@Serializable
data class PoolData(val puzzles: Map<String, List<Puzzle>> = emptyMap(), val seeded: Boolean = false, val counter: Long = 0) // المخزون

/** JSON المشترك: يتجاهل الحقول المجهولة (للتوافق مع الإصدارات القادمة). */
val AppJson = Json { ignoreUnknownKeys = true; encodeDefaults = false } // الإعدادات

/** محوّل DataStore عام بصيغة JSON. */
class JsonSerializer<T>(private val ser: KSerializer<T>, override val defaultValue: T) : Serializer<T> {
    override suspend fun readFrom(input: InputStream): T = try { AppJson.decodeFromString(ser, input.readBytes().decodeToString()) } catch (e: SerializationException) { throw CorruptionException("bad json", e) } // القراءة
    override suspend fun writeTo(t: T, output: OutputStream) = output.write(AppJson.encodeToString(ser, t).encodeToByteArray()) // الكتابة
}

/** المخازن (نسخة واحدة لكل ملف في العملية، كما تشترط DataStore). */
object Stores {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob()) // نطاق الكتابة
    @Volatile private var progress: DataStore<ProgressData>? = null // التقدم
    @Volatile private var games: DataStore<SavedGames>? = null // الألعاب
    @Volatile private var pool: DataStore<PoolData>? = null // المخزون

    /** ينشئ مخزنًا مع استبدال الملف التالف بالقيمة الافتراضية بدل الانهيار. */
    private fun <T> create(ctx: Context, name: String, ser: KSerializer<T>, def: T): DataStore<T> = DataStoreFactory.create( // الإنشاء
        serializer = JsonSerializer(ser, def), corruptionHandler = ReplaceFileCorruptionHandler { def }, scope = scope, // المحوّل والمعالج
        produceFile = { File(ctx.applicationContext.filesDir, "datastore/$name.json") }, // المسار
    )

    /** مخزن التقدم. */
    fun progress(ctx: Context): DataStore<ProgressData> = progress ?: synchronized(this) { progress ?: create(ctx, "progress", ProgressData.serializer(), ProgressData()).also { progress = it } } // مرة واحدة
    /** مخزن الألعاب. */
    fun games(ctx: Context): DataStore<SavedGames> = games ?: synchronized(this) { games ?: create(ctx, "games", SavedGames.serializer(), SavedGames()).also { games = it } } // مرة واحدة
    /** مخزن المخزون. */
    fun pool(ctx: Context): DataStore<PoolData> = pool ?: synchronized(this) { pool ?: create(ctx, "pool", PoolData.serializer(), PoolData()).also { pool = it } } // مرة واحدة
}
