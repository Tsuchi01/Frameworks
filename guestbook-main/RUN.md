# Run (Lab 5)

## Build
mvn -pl web -am clean package

## Run (Javalin)
mvn -pl web -am exec:java

## URLs
- http://localhost:8080/books
- http://localhost:8080/comments

## Curl examples
curl http://localhost:8080/api/books
curl -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"1984\",\"author\":\"George Orwell\",\"pubYear\":1949}"
curl "http://localhost:8080/api/comments?bookId=1"
curl -X POST http://localhost:8080/api/comments -H "Content-Type: application/json" -d "{\"bookId\":1,\"author\":\"User\",\"text\":\"Nice\"}"
curl -X DELETE "http://localhost:8080/api/comments/1?bookId=1"

## Beans and DI
- Main entrypoint: sumdu.edu.ua.web.JavalinBookApp
- Manual wiring: sumdu.edu.ua.infrastructure.ApplicationInitializer
