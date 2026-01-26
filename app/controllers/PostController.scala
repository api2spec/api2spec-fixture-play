package controllers

import play.api.mvc._
import play.api.libs.json._
import javax.inject._

case class Post(id: Int, userId: Int, title: String, body: String)
object Post {
  implicit val format: Format[Post] = Json.format[Post]
}

@Singleton
class PostController @Inject()(cc: ControllerComponents) extends AbstractController(cc) {

  def list(limit: Option[Int], offset: Option[Int]): Action[AnyContent] = Action {
    val posts = List(
      Post(1, 1, "First Post", "Hello world"),
      Post(2, 1, "Second Post", "Another post")
    )
    Ok(Json.toJson(posts))
  }

  def get(id: Int): Action[AnyContent] = Action {
    if (id > 100) {
      NotFound(Json.obj("error" -> "Post not found"))
    } else {
      Ok(Json.toJson(Post(id, 1, "Sample Post", "Post body")))
    }
  }

  def create: Action[JsValue] = Action(parse.json) { request =>
    request.body.validate[Post].fold(
      _ => BadRequest(Json.obj("error" -> "Invalid request body")),
      post => Created(Json.toJson(Post(1, post.userId, post.title, post.body)))
    )
  }

  def update(id: Int): Action[JsValue] = Action(parse.json) { request =>
    if (id > 100) {
      NotFound(Json.obj("error" -> "Post not found"))
    } else {
      request.body.validate[Post].fold(
        _ => BadRequest(Json.obj("error" -> "Invalid request body")),
        post => Ok(Json.toJson(Post(id, post.userId, post.title, post.body)))
      )
    }
  }

  def delete(id: Int): Action[AnyContent] = Action {
    if (id > 100) {
      NotFound(Json.obj("error" -> "Post not found"))
    } else {
      NoContent
    }
  }
}
