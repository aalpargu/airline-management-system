# Havayolu Yönetim Sistemi

Uçuş arama, koltuk rezervasyonu, biletleme ve personel işlemleri için JavaFX ile geliştirdiğim akademik masaüstü uygulaması. Ayrı bir simülasyon, koltuklara senkronize ve senkronize olmayan eşzamanlı erişimi karşılaştırır.

[English](README.md)

## Kodun düzeni

Veri modelleri `model/`, arama/fiyatlandırma/kayıt mantığı `service/`, JavaFX ekranları `ui/` altında. `concurrency/` içindeki simülasyon, yolcu thread'lerini CountDownLatch ile birlikte başlatır. Bunlar `src/main/java/com/airline/` klasöründedir.

`src/test/java/com/airline/service/` JUnit 5 testlerini, `data/` uygulamanın metin dosyalarını içerir. Rezervasyon simülasyonu, uygulamanın bütün işlemlerinin eşzamanlı erişime dayanıklı olduğu anlamına gelmez.

## Çalıştırma

JDK 17 veya üzeri gerekir. JAVA_HOME bir JDK'yı göstermelidir. Maven wrapper gerekli Maven/JavaFX bağımlılıklarını indirir.

```sh
./mvnw test
./mvnw javafx:run
```

Windows'ta `mvnw.cmd test` ve `mvnw.cmd javafx:run` kullanılır. Veri yolları göreli olduğu için komutları depo kökünde çalıştırın.

30 Ekim 2026'da OpenJDK 27 üzerinde Maven test çalıştırması geçti: fiyatlandırmada 13, aramada 11, koltuk işlemlerinde 12 olmak üzere **36 test**. Projenin Java 17 kaynak/hedef ayarları korundu. Bu çalıştırma, grafik arayüzün ve bütün eşzamanlılık senaryolarının test edildiği anlamına gelmez.

Bu proje metin dosyalarında kayıt tutan bir ders uygulamasıdır; üretim ölçeğinde rezervasyon, ödeme veya kimlik doğrulama sistemi iddiası yoktur. Depoda hazır kurulum paketi veya CI iş akışı bulunmaz.
