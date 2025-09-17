package pl.edu.agh.quiz;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.agh.answer.Answer;
import pl.edu.agh.answer.AnswerRepository;
import pl.edu.agh.answer.AnswerSum;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly=true)
public class QuizService {

    public static final int WINNER_ANSWERS_COUNT = 3;

    private final CsvImporter csvImporter;

    private final QuizRepository quizRepository;

    private final AnswerRepository answerRepository;

    public QuizService(CsvImporter csvImporter, QuizRepository quizRepository, AnswerRepository answerRepository) {
        this.csvImporter = csvImporter;
        this.quizRepository = quizRepository;
        this.answerRepository = answerRepository;
    }

    public List<Answer> getAllAnswers(int quizId) throws QuizNotFoundException {
        return quizRepository.findById(quizId)
                .map(Quiz::getAnswers)
                .orElseThrow(QuizNotFoundException::new);
    }

    public Page<Answer> getWinnerAnswers(int quizId, Pageable pageable) {
        return answerRepository.findAllByQuizIdAndCorrectAnswersCountOrderByPersonName(quizId, WINNER_ANSWERS_COUNT, pageable);
    }

    public List<AnswerSum> getGlobalWinners() {
        return answerRepository.findTopWinners(5);
    }

    @Transactional
    public Optional<Quiz> createQuiz(String quizCsv) {
        try {
            Quiz quiz = new Quiz();
            quizRepository.save(quiz);

            List<Answer> answers = csvImporter.parseQuizAnswers(quizCsv);
            answers.forEach(quiz::addAnswer);
            answerRepository.saveAll(quiz.getAnswers());
            return Optional.of(quizRepository.save(quiz));
        } catch (IOException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

//    @PostConstruct
//    void initQuiz() throws IOException, QuizNotFoundException {
//        createQuiz(Files.readString(Path.of("quiz1.csv")))
//                .ifPresent(quiz -> quiz.getAnswers().forEach(System.out::println));
//        createQuiz(Files.readString(Path.of("quiz2.csv")))
//                .ifPresent(quiz -> quiz.getAnswers().forEach(System.out::println));
//    }
}
