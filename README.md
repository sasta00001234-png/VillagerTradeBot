# Minecraft 1.21.1 Otomatik Köylü Ticareti Botu

Bu mod, Minecraft'ta etrafında sandıklar bularak, köylüleri algılayıp otomatik olarak ticareti yapan bir bot sağlar.

## Özellikler

✅ Otomatik sandık taraması (32 blok yarıçapında)
✅ Köylü algılama ve takibi
✅ Otomatik et ticareti (Tavuk, Domuz, İnek, Koyun)
✅ Zümrüt otomatik toplama ve yere bırakma
✅ Görsel sandık seçim arayüzü
✅ Kolay yapılandırma sistemi

## Gereksinimler

- Java 21 veya üzeri
- Minecraft 1.21.1
- Minecraft Forge 53.0.0 veya üzeri
- 4GB RAM (minimum)

## Kurulum

### 1. Projeyi İndir
```bash
git clone [repo-url]
cd VillagerTradeBot
```

### 2. Mod Dosyasını Oluştur

**Windows için:**
```bash
gradlew.bat build
```

**Linux/Mac için:**
```bash
chmod +x gradlew
./gradlew build
```

Derleme tamamlandıktan sonra, mod dosyası şurada olacaktır:
```
build/libs/villagerbot-1.0.0.jar
```

### 3. Modu Yükle

1. Minecraft klasörüne git: `%APPDATA%/.minecraft` (Windows) veya `~/.minecraft` (Linux/Mac)
2. `mods` klasörüne `villagerbot-1.0.0.jar` dosyasını kopyala
3. Minecraft Launcher'ı aç ve Forge profili ile oyna

## Kullanım

### Bot'u Başlatma

Oyunun içinde **B tuşuna basarak** bot arayüzünü aç.

### Adımlar

1. **Sandık Taraması**: Bot otomatik olarak yakındaki sandıkları tarar
2. **Eti Seç**: Her sandık için sağ tarafta bulunan et tipini seç:
   - 🐔 Çiğ Tavuk Eti
   - 🐷 Çiğ Domuz Pirzolası
   - 🐄 Çiğ İnek Eti
   - 🐑 Çiğ Koyun Eti

3. **Başla**: Tüm sandıklar yapılandırıldıktan sonra "Başla" tuşuna bas

### Kontrol Tuşları

- **B**: Bot arayüzünü aç/kapat
- **N**: Bot'u durdur
- **ESC**: Arayüzü kapat

## Mod Yapısı

```
VillagerTradeBot/
├── src/main/java/com/example/villagerbot/
│   ├── VillagerBotMod.java           # Ana mod sınıfı
│   ├── bot/
│   │   ├── AdvancedBotManager.java   # Ana bot yöneticisi
│   │   ├── BotManager.java           # Temel bot fonksiyonları
│   │   └── VillagerTradeHandler.java # Ticaret işlemleri
│   ├── data/
│   │   └── ChestData.java            # Sandık veri yapısı
│   ├── event/
│   │   ├── AdvancedEventHandler.java # Event dinleyicileri
│   │   ├── ClientEventHandler.java   # Client event'leri
│   │   └── TickEventHandler.java     # Tick event'leri
│   ├── gui/
│   │   ├── AdvancedChestSelectionScreen.java # Gelişmiş UI
│   │   └── ChestSelectionScreen.java         # Temel UI
│   └── config/
│       └── BotConfig.java            # Konfigürasyon
├── src/main/resources/
│   └── META-INF/
│       └── mods.toml                 # Mod bilgileri
├── build.gradle                      # Gradle konfigürasyonu
├── settings.gradle                   # Gradle ayarları
├── gradle.properties                 # Gradle özellikleri
├── gradlew                          # Gradle wrapper (Linux/Mac)
└── README.md                        # Bu dosya
```

## Ayarlar

`config/villagerbot-client.toml` dosyasında aşağıdaki ayarlar yapılabilir:

```toml
[Bot Settings]
    # Bot'un çevresi kaç blok taranacak (varsayılan: 32)
    scanRadius = 32
    
    # Ticaret arasında gecikme (tick) (varsayılan: 20)
    tradeDelay = 20
    
    # Oyun başladığında bot otomatik başlasın mı (varsayılan: false)
    autoStart = false
```

## Sorun Giderme

### Mod yüklenmiyor
- Java 21+ yüklü mü kontrol et
- Forge 53.0.0+ yüklü mü kontrol et
- `mods` klasörünün doğru yerde olduğunu kontrol et

### Bot sandıkları bulamıyor
- Çevrenizde gerçekten sandık var mı?
- Sandıklar oyuncu konumundan 32 blok içinde mi?
- Sandık 0 seviyesinin üstünde mi?

### Köylüleri bulmuyor
- Çevrenizde köylü var mı?
- Köylüler oyuncudan 32 blok içinde mi?

## Geliştirme

Projeyi kendi bilgisayarında geliştirmek için:

```bash
./gradlew genEclipseRuns  # Eclipse IDE için
./gradlew genIntellijRuns # IntelliJ IDE için
```

## Lisans

MIT License - Dilediğince kullan ve değiştir

## Destek

Hataları bulursan veya önerilerin varsa issue açabilirsin.

---

**Versiyon**: 1.0.0  
**Minecraft**: 1.21.1  
**Forge**: 53.0.0+

Keyifli oynama! 🎮
