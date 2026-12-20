package com.mustafasen.apitests.tests;

import com.mustafasen.apitests.config.TestConfig;
import com.mustafasen.apitests.data.TestData;
import com.mustafasen.apitests.model.Post;
import com.mustafasen.apitests.spec.Specs;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.concurrent.TimeUnit;

import static com.mustafasen.apitests.data.TestData.NEXT_POST_ID;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@DisplayName("POST /posts – yeni gönderi oluşturma (request body ile)")
class PostsCreateTest extends BaseApiTest {

    /**
     * Ödevin istediği POST örneği: JSON request body gönderilir,
     * status code, body değerleri ve cevap süresi açıkça kontrol edilir.
     */
    @Test
    @Tag("smoke")
    @DisplayName("Yeni gönderi: 201 döner, gönderilen alanlar geri gelir, süre sınırın altında")
    void createPost_returnsCreatedPost() {
        Post newPost = TestData.uniquePost();

        given()
                .baseUri(TestConfig.baseUri())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(newPost)                     // POJO -> JSON (Jackson)
        .when()
                .post("/posts")
        .then()
                // 1) status code kontrolü
                .statusCode(201)
                // 2) response body içinde beklenen değer kontrolleri
                .body("id", equalTo(NEXT_POST_ID))
                .body("userId", equalTo(newPost.userId()))
                .body("title", equalTo(newPost.title()))
                .body("body", equalTo(newPost.body()))
                // 3) x süre altında cevap kontrolü
                .time(lessThan(TestConfig.maxResponseTimeMs()), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag("regression")
    @DisplayName("Dosyadan okunan ham JSON gövdesi ile gönderi oluşturulur ve şemaya uyar")
    void createPost_fromJsonFile_matchesSchema() {
        given()
                .spec(Specs.request())
                .body(getClass().getResourceAsStream("/payloads/new-post.json"))
        .when()
                .post("/posts")
        .then()
                .spec(Specs.created())
                .body("id", equalTo(NEXT_POST_ID))
                .body("title", equalTo("Dosyadan gelen başlık"))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @Tag("regression")
    @DisplayName("Cevap nesnesi, gönderilen nesneyle (id hariç) birebir aynıdır")
    void createPost_responseEqualsRequestExceptId() {
        Post request = TestData.uniquePost();

        Post response = given()
                .spec(Specs.request())
                .body(request)
        .when()
                .post("/posts")
        .then()
                .spec(Specs.created())
                .extract().as(Post.class);

        assertThat(response.id()).isPositive();
        assertThat(response)
                .usingRecursiveComparison()
                .ignoringFields("id")
                .isEqualTo(request);
    }

    @ParameterizedTest(name = "[{index}] userId={0}, title=\"{1}\"")
    @CsvSource({
            "1, Kısa başlık,                         Kısa içerik",
            "5, 'Türkçe karakterler: çğıöşü ÇĞİÖŞÜ', İçerikte de Türkçe: ışık",
            "10, Özel karakterler !@#$%^&*(),        '{\"iç içe\": \"json gibi metin\"}'"
    })
    @Tag("regression")
    @DisplayName("Farklı veri setleriyle gönderi oluşturma (veri odaklı test)")
    void createPost_withVariousPayloads(int userId, String title, String body) {
        given()
                .spec(Specs.request())
                .body(Post.newPost(userId, title, body))
        .when()
                .post("/posts")
        .then()
                .spec(Specs.created())
                .body("userId", equalTo(userId))
                .body("title", equalTo(title))
                .body("body", equalTo(body));
    }
}
