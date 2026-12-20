package com.mustafasen.apitests.tests;

import com.mustafasen.apitests.model.Post;
import com.mustafasen.apitests.spec.Specs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.mustafasen.apitests.data.TestData.EXISTING_POST_ID;
import static com.mustafasen.apitests.data.TestData.EXISTING_USER_ID;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@DisplayName("PUT / PATCH / DELETE /posts/{id} – gönderi güncelleme ve silme")
@Tag("regression")
class PostsUpdateDeleteTest extends BaseApiTest {

    @Test
    @DisplayName("PUT: gönderinin tamamı güncellenir")
    void putPost_replacesWholeResource() {
        Post updated = new Post(EXISTING_POST_ID, EXISTING_USER_ID, "Güncel başlık", "Güncel içerik");

        given()
                .spec(Specs.request())
                .pathParam("id", EXISTING_POST_ID)
                .body(updated)
        .when()
                .put("/posts/{id}")
        .then()
                .spec(Specs.ok())
                .body("id", equalTo(EXISTING_POST_ID))
                .body("title", equalTo("Güncel başlık"))
                .body("body", equalTo("Güncel içerik"));
    }

    @Test
    @DisplayName("PATCH: yalnızca gönderilen alan değişir, diğerleri korunur")
    void patchPost_updatesOnlyGivenField() {
        given()
                .spec(Specs.request())
                .pathParam("id", EXISTING_POST_ID)
                .body(Map.of("title", "Sadece başlık değişti"))
        .when()
                .patch("/posts/{id}")
        .then()
                .spec(Specs.ok())
                .body("title", equalTo("Sadece başlık değişti"))
                .body("userId", equalTo(EXISTING_USER_ID))
                .body("body", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("DELETE: gönderi silinir ve boş gövde döner")
    void deletePost_returnsEmptyBody() {
        given()
                .spec(Specs.request())
                .pathParam("id", EXISTING_POST_ID)
        .when()
                .delete("/posts/{id}")
        .then()
                .spec(Specs.ok())
                .body("isEmpty()", is(true));
    }
}
