package engine.repository;

import engine.model.QuizCompletion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;

public interface QuizCompletionRepository extends
        ListPagingAndSortingRepository<QuizCompletion, Long>,
        CrudRepository<QuizCompletion, Long> {

    Page<QuizCompletion> findByUserIdOrderByCompletedAtDesc(Long userId, Pageable pageable);

    void deleteAllByQuizId(Long quizId);
}
