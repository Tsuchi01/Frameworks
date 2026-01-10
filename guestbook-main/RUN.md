# Run (Lab 3)

## Build (WAR)
mvn -f "D:\Magistratura\Frameworks\Code\Lab 3\guestbook-main\pom.xml" -pl web -am clean package

## Run (Spring Boot)
# run from web module to avoid plugin prefix issues in parent
mvn -f "D:\Magistratura\Frameworks\Code\Lab 3\guestbook-main\web\pom.xml" clean spring-boot:run

## URLs
- http://localhost:8080/books
- http://localhost:8080/comments

## Beans and DI
- @SpringBootApplication: sumdu.edu.ua.web.AppInit
- @Configuration: sumdu.edu.ua.web.config.ServletConfig
- @Configuration: sumdu.edu.ua.persistence.config.PersistenceConfig
- @Configuration: sumdu.edu.ua.persistence.config.DbInitRunner
- @Repository: sumdu.edu.ua.persistence.jdbc.JdbcBookRepository, JdbcCommentRepository
- @Service: sumdu.edu.ua.core.service.CommentService
- @Component with field injection: sumdu.edu.ua.web.config.props.AppInfo
- @Bean custom: PageRequest defaultPageRequest in ServletConfig
- Constructor injection: BooksServlet, CommentsServlet, CommentService
