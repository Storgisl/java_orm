# Модель данных учебной платформы

В проекте используется 15 JPA-сущностей. Коллекции и связи `ManyToOne` явно настроены на `LAZY`.

## Сущности

| Сущность | Таблица | Назначение |
|---|---|---|
| `User` | `app_users` | Студент, преподаватель или администратор |
| `Profile` | `profiles` | Дополнительные данные пользователя |
| `Category` | `categories` | Категория курсов |
| `Course` | `courses` | Учебный курс |
| `Enrollment` | `enrollments` | Запись студента на курс |
| `CourseModule` | `course_modules` | Модуль курса |
| `Lesson` | `lessons` | Урок модуля |
| `Assignment` | `assignments` | Домашнее задание |
| `Submission` | `submissions` | Решение студента |
| `Quiz` | `quizzes` | Тест модуля |
| `Question` | `questions` | Вопрос теста |
| `AnswerOption` | `answer_options` | Вариант ответа |
| `QuizSubmission` | `quiz_submissions` | Результат прохождения теста |
| `CourseReview` | `course_reviews` | Отзыв студента о курсе |
| `Tag` | `tags` | Метка курса |

## Диаграмма

```mermaid
erDiagram
    USER ||--|| PROFILE : has
    USER ||--o{ COURSE : teaches
    CATEGORY ||--o{ COURSE : categorizes
    COURSE ||--o{ COURSE_MODULE : contains
    COURSE ||--o{ ENROLLMENT : has
    USER ||--o{ ENROLLMENT : enrolls
    COURSE ||--o{ COURSE_REVIEW : receives
    USER ||--o{ COURSE_REVIEW : writes
    COURSE }o--o{ TAG : tagged_with
    COURSE_MODULE ||--o{ LESSON : contains
    COURSE_MODULE ||--o| QUIZ : has
    LESSON ||--o{ ASSIGNMENT : includes
    ASSIGNMENT ||--o{ SUBMISSION : receives
    USER ||--o{ SUBMISSION : submits
    QUIZ ||--o{ QUESTION : contains
    QUESTION ||--o{ ANSWER_OPTION : offers
    QUIZ ||--o{ QUIZ_SUBMISSION : records
    USER ||--o{ QUIZ_SUBMISSION : takes
```

## Принятые решения

- `Enrollment` — отдельная сущность, а не голая `ManyToMany`: в ней хранятся дата записи и статус.
- `Submission` и `QuizSubmission` сохраняют учебные результаты отдельно от пользователя и задания/теста.
- `Course`–`Tag` — прямая `ManyToMany`, потому что у связи пока нет собственных атрибутов.
- Для `User` используется таблица `app_users`, чтобы не использовать потенциально конфликтующее имя `user`.
- `CourseModule` вместо `Module` — чтобы не путать сущность с `java.lang.Module`.
- Уникальные ограничения защищают от повторной записи на курс, повторной сдачи задания и повторного отзыва на один курс.
- Удаление пользователей, курсов и учебных результатов не настроено каскадно наугад. Каскад `PERSIST`/`MERGE` используется для принадлежащей родителю структуры учебного контента.
- `open-in-view=false` оставляет границы транзакций явными. Для выдачи вложенных данных позднее добавим запросы с `JOIN FETCH` или `EntityGraph`.

## Важное замечание о Lazy

Все коллекции загружаются лениво. `ManyToOne` и `OneToOne` также явно настроены на `LAZY`, хотя стандарт JPA для них по умолчанию использует `EAGER`. Для обратной стороны `OneToOne` фактическая ленивость Hibernate может зависеть от bytecode enhancement; практический тест ленивой загрузки будем проводить на коллекции `Course.modules`.
