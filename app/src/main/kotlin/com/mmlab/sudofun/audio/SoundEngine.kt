package com.mmlab.sudofun.audio // حزمة الصوت

import android.media.AudioAttributes // خصائص الصوت
import android.media.AudioFormat // صيغة العينات
import android.media.AudioTrack // مشغّل العينات
import com.mmlab.sudofun.data.ThemeId // السمة
import java.util.concurrent.ConcurrentHashMap // خريطة آمنة للخيوط
import java.util.concurrent.Executors // خيط خلفي
import kotlin.math.PI // ط
import kotlin.math.exp // الأس
import kotlin.math.pow // القوة
import kotlin.math.sin // الجيب
import kotlin.random.Random // العشوائية

/** الأصوات المتاحة. */
enum class Sfx { CLICK, NOTE, ERROR, HINT, WIN, FAIL } // نقرة الترس، ملاحظة، خطأ، تلميح، فوز، انتهاء الأخطاء

/**
 * أصوات أصلية مولّدة بالشيفرة (لا ملفات صوت): نقرة ترس مشتركة لكل السمات،
 * ولمسات خاصة بكل سمة في الفوز والتلميح: جرس للتقليدية، نقر شبيه بالكوتو لليابانية،
 * شبيه بالغوتشنغ للصينية (انزلاق نغمي)، وشبيه بالعود للعربية (مقام حجاز).
 * الأوتار بخوارزمية Karplus-Strong البسيطة.
 */
class SoundEngine {
    private val rate = 22050 // معدل العينات (يكفي لأصوات قصيرة ويوفر الذاكرة)
    private val io = Executors.newSingleThreadExecutor() // خيط التوليد والتشغيل (لا نثقل الخيط الرئيسي)
    private val tracks = ConcurrentHashMap<String, AudioTrack>() // المشغّلات الجاهزة لكل صوت وسمة
    /** يشغّل صوتًا (يُتجاهل بصمت إن فشل الجهاز في تشغيله). */
    fun play(sfx: Sfx, theme: ThemeId) { // التشغيل
        io.execute { // في الخلفية
            runCatching { // الصوت تحسين لا يجب أن يوقف اللعب
                val key = if (sfx in themed) "${sfx.name}_${theme.name}" else sfx.name // المفتاح
                val t = tracks.getOrPut(key) { build(synth(sfx, theme)) } // التوليد مرة واحدة
                if (t.playState == AudioTrack.PLAYSTATE_PLAYING) t.stop() // إيقاف التشغيل السابق
                t.reloadStaticData(); t.play() // من البداية
            }
        }
    }

    /** يحرّر المشغّلات. */
    fun release() { io.execute { tracks.values.forEach { runCatching { it.release() } }; tracks.clear() } } // التحرير

    /** الأصوات التي تختلف حسب السمة. */
    private val themed = setOf(Sfx.HINT, Sfx.WIN) // اللمسات

    /** يبني مشغّلًا ثابتًا من العينات. */
    private fun build(pcm: ShortArray): AudioTrack { // البناء
        val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build() // صوت لعبة
        val fmt = AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build() // أحادي 16 بت
        val t = AudioTrack.Builder().setAudioAttributes(attrs).setAudioFormat(fmt).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(pcm.size * 2).build() // المشغّل الثابت
        t.write(pcm, 0, pcm.size) // نسخ العينات
        return t // المشغّل
    }

    /** يولّد عينات الصوت. */
    private fun synth(sfx: Sfx, theme: ThemeId): ShortArray = when (sfx) { // حسب النوع
        Sfx.CLICK -> click(0.5f, 2200.0) // نقرة ترس واضحة
        Sfx.NOTE -> click(0.3f, 3200.0) // نقرة أخف للملاحظات
        Sfx.ERROR -> tones(listOf(196.0 to 0.09, 147.0 to 0.14), 0.35f) // نغمتان منخفضتان هادئتان
        Sfx.FAIL -> tones(listOf(220.0 to 0.12, 185.0 to 0.12, 147.0 to 0.22), 0.3f) // هبوط ثلاثي لطيف
        Sfx.HINT -> melody(theme, 2) // لمسة قصيرة من نغمة السمة
        Sfx.WIN -> melody(theme, 5) // نغمة الفوز كاملة
    }

    /** نقرة ترس: ضوضاء متلاشية بسرعة مع رنين معدني قصير. */
    private fun click(gain: Float, ring: Double): ShortArray { // النقرة
        val n = (rate * 0.045).toInt(); val rnd = Random(7) // الطول والضوضاء الثابتة
        return ShortArray(n) { i -> val t = i.toDouble() / rate; val env = exp(-t * 160); val tick = (rnd.nextDouble(-1.0, 1.0) * 0.5 + sin(2 * PI * ring * t)) * env; (tick * gain * 20000).toInt().coerceIn(-32767, 32767).toShort() } // العينات
    }

    /** نغمات جيبية ناعمة متتابعة (للخطأ). */
    private fun tones(notes: List<Pair<Double, Double>>, gain: Float): ShortArray { // النغمات
        val out = ArrayList<Short>() // العينات
        for ((f, d) in notes) { val n = (rate * d).toInt(); for (i in 0 until n) { val t = i.toDouble() / rate; val env = sin(PI * i / n); out += ((sin(2 * PI * f * t) + 0.3 * sin(4 * PI * f * t)) * env * gain * 16000).toInt().toShort() } } // كل نغمة بغلاف ناعم
        return out.toShortArray() // المصفوفة
    }

    /** نغمة السمة: سلّم وطابع صوتي مختلف لكل سمة. */
    private fun melody(theme: ThemeId, count: Int): ShortArray { // النغمة
        val semis = when (theme) { // درجات السلّم بأنصاف النغمات من القرار
            ThemeId.TRADITIONAL -> listOf(0, 4, 7, 12, 16) // أربيج كبير
            ThemeId.JAPANESE -> listOf(0, 2, 3, 7, 8, 12) // سلّم هيراجوشي
            ThemeId.CHINESE -> listOf(0, 2, 4, 7, 9, 12) // خماسي (غونغ)
            ThemeId.ARABIC -> listOf(0, 1, 4, 5, 7, 12) // مقام حجاز
        }
        val base = when (theme) { ThemeId.ARABIC -> 196.0; ThemeId.CHINESE -> 293.7; ThemeId.JAPANESE -> 293.7; ThemeId.TRADITIONAL -> 523.3 } // القرار (العود أخفض)
        val step = if (theme == ThemeId.ARABIC) 0.16 else 0.12 // الزمن بين النغمات
        val total = (rate * (step * count + 1.0)).toInt(); val mix = DoubleArray(total) // المزيج
        val picks = if (count <= 2) listOf(semis[2], semis.last()) else semis.take(count) // النغمات المختارة
        picks.forEachIndexed { k, s -> // لكل نغمة
            val f = base * 2.0.pow(s / 12.0); val start = (rate * step * k).toInt() // التردد والبداية
            val voice = if (theme == ThemeId.TRADITIONAL) bell(f) else pluck(f, theme) // الطابع
            for (i in voice.indices) if (start + i < total) mix[start + i] += voice[i] // الجمع
        }
        val peak = mix.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6) // الذروة للتطبيع
        return ShortArray(total) { i -> (mix[i] / peak * 0.55 * 32767).toInt().toShort() } // التطبيع
    }

    /** جرس ناعم: جيب مع توافقيات متلاشية. */
    private fun bell(f: Double): DoubleArray { val n = (rate * 0.9).toInt(); return DoubleArray(n) { i -> val t = i.toDouble() / rate; (sin(2 * PI * f * t) + 0.4 * sin(2 * PI * f * 2.76 * t) * exp(-t * 6)) * exp(-t * 4) } } // الجرس

    /** وتر منقور (Karplus-Strong): السطوع والتلاشي والانزلاق حسب السمة. */
    private fun pluck(f: Double, theme: ThemeId): DoubleArray { // الوتر
        val n = (rate * 0.9).toInt(); val raw = DoubleArray(n + rate / 10); val rnd = Random(f.toInt()) // الطول والضوضاء
        val decay = when (theme) { ThemeId.JAPANESE -> 0.996; ThemeId.CHINESE -> 0.997; else -> 0.993 } // طول الرنين
        val bright = when (theme) { ThemeId.JAPANESE -> 0.9; ThemeId.CHINESE -> 0.75; else -> 0.5 } // السطوع (العود أدفأ)
        val len = (rate / f).toInt().coerceAtLeast(2); val buf = DoubleArray(len) { rnd.nextDouble(-1.0, 1.0) } // خط التأخير بطول الدورة
        for (i in raw.indices) { val a = i % len; val v = buf[a]; raw[i] = v; buf[a] = decay * (bright * v + (1 - bright) * 0.5 * (v + buf[(a + 1) % len])) } // الدوران مع المرشح
        if (theme != ThemeId.CHINESE) return raw.copyOf(n) // بلا انزلاق
        val out = DoubleArray(n); var pos = 0.0; val glide = rate / 6.0 // الانزلاق خلال سدس ثانية
        for (i in 0 until n) { val ratio = if (i < glide) 0.97 + 0.03 * (i / glide) else 1.0; val k = pos.toInt(); out[i] = raw[k] + (raw[k + 1] - raw[k]) * (pos - k); pos += ratio } // قراءة بمعدل متغير = صعود نغمي خفيف (طابع الغوتشنغ)
        return out // العينات
    }
}
