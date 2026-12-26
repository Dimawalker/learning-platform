package ru.education.platform;

import org.junit.jupiter.api.Test;
import ru.education.platform.entity.AnswerOption;
import ru.education.platform.entity.Question;
import ru.education.platform.entity.QuestionType;
import ru.education.platform.entity.Quiz;
import ru.education.platform.service.QuizScoringService;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class QuizScoringServiceTest {
    private final QuizScoringService scoring=new QuizScoringService();

    @Test void perfectAnswersReturnOneHundredPercent() {
        Quiz quiz=quiz(question(1,option(11,true),option(12,false)),question(2,option(21,true),option(22,false)));
        assertEquals(100,scoring.score(quiz,List.of(11L,21L)));
    }

    @Test void halfCorrectAnswersReturnFiftyPercent() {
        Quiz quiz=quiz(question(1,option(11,true),option(12,false)),question(2,option(21,true),option(22,false)));
        assertEquals(50,scoring.score(quiz,List.of(11L,22L)));
    }

    @Test void multipleChoiceRequiresEveryAndOnlyCorrectOption() {
        Question question=question(1,option(11,true),option(12,true),option(13,false));
        question.setType(QuestionType.MULTIPLE_CHOICE);
        assertEquals(100,scoring.score(quiz(question),List.of(11L,12L)));
        assertEquals(0,scoring.score(quiz(question),List.of(11L,13L)));
    }

    @Test void emptyQuizReturnsZero() { assertEquals(0,scoring.score(new Quiz(),List.of())); }

    private Quiz quiz(Question... questions) {
        Quiz quiz=new Quiz();
        for(Question question:questions) { question.setQuiz(quiz); quiz.getQuestions().add(question); }
        return quiz;
    }
    private Question question(long id,AnswerOption... options) {
        Question question=new Question(); question.setId(id); question.setType(QuestionType.SINGLE_CHOICE);
        for(AnswerOption option:options) { option.setQuestion(question); question.getOptions().add(option); }
        return question;
    }
    private AnswerOption option(long id,boolean correct) { AnswerOption option=new AnswerOption(); option.setId(id); option.setCorrect(correct); return option; }
}
