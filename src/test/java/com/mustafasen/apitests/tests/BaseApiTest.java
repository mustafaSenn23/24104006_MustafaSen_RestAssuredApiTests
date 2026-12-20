package com.mustafasen.apitests.tests;

import com.mustafasen.apitests.config.TestConfig;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;

import java.util.Locale;

/**
 * Tüm API test sınıflarının ortak atası.
 * Rest Assured'ın genel ayarları burada bir kez yapılır.
 */
abstract class BaseApiTest {

    static {
        // Türkçe locale'de "FAILURE".toLowerCase() "faılure" olur ve Rest Assured 4xx cevaplarını
        // işleyemez. Maven bunu pom.xml'deki argLine ile çözer; bu satır IDE'den çalıştırmalar içindir.
        Locale.setDefault(Locale.US);
    }

    @BeforeAll
    static void configureRestAssured() {
        if (TestConfig.logOnFailure()) {
            // Test başarısız olursa istek ve cevabın tamamı konsola yazılır: hata ayıklamayı kolaylaştırır.
            RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        }
    }
}
