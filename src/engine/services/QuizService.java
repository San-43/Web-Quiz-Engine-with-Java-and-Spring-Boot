package engine.services;

import engine.dto.AnswerResponse;
import engine.dto.CreateQuizRequest;
import engine.dto.QuizCompletionResponse;
import engine.dto.QuizResponse;
import engine.exceptions.QuizForbiddenException;
import engine.exceptions.QuizNotFoundException;
import engine.model.Quiz;
import engine.model.AppUser;
import engine.model.QuizCompletion;
import engine.model.UserAdapter;
import engine.repository.QuizCompletionRepository;
import engine.repository.QuizRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizCompletionRepository quizCompletionRepository;

    public QuizService(QuizRepository quizRepository, QuizCompletionRepository quizCompletionRepository) {
        this.quizRepository = quizRepository;
        this.quizCompletionRepository = quizCompletionRepository;
    }

    public QuizResponse getQuiz(long id) {
        Quiz q = quizRepository.findById(id).orElseThrow(() -> new QuizNotFoundException("Quiz not found"));
        return toResponse(q);
    }

    public Page<QuizResponse> getQuizzes(Integer page) {
        return quizRepository.findAll(PageRequest.of(page, 10, Sort.by("id").descending())).map(this::toResponse);
    }

    public Page<QuizCompletionResponse> getCompletedQuizzes(Integer page) {
        AppUser appUser = getAuthenticatedUser();

        Page<QuizCompletion> quizCompletions =
                quizCompletionRepository.findByUserIdOrderByCompletedAtDesc(
                        appUser.getId(),
                        PageRequest.of(page, 10)
                );

        return quizCompletions.map(qc -> new QuizCompletionResponse(
                        qc.getQuiz().getId(),
                        qc.getCompletedAt()
                )
        );
    }

    @Transactional
    public QuizResponse createQuiz(@NonNull CreateQuizRequest createQuizRequest) {
        Set<Integer> answer = createQuizRequest.answer() == null ? Collections.emptySet() : createQuizRequest.answer();
        AppUser appUser = getAuthenticatedUser();

        Quiz quiz = new Quiz(createQuizRequest.title(), createQuizRequest.text(), createQuizRequest.options(), answer, appUser);
        Quiz savedQuiz = quizRepository.save(quiz);
        return toResponse(savedQuiz);
    }

    @Transactional
    public AnswerResponse answer(long id, Set<Integer> answer) {
        Quiz q = quizRepository.findById(id).orElseThrow(() -> new QuizNotFoundException("Quiz not found"));
        Set<Integer> answers = q.getAnswer();

        if(answers.equals(answer)) {
            AppUser appUser = getAuthenticatedUser();
            QuizCompletion quizCompletion = new QuizCompletion(q, appUser);
            quizCompletionRepository.save(quizCompletion);
            return new AnswerResponse(true, "Congratulations, you're right!");
        }

        return new AnswerResponse(false, "Wrong answer! Please, try again.");
    }

    private QuizResponse toResponse(Quiz quiz) {
        return new QuizResponse(quiz.getId(), quiz.getTitle(), quiz.getText(), quiz.getOptions());
    }

    @Transactional
    public void deleteQuiz(long id) {
        Quiz quiz = quizRepository.findById(id).orElseThrow(() -> new QuizNotFoundException("Quiz not found"));
        AppUser appUser = getAuthenticatedUser();

        if (quiz.getAuthor().getId() != appUser.getId()) {
            throw new QuizForbiddenException("You are not the author of this quiz");
        }

        quizCompletionRepository.deleteAllByQuizId(quiz.getId());
        quizRepository.delete(quiz);
    }

    private AppUser getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserAdapter principal = (UserAdapter) auth.getPrincipal();
        return principal.appUser();
    }
}