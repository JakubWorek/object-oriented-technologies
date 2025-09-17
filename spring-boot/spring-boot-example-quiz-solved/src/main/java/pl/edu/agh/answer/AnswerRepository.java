package pl.edu.agh.answer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Integer> {

    @Query("select a.personName as personName, sum(a.correctAnswersCount) as totalCorrectAnswersCount" +
            " from Answer a group by a.personName order by totalCorrectAnswersCount desc limit :topCount")
    List<AnswerSum> findTopWinners(@Param("topCount") int topCount);

    Page<Answer> findAllByQuizIdAndCorrectAnswersCountOrderByPersonName(int quizId, int correctAnswersCount, Pageable pageable);
}
