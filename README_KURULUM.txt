=== TIERFORGE 1.21.1 NEOFORGE - .JAR OLUŞTURMA REHBERİ ===

YÖNTEM 1: HİÇBİR PROGRAM KURMADAN (GitHub ile 2 Dakikada .JAR Almak)
1. GitHub'da yeni ve boş bir repo oluşturun (örn: tierforge).
2. Bu ZIP içindeki tüm dosya ve klasörleri (.github klasörü dahil) repoya yükleyin (Upload files / git push).
3. Repo sayfasında üstteki "Actions" sekmesine tıklayın.
4. "Build TierForge JAR" işinin tamamlanmasını (~2 dakika) bekleyin.
5. İşleme tıklayıp en alttaki "Artifacts" bölümünden "tierforge-1.21.1-neoforge-jar" dosyasını indirin.
6. İçindeki .jar dosyasını doğrudan Minecraft 'mods' klasörüne atın!

YÖNTEM 2: BİLGİSAYARDA DERLEMEK (JDK 21 + Gradle)
1. JDK 21 (Adoptium Temurin) ve Gradle 8.10+ kurulu olduğundan emin olun.
2. Bu klasörde terminali açıp şu komutu çalıştırın:
   gradle build
3. Hazır .jar dosyası 'build/libs/tierforge-1.21.1-neoforge-1.0.0.jar' konumunda oluşacaktır.
