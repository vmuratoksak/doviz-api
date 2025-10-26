
# 💱 Döviz Dönüştürücü API & Arayüz

Bu proje, kullanıcıların farklı para birimleri arasında güncel veya geçmiş tarihlere ait döviz kurlarıyla dönüşüm yapmasını sağlayan bir Java Spring Boot API ve HTML/CSS tabanlı frontend arayüzüdür.

## 🚀 Özellikler

### 🔧 Backend (Java + Spring Boot)
- ✅ Anlık döviz kuru dönüşümü (`/api/convert`)
- 📅 Geçmiş tarihli kur ile dönüşüm desteği (`/api/convert?date=YYYY-MM-DD`)
- 📦 Bellek içi döviz kuru cache sistemi
- 📤 CSV / JSON formatında dışa aktarma (`/api/export-csv`, `/api/export-json`)
- 🧹 Cache temizleme endpointleri (`/api/clear-cache`, `/api/cache?from=USD`)
- 📋 Tüm cache'lenmiş kurların listesi (`/api/rates/all`)

### 🌐 Frontend (HTML + CSS + JS)
- Kullanıcı dostu döviz dönüştürme arayüzü
- Geçmiş tarihli dönüşüm alanı
- Sonuçlar alt alta eklenir, silinmez
- "Temizle" butonu ile sonuçlar sıfırlanabilir
- Geçersiz giriş kontrolü (örneğin sıfırdan küçük değer)
- "Yükleniyor..." animasyonu
- Masaüstü için sade ve responsive arayüz

## 📂 Proje Yapısı

```
dovizapi/
├── src/
│   └── main/
│       ├── java/com/doviz/dovizapi/
│       │   ├── controller/
│       │   │   └── CurrencyController.java
│       │   ├── dto/
│       │   │   └── CurrencyResponse.java
│       │   ├── service/
│       │   │   ├── CurrencyService.java
│       │   │   └── CurrencyRateCacheService.java
│       │   └── DovizapiApplication.java
│       └── resources/
│           └── application.properties
├── index.html
└── README.md
```

## 🔗 Örnek API Kullanımı

```http
GET http://localhost:8080/api/convert?from=USD&to=TRY&amount=100
GET http://localhost:8080/api/convert?from=USD&to=TRY&amount=100&date=2023-07-01
GET http://localhost:8080/api/rates/all
GET http://localhost:8080/api/export-json?from=USD
GET http://localhost:8080/api/export-csv?from=USD&to=TRY&amount=100
DELETE http://localhost:8080/api/cache?from=USD
```

## ⚙️ Kurulum & Çalıştırma

### Backend

1. Projeyi klonlayın veya indirin.
2. `Java 17+` ve `Maven` yüklü olmalıdır.
3. Terminalden çalıştırın:

```bash
mvn spring-boot:run
```

### Frontend

- `index.html` dosyasını doğrudan bir tarayıcıda açabilirsiniz.

## 🛠 Kullanılan Teknolojiler

- Java 17 / 23
- Spring Boot 3.x
- REST API
- HTML5 + CSS3 + Vanilla JavaScript
- Open Exchange Rates API (https://open.er-api.com)

## 👤 Geliştirici

**Veysel Murat Oksak**  
Java Backend Developer & Unity Game Developer

## 📃 Lisans

Bu proje MIT lisansı ile lisanslanmıştır. Herkese açıktır.
