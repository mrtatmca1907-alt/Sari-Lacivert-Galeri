# Hashtag

Bağımsız Android uygulaması; mevcut Sarı-Lacivert Galeri uygulamasından ayrı tutulur.

## İstemci
- Kullanıcı istediği etiketi girer; sabit etiket yoktur.
- Arama isteği yalnızca HTTPS üzerinden yapılandırılmış API sunucusuna gönderilir.
- Uygulama Instagram parolası, oturum çerezi veya erişim token'ı istemez ve saklamaz.
- Instagram bağlantıları yalnızca `instagram.com` alan adına açılır.
- Yanıt boyutu ve listelenen kayıt sayısı sınırlandırılır.
- HTTP 429 geldiğinde istek tekrarıyla limiti aşmaya çalışmaz; kullanıcıya beklemesi gerektiğini bildirir.
- Yalnızca yetkili API'nin döndürdüğü herkese açık ve erişilebilir içerikler listelenir.

## Instagram erişimi ve sınırlar
Canlı hashtag araması için Meta tarafından onaylanmış uygulama, uygun Instagram profesyonel hesabı, gerekli izinler/özellikler ve sunucu tarafında saklanan geçerli erişim bilgileri gerekir. Hashtag araması tüm Instagram içeriklerini garanti etmez; API'nin döndürdüğü kapsam, içerik türleri ve limitler geçerlidir. Gizli hesaplar, erişim kısıtları veya API'nin sunmadığı içerikler aşılmaya çalışılmaz.

Sunucu:
- Meta'nın resmî Instagram API uç noktalarını ve geçerli izinleri kullanmalı.
- Token'ları yalnızca sunucu ortam değişkenlerinde/secret kasasında tutmalı; APK'ya veya GitHub deposuna koymamalı.
- Meta'nın rate limit yanıtlarını aynen dikkate almalı; 429/izin hatalarında otomatik agresif tekrar yapmamalı.
- İstek başına sonuç sayısını sınırlamalı, zaman aşımı ve istek başına hız sınırı uygulamalı.
- İstemciye yalnızca gerekli alanları döndürmeli.

## API sözleşmesi
Android tarafındaki adres, gizli bilgi içermeyen Gradle özelliğiyle verilir:

```bash
gradle -PhashtagApiBaseUrl=https://api.example.com -p Hashtag :app:assembleDebug
```

İstek: `GET {baseUrl}/v1/hashtag?tag=tatil`

Yanıt:
```json
{"items":[{"media_type":"IMAGE","caption":"Açıklama","permalink":"https://www.instagram.com/p/ORNEK/"}]}
```

Sunucu adresi henüz yapılandırılmadı ve bu depoda bir API sunucusu ya da Meta erişim token'ı bulunmuyor. Bu nedenle mevcut APK kodu tek başına canlı Instagram araması yapamaz.

## Derleme
GitHub Actions debug APK üretip `Hashtag-debug-APK` artifact'ı olarak yükler.
