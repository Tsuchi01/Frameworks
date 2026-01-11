# Run (Lab 4)

## Build
mvn -pl web -am clean package

## Run (Spring Boot)
mvn -pl web -am spring-boot:run

## URLs
- http://localhost:8080/books
- http://localhost:8080/books/1

## Curl examples
curl http://localhost:8080/books
curl http://localhost:8080/books/1
curl -X POST http://localhost:8080/comments -H "Content-Type: application/json" -d "{\"bookId\":1,\"author\":\"Test\",\"text\":\"Nice\"}"

## Beans and DI
- @SpringBootApplication: sumdu.edu.ua.web.AppInit
- @Configuration: sumdu.edu.ua.web.config.WebConfig
- @Configuration: sumdu.edu.ua.persistence.config.PersistenceConfig
- @Configuration: sumdu.edu.ua.persistence.config.DbInitRunner
- @Repository: sumdu.edu.ua.persistence.jdbc.JdbcBookRepository, JdbcCommentRepository
- @Service: sumdu.edu.ua.core.service.CommentService
- Constructor injection: Controllers, CommentService