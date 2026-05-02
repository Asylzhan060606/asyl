# Зертханалық жұмыс №10 / Лабораторная работа №10

**Тақырыбы / Тема:** Email арқылы хабарлама жіберу / Отправка email уведомлений  
**Жоба / Проект:** `labka`  
**Күні / Дата:** 2026-04-11

## Мақсаты / Цель

Қазақша: Spring Boot қосымшасында пайдаланушыға email хабарлама жіберуді жүзеге асыру.  
Русский: Реализовать отправку email уведомлений пользователю в Spring Boot приложении.

## Теория / Теория

Қазақша: Email жіберу үшін Spring Boot-та `Spring Mail` және `JavaMailSender` қолданылады.  
Русский: Для отправки email используется `Spring Mail` и `JavaMailSender`.

## Қадамдар / Шаги

### 1. Spring Mail тәуелділігін қосу / Добавить зависимость Spring Mail

`pom.xml` ішінде:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>
```

Жобада бұл тәуелділік қосылған.  
В проекте эта зависимость уже подключена.

### 2. SMTP баптау / Настроить SMTP

`src/main/resources/application.properties`:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${MAIL_USERNAME:your_email@gmail.com}
spring.mail.password=${MAIL_PASSWORD:your_password}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.default-encoding=UTF-8
app.mail.from=${MAIL_FROM:${spring.mail.username}}
app.mail.enabled=${APP_MAIL_ENABLED:false}
app.mail.fail-fast=${APP_MAIL_FAIL_FAST:false}
```

Қазақша: SMTP сервер параметрлері `application.properties` арқылы беріледі.  
Русский: Параметры SMTP-сервера задаются в `application.properties`.

### 3. EmailService құру / Создать EmailService

Негізгі сервис: `src/main/java/com/example/labka/service/EmailService.java`  
Основной сервис: `src/main/java/com/example/labka/service/EmailService.java`

Ол `JavaMailSender` арқылы хат жібереді.  
Он отправляет письма через `JavaMailSender`.

Қосымша сервистер:
- `src/main/java/com/example/labka/service/EmailVerificationService.java`
- `src/main/java/com/example/labka/service/AccountNotificationService.java`

Мақсаты:
- тіркелгенде verification кодын жіберу
- пароль өзгергенде ескерту жіберу

Назначение:
- отправка verification-кода при регистрации
- отправка уведомления при смене пароля

### 4. Контроллер арқылы шақыру / Вызов через контроллер

REST контроллер: `src/main/java/com/example/labka/controller/EmailController.java`

Endpoint:

```http
POST /email/send
```

Мысал body:

```json
{
  "to": "user@mail.com",
  "subject": "Hello",
  "text": "Test message"
}
```

Нәтиже / Результат:

```json
{
  "message": "Email sent",
  "to": "user@mail.com",
  "subject": "Hello"
}
```

### 5. Практика / Практика

Жобада төмендегі практикалық бөліктер іске асырылған:  
В проекте реализованы следующие практические сценарии:

1. Тіркелу кезінде email жіберу / Отправка письма при регистрации  
   `POST /api/auth/register` кезінде пайдаланушыға verification коды жіберіледі.

2. Email кодын тексеру / Проверка кода из email  
   `POST /api/auth/verify` арқылы код енгізіледі, содан кейін аккаунт белсенді болады.

3. Кодты қайта жіберу / Повторная отправка кода  
   `POST /api/auth/resend-code` және web формадағы `/verify/resend`.

4. Пароль өзгергенде хабарлама / Уведомление при смене пароля  
   Админ панелінде пароль өзгертілсе, пайдаланушының email-іне хабарлама жіберіледі.

## Нақты қолданылуы / Реальное применение в проекте

### API

- `POST /api/auth/register`  
  Қолданушы тіркеледі, аккаунт уақытша `enabled=false` болады, email-ге 6 таңбалы код жіберіледі.

- `POST /api/auth/verify`  
  Email мен код қабылдайды, код дұрыс болса аккаунт белсенді болады.

- `POST /api/auth/resend-code`  
  Жаңа verification кодын жібереді.

- `POST /api/auth/login`  
  Егер аккаунт расталмаса, login жасалмайды.

### Web

- `/register`  
  Тіркелгеннен кейін `/verify?email=...` бетіне өтеді.

- `/verify`  
  Пайдаланушы код енгізеді.

- `/verify/resend`  
  Кодты қайта сұратады.

## Қалай тексеру / Как проверить

1. Қосымшаны іске қосу / Запустить приложение

```powershell
cd C:\Users\asylz\IdeaProjects\labka
.\mvnw.cmd spring-boot:run
```

2. SMTP параметрлерін орнату / Настроить SMTP параметры

```powershell
$env:MAIL_USERNAME="your_email@gmail.com"
$env:MAIL_PASSWORD="your_app_password"
$env:APP_MAIL_ENABLED="true"
```

3. Тіркелу эндпоинтын шақыру / Вызвать регистрацию

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "fullName": "Asyl User",
  "email": "user@mail.com",
  "password": "Secret123"
}
```

4. Email-ден кодты алу және тексеру / Получить код из email и подтвердить

```http
POST /api/auth/verify
Content-Type: application/json
```

```json
{
  "email": "user@mail.com",
  "code": "123456"
}
```

5. Қолмен тест жіберу / Ручная отправка тестового письма

```http
POST /email/send
Content-Type: application/json
```

```json
{
  "to": "user@mail.com",
  "subject": "Hello",
  "text": "Test message"
}
```

## Нәтиже / Результат

Қазақша:
- Пайдаланушыға email жіберіледі
- Тіркелген кезде verification код келеді
- Код енгізілгеннен кейін ғана аккаунт белсенді болады
- Пароль өзгергенде email ескерту жіберіледі

Русский:
- Пользователь получает email
- При регистрации приходит verification-код
- Аккаунт активируется только после ввода кода
- При смене пароля отправляется email-уведомление
