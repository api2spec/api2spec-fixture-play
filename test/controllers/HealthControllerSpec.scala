package controllers

import org.scalatestplus.play._
import org.scalatestplus.play.guice._
import play.api.test._
import play.api.test.Helpers._
import play.api.libs.json._

class HealthControllerSpec extends PlaySpec with GuiceOneAppPerTest with Injecting {

  "HealthController GET /health" should {
    "return OK with status ok" in {
      val request = FakeRequest(GET, "/health")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "status").as[String] mustBe "ok"
      (json \ "version").as[String] mustBe "0.1.0"
    }
  }

  "HealthController GET /health/ready" should {
    "return OK with status ready" in {
      val request = FakeRequest(GET, "/health/ready")
      val result = route(app, request).get

      status(result) mustBe OK
      contentType(result) mustBe Some("application/json")

      val json = contentAsJson(result)
      (json \ "status").as[String] mustBe "ready"
      (json \ "version").as[String] mustBe "0.1.0"
    }
  }
}
