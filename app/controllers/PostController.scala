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

  def list(limit: Option[Int], offset: Option[Int]) = Action {
    val posts = List(
      Post(1, 1, "First Post", "Hello world"),
      Post(2, 1, "Second Post", "Another post")
    )
    Ok(Json.toJson(posts))
  }

  def get(id: Int) = Action {
    Ok(Json.toJson(Post(id, 1, "Sample Post", "Post body")))
  }

  def create = Action(parse.json) { request =>
    request.body.validate[Post].fold(
      _ => BadRequest,
      post => Created(Json.toJson(Post(1, post.userId, post.title, post.body)))
    )
  }
}
