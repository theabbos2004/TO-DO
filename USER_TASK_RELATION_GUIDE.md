# User ichida tasks ko'rsatish: qayta yozish ketma-ketligi

## Maqsad

`GET /api/v1/auth/users` yoki `GET /api/v1/auth/users/{id}` so'rovida user bilan birga unga tegishli tasklar ham qaytishi kerak:

```json
{
  "id": 1,
  "username": "ali",
  "tasks": [
    {
      "id": 10,
      "status": "NEW",
      "title": "Java o'rganish",
      "message": "JPA relation mavzusini takrorlash"
    }
  ]
}
```

Bog'lanish turi: **bitta userda ko'p task bo'ladi** (`OneToMany`), **har bir task bitta userga tegishli** (`ManyToOne`). Bazadagi foreign key `tasks` jadvalidagi `user_id` ustunida saqlanadi.

## Ishlash tartibi

Quyidagi qadamlarni aynan shu tartibda qayta yozish qulay:

1. `TaskEntity` ichida relation egasini yozish.
2. `UserEntity` ichida tasklar ro'yxatini yozish.
3. Relationning ikki tomonini bir vaqtda bog'laydigan `addTask` metodini yozish.
4. Task yaratishda `userId` orqali userni topib, taskni unga biriktirish.
5. Tashqariga qaytarish uchun task va user response DTOlarini yozish.
6. Userlarni tasklari bilan olish uchun repository metodini yozish.
7. `UserService` ichida entitylarni nested DTOga aylantirish.
8. Controller endpointlarini ochish va so'rovlar bilan tekshirish.

## 1-qadam: relation egasi `TaskEntity`

Fayl: `src/main/java/com/example/demo/task/entity/TaskEntity.java`

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "user_id", nullable = false)
private UserEntity user;
```

Bu tomon relationning **egasi**, chunki `@JoinColumn` shu yerda. Natijada `tasks` jadvalida `user_id` paydo bo'ladi.

- `@ManyToOne`: ko'p task bitta userga bog'lanadi.
- `LAZY`: user faqat kerak bo'lganda yuklanadi.
- `optional = false` va `nullable = false`: usersiz task bo'lishiga ruxsat yo'q.

## 2-qadam: `UserEntity` ichida tasklar

Fayl: `src/main/java/com/example/demo/user/entity/UserEntity.java`

```java
@OneToMany(
        mappedBy = "user",
        fetch = FetchType.LAZY,
        cascade = CascadeType.ALL,
        orphanRemoval = true
)
private List<TaskEntity> tasks = new ArrayList<>();
```

`mappedBy = "user"` qiymati `TaskEntity` ichidagi `private UserEntity user` maydonining nomi bilan bir xil bo'lishi shart. Bu yangi oraliq jadval yaratmaydi; relation `tasks.user_id` orqali boshqarilishini bildiradi.

- `cascade = ALL`: user bilan bajarilgan persist/remove amallari tasklarga ham o'tadi.
- `orphanRemoval = true`: task userning ro'yxatidan olib tashlansa, u bazadan ham o'chiriladi.
- `new ArrayList<>()`: ro'yxat `null` bo'lib qolmaydi.

Relationning ikkala tomonini bir xil holatda ushlash uchun helper metodlar:

```java
public void addTask(TaskEntity task) {
    tasks.add(task);
    task.setUser(this);
}

public void removeTask(TaskEntity task) {
    tasks.remove(task);
    task.setUser(null);
}
```

Faqat `user.getTasks().add(task)` qilish yetarli emas. Foreign keyni saqlaydigan tomon `TaskEntity.user` bo'lgani uchun `task.setUser(user)` ham bajarilishi kerak. `addTask` ikkalasini bir joyda bajaradi.

## 3-qadam: task request DTO

Fayl: `src/main/java/com/example/demo/task/dto/TaskRequestDto.java`

```java
public record TaskRequestDto(
        String status,
        String title,
        String message,
        Integer userId
) {}
```

Client task yaratishda qaysi userga tegishli ekanini `userId` bilan yuboradi.

## 4-qadam: taskni userga bog'lab saqlash

Fayl: `src/main/java/com/example/demo/task/service/TaskService.java`

```java
@Transactional
public TaskReponseDto createTask(TaskRequestDto request) {
    UserEntity user = userRepository.findById(request.userId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found: " + request.userId()
            ));

    TaskEntity task = new TaskEntity();
    task.setStatus(request.status());
    task.setTitle(request.title());
    task.setMessage(request.message());

    user.addTask(task);
    TaskEntity savedTask = taskRepository.save(task);

    return new TaskReponseDto(
            savedTask.getId(),
            savedTask.getStatus(),
            savedTask.getTitle(),
            savedTask.getMessage()
    );
}
```

Muhim qator `user.addTask(task)`: shu metod `user.tasks` ro'yxatini ham, `task.user` maydonini ham bog'laydi. `@Transactional` barcha ishni bitta tranzaksiyada bajaradi.

## 5-qadam: response DTOlar

Entitylarni controllerdan to'g'ridan-to'g'ri qaytarmaslik kerak. Ikki tomonlama relation JSON serializatsiyada cheksiz `user -> tasks -> user` aylanishini yoki `LazyInitializationException`ni keltirib chiqarishi mumkin.

Task uchun response DTO:

```java
public record TaskReponseDto(
        Integer id,
        String status,
        String title,
        String message
) {}
```

User uchun response DTO (`src/main/java/com/example/demo/user/dto/UserResponseDto.java`):

```java
public record UserResponseDto(
        Integer id,
        String username,
        List<TaskReponseDto> tasks
) {}
```

`UserResponseDto` ichida `List<TaskReponseDto>` bo'lgani uchun yakuniy JSONda `tasks` userning ichida ko'rinadi. Task DTO ichida esa `UserEntity` yo'q, shuning uchun rekursiya bo'lmaydi va password ham tashqariga chiqmaydi.

## 6-qadam: userlarni tasklari bilan olish

Fayl: `src/main/java/com/example/demo/user/repository/UserRepository.java`

```java
@EntityGraph(attributePaths = "tasks")
@Query("select distinct u from UserEntity u")
List<UserEntity> findAllWithTasks();
```

`tasks` `LAZY` bo'lsa ham, bu metod ularni userlar bilan bir so'rov doirasida yuklaydi. `distinct` join natijasida bir user bir necha marta qaytishining oldini oladi.

Bitta user uchun hozirgi `findById(id)` ham ishlaydi, chunki `UserService.getUser` `@Transactional(readOnly = true)` ichida DTOga map qilinadi. Istalsa keyinchalik bitta user uchun ham alohida `@EntityGraph` metod yozish mumkin.

## 7-qadam: `UserService`da nested DTO yasash

Fayl: `src/main/java/com/example/demo/user/service/UserService.java`

Avval barcha userlarni olish:

```java
@Transactional(readOnly = true)
public List<UserResponseDto> getUsers() {
    return userRepository.findAllWithTasks()
            .stream()
            .map(this::toResponseDto)
            .toList();
}
```

Bitta userni olish:

```java
@Transactional(readOnly = true)
public UserResponseDto getUser(int id) {
    UserEntity user = userRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found: " + id
            ));

    return toResponseDto(user);
}
```

Eng muhim qism: user va uning tasklarini response DTOga map qilish:

```java
private UserResponseDto toResponseDto(UserEntity user) {
    List<TaskReponseDto> tasks = user.getTasks()
            .stream()
            .map(task -> new TaskReponseDto(
                    task.getId(),
                    task.getStatus(),
                    task.getTitle(),
                    task.getMessage()
            ))
            .toList();

    return new UserResponseDto(
            user.getId(),
            user.getUsername(),
            tasks
    );
}
```

Oqim quyidagicha:

```text
UserEntity
  -> user.getTasks()
  -> har bir TaskEntity ni TaskReponseDto ga aylantirish
  -> task DTOlar ro'yxatini UserResponseDto ichiga joylash
  -> controller orqali JSON qaytarish
```

## 8-qadam: controller endpointlari

Fayl: `src/main/java/com/example/demo/user/controller/UserController.java`

```java
@GetMapping("/users")
public List<UserResponseDto> getUsers() {
    return userService.getUsers();
}

@GetMapping("/users/{id}")
public UserResponseDto getUser(@PathVariable int id) {
    return userService.getUser(id);
}
```

Controller faqat HTTP so'rovini qabul qiladi; database va DTO mapping ishlari service ichida qoladi.

## Tekshirish ketma-ketligi

### 1. User yaratish

```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "ali",
  "password": "12345"
}
```

Javobdan yoki bazadan yaratilgan userning `id` qiymatini aniqlang.

### 2. Shu user uchun task yaratish

```http
POST /api/v1/task
Content-Type: application/json

{
  "status": "NEW",
  "title": "Java o'rganish",
  "message": "JPA relation mavzusini takrorlash",
  "userId": 1
}
```

### 3. Bitta userni tasklari bilan olish

```http
GET /api/v1/auth/users/1
```

Kutiladigan javob:

```json
{
  "id": 1,
  "username": "ali",
  "tasks": [
    {
      "id": 1,
      "status": "NEW",
      "title": "Java o'rganish",
      "message": "JPA relation mavzusini takrorlash"
    }
  ]
}
```

### 4. Barcha userlarni tasklari bilan olish

```http
GET /api/v1/auth/users
```

Bu endpoint array qaytaradi. Taski yo'q userda `"tasks": []` bo'ladi.

## Eslab qolish uchun qisqa qoida

```text
TaskEntity.user     = relation egasi, chunki user_id shu jadvalda
UserEntity.tasks    = relationning teskari tomoni, mappedBy = "user"
user.addTask(task)  = ikkala Java obyektini bir-biriga bog'laydi
UserResponseDto     = users ichida tasks ko'rinishini belgilaydi
toResponseDto       = entity relationni kerakli JSON shakliga aylantiradi
```

Entity relation bazadagi bog'lanishni yaratadi, DTO esa API javobining ko'rinishini belgilaydi. `users` ichida `tasks` chiqishi uchun ikkalasi ham kerak.
