import java.sql.{Connection, DriverManager}
import scala.util.{Try, Using}

object Main extends cask.MainRoutes {

  override def host: String = "0.0.0.0"
  override def port: Int    = 8081

  override def debugMode: Boolean = false

  DriverManager.setLoginTimeout(2)

  private def connect[T](body: Connection => T): T =
    Using.resource(DriverManager.getConnection(sys.env("DB_URL"), sys.env("DB_USER"), sys.env("DB_PASSWORD")))(body)

  private lazy val schema: Boolean = connect(
    _.createStatement().execute("CREATE TABLE IF NOT EXISTS messages (id SERIAL PRIMARY KEY, content TEXT NOT NULL)")
  )

  private def withConnection[T](body: Connection => T): T = {
    schema
    connect(body)
  }

  @cask.get("/")
  def hello(): String = "Backend gotowy!"

  @cask.get("/health")
  def health(): String = "OK"

  @cask.get("/ready")
  def ready(): cask.Response[String] =
    if (Try(withConnection(_.isValid(1))).getOrElse(false)) cask.Response("READY")
    else cask.Response("NOT READY", statusCode = 503)

  @cask.post("/add")
  def addMessage(req: cask.Request): cask.Response[String] =
    MessageValidation.validate(req.text()) match {
      case Left(rejection) =>
        cask.Response(rejection.message, statusCode = rejection.statusCode)
      case Right(text) =>
        withConnection { conn =>
          val insert = conn.prepareStatement("INSERT INTO messages (content) VALUES (?)")
          insert.setString(1, text)
          insert.executeUpdate()
        }
        cask.Response("Zapisano!")
    }

  @cask.get("/messages")
  def getMessages(): String = withConnection { conn =>
    val rows = conn.createStatement().executeQuery("SELECT content FROM messages ORDER BY id DESC LIMIT 5")
    Iterator.continually(rows).takeWhile(_.next()).map(row => s"- ${row.getString("content")}\n").mkString
  }

  initialize()
}
