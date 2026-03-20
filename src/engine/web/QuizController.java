package engine.web;

import engine.dto.*;
import engine.model.QuizCompletion;
import engine.services.QuizService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@Validated
@RequestMapping("/api/quizzes")
public class QuizController {
    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/{id}")
    public QuizResponse getQuiz(@PathVariable long id) {
        return quizService.getQuiz(id);
    }

    @GetMapping
    public Page<QuizResponse> getQuizzes(@RequestParam(required = true) Integer page) {
        return quizService.getQuizzes(page);
    }

    @GetMapping("/completed")
    public Page<QuizCompletionResponse> getCompletedQuizzes(@RequestParam(required = true) Integer page) {
        return quizService.getCompletedQuizzes(page);
    }

    @PostMapping
    public QuizResponse createQuiz(@Valid @RequestBody CreateQuizRequest createQuizRequest) {
        return quizService.createQuiz(createQuizRequest);
    }

    @PostMapping("/{id}/solve")
    public AnswerResponse answer(@PathVariable long id, @RequestBody AnswerRequest answerRequest) {
        Set<Integer> answer = answerRequest.answer() == null ? Collections.emptySet() : answerRequest.answer();
        return quizService.answer(id, answer);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuiz(@PathVariable long id) {
        quizService.deleteQuiz(id);
    }
}