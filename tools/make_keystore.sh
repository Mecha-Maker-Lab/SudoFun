#!/usr/bin/env bash
# ينشئ مفتاح الرفع (upload key) لتطبيق سودوكو على جهازك، وملف .env بصلاحية 600.
# التشغيل من جذر المشروع: bash tools/make_keystore.sh
set -euo pipefail                                   # توقف عند أي خطأ
KS_DIR="$HOME/keys"                                 # مجلد المفاتيح خارج المستودع
KS="$KS_DIR/sudofun-upload.jks"                     # مسار ملف المفاتيح
[ -e "$KS" ] && { echo "المفتاح موجود مسبقًا: $KS"; exit 1; }  # لا نستبدل مفتاحًا موجودًا
[ -e .env ] && { echo "ملف .env موجود مسبقًا"; exit 1; }       # لا نستبدل أسرارًا موجودة
mkdir -p "$KS_DIR" && chmod 700 "$KS_DIR"           # إنشاء المجلد بصلاحيات خاصة
PW="$(python3 -c 'import secrets,string;a=string.ascii_letters+string.digits;print("".join(secrets.choice(a) for _ in range(32)))')"  # كلمة مرور قوية من مولّد آمن
keytool -genkeypair -storetype PKCS12 -keystore "$KS" -alias upload -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass "$PW" -keypass "$PW" -dname "CN=Mecha Maker Lab, O=Mecha Maker Lab" >/dev/null 2>&1   # إنشاء المفتاح
chmod 600 "$KS"                                     # صلاحية القراءة لك فقط
umask 177                                           # الملف الجديد بصلاحية 600
printf 'SUDOFUN_KEYSTORE_PATH=%s\nSUDOFUN_KEYSTORE_PASSWORD=%s\nSUDOFUN_KEY_ALIAS=upload\nSUDOFUN_KEY_PASSWORD=%s\n' "$KS" "$PW" "$PW" > .env  # ملف الأسرار
chmod 600 .env                                      # تأكيد الصلاحية
echo "تم. المفتاح: $KS  والأسرار في: $(pwd)/.env  (احفظ نسخة احتياطية من الاثنين في مكان آمن)"
