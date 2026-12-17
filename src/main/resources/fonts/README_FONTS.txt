Indian Script Font Support (Noto Sans)
========================================
To bundle Noto Sans fonts directly inside the JAR:
1. Download NotoSans-Regular.ttf, NotoSansDevanagari-Regular.ttf,
   NotoSansKannada-Regular.ttf, NotoSansTelugu-Regular.ttf, and
   NotoSansTamil-Regular.ttf from https://fonts.google.com/noto
2. Place them in this folder: src/main/resources/fonts/
3. MainApp.java automatically loads any .ttf files found in /fonts/ at startup
   via Font.loadFont(...) and falls back to Nirmala UI / Noto Sans / System
   on Windows/Linux/macOS.
