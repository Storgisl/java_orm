package ru.storgi.ormlearningplatform.config;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ru.storgi.ormlearningplatform.dto.AnswerOptionInput;
import ru.storgi.ormlearningplatform.entity.Category;
import ru.storgi.ormlearningplatform.entity.Course;
import ru.storgi.ormlearningplatform.entity.CourseModule;
import ru.storgi.ormlearningplatform.entity.Lesson;
import ru.storgi.ormlearningplatform.entity.Quiz;
import ru.storgi.ormlearningplatform.entity.Tag;
import ru.storgi.ormlearningplatform.entity.User;
import ru.storgi.ormlearningplatform.entity.enums.QuestionType;
import ru.storgi.ormlearningplatform.entity.enums.UserRole;
import ru.storgi.ormlearningplatform.repository.AssignmentRepository;
import ru.storgi.ormlearningplatform.repository.CategoryRepository;
import ru.storgi.ormlearningplatform.repository.CourseModuleRepository;
import ru.storgi.ormlearningplatform.repository.CourseRepository;
import ru.storgi.ormlearningplatform.repository.ProfileRepository;
import ru.storgi.ormlearningplatform.repository.QuestionRepository;
import ru.storgi.ormlearningplatform.repository.QuizRepository;
import ru.storgi.ormlearningplatform.repository.SubmissionRepository;
import ru.storgi.ormlearningplatform.repository.TagRepository;
import ru.storgi.ormlearningplatform.repository.UserRepository;
import ru.storgi.ormlearningplatform.service.AssignmentService;
import ru.storgi.ormlearningplatform.service.CourseService;
import ru.storgi.ormlearningplatform.service.CourseTagService;
import ru.storgi.ormlearningplatform.service.EnrollmentService;
import ru.storgi.ormlearningplatform.service.ProfileService;
import ru.storgi.ormlearningplatform.service.QuizService;

@Component
@Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DemoDataInitializer.class);

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final CourseModuleRepository courseModuleRepository;
    private final AssignmentRepository assignmentRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final SubmissionRepository submissionRepository;
    private final TagRepository tagRepository;

    private final ProfileService profileService;
    private final CourseService courseService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;
    private final QuizService quizService;
    private final CourseTagService courseTagService;

    public DemoDataInitializer(
            UserRepository userRepository,
            ProfileRepository profileRepository,
            CategoryRepository categoryRepository,
            CourseRepository courseRepository,
            CourseModuleRepository courseModuleRepository,
            AssignmentRepository assignmentRepository,
            QuizRepository quizRepository,
            QuestionRepository questionRepository,
            SubmissionRepository submissionRepository,
            TagRepository tagRepository,
            ProfileService profileService,
            CourseService courseService,
            AssignmentService assignmentService,
            EnrollmentService enrollmentService,
            QuizService quizService,
            CourseTagService courseTagService) {

        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.categoryRepository = categoryRepository;
        this.courseRepository = courseRepository;
        this.courseModuleRepository = courseModuleRepository;
        this.assignmentRepository = assignmentRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.submissionRepository = submissionRepository;
        this.tagRepository = tagRepository;

        this.profileService = profileService;
        this.courseService = courseService;
        this.assignmentService = assignmentService;
        this.enrollmentService = enrollmentService;
        this.quizService = quizService;
        this.courseTagService = courseTagService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing demonstration data...");

        User teacher = ensureUser(
                "Alex Morgan",
                "teacher@demo.example",
                UserRole.TEACHER
        );

        User studentOne = ensureUser(
                "John Smith",
                "student1@demo.example",
                UserRole.STUDENT
        );

        User studentTwo = ensureUser(
                "Emily Johnson",
                "student2@demo.example",
                UserRole.STUDENT
        );

        ensureProfile(
                teacher,
                "Java and database instructor",
                "+10000000001"
        );

        ensureProfile(
                studentOne,
                "Java backend developer student",
                "+10000000002"
        );

        ensureProfile(
                studentTwo,
                "Interested in databases and ORM",
                "+10000000003"
        );

        Category programming = ensureCategory(
                "Programming",
                "Programming languages and software development"
        );

        Category databases = ensureCategory(
                "Databases",
                "Database systems, SQL and data persistence"
        );

        Course javaCourse = ensureCourse(
                teacher,
                programming,
                "Java Persistence API and Hibernate",
                "Learn ORM concepts, JPA mappings and Hibernate."
        );

        Course sqlCourse = ensureCourse(
                teacher,
                databases,
                "SQL and PostgreSQL Fundamentals",
                "Learn relational databases, SQL queries and PostgreSQL."
        );

        CourseModule javaModule = ensureModule(
                javaCourse,
                "Introduction to ORM",
                "ORM fundamentals and JPA architecture",
                1
        );

        Lesson javaLesson = ensureLesson(
                javaModule,
                "What is Object-Relational Mapping?",
                "ORM maps objects in an application to relational database tables.",
                1
        );

        CourseModule sqlModule = ensureModule(
                sqlCourse,
                "Relational Database Basics",
                "Tables, relations and SQL fundamentals",
                1
        );

        ensureLesson(
                sqlModule,
                "Introduction to PostgreSQL",
                "PostgreSQL is an open-source relational database system.",
                1
        );

        ensureAssignment(
                teacher,
                javaLesson,
                "Create your first JPA entity",
                "Create a Java entity with an identifier and basic column mappings."
        );

        Quiz quiz = ensureQuiz(
                teacher,
                javaModule,
                "JPA Fundamentals Quiz"
        );

        ensureQuestion(
                teacher,
                quiz,
                "What does ORM stand for?",
                List.of(
                        new AnswerOptionInput(
                                "Object-Relational Mapping", true),
                        new AnswerOptionInput(
                                "Object Runtime Model", false),
                        new AnswerOptionInput(
                                "Operational Resource Management", false)
                )
        );

        Tag javaTag = ensureTag("java");
        Tag hibernateTag = ensureTag("hibernate");
        Tag jpaTag = ensureTag("jpa");
        Tag sqlTag = ensureTag("sql");
        Tag postgresTag = ensureTag("postgresql");

        ensureCourseTag(javaCourse, javaTag);
        ensureCourseTag(javaCourse, hibernateTag);
        ensureCourseTag(javaCourse, jpaTag);

        ensureCourseTag(sqlCourse, sqlTag);
        ensureCourseTag(sqlCourse, postgresTag);

        ensureEnrollment(studentOne, javaCourse);
        ensureEnrollment(studentTwo, javaCourse);
        ensureEnrollment(studentTwo, sqlCourse);

        log.info("Demonstration data initialization completed.");
        log.info("Demo teacher: teacher@demo.example");
        log.info("Demo student: student1@demo.example");
        log.info("Demo student: student2@demo.example");
    }

    private User ensureUser(String name, String email, UserRole role) {
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.save(
                        new User(name, email, role)
                ));

        if (user.getRole() != role) {
            throw new IllegalStateException(
                    "Demo account has an unexpected role: " + email);
        }

        return user;
    }

    private void ensureProfile(User user, String bio, String phone) {
        if (profileRepository.findByUserId(user.getId()).isEmpty()) {
            profileService.createProfile(
                    user.getId(),
                    bio,
                    null,
                    phone
            );
        }
    }

    private Category ensureCategory(String name, String description) {
        return categoryRepository.findByName(name)
                .orElseGet(() -> categoryRepository.save(
                        new Category(name, description)
                ));
    }

    private Course ensureCourse(
            User teacher,
            Category category,
            String title,
            String description) {

        return courseRepository.findByTeacherIdOrderByCreatedAtDesc(
                        teacher.getId())
                .stream()
                .filter(course -> course.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> {
                    Long id = courseService.createCourse(
                            title,
                            description,
                            12,
                            category.getId(),
                            teacher.getId()
                    );

                    return courseRepository.findById(id)
                            .orElseThrow();
                });
    }

    private CourseModule ensureModule(
            Course course,
            String title,
            String description,
            int orderIndex) {

        return course.getModules()
                .stream()
                .filter(module -> module.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> {
                    Long id = courseService.addModule(
                            course.getId(),
                            title,
                            description,
                            orderIndex
                    );

                    return courseModuleRepository.findById(id)
                            .orElseThrow();
                });
    }

    private Lesson ensureLesson(
            CourseModule module,
            String title,
            String content,
            int orderIndex) {

        return module.getLessons()
                .stream()
                .filter(lesson -> lesson.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> {
                    Long id = courseService.addLesson(
                            module.getId(),
                            title,
                            content,
                            null,
                            orderIndex
                    );

                    return courseModuleRepository.findById(module.getId())
                            .orElseThrow()
                            .getLessons()
                            .stream()
                            .filter(lesson -> lesson.getId().equals(id))
                            .findFirst()
                            .orElseThrow();
                });
    }

    private void ensureAssignment(
            User teacher,
            Lesson lesson,
            String title,
            String description) {

        boolean exists = assignmentRepository.findAll()
                .stream()
                .anyMatch(assignment ->
                        assignment.getLesson().getId().equals(lesson.getId())
                                && assignment.getTitle().equals(title));

        if (!exists) {
            assignmentService.createAssignment(
                    teacher.getId(),
                    lesson.getId(),
                    title,
                    description,
                    Instant.now().plus(14, ChronoUnit.DAYS),
                    BigDecimal.valueOf(100)
            );
        }
    }

    private Quiz ensureQuiz(
            User teacher,
            CourseModule module,
            String title) {

        return quizRepository.findByCourseModuleId(module.getId())
                .orElseGet(() -> {
                    Long id = quizService.createQuiz(
                            teacher.getId(),
                            module.getId(),
                            title,
                            "A short quiz about JPA and ORM fundamentals.",
                            600
                    );

                    return quizRepository.findById(id)
                            .orElseThrow();
                });
    }

    private void ensureQuestion(
            User teacher,
            Quiz quiz,
            String questionText,
            List<AnswerOptionInput> options) {

        boolean exists = questionRepository
                .findByQuizIdOrderByOrderIndexAsc(quiz.getId())
                .stream()
                .anyMatch(question ->
                        question.getQuestionText().equals(questionText));

        if (!exists) {
            int orderIndex = questionRepository
                    .findByQuizIdOrderByOrderIndexAsc(quiz.getId())
                    .stream()
                    .mapToInt(question -> question.getOrderIndex())
                    .max()
                    .orElse(0) + 1;

            quizService.addQuestion(
                    teacher.getId(),
                    quiz.getId(),
                    questionText,
                    QuestionType.SINGLE_CHOICE,
                    orderIndex,
                    options
            );
        }
    }

    private Tag ensureTag(String name) {
        return tagRepository.findByName(name)
                .orElseGet(() -> tagRepository.save(new Tag(name)));
    }

    private void ensureCourseTag(Course course, Tag tag) {
        boolean exists = courseTagService.getCourseTags(course.getId())
                .stream()
                .anyMatch(existing -> existing.id().equals(tag.getId()));

        if (!exists) {
            courseTagService.addTag(course.getId(), tag.getId());
        }
    }

    private void ensureEnrollment(User student, Course course) {
        boolean exists = enrollmentService
                .getStudentEnrollments(student.getId())
                .stream()
                .anyMatch(enrollment ->
                        enrollment.courseId().equals(course.getId()));

        if (!exists) {
            enrollmentService.enrollStudent(
                    student.getId(),
                    course.getId()
            );
        }
    }
}
