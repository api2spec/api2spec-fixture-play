package controllers

import play.api.mvc._
import play.api.libs.json._
import javax.inject._

case class User(id: Int, name: String, email: String)
object User {
  implicit val format: Format[User] = Json.format[User]
}

@Singleton
class UserController @Inject()(cc: ControllerComponents) extends AbstractController(cc) {

  def list = Action {
    val users = List(
      User(1, "Alice", "alice@example.com"),
      User(2, "Bob", "bob@example.com")
    )
    Ok(Json.toJson(users))
  }

  def get(id: Int) = Action {
    Ok(Json.toJson(User(id, "Sample User", "user@example.com")))
  }

  def create = Action(parse.json) { request =>
    request.body.validate[User].fold(
      _ => BadRequest,
      user => Created(Json.toJson(User(1, user.name, user.email)))
    )
  }

  def update(id: Int) = Action(parse.json) { request =>
    request.body.validate[User].fold(
      _ => BadRequest,
      user => Ok(Json.toJson(User(id, user.name, user.email)))
    )
  }

  def delete(id: Int) = Action {
    NoContent
  }

  def posts(userId: Int) = Action {
    Ok(Json.arr(Json.obj("id" -> 1, "userId" -> userId, "title" -> "Post")))
  }
}
