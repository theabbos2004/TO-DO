# ToDo loyihasi arxitekturasi

## 1. Joriy holat

Loyiha Spring Boot asosidagi modular monolith:

- Auth moduli implementatsiya qilingan: register, login va JWT autentifikatsiya ishlaydi.
- PostgreSQL `ToDo` database'iga Spring Data JPA orqali ulanadi.
- `users` jadvali Flyway migration orqali boshqariladi.
- Kodlar business feature bo'yicha `auth`, `user` va kelajakdagi `task`
  modullariga guruhlangan.
- Featurelararo security, exception, common va config komponentlari alohida
  umumiy package'larda saqlanadi.
- Task moduli hali keyingi bosqichda implementatsiya qilinadi.
- Auth integratsion testlari PostgreSQL bilan muvaffaqiyatli ishlaydi.

## 2. Arxitektura uslubi

Loyiha uchun **modular monolith** va **package-by-feature** yondashuvi ishlatiladi.
Ilova bitta deploy qilinadigan Spring Boot servis bo'ladi. Yuqori darajadagi
package'lar texnik qatlam emas, business feature bo'yicha ajratiladi. Har bir
feature o'z controller, DTO, service, entity, repository va mapper'larini ichida
saqlaydi.

```text
Client
  |
  v
REST Controller -> Validation -> Application Service -> Repository -> Database
                         |               |
                         v               v
                    Security       Domain rules
```

Feature ichidagi qatlamlar mas'uliyati:

| Qatlam | Mas'uliyat |
|---|---|
| `controller` | API requestlarini qabul qiladi va HTTP response qaytaradi |
| `service` | Business logic va transaction chegaralarini boshqaradi |
| `repository` | Database bilan ishlaydi |
| `entity` | Database table modellarini saqlaydi |
| `dto` | Request va response obyektlarini saqlaydi |
| `mapper` | Entity va DTO o'rtasida aylantiradi |

Umumiy package'lar mas'uliyati:

| Package | Mas'uliyat |
|---|---|
| `security` | JWT, authentication context va umumiy security sozlamalari |
| `exception` | Featurelararo exception va global error handling |
| `common` | Qayta ishlatiladigan response/model komponentlari |
| `config` | OpenAPI va boshqa umumiy loyiha konfiguratsiyalari |

Feature controller'i repository bilan to'g'ridan-to'g'ri ishlamasligi kerak.
Biznes qoidalari feature'ning `service` va `entity` qatlamlarida bo'ladi.

## 3. Folder va fayllar tuzilishi

### 3.1. Joriy struktura

```text
src/main/java/com/example/demo/
|-- auth/
|   |-- controller/
|   |   `-- AuthController.java
|   |-- dto/
|   |   |-- RegisterRequest.java
|   |   |-- LoginRequest.java
|   |   `-- AuthResponse.java
|   |-- exception/
|   |   `-- InvalidCredentialsException.java
|   `-- service/
|       `-- AuthService.java
|-- user/
|   |-- dto/
|   |   `-- UserResponse.java
|   |-- entity/
|   |   `-- User.java
|   |-- exception/
|   |   `-- DuplicateEmailException.java
|   |-- mapper/
|   |   `-- UserMapper.java
|   `-- repository/
|       `-- UserRepository.java
|-- security/
|   |-- CurrentUserProvider.java
|   |-- JwtProperties.java
|   |-- JwtService.java
|   |-- RestAuthenticationEntryPoint.java
|   `-- SecurityConfig.java
|-- exception/
|   `-- GlobalExceptionHandler.java
|-- common/
|   `-- ApiError.java
`-- TodoApplication.java
```

Resource va test fayllari:

```text
src/
|-- main/resources/
|   |-- application.properties
|   |-- application-local.properties
|   `-- db/migration/
|       `-- V1__create_users_table.sql
`-- test/java/com/example/demo/
    `-- TodoApplicationTests.java
```

`application-local.properties` local development secretlarini saqlaydi va Git
orqali commit qilinmaydi.

### 3.2. Maqsadli struktura

Yangi feature qo'shilganda uning ichki qatlamlari o'sha feature package'i ichida
yaratiladi. Bo'sh yoki ishlatilmaydigan klasslar oldindan yaratilmaydi:

```text
src/main/java/com/example/demo/
|-- auth/
|   |-- controller/
|   |-- dto/
|   |-- exception/
|   `-- service/
|-- user/
|   |-- controller/
|   |-- dto/
|   |-- entity/
|   |-- exception/
|   |-- mapper/
|   |-- repository/
|   `-- service/
|-- task/
|   |-- controller/
|   |-- dto/
|   |-- entity/
|   |-- enums/
|   |-- exception/
|   |-- mapper/
|   |-- repository/
|   |-- service/
|   `-- specification/
|-- security/
|-- exception/
|-- common/
|-- config/
`-- TodoApplication.java
```

`TodoApplication` root `com.example.demo` package'da joylashgani sabab
`@SpringBootApplication` barcha feature va umumiy sub-package'larni avtomatik
topadi.

### 3.3. Dependency qoidalari

```text
auth     -> user, security, exception
task     -> user, security, common, exception
user     -> common
security -> user
```

- `user` auth controller yoki auth DTO'larga bog'lanmaydi.
- `task` auth service'ga bog'lanmaydi; joriy user'ni `security` orqali oladi.
- Featurelar bir-birining repository'sini faqat zarur use-case bo'lsa ishlatadi.
- Umumiy package'lar feature controller yoki DTO'lariga bog'lanmaydi.
- `JwtAuthenticationFilter` alohida yozilmaydi: OAuth2 Resource Server'ning
  standart Bearer token filter'i ishlatiladi.

## 4. Domain modeli

### User

| Maydon | Tip | Qoida |
|---|---|---|
| `id` | `Long` | Primary key, tizim yaratadi |
| `name` | `String` | Bo'sh bo'lmasligi kerak |
| `email` | `String` | Majburiy, normalize qilinadi, unique |
| `passwordHash` | `String` | Ochiq parol saqlanmaydi |
| `createdAt` | `Instant` | Yaratilgan vaqt |

### Task

| Maydon | Tip | Qoida |
|---|---|---|
| `id` | `Long` | Primary key, tizim yaratadi |
| `title` | `String` | Majburiy |
| `description` | `String` | Ixtiyoriy |
| `status` | `TaskStatus` | Dastlab `PENDING` |
| `dueAt` | `Instant` | Ixtiyoriy muddat |
| `completedAt` | `Instant` | Faqat bajarilganda yoziladi |
| `createdAt` | `Instant` | Yaratilgan vaqt |
| `updatedAt` | `Instant` | Oxirgi o'zgartirilgan vaqt |
| `owner` | `User` | Majburiy, vazifa egasi |

```text
User (1) ---------------- (N) Task
                              status: PENDING | COMPLETED
```

Database darajasida `users.email` uchun unique constraint, `tasks.owner_id`
uchun foreign key va tez qidirish uchun `(owner_id, status)` index bo'lishi kerak.

## 5. REST API

| Method | Endpoint | Vazifa | Natija |
|---|---|---|---|
| `POST` | `/api/auth/register` | Ro'yxatdan o'tish | `201 Created` |
| `POST` | `/api/auth/login` | Tizimga kirish | `200 OK` |
| `POST` | `/api/tasks` | Vazifa yaratish | `201 Created` |
| `GET` | `/api/tasks` | Joriy foydalanuvchi vazifalari | `200 OK` |
| `GET` | `/api/tasks/{id}` | Bitta vazifani olish | `200 OK` |
| `PUT` | `/api/tasks/{id}` | Vazifani tahrirlash | `200 OK` |
| `PATCH` | `/api/tasks/{id}/complete` | Bajarilgan deb belgilash | `200 OK` |
| `DELETE` | `/api/tasks/{id}` | Vazifani o'chirish | `204 No Content` |

`ownerId` client requestidan olinmaydi. U autentifikatsiya qilingan principal
orqali serverda aniqlanadi. Shu yo'l bilan boshqa foydalanuvchi nomidan vazifa
yaratishning oldi olinadi.

## 6. Biznes jarayonlari

### 6.1. Foydalanuvchini ro'yxatdan o'tkazish

```text
POST /api/auth/register
-> AuthController request DTO'ni qabul qiladi
-> Bean Validation name/email/password maydonlarini tekshiradi
-> AuthService emailni trim va lowercase qiladi
-> UserRepository.existsByEmail(normalizedEmail) tekshiriladi
-> Takroriy email bo'lsa 409 Conflict qaytariladi
-> PasswordEncoder parolni hash qiladi
-> User yaratiladi va transaction ichida saqlanadi
-> UserResponse va 201 Created qaytariladi
```

Unique constraint parallel kelgan bir xil email requestlariga qarshi yakuniy
himoya hisoblanadi. Response ichida `passwordHash` hech qachon qaytarilmaydi.

### 6.2. Tizimga kirish

```text
POST /api/auth/login
-> AuthController email va parolni qabul qiladi
-> AuthService normalized email orqali User'ni topadi
-> PasswordEncoder.matches(rawPassword, passwordHash) tekshiradi
-> Ma'lumot noto'g'ri bo'lsa 401 Unauthorized qaytariladi
-> JwtService access token yaratadi
-> Token va xavfsiz UserResponse qaytariladi
```

Himoyalangan `/api/tasks/**` endpointlari tokenni tekshiradi va undan joriy
foydalanuvchi identifikatorini oladi. Noto'g'ri email va noto'g'ri parol uchun
bir xil umumiy xabar qaytarilishi account enumeration xavfini kamaytiradi.

### 6.3. Vazifa yaratish

```text
POST /api/tasks
-> Security joriy foydalanuvchini aniqlaydi
-> TaskController CreateTaskRequest'ni qabul qiladi
-> Bean Validation title va boshqa cheklovlarni tekshiradi
-> TaskService yangi Task yaratadi
-> owner joriy foydalanuvchiga, status PENDING holatiga o'rnatiladi
-> TaskRepository transaction ichida saqlaydi
-> TaskResponse va 201 Created qaytariladi
```

### 6.4. Vazifani bajarish

```text
PATCH /api/tasks/{id}/complete
-> Security joriy foydalanuvchini aniqlaydi
-> TaskService vazifani id va ownerId orqali qidiradi
-> Topilmasa 404 Not Found qaytariladi
-> Task.complete(clock.instant()) domain metodi chaqiriladi
-> status COMPLETED va completedAt joriy vaqtga o'rnatiladi
-> O'zgarish transaction ichida saqlanadi
-> Yangilangan TaskResponse qaytariladi
```

Ownership tekshiruvi uchun `findByIdAndOwnerId` ishlatish tavsiya etiladi. Bu
boshqa foydalanuvchining vazifasi mavjudligini oshkor qilmaydi. Qayta complete
requesti idempotent bo'lishi, ya'ni avvalgi `completedAt` qiymatini
o'zgartirmasligi kerak.

### 6.5. Vazifani o'chirish

```text
DELETE /api/tasks/{id}
-> Security joriy foydalanuvchini aniqlaydi
-> TaskService vazifani id va ownerId orqali qidiradi
-> Topilmasa 404 Not Found qaytariladi
-> TaskRepository vazifani transaction ichida o'chiradi
-> 204 No Content qaytariladi
```

## 7. Asosiy biznes qoidalari

1. Email case-insensitive unique bo'lishi kerak.
2. Parol faqat kuchli adaptive hash (`BCrypt` yoki `Argon2`) ko'rinishida saqlanadi.
3. Faqat autentifikatsiya qilingan foydalanuvchi vazifa endpointlariga kira oladi.
4. Foydalanuvchi faqat o'z vazifalarini ko'radi, o'zgartiradi va o'chiradi.
5. Yangi vazifa har doim `PENDING` statusida yaratiladi.
6. `completedAt` faqat status `COMPLETED` bo'lganda qiymatga ega bo'ladi.
7. Entity'lar API response sifatida bevosita qaytarilmaydi; DTO ishlatiladi.
8. Yaratish, bajarish va o'chirish use-case'lari transaction ichida bajariladi.

## 8. Xatolar formati

`GlobalExceptionHandler` barcha xatolarni yagona formatda qaytaradi:

```json
{
  "timestamp": "2026-07-28T10:00:00Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Request ma'lumotlari noto'g'ri",
  "path": "/api/tasks",
  "fieldErrors": {
    "title": "bo'sh bo'lmasligi kerak"
  }
}
```

Asosiy statuslar: validation uchun `400`, login uchun `401`, ruxsat uchun `403`,
topilmagan resource uchun `404`, takroriy email uchun `409`.

## 9. Texnik komponentlar

Hozirgi Gradle konfiguratsiyasida quyidagilar ishlatiladi:

- Spring Data JPA;
- Spring Security va OAuth2 Resource Server;
- PostgreSQL driver;
- Spring Security JWT encoder/decoder;
- Flyway database migration;
- Spring MVC va Bean Validation;
- Spring Security Test va MockMvc.

Testlar hozir local PostgreSQL database bilan ishlaydi. Izolyatsiyalangan CI muhiti
qo'shilganda Testcontainers/PostgreSQL ishlatiladi.

Konfiguratsiya secretlari (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, token secret)
environment variable orqali beriladi. Schema `ddl-auto` bilan productionda
avtomatik o'zgartirilmaydi; versiyalangan Flyway migration ishlatiladi.

## 10. Test strategiyasi

- Domain unit test: status transition va `completedAt` qoidalari.
- Service unit test: duplicate email, password tekshiruvi va ownership.
- Controller test: validation, HTTP status va response formatlari.
- Repository integration test: unique email va `findByIdAndOwnerId`.
- End-to-end test: register -> login -> create task -> complete -> delete.
