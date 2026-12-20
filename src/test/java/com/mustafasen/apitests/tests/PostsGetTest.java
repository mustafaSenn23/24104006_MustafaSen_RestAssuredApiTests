package com.mustafasen.apitests.tests;

import com.mustafasen.apitests.config.TestConfig;
import com.mustafasen.apitests.model.Post;
import com.mustafasen.apitests.spec.Specs;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.TimeUnit;

import static com.mustafasen.apitests.data.TestData.*;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@DisplayName("GET /posts – gönderileri okuma")
class PostsGetTest extends BaseApiTest {

    /**
     * Ödevin istediği üç kontrolün açıkça yazıldığı temel örnek:
     * status code, response body değerleri ve cevap süresi.
     * (Diğer testler aynı kontrolleri Specs sınıfındaki ortak şablonla yapar.)
     */
    @Test
    @Tag("smoke")
    @DisplayName("Var olan gönderi: 200 döner, gövde doğru, süre sınırın altında")
    void getSinglePost_returnsExpectedPost() {
        given()
                .baseUri(TestConfig.baseUri())
                .accept(ContentType.JSON)
                .pathParam("id", EXISTING_POST_ID)
        .when()
                .get("/posts/{id}")
        .then()
                // 1) status code kontrolü
                .statusCode(200)
                .contentType(ContentType.JSON)
                // 2) response body içinde beklenen değer kontrolleri
                .body("id", equalTo(EXISTING_POST_ID))
                .body("userId", equalTo(EXISTING_USER_ID))
                .body("title", startsWith("sunt aut facere"))
                .body("body", not(emptyOrNullString()))
                // 3) x süre altında cevap kontrolü
                .time(lessThan(TestConfig.maxResponseTimeMs()), TimeUnit.MILLISECONDS);
    }

    @Test
    @Tag("regression")
    @DisplayName("Gönderi listesi: 100 kayıt döner ve her kayıt şemaya uyar")
    void getAllPosts_returnsFullListMatchingSchema() {
        given()
                .spec(Specs.request())
        .when()
                .get("/posts")
        .then()
                .spec(Specs.ok())
                .body("$", hasSize(TOTAL_POST_COUNT))
                .body("id", everyItem(greaterThan(0)))
                .body(matchesJsonSchemaInClasspath("schemas/posts-schema.json"));
    }

    @Test
    @Tag("regression")
    @DisplayName("Query parametresi ile filtre: yalnızca istenen kullanıcının gönderileri döner")
    void getPostsByUser_returnsOnlyThatUsersPosts() {
        given()
                .spec(Specs.request())
                .queryParam("userId", EXISTING_USER_ID)
        .when()
                .get("/posts")
        .then()
                .spec(Specs.ok())
                .body("$", hasSize(POSTS_PER_USER))
                .body("userId", everyItem(equalTo(EXISTING_USER_ID)));
    }

    @ParameterizedTest(name = "id = {0}")
    @ValueSource(ints = {1, 50, 100})
    @Tag("regression")
    @DisplayName("Farklı id'ler için doğru gönderi döner (parametreli test)")
    void getPostById_returnsPostWithRequestedId(int id) {
        given()
                .spec(Specs.request())
                .pathParam("id", id)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(Specs.ok())
                .body("id", equalTo(id))
                .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }

    @Test
    @Tag("regression")
    @DisplayName("Cevap Java nesnesine dönüştürülüp alanları doğrulanır")
    void getSinglePost_deserializesToPojo() {
        Post post = given()
                .spec(Specs.request())
                .pathParam("id", EXISTING_POST_ID)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(Specs.ok())
                .extract().as(Post.class);

        assertThat(post.id()).isEqualTo(EXISTING_POST_ID);
        assertThat(post.userId()).isEqualTo(EXISTING_USER_ID);
        assertThat(post.title()).isNotBlank();
        assertThat(post.body()).contains("\n");
    }

    @Test
    @Tag("regression")
    @DisplayName("Negatif senaryo: olmayan gönderi için 404 döner")
    void getNonExistingPost_returns404() {
        given()
                .spec(Specs.request())
                .pathParam("id", NON_EXISTING_POST_ID)
        .when()
                .get("/posts/{id}")
        .then()
                .spec(Specs.response(404))
                // Hata cevabında gövde boş bir JSON nesnesidir; ham metin olarak karşılaştırılır.
                .body(equalTo("{}"));
    }
}
