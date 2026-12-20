package com.mustafasen.apitests.spec;

import com.mustafasen.apitests.config.TestConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import java.util.concurrent.TimeUnit;

import static org.hamcrest.Matchers.lessThan;

/**
 * Tüm testlerin ortak kullandığı istek / cevap şablonları.
 * <p>
 * Ortak kuralları (base URI, içerik tipi, süre sınırı) tek yerde toplamak, testleri kısa tutar
 * ve bir kural değiştiğinde tek dosyanın güncellenmesini sağlar (DRY).
 */
public final class Specs {

    private Specs() {
    }

    /** JSON gönderip JSON bekleyen standart istek şablonu. */
    public static RequestSpecification request() {
        return new RequestSpecBuilder()
                .setBaseUri(TestConfig.baseUri())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    /**
     * Her başarılı cevapta geçerli olması gereken kurallar:
     * beklenen status code, JSON içerik tipi ve yapılandırılmış süre sınırının altında cevap.
     */
    public static ResponseSpecification response(int expectedStatus) {
        return new ResponseSpecBuilder()
                .expectStatusCode(expectedStatus)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(TestConfig.maxResponseTimeMs()), TimeUnit.MILLISECONDS)
                .build();
    }

    public static ResponseSpecification ok() {
        return response(200);
    }

    public static ResponseSpecification created() {
        return response(201);
    }
}
