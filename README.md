# REST Assured ile Servis Otomatik Regresyon Testi

Java + Maven + JUnit 5 + **Rest Assured** ile yazılmış, bir REST servisi için otomatik regresyon testi projesi.
Test edilen servis: [JSONPlaceholder](https://jsonplaceholder.typicode.com) (ücretsiz, herkese açık örnek REST API).

| Bilgi | Açıklama |
|---|---|
| Ders | Yazılım Test Mühendisliği |
| Öğrenci | Mustafa Şen – 24104006 |
| Sunum | [`docs/Sunum.pptx`](docs/Sunum.pptx) |

## Ödev gereksinimleri nerede karşılanıyor?

| Gereksinim | Karşılayan test |
|---|---|
| Status code kontrolü | Tüm testler – `statusCode(200)`, `statusCode(201)`, `404` |
| Response body içinde beklenen değer kontrolü | `body("id", equalTo(1))`, `body("address.city", ...)`, JSON şema, POJO karşılaştırma |
| X süre altında cevap kontrolü | `time(lessThan(...), MILLISECONDS)` – sınır `config.properties` içinde (varsayılan 3000 ms) |
| GET örneği | [`PostsGetTest`](src/test/java/com/mustafasen/apitests/tests/PostsGetTest.java), [`UsersGetTest`](src/test/java/com/mustafasen/apitests/tests/UsersGetTest.java) |
| POST örneği + request body | [`PostsCreateTest`](src/test/java/com/mustafasen/apitests/tests/PostsCreateTest.java) – POJO, JSON dosyası ve parametreli veriyle |

Üç kontrolün açıkça, tek tek yazıldığı iki "vitrin" testi:
`PostsGetTest.getSinglePost_returnsExpectedPost` ve `PostsCreateTest.createPost_returnsCreatedPost`.

## Çalıştırma

Gerekenler: **JDK 17+** (Maven kurulu olması gerekmez, proje Maven Wrapper içerir) ve internet bağlantısı.

```bash
# Tüm testler (Windows'ta: mvnw.cmd test)
./mvnw test

# Sadece hızlı "smoke" testleri
./mvnw test -Dgroups=smoke

# Tek bir test sınıfı / metodu
./mvnw test -Dtest=PostsCreateTest
./mvnw test -Dtest="PostsGetTest#getSinglePost_returnsExpectedPost"

# Ayarları kod değiştirmeden ezmek (örn. daha sıkı süre sınırı veya başka ortam)
./mvnw test -Dapi.maxResponseTimeMs=1500
./mvnw test -Dapi.baseUri=https://staging.ornek.com
```

Raporlar: `target/surefire-reports/`.

## Proje yapısı

```
src/test/java/com/mustafasen/apitests/
├── config/TestConfig.java        Ayarları okur (-D > ortam değişkeni > config.properties)
├── spec/Specs.java               Ortak istek/cevap şablonları (base URI, JSON, süre sınırı)
├── model/Post.java               İstek/cevap veri modeli (Java record + Jackson)
├── data/TestData.java            Test verileri ve sabitler (magic number yok)
└── tests/
    ├── BaseApiTest.java          Ortak kurulum (hata durumunda istek/cevap loglama)
    ├── PostsGetTest.java         GET  – tekil, liste, query param, parametreli, POJO, 404
    ├── PostsCreateTest.java      POST – POJO body, JSON dosyası body, veri odaklı test
    ├── PostsUpdateDeleteTest.java PUT / PATCH / DELETE
    └── UsersGetTest.java         GET  – iç içe alanlar, GPath sorguları, ilişkili kaynak
src/test/resources/
├── config.properties             baseUri, maxResponseTimeMs
├── schemas/*.json                JSON şemaları (sözleşme testi)
└── payloads/new-post.json        Dosyadan okunan request body
.github/workflows/api-tests.yml   Her push'ta ve her gün otomatik regresyon koşusu (GitHub Actions)
```

## Uygulanan test geliştirme pratikleri

- **Given / When / Then** (BDD) yapısı ve Türkçe `@DisplayName` ile okunabilir testler.
- **Tekrarı önleme:** ortak kurallar `Specs` içinde (`RequestSpecification` / `ResponseSpecification`).
- **Yapılandırılabilirlik:** base URI ve süre sınırı koddan ayrı; komut satırından ezilebilir.
- **Sözleşme (contract) testi:** JSON Schema ile alan tipleri ve zorunlu alanlar doğrulanır.
- **Veri odaklı test:** `@ParameterizedTest` + `@ValueSource` / `@CsvSource` (Türkçe ve özel karakterler dahil).
- **Pozitif ve negatif senaryolar:** olmayan kayıt için `404`.
- **Etiketleme:** `@Tag("smoke")` hızlı kontrol, `@Tag("regression")` tam regresyon.
- **Bağımsız testler:** her test kendi verisini hazırlar, sıraya bağımlı değildir.
- **Hata ayıklama:** test başarısız olursa istek ve cevabın tamamı loglanır.
- **Sürekli entegrasyon:** GitHub Actions ile her push'ta ve zamanlanmış olarak otomatik çalışır.

## Karşılaşılan ilginç hata: Türkçe "I" sorunu

İlk çalıştırmada 404 bekleyen test, `HttpResponseException: status code: 404` ile patladı. Sebep, Türkçe
sistem dilinde `"FAILURE".toLowerCase()` sonucunun `"faılure"` (noktasız **ı**) olması ve Rest Assured'ın
4xx cevaplar için kaydettiği hata işleyicisini bu yüzden bulamamasıdır. Çözüm olarak testler
`pom.xml` içindeki surefire `argLine` ile İngilizce locale'de çalıştırılır (IDE için `BaseApiTest` içinde
`Locale.setDefault(Locale.US)`).

> Not: JSONPlaceholder sahte bir servistir; POST/PUT/DELETE istekleri doğru cevap döner ama veriyi
> kalıcı olarak değiştirmez. Bu yüzden testler birbirini etkilemez ve her zaman tekrar çalıştırılabilir.
