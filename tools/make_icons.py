#!/usr/bin/env python3
# مولّد الشعار والأيقونات من مصدر هندسي واحد (يطابق Geometry.drawAppSymbol في نظام التصميم).
# الناتج: docs/brand/logo.svg و logo_mono.svg، وأيقونة المشغّل المتكيفة والأحادية، وأيقونة شاشة البداية.
# التشغيل: python3 tools/make_icons.py
import math, os

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")  # جذر المستودع
ACCENT, PAPER, INK = "#2B4C7E", "#FFFDF7", "#16161A"  # الألوان: الأزرق الحبري والورق والحبر

def f(v):  # تنسيق رقم بخانتين عشريتين
    return f"{v:.2f}"

def gear(cx, cy, outer, inner, teeth):  # مسار الترس: أسنان شبه منحرفة (مثل gearPath)
    step = 2 * math.pi / teeth  # زاوية السن
    pts = []  # النقاط
    for i in range(teeth):  # لكل سن
        a = i * step  # البداية
        for ang, r in ((a, inner), (a + step * .18, outer), (a + step * .5, outer), (a + step * .68, inner)):  # أركان السن
            pts.append((cx + r * math.cos(ang), cy + r * math.sin(ang)))  # الإحداثيات
    d = "M" + " L".join(f"{f(x)},{f(y)}" for x, y in pts) + " Z"  # المحيط
    h = outer * .22 / 0.80 * 0.80  # نصف قطر الفتحة (0.22 من نصف القطر)
    h = outer * .22  # كما في gearPath
    d += f" M{f(cx - h)},{f(cy)} a{f(h)},{f(h)} 0 1,0 {f(2*h)},0 a{f(h)},{f(h)} 0 1,0 {f(-2*h)},0 Z"  # الفتحة
    return d

def star(cx, cy, r, inner=.72):  # نجمة ثمانية
    pts = []  # النقاط
    for k in range(16):  # 16 رأسًا
        ang = k * math.pi / 8 - math.pi / 2  # الزاوية
        rr = r if k % 2 == 0 else r * inner  # قمة أو تجويف
        pts.append((cx + rr * math.cos(ang), cy + rr * math.sin(ang)))  # النقطة
    return "M" + " L".join(f"{f(x)},{f(y)}" for x, y in pts) + " Z"  # المسار

def nine(bx, by, bw, bh):  # الرقم 9 كحلقة وذيل (مثل drawNine)
    r = bw * .30; cx = bx + bw / 2; cy = by + bh * .34  # الحلقة
    ring = f"M{f(cx - r)},{f(cy)} a{f(r)},{f(r)} 0 1,0 {f(2*r)},0 a{f(r)},{f(r)} 0 1,0 {f(-2*r)},0"  # الحلقة
    tail = f"M{f(cx + r)},{f(cy)} C{f(cx + r)},{f(by + bh*.70)} {f(cx + r*.4)},{f(by + bh - bh*.08)} {f(cx - r*.9)},{f(by + bh - bh*.10)}"  # الذيل
    return ring, tail

def parts(x0, y0, g):  # مكوّنات الرمز في مربع ضلعه g
    cell = g / 3; st = g / .84 * .035  # الخلية والسماكة
    rad = cell * .28  # نصف قطر الزوايا
    tile = f"M{f(x0+rad)},{f(y0)} H{f(x0+g-rad)} A{f(rad)},{f(rad)} 0 0 1 {f(x0+g)},{f(y0+rad)} V{f(y0+g-rad)} A{f(rad)},{f(rad)} 0 0 1 {f(x0+g-rad)},{f(y0+g)} H{f(x0+rad)} A{f(rad)},{f(rad)} 0 0 1 {f(x0)},{f(y0+g-rad)} V{f(y0+rad)} A{f(rad)},{f(rad)} 0 0 1 {f(x0+rad)},{f(y0)} Z"  # الورقة المستديرة
    lines = " ".join([f"M{f(x0+cell*i)},{f(y0)} V{f(y0+g)} M{f(x0)},{f(y0+cell*i)} H{f(x0+g)}" for i in (1, 2)])  # خطوط الشبكة
    gc = (x0 + cell * 1.5, y0 + cell * 1.5); gr = cell * .40  # الترس في الخلية الوسطى
    gearp = gear(gc[0], gc[1], gr, gr * .8, 10); starp = star(gc[0], gc[1], gr * .5)  # الترس والنجمة
    ring, tail = nine(x0 + cell * 2 + cell * .22, y0 + cell * .14, cell * .56, cell * .72)  # الرقم في الخلية العليا البعيدة عن البرغي
    return dict(tile=tile, lines=lines, gear=gearp, star=starp, ring=ring, tail=tail, st=st)

RIVET = (32.0, 32.0, 3.2)  # برغي MMLab: الموضع الثابت في الزاوية العليا اليسرى

def svg_paths(p, accent, paper, ink, mono=False):  # عناصر SVG
    c = (lambda col: ink) if mono else (lambda col: col)  # الأحادي بلون واحد
    out = [f'<path d="{p["tile"]}" fill="{paper if not mono else "none"}" stroke="{ink}" stroke-width="{f(p["st"])}"/>']  # الورقة والإطار
    out.append(f'<path d="{p["lines"]}" fill="none" stroke="{ink}" stroke-width="{f(p["st"]*.7)}"/>')  # الشبكة
    out.append(f'<path d="{p["gear"]}" fill="{c(accent)}" fill-rule="evenodd" stroke="{ink}" stroke-width="{f(p["st"]*.6)}" stroke-linejoin="round"/>')  # الترس
    if not mono: out.append(f'<path d="{p["star"]}" fill="none" stroke="{ink}" stroke-width="{f(p["st"]*.48)}" stroke-linejoin="round"/>')  # النجمة
    for k in ("ring", "tail"): out.append(f'<path d="{p[k]}" fill="none" stroke="{c(accent)}" stroke-width="{f(p["st"]*1.25)}" stroke-linecap="round"/>')  # الرقم
    x, y, r = RIVET  # البرغي
    out.append(f'<circle cx="{f(x)}" cy="{f(y)}" r="{f(r)}" fill="{ink}"/>')  # البرغي الحبري
    return "\n".join(out)

def vec_paths(p, accent, paper, ink, mono=False):  # عناصر VectorDrawable
    def path(d, fill=None, stroke=None, w=0, even=False, cap=False):  # مسار واحد
        a = [f'android:pathData="{d}"']  # البيانات
        if fill: a.append(f'android:fillColor="{fill}"')  # التعبئة
        if even: a.append('android:fillType="evenOdd"')  # الفتحة
        if stroke: a += [f'android:strokeColor="{stroke}"', f'android:strokeWidth="{f(w)}"', 'android:strokeLineJoin="round"']  # الحد
        if cap: a.append('android:strokeLineCap="round"')  # نهايات مستديرة
        return "    <path " + " ".join(a) + "/>"  # العنصر
    col = (lambda c: "#FFFFFFFF") if mono else (lambda c: c)  # الأحادي: أبيض (ألفا فقط)
    st = p["st"]  # السماكة
    out = [path(p["tile"], fill=None if mono else paper, stroke=col(ink), w=st)]  # الورقة
    out.append(path(p["lines"], stroke=col(ink), w=st * .7))  # الشبكة
    out.append(path(p["gear"], fill=col(accent), even=True, stroke=col(ink), w=st * .6))  # الترس
    if not mono: out.append(path(p["star"], stroke=ink, w=st * .48))  # النجمة
    for k in ("ring", "tail"): out.append(path(p[k], stroke=col(accent), w=st * 1.25, cap=True))  # الرقم
    x, y, r = RIVET  # البرغي
    out.append(path(f"M{f(x-r)},{f(y)} a{f(r)},{f(r)} 0 1,0 {f(2*r)},0 a{f(r)},{f(r)} 0 1,0 {f(-2*r)},0", fill=col(ink)))  # البرغي
    return "\n".join(out)

def vector(path, comment, body, size=108):  # كتابة ملف VectorDrawable
    os.makedirs(os.path.dirname(path), exist_ok=True)  # المجلد
    open(path, "w").write(f'<?xml version="1.0" encoding="utf-8"?>\n<!-- {comment} (مولّد من tools/make_icons.py) -->\n<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="{size}dp" android:height="{size}dp"\n    android:viewportWidth="108" android:viewportHeight="108">\n{body}\n</vector>\n')  # الكتابة

G = 48.0; X0 = (108 - G) / 2  # الرمز داخل منطقة الأمان (قطر 66): ضلع 48
p = parts(X0, X0, G)  # المكوّنات
res = os.path.join(R, "app/src/main/res/drawable")  # مجلد الرسومات
vector(os.path.join(res, "ic_launcher_foreground.xml"), "واجهة أيقونة سودوكو: شبكة 3×3 خليتها الوسطى ترس ورقم 9 عريض، وبرغي MMLab", vec_paths(p, ACCENT, PAPER, INK))  # الواجهة
vector(os.path.join(res, "ic_launcher_monochrome.xml"), "الأيقونة الأحادية لسمات Android 13+: الرمز والبرغي", vec_paths(p, ACCENT, PAPER, INK, mono=True))  # الأحادية
vector(os.path.join(res, "splash_icon.xml"), "أيقونة شاشة بداية النظام: الرمز نفسه على لون الخلفية", vec_paths(p, ACCENT, PAPER, INK))  # البداية
svg = lambda body, bg: f'<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 108 108">\n{bg}{body}\n</svg>\n'  # قالب SVG
open(os.path.join(R, "docs/brand/logo.svg"), "w").write(svg(svg_paths(p, ACCENT, PAPER, INK), f'<rect width="108" height="108" fill="{ACCENT}"/>\n'))  # الشعار الملون
open(os.path.join(R, "docs/brand/logo_mono.svg"), "w").write(svg(svg_paths(p, ACCENT, PAPER, INK, mono=True), ""))  # الشعار الأحادي
alt = svg(svg_paths(p, INK, PAPER, INK), f'<rect width="108" height="108" fill="{PAPER}"/>\n')  # بديل لتجربة المتجر: ورق وحبر
os.makedirs(os.path.join(R, "store/experiments"), exist_ok=True); open(os.path.join(R, "store/experiments/icon_alt.svg"), "w").write(alt)  # البديل
print("ok")
