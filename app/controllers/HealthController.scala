package controllers

import play.api.mvc._
import play.api.libs.json._
import javax.inject._

@Singleton
class HealthController @Inject()(cc: ControllerComponents) extends AbstractController(cc) {

  def health = Action {
    Ok(Json.obj("status" -> "ok", "version" -> "0.1.0"))
  }

  def ready = Action {
    Ok(Json.obj("status" -> "ready", "version" -> "0.1.0"))
  }
}
