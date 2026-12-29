package ru.storgi.ormlearningplatform.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import ru.storgi.ormlearningplatform.entity.enums.QuestionType;

@Entity
@Table(name = "questions", uniqueConstraints = @UniqueConstraint(name = "uk_questions_quiz_order", columnNames = {"quiz_id", "order_index"}))
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_text", nullable = false, columnDefinition = "text")
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private QuestionType type = QuestionType.SINGLE_CHOICE;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    @OneToMany(mappedBy = "question", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    private List<AnswerOption> answerOptions = new ArrayList<>();

    public Question(String questionText, QuestionType type, Integer orderIndex) {
        this.questionText = questionText;
        this.type = type;
        this.orderIndex = orderIndex;
    }

    protected Question() {
    }

    public Long getId() {
        return id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public QuestionType getType() {
        return type;
    }

    public void setType(QuestionType type) {
        this.type = type;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public List<AnswerOption> getAnswerOptions() {
        return answerOptions;
    }

    public void addAnswerOption(AnswerOption option) {
        answerOptions.add(option);
        option.setQuestion(this);
    }

}
