package ru.storgi.ormlearningplatform.dto;

/** Input used by a teacher when authoring a quiz question. */
public record AnswerOptionInput(String text, boolean correct) {
}
