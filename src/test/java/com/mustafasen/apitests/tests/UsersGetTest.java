package com.mustafasen.apitests.tests;

import com.mustafasen.apitests.spec.Specs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.mustafasen.apitests.data.TestData.*;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

@DisplayName("GET /users – kullanıcıları okuma")
class UsersGetTest extends BaseApiTest {

    @Test
    @Tag("smoke")
    @DisplayName("Var olan kullanıcı: iç içe (nested) alanlar doğru döner")
    void getUser_returnsNestedFields() {
        given()
                .spec(Specs.request())
                .pathParam("id", EXISTING_USER_ID)
        .when()
                .get("/users/{id}")
        .then()
                .spec(Specs.ok())
                .body("name", equalTo(EXISTING_USER_NAME))
                .body("email", equalTo(EXISTING_USER_EMAIL))
                .body("address.city", equalTo("Gwenborough"))
                .body("address.geo.lat", notNullValue())
                .body("company.name", equalTo("Romaguera-Crona"))
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    @Test
    @Tag("regression")
    @DisplayName("Kullanıcı listesi: 10 kayıt, tüm e-postalar geçerli biçimde")
    void getAllUsers_returnsValidEmails() {
        given()
                .spec(Specs.request())
        .when()
                .get("/users")
        .then()
                .spec(Specs.ok())
                .body("$", hasSize(TOTAL_USER_COUNT))
                .body("email", everyItem(matchesPattern("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")))
                .body("username", hasItem("Bret"))
                // Groovy GPath: koşula uyan ilk kaydı bulup alanını okuma
                .body("find { it.username == 'Bret' }.name", equalTo(EXISTING_USER_NAME));
    }

    @Test
    @Tag("regression")
    @DisplayName("İlişkili kaynak: kullanıcının gönderileri /users/{id}/posts ile gelir")
    void getUserPosts_returnsOnlyOwnPosts() {
        given()
                .spec(Specs.request())
                .pathParam("id", EXISTING_USER_ID)
        .when()
                .get("/users/{id}/posts")
        .then()
                .spec(Specs.ok())
                .body("$", hasSize(POSTS_PER_USER))
                .body("userId", everyItem(equalTo(EXISTING_USER_ID)));
    }
}
