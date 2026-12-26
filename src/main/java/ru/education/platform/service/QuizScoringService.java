package ru.education.platform.service;

import org.springframework.stereotype.Service;
import ru.education.platform.entity.AnswerOption;
import ru.education.platform.entity.Question;
import ru.education.platform.entity.Quiz;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class QuizScoringService {
    public int score(Quiz quiz, List<Long> selectedOptionIds) {
        List<Question> questions=quiz.getQuestions();
        if (questions.isEmpty()) return 0;
        int correctAnswers=0;
        for (Question question: questions) {
            Set<Long> correct=question.getOptions().stream().filter(AnswerOption::isCorrect)
                    .map(AnswerOption::getId).collect(java.util.stream.Collectors.toSet());
            Set<Long> selected=question.getOptions().stream().map(AnswerOption::getId)
                    .filter(selectedOptionIds::contains).collect(java.util.stream.Collectors.toSet());
            if (!correct.isEmpty() && correct.equals(selected)) correctAnswers++;
        }
        return correctAnswers*100/questions.size();
    }
}
