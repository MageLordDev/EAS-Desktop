# EnderArcane Studio Desktop (EAS-Desktop)

**Siyah · Kırmızı · Beyaz** temalı masaüstü kabuk uygulaması.

Web araçlarını (User Looper Gen / EnderArcane Audio Production) ve yerel müzik çaları / enstrüman tarayıcısını tek pencerede birleştirir.

## Özellikler (v0.1.0-alpha)

- JavaFX tabanlı modern arayüz
- Burger menü: Kullanım Koşulları, Gizlilik, Araçlar, Ayarlar, Destek, İletişim
- Alt navigasyon: 🎧 Müzik Çalar · ＋ Stüdyo · 📂 Dosyalar · 🌐 Web · ❓ Öğren
- Yerel ses dosyası oynatıcı (MP3, WAV, OGG, FLAC…)
- WebView ile User Looper Gen ve ana site
- eas-sound-samples enstrüman listesi + GitHub linki
- Tek ana sınıf + CSS (basit bakım)

## Gereksinimler (geliştirme)

- JDK 21+ (Temurin önerilir)
- JavaFX 21+ (SDK veya Maven bağımlılığı)

## Yerel çalıştırma (hızlı)

```bash
# JavaFX SDK yolunu ayarla
export PATH_TO_FX=/path/to/javafx-sdk-21/lib

javac --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.web,javafx.media \
  -d out src/main/java/com/enderarcane/studio/EASDesktopApp.java

cp -r src/main/resources out/

java --module-path $PATH_TO_FX --add-modules javafx.controls,javafx.web,javafx.media \
  -cp out com.enderarcane.studio.EASDesktopApp
```

## İndirme (Windows v0.1.0)

Hazır derlenmiş dosyalar `dist/v0.1.0/` klasöründe:

| Dosya | Açıklama | Boyut |
|-------|----------|-------|
| [EnderArcaneStudio-0.1.0.msi](dist/v0.1.0/EnderArcaneStudio-0.1.0.msi) | Windows kurulum sihirbazı (önerilen) | ~31 MB |
| [EnderArcaneStudio-0.1.0-windows-appimage.zip](dist/v0.1.0/EnderArcaneStudio-0.1.0-windows-appimage.zip) | Taşınabilir app-image (zip’i açıp `EnderArcaneStudio.exe` çalıştır) | ~30 MB |

**Kurulum önerisi:** MSI’yı çalıştırın. Alternatif olarak zip’i herhangi bir yere çıkarıp `EnderArcaneStudio.exe` dosyasını çalıştırabilirsiniz (Java gerekmez, runtime gömülü).

## GitHub Actions ile yeniden derleme

`.github/workflows/build-windows.yml` workflow’u:

1. JDK 21 + JavaFX indirir
2. Derler
3. `jpackage` ile Windows installer / app-image üretir
4. Artifact olarak yükler

Manuel tetikleme: Actions → Build Windows EXE → Run workflow

## Renk Teması

| Rol        | Hex     |
|------------|---------|
| Arka plan  | `#0d0d0d` |
| Panel      | `#1a1a1a` |
| Vurgu (kırmızı) | `#e10600` |
| Metin      | `#f0f0f0` |

FL Studio (turkuaz-turuncu) ve GroovePad (mavi-siyah) referans alınmış, kendi kimliğimiz kırmızı-siyah-beyaz.

## Enstrümanlar / Örnekler

- [eas-sound-samples](https://github.com/MageLordDev/eas-sound-samples) – Piano 88-key + orkestra / gitar / bas vb.
- Web stüdyo: https://userloopergen.enderarcanestudio.com.tr/

## İletişim

- Destek: https://help.enderarcanestudio.com.tr
- E-posta: enderarcanestudio@gmail.com
- Web: https://enderarcane.pages.dev/

---

EnderArcane Studio – bağımsız iki kişilik ekip.
