#!/usr/bin/env bash
# يحمّل الخطوط العربية (مجانية OFL) إلى assets/fonts ليتضمنها التطبيق
set -u
cd "$(dirname "$0")"
mkdir -p app/src/main/assets/fonts
cd app/src/main/assets/fonts
base=https://github.com/google/fonts/raw/main/ofl
for f in tajawal/Tajawal-Regular tajawal/Tajawal-Bold almarai/Almarai-Regular almarai/Almarai-Bold ibmplexsansarabic/IBMPlexSansArabic-Regular ibmplexsansarabic/IBMPlexSansArabic-Bold; do
  n=$(basename "$f").ttf
  if [ -s "$n" ]; then echo "موجود: $n"; continue; fi
  if curl -fsSL -o "$n" "$base/$f.ttf"; then echo "تم: $n"; else echo "تعذر: $n"; rm -f "$n"; fi
done
ls -la
