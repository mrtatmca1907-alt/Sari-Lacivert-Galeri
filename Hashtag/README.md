# Hashtag

Bağımsız Android uygulaması; mevcut Sarı-Lacivert Galeri uygulamasından ayrı tutulur.

## İstemci
- Kullanıcının girdiği hashtag aranır; sabit etiket yoktur.
- Girdi doğrulanır, yapılandırılmış API sunucusuna istek gönderilir.
- Sonuçlar içerik türü, açıklama ve Instagram bağlantısıyla listelenir.
- Servis yapılandırılmamışsa uygulama bunu açıkça bildirir; sahte sonuç göstermez.
- Yalnızca herkese açık ve erişim izni bulunan içerikler hedeflenir.

## API sözleşmesi
Şimdilik `HASHTAG_API_BASE_URL` boş bırakılmıştır. Yetkili sunucu adresi Android Gradle yapılandırmasına eklenmeden canlı arama yapılmaz.

İstek: `GET {baseUrl}/v1/hashtag?tag=tatil`

Yanıt:
```json
{"items":[{"media_type":"IMAGE","caption":"Açıklama","media_url":"https://...","permalink":"https://www.instagram.com/p/..."}]}
```

Sunucu Instagram'ın yetkili erişim yöntemini kullanmalıdır. Token'lar APK içine gömülmemelidir. Bu depo API sunucusu veya Instagram erişim token'ı içermez.

## Derleme
GitHub Actions debug APK üretip `Hashtag-debug-APK` artifact'ı olarak yükler.
