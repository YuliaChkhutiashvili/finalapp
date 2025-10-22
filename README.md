დაწერეთ spotify-ს მსგავსი აპლიკაცია.
იუზერები განსხვავება შესაძლებელი უნდა იყოს როლებით და ფერმიშენებით.
მაგალითად:
ვიღაც ადმინი იქნება,
ვიღაც უბრალოდ მსმენელი,
ვიღაც არტისტი.

Prerequisites

- Java 17 or higher
- PostgreSQL 12 or higher
- Gmail account for email verification (with App Password)




ependencies
Spring Web – REST API endpoints

Spring Data JPA – ORM

PostgreSQL Driver – ბაზასთან კავშირი

Spring Security – ავტორიზაცია

Spring Boot DevTools – live reload

Java Mail Sender – ვერიფიკაციისთვის

Springdoc OpenAPI UI – Swagger დოკუმენტაცია

Validation – DTO ვალიდაცია

Lombok – ბოილერპლეიტის შემცირება

Scheduler (Spring Boot Starter) – სტატისტიკისთვის

Testcontainers (optional) – ტესტებისთვის

Spring Boot Actuator – მონიტორინგისთვის


Tech Stack

- **Framework**: Spring Boot 3.x
- **Database**: PostgreSQL
- **Security**: Spring Security + JWT
- **Email**: JavaMailSender (Gmail SMTP)
- **API Documentation**: SpringDoc OpenAPI (Swagger)
- **Testing**: JUnit 5 + Mockito
- **Build Tool**: Maven/Gradle



datasource:
url: jdbc:postgresql://localhost:5432/spotify_clone
username: postgreDb
password: Madagaskar28!
jpa:
hibernate:
ddl-auto: update
show-sql: true

mail:
host: smtp.gmail.com
port: 587
username: iulia.chkhutiashvili@gmail.com
password: Madagaskar26!
properties:
mail:
smtp:
auth: true
starttls:
enable: true

jwt:
secret: your_secret_key_here_min_256_bits
expiration: 86400000  # 24 hours

server:
port: 8080



Connect to PostgreSQL and run:

INSERT INTO users (username, email, password, first_name, last_name, role, status, is_deleted, created_at, updated_at)
VALUES (
    'admin',
    'admin@spotify.com',
    '$2a$10$encoded_password_here',  -- Use BCrypt encoder
    'Admin',
    'User',
    'ADMIN',
    'ACTIVE',
    false,
    NOW(),
    NOW()
);



Testing with Swagger

http://localhost:8080/swagger-ui.html

GET `/api/music/search?query= - Search music
- GET `/api/music/{id}` - Get music (records listening history)
- POST `/api/playlists` - Create playlist
- - GET `/api/admin/users` - View all users
    - GET `/api/admin/users/role/ARTIST` - Filter by role
    - POST `/api/admin/users/{id}/block` - Block user
    - DELETE `/api/admin/music/{id}` - Delete any music
    - DELETE `/api/admin/albums/{id}` - Delete any album

- POST `/api/playlists/{playlistId}/songs/{musicId}` - Add song
- POST `/api/recommendations/generate-playlists` - Generate recommendations


Project Structure

```
src/main/java/com/finalproject/
├── config/
│   ├── MainConfig.java
│   └── OpenApiConfig.java
├── controller/
│   ├── AuthController.java
│   ├── MusicController.java
│   ├── ArtistController.java
│   ├── PlaylistController.java
│   └── AdminController.java
├── dto/
│   ├── AlbumDto.java
│   ├── LoginDto.java
│   ├── MusicDto.java
│   ├── PlaylistDto.java
│   ├── UserRegistrationDto.java
├── exception/
│   ├── BadRequestException.java
│   └── ErrorResponse.java
├── model/
│   ├── Album.java
│   └── Music.java
│   └── Playlist.java
│   └── Role.java
│   └── User.java
├── repository/
│   └── AlbumRepository.java
│   └── MusicRepository.java
│   └── PlaylistRepository.java
│   └── UserRepository.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtAuthFilter.java
├── service/
│   ├── MusicService.java
│   ├── AlbumService.java
│   ├── PlaylistService.java
│   ├── UserService.java
│   ├── EmailService.java
└── FinalAppAplication.java

src/test/java/com/finalproject/service/
├── MusicServiceTest.java
├── AlbumServiceTest.java
├── PlaylistServiceTest.java
├── UserServiceTest.java
├── EmailServiceTest.java
TestFinalAppApplication
```
