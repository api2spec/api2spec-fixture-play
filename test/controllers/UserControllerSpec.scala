package controllers

import org.scalatestplus.play._
import org.scalatestplus.play.guice._
import play.api.test._
import play.api.test.Helpers._
import play.api.libs.json._

class UserControllerSpec extends PlaySpec with GuiceOneAppPerTest with Injecting {

  "UserController GET /users" should {
    "return OK with list of users" in {
      val request = FakeRequest(GET, "/users")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      json.as[JsArray].value.length mustBe 2

      val firstUser = json.as[JsArray].value.head
      (firstUser \ "id").as[Int] mustBe 1
      (firstUser \ "name").as[String] mustBe "Alice"
      (firstUser \ "email").as[String] mustBe "alice@example.com"
    }
  }

  "UserController GET /users/:id" should {
    "return OK with user when found" in {
      val request = FakeRequest(GET, "/users/42")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "id").as[Int] mustBe 42
      (json \ "name").as[String] mustBe "Sample User"
      (json \ "email").as[String] mustBe "user@example.com"
    }

    "return 400 for invalid id format" in {
      val request = FakeRequest(GET, "/users/invalid")
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }

    "return 404 Not Found when id > 100" in {
      val request = FakeRequest(GET, "/users/101")
      val result = route(app, request).get

      status(result) mustBe NOT_FOUND
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "User not found"
    }
  }

  "UserController POST /users" should {
    "return 201 Created for valid user data" in {
      val userJson = Json.obj(
        "id" -> 0,
        "name" -> "New User",
        "email" -> "new@example.com"
      )

      val request = FakeRequest(POST, "/users")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(userJson)
      val result = route(app, request).get

      status(result) mustBe CREATED
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "name").as[String] mustBe "New User"
      (json \ "email").as[String] mustBe "new@example.com"
    }

    "return 400 Bad Request for invalid JSON" in {
      val invalidJson = Json.obj(
        "invalid" -> "data"
      )

      val request = FakeRequest(POST, "/users")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(invalidJson)
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }

    "return 400 Bad Request for missing body" in {
      val request = FakeRequest(POST, "/users")
        .withHeaders("Content-Type" -> "application/json")
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }
  }

  "UserController PUT /users/:id" should {
    "return 200 OK for valid update" in {
      val userJson = Json.obj(
        "id" -> 5,
        "name" -> "Updated User",
        "email" -> "updated@example.com"
      )

      val request = FakeRequest(PUT, "/users/5")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(userJson)
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "id").as[Int] mustBe 5
      (json \ "name").as[String] mustBe "Updated User"
      (json \ "email").as[String] mustBe "updated@example.com"
    }

    "return 400 Bad Request for invalid JSON" in {
      val invalidJson = Json.obj(
        "invalid" -> "data"
      )

      val request = FakeRequest(PUT, "/users/5")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(invalidJson)
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }

    "return 404 Not Found when id > 100" in {
      val userJson = Json.obj(
        "id" -> 101,
        "name" -> "Updated User",
        "email" -> "updated@example.com"
      )

      val request = FakeRequest(PUT, "/users/101")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(userJson)
      val result = route(app, request).get

      status(result) mustBe NOT_FOUND
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "User not found"
    }
  }

  "UserController DELETE /users/:id" should {
    "return 204 No Content on deletion" in {
      val request = FakeRequest(DELETE, "/users/5")
      val result = route(app, request).get

      status(result) mustBe NO_CONTENT
    }

    "return 404 Not Found when id > 100" in {
      val request = FakeRequest(DELETE, "/users/101")
      val result = route(app, request).get

      status(result) mustBe NOT_FOUND
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "User not found"
    }
  }

  "UserController GET /users/:userId/posts" should {
    "return OK with list of posts for user" in {
      val request = FakeRequest(GET, "/users/1/posts")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      json.as[JsArray].value.length mustBe 1

      val firstPost = json.as[JsArray].value.head
      (firstPost \ "userId").as[Int] mustBe 1
      (firstPost \ "title").as[String] mustBe "Post"
    }

    "return 404 Not Found when userId > 100" in {
      val request = FakeRequest(GET, "/users/101/posts")
      val result = route(app, request).get

      status(result) mustBe NOT_FOUND
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "User not found"
    }
  }
}
