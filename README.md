# Учебная платформа

Учебный проект на Java 17, Spring Boot 3, Spring Data JPA/Hibernate и PostgreSQL. Включает каталог курсов, структуру модулей и уроков, запись студентов, задания, сдачу и проверку решений, квизы, результаты и отзывы. В каталоге `src/main/resources/static` есть простая страница для просмотра и создания курсов.

## Запуск в IntelliJ IDEA

1. Откройте папку проекта (`File → Open`) или выберите `pom.xml` и импортируйте как Maven-проект.
2. Убедитесь, что для проекта выбран JDK 17.
3. Скопируйте `.env.example` в `.env`, задайте локальный пароль и запустите PostgreSQL через Docker Compose: `docker compose up -d`.
4. В IDEA укажите профиль `dev` и переменные `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, либо выполните `mvn spring-boot:run -Dspring-boot.run.profiles=dev` после установки этих переменных в окружении.
5. Откройте `http://localhost:8080`. Первый запуск создаёт демо-данные: преподаватель, студент, категория, курс, модуль, урок, задание и квиз с вопросом.

Локальная база называется `learning_platform`, контейнер доступен на порту 5433. `.env` исключён из Git; реальные пароли задаются только локально через переменные окружения. Профиль `test` использует H2; `dev` — PostgreSQL и демонстрационные данные. Для отключения демо-записей задайте `APP_SEED_DEMO=false`.

## API

| Метод | Путь | Назначение |
|---|---|---|
| `POST/GET` | `/api/users` | создать пользователя / список пользователей |
| `GET/PUT/DELETE` | `/api/users/{id}` | получить, изменить или удалить пользователя |
| `POST/GET` | `/api/categories` | создать категорию / список категорий |
| `GET/PUT/DELETE` | `/api/categories/{id}` | получить, изменить или удалить категорию |
| `POST/GET` | `/api/courses` | создать курс / каталог курсов |
| `GET/PUT/DELETE` | `/api/courses/{id}` | получить, изменить или удалить курс |
| `POST` | `/api/courses/{id}/enroll?studentId={id}` | записать студента |
| `GET/DELETE` | `/api/courses/{id}/enrollments` | список записей / отмена `.../{studentId}` |
| `GET` | `/api/users/{studentId}/enrollments` | курсы, на которые записан студент |
| `PUT/DELETE` | `/api/enrollments/{id}` | изменить статус / удалить запись |
| `POST` | `/api/courses/{courseId}/modules` | добавить модуль |
| `GET` | `/api/courses/{courseId}/modules` | модули курса |
| `GET/PUT/DELETE` | `/api/modules/{id}` | получить, изменить или удалить модуль |
| `POST` | `/api/modules/{moduleId}/lessons` | добавить урок |
| `GET/PUT/DELETE` | `/api/lessons/{id}` | получить, изменить или удалить урок |
| `POST` | `/api/lessons/{lessonId}/assignments` | добавить задание |
| `GET/PUT/DELETE` | `/api/assignments/{id}` | получить, изменить или удалить задание |
| `POST` | `/api/assignments/{assignmentId}/submissions` | сдать решение |
| `PATCH` | `/api/submissions/{submissionId}/grade` | выставить оценку и отзыв |
| `GET` | `/api/users/{studentId}/submissions` | решения студента |
| `GET/DELETE` | `/api/submissions/{id}` | получить или удалить решение |
| `PUT` | `/api/users/{userId}/profile` | создать или заменить профиль пользователя |
| `GET` | `/api/users/{userId}/profile` | получить профиль |
| `PUT/DELETE` | `/api/profiles/{id}` | изменить или удалить профиль |
| `POST/GET` | `/api/tags` | создать тег / список тегов |
| `GET/PUT/DELETE` | `/api/tags/{id}` | получить, изменить или удалить тег |
| `PUT/DELETE` | `/api/courses/{courseId}/tags/{tagId}` | связать тег с курсом / отвязать |
| `POST` | `/api/modules/{moduleId}/quiz` | создать квиз для модуля |
| `GET` | `/api/quizzes/{quizId}` | получить квиз с вопросами и вариантами |
| `POST` | `/api/quizzes/{quizId}/questions` | добавить вопрос и варианты ответа |
| `PUT/DELETE` | `/api/quizzes/{id}` | изменить или удалить квиз |
| `GET` | `/api/modules/{moduleId}/quiz` | квиз модуля |
| `PUT/DELETE` | `/api/questions/{id}` | изменить или удалить вопрос |
| `PUT/DELETE` | `/api/answer-options/{id}` | изменить или удалить вариант ответа |
| `POST` | `/api/quizzes/{quizId}/submissions` | сохранить результат квиза по выбранным ID вариантов |
| `GET` | `/api/quizzes/{quizId}/submissions` | результаты по квизу |
| `GET` | `/api/users/{studentId}/quiz-submissions` | результаты студента |
| `GET/PUT/DELETE` | `/api/quiz-submissions/{id}` | получить, исправить балл или удалить результат |
| `POST/GET` | `/api/courses/{id}/reviews` | создать отзыв / получить отзывы |
| `PUT/DELETE` | `/api/reviews/{id}` | изменить или удалить отзыв |
| `POST` | `/api/courses/{id}/reviews` | добавить отзыв с оценкой 1–5 |

Пример создания пользователя:

```json
{"name":"Иван Студент","email":"ivan@example.com","role":"STUDENT"}
```

Пример создания курса:

```json
{"title":"Spring Data JPA","description":"Курс по ORM","categoryId":1,"teacherId":1,"duration":"4 недели","startDate":"2026-12-26"}
```

Создание квиза: `POST /api/modules/1/quiz` с телом `{"title":"Проверка JPA","timeLimit":15}`. Вопрос добавляется через `POST /api/quizzes/{quizId}/questions`, например `{"text":"Что делает @Entity?","type":"SINGLE_CHOICE","options":[{"text":"Обозначает JPA-сущность","correct":true},{"text":"Создаёт HTTP-контроллер","correct":false}]}`. Для прохождения отправьте `{"studentId":2,"selectedOptionIds":[1]}`.

## Модель и LAZY-загрузка

В модели 15 JPA-сущностей: `User`, `Profile`, `Category`, `Course`, `Tag`, `Enrollment`, `Module`, `Lesson`, `Assignment`, `Submission`, `Quiz`, `Question`, `AnswerOption`, `QuizSubmission`, `CourseReview`. Коллекции имеют `FetchType.LAZY`; `ManyToOne` и обе стороны `OneToOne` также явно настроены на LAZY. Связь студент–курс реализована сущностью `Enrollment` с уникальностью пары. Теги связаны через `ManyToMany`.

`spring.jpa.open-in-view=false`. Сервисные операции транзакционны; DTO формируются пока транзакция открыта. Для чтения детальной структуры курса и вопросов квиза применяются `@EntityGraph`. Тест отдельно демонстрирует `LazyInitializationException`, если обратиться к коллекции после закрытия транзакции.

## Тесты

Тесты работают на H2 в PostgreSQL-совместимом режиме и не требуют установленного PostgreSQL:

```bash
mvn verify
```

Профиль `test` использует H2. Сейчас выполняются 18 интеграционных и 4 unit-теста: CRUD пользователей, категорий, профилей, тегов, модулей, уроков, заданий, отзывов, записей и результатов квизов; сдача и оценка задания; прохождение квиза; HTTP-статусы валидации и 404; ожидаемая ошибка lazy-доступа вне транзакции; расчёт баллов за single-choice и multiple-choice. Команда также выполняет Checkstyle. GitHub Actions запускает `mvn verify` на push и pull request.

## Структура

- `entity` — JPA-модель и перечисления;
- `repository` — Spring Data репозитории;
- `service` — транзакционная бизнес-логика;
- `api` — REST-контроллеры, DTO и обработчик ошибок;
- `config` — демонстрационные данные.
