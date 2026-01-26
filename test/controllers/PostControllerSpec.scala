package controllers

import org.scalatestplus.play._
import org.scalatestplus.play.guice._
import play.api.test._
import play.api.test.Helpers._
import play.api.libs.json._

class PostControllerSpec extends PlaySpec with GuiceOneAppPerTest with Injecting {

  "PostController GET /posts" should {
    "return OK with list of posts" in {
      val request = FakeRequest(GET, "/posts")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      json.as[JsArray].value.length mustBe 2

      val firstPost = json.as[JsArray].value.head
      (firstPost \ "id").as[Int] mustBe 1
      (firstPost \ "userId").as[Int] mustBe 1
      (firstPost \ "title").as[String] mustBe "First Post"
      (firstPost \ "body").as[String] mustBe "Hello world"
    }

    "accept optional limit parameter" in {
      val request = FakeRequest(GET, "/posts?limit=10")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
    }

    "accept optional offset parameter" in {
      val request = FakeRequest(GET, "/posts?offset=5")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
    }

    "accept both limit and offset parameters" in {
      val request = FakeRequest(GET, "/posts?limit=10&offset=5")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")
    }
  }

  "PostController GET /posts/:id" should {
    "return OK with post when found" in {
      val request = FakeRequest(GET, "/posts/42")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "id").as[Int] mustBe 42
      (json \ "userId").as[Int] mustBe 1
      (json \ "title").as[String] mustBe "Sample Post"
      (json \ "body").as[String] mustBe "Post body"
    }

    "return 400 for invalid id format" in {
      val request = FakeRequest(GET, "/posts/invalid")
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }

    "return 404 Not Found when id > 100" in {
      val request = FakeRequest(GET, "/posts/101")
      val result = route(app, request).get

      status(result) mustBe NOT_FOUND
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "Post not found"
    }
  }

  "PostController POST /posts" should {
    "return 201 Created for valid post data" in {
      val postJson = Json.obj(
        "id" -> 0,
        "userId" -> 1,
        "title" -> "New Post",
        "body" -> "Post content"
      )

      val request = FakeRequest(POST, "/posts")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(postJson)
      val result = route(app, request).get

      status(result) mustBe CREATED
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "userId").as[Int] mustBe 1
      (json \ "title").as[String] mustBe "New Post"
      (json \ "body").as[String] mustBe "Post content"
    }

    "return 400 Bad Request for invalid JSON" in {
      val invalidJson = Json.obj(
        "invalid" -> "data"
      )

      val request = FakeRequest(POST, "/posts")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(invalidJson)
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }

    "return 400 Bad Request for missing required fields" in {
      val incompleteJson = Json.obj(
        "id" -> 0,
        "title" -> "Missing userId and body"
      )

      val request = FakeRequest(POST, "/posts")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(incompleteJson)
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }

    "return 400 Bad Request for missing body" in {
      val request = FakeRequest(POST, "/posts")
        .withHeaders("Content-Type" -> "application/json")
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
    }
  }

  "PostController PUT /posts/:id" should {
    "return OK with updated post for valid data" in {
      val postJson = Json.obj(
        "id" -> 42,
        "userId" -> 1,
        "title" -> "Updated Post",
        "body" -> "Updated content"
      )

      val request = FakeRequest(PUT, "/posts/42")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(postJson)
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "id").as[Int] mustBe 42
      (json \ "userId").as[Int] mustBe 1
      (json \ "title").as[String] mustBe "Updated Post"
      (json \ "body").as[String] mustBe "Updated content"
    }

    "return 400 Bad Request for invalid JSON" in {
      val invalidJson = Json.obj(
        "invalid" -> "data"
      )

      val request = FakeRequest(PUT, "/posts/42")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(invalidJson)
      val result = route(app, request).get

      status(result) mustBe BAD_REQUEST
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "Invalid request body"
    }

    "return 404 Not Found when id > 100" in {
      val postJson = Json.obj(
        "id" -> 101,
        "userId" -> 1,
        "title" -> "Updated Post",
        "body" -> "Updated content"
      )

      val request = FakeRequest(PUT, "/posts/101")
        .withHeaders("Content-Type" -> "application/json")
        .withBody(postJson)
      val result = route(app, request).get

      status(result) mustBe NOT_FOUND
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "Post not found"
    }
  }

  "PostController DELETE /posts/:id" should {
    "return 204 No Content for successful deletion" in {
      val request = FakeRequest(DELETE, "/posts/42")
      val result = route(app, request).get

      status(result) mustBe NO_CONTENT
    }

    "return 404 Not Found when id > 100" in {
      val request = FakeRequest(DELETE, "/posts/101")
      val result = route(app, request).get

      status(result) mustBe NOT_FOUND
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "error").as[String] mustBe "Post not found"
    }
  }
}
