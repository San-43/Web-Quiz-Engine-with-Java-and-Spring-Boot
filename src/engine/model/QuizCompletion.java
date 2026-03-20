package engine.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class QuizCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn
    Quiz quiz;
    @ManyToOne
    @JoinColumn
    AppUser user;
    @Column
    LocalDateTime completedAt;

    public QuizCompletion() {
    }

    public QuizCompletion(Quiz quiz, AppUser user) {
        this.quiz = quiz;
        this.user = user;
        this.completedAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public AppUser getUser() {
        return user;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }
}
