# Зертханалық жұмыс №11 / Лабораторная работа №11
**Тақырып / Тема:** Бизнес-логика және MVP / Бизнес-логика и MVP  
**Жоба / Проект:** `labka`  
**Күні / Дата:** 2026-04-25

## Мақсаты / Цель
Қосымшада бизнес-логиканы тексеру, validation қосу, exception handling енгізу және MVP функционалын анықтау.  
Реализовать проверку бизнес-логики, добавить validation, обработку ошибок и определить MVP-функционал.

## Теория / Теория
**Қазақша:** Бизнес-логика дегеніміз жүйенің жұмыс ережелері. Мысалы: пайдаланушы бірегей болуы керек, пароль ұзындығы жеткілікті болуы керек, email дұрыс форматта болуы керек.  
**Русский:** Бизнес-логика - это правила работы системы. Например: пользователь должен быть уникальным, пароль должен иметь минимальную длину, email должен быть корректного формата.

## Орындау қадамдары / Шаги выполнения
1. DTO деңгейінде validation қосу.
2. Service деңгейінде бизнес-ережелерді тексеру.
3. Негізгі MVP сценарийлерін анықтау.
4. Қателерді бір форматта өңдеу.
5. Тұрақтылықты тесттермен тексеру.

## Қолданылған validation / Использованная validation
Мысал / Пример:

```java
@NotBlank(message = "Password is required")
@Size(min = 6, max = 100, message = "Password length must be at least 6")
private String password;
```

Файлдар / Файлы:
- `src/main/java/com/example/labka/api/dto/RegisterRequest.java`
- `src/main/java/com/example/labka/api/dto/LoginRequest.java`
- `src/main/java/com/example/labka/api/dto/UserCreateRequest.java`
- `src/main/java/com/example/labka/dto/RegisterForm.java`

## Service деңгейіндегі тексеру / Проверка на уровне service
`UserService` және `RegistrationService` ішінде келесі ережелер тексеріледі:
- email немесе phone кемінде біреуі толтырылуы керек
- email форматы дұрыс болуы керек
- phone цифрлары жеткілікті болуы керек
- пароль ұзындығы кемінде 6 символ болуы керек
- email, phone, username қайталанбауы керек
- role тек `USER` немесе `ADMIN` болуы керек

Мысал / Пример:

```java
if (userRepository.existsByUsernameIgnoreCase(username)) {
    throw new ConflictException("Username already exists");
}
```

## Бизнес ережелер / Бизнес-правила
**Қазақша**
- Пайдаланушы қайталанбауы керек
- Пароль кемінде 6 символ болуы керек
- Email дұрыс форматта болуы керек
- Role тек рұқсат етілген мәндерден тұруы керек

**Русский**
- Пользователь должен быть уникальным
- Пароль минимум 6 символов
- Email должен быть валидным
- Role должен содержать только допустимые значения

## MVP анықтамасы / Определение MVP
**Қазақша:** MVP - ең минималды жұмыс істейтін өнім. Ол негізгі қолдану сценарийлерін жауып тұрады.  
**Русский:** MVP - минимально жизнеспособный продукт, который покрывает основные пользовательские сценарии.

## Осы жоба үшін MVP / MVP для этого проекта
- Тіркелу / Регистрация: `POST /api/auth/register`
- Логин / Авторизация: `POST /api/auth/login`
- Пайдаланушыларды көру / Просмотр пользователей: `GET /api/users`
- Бір пайдаланушыны көру / Просмотр пользователя по id: `GET /api/users/{id}`
- Роль беру / Назначение роли при создании: `POST /api/users`

## Exception handling / Обработка ошибок
Қателер `ApiExceptionHandler` арқылы бірдей JSON форматында қайтарылады.  
Ошибки возвращаются через `ApiExceptionHandler` в едином JSON-формате.

Қамтылған статустар / Покрытые статусы:
- `400 Bad Request`
- `401 Unauthorized`
- `404 Not Found`
- `409 Conflict`
- `500 Internal Server Error`

Мысал / Пример:

```json
{
  "timestamp": "2026-04-25T10:00:00Z",
  "error": "Email already exists"
}
```

## Тексеру / Проверка
Business logic үшін unit tests қосылды:
- `src/test/java/com/example/labka/service/UserServiceTest.java`

Тесттер келесіні тексереді:
- бос email/phone жағдайы
- қысқа пароль
- duplicate email
- phone normalization
- email registration verification flow
- admin role validation

Іске қосу / Запуск:

```powershell
.\mvnw.cmd test
```

## Нәтиже / Результат
- Бизнес-логика service деңгейінде тексерілді
- Validation енгізілді
- MVP сценарийлері анықталды
- Exception handling біріздендірілді
- Қосымша тұрақты жұмыс істеуге жақындатылды

## Бақылау сұрақтары / Контрольные вопросы
1. Бизнес-логика деген не?
2. MVP не үшін қажет?
3. Validation қай деңгейде жүзеге асады?
