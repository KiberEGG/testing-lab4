import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

class ApiTest {
    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
        String host = System.getProperty("api.proxyHost");
        if (host != null) {
            RestAssured.proxy(host, Integer.parseInt(System.getProperty("api.proxyPort", "8080")));
        }
    }

    private ValidatableResponse get(String path, int status, String schema) {
        return given().when().get(path).then().statusCode(status)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/" + schema + ".json"));
    }

    private ValidatableResponse write(String method, String path, int status, String json, String schema) {
        return given().contentType(ContentType.JSON).body(json)
                .when().request(method, path).then().statusCode(status)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/" + schema + ".json"));
    }

    @Test void postsList() {
        get("/posts", 200, "posts").body("size()", is(100));
    }

    @Test void postById() {
        get("/posts/1", 200, "post").body("id", is(1));
    }

    @Test void missingPost() {
        get("/posts/999", 404, "empty");
    }

    @Test void filterPosts() {
        get("/posts?userId=1", 200, "posts")
                .body("size()", is(10)).body("userId", everyItem(is(1)));
    }

    @Test void createPost() {
        write("POST", "/posts", 201,
                "{\"title\":\"New post\",\"body\":\"Test\",\"userId\":1}", "post")
                .body("id", is(101)).body("title", is("New post"))
                .body("body", is("Test")).body("userId", is(1));
    }

    @Test void replacePost() {
        write("PUT", "/posts/1", 200,
                "{\"title\":\"Updated\",\"body\":\"New text\",\"userId\":1}", "post")
                .body("id", is(1)).body("title", is("Updated"))
                .body("body", is("New text")).body("userId", is(1));
    }

    @Test void patchPost() {
        write("PATCH", "/posts/1", 200, "{\"title\":\"Changed title\"}", "post")
                .body("id", is(1)).body("title", is("Changed title"));
    }

    @Test void deletePost() {
        given().when().delete("/posts/1").then().statusCode(200)
                .contentType(ContentType.JSON)
                .body(matchesJsonSchemaInClasspath("schemas/empty.json"));
    }

    @Test void commentsList() {
        get("/comments", 200, "comments").body("size()", is(500));
    }

    @Test void commentById() {
        get("/comments/1", 200, "comment").body("id", is(1));
    }

    @Test void nestedComments() {
        get("/posts/1/comments", 200, "comments")
                .body("size()", is(5)).body("postId", everyItem(is(1)));
    }

    @Test void usersList() {
        get("/users", 200, "users").body("size()", is(10));
    }

    @Test void userById() {
        get("/users/1", 200, "user").body("id", is(1));
    }

    @Test void missingUser() {
        get("/users/999", 404, "empty");
    }

    @Test void todosList() {
        get("/todos", 200, "todos").body("size()", is(200));
    }

    @Test void todoById() {
        get("/todos/1", 200, "todo").body("id", is(1));
    }
}
