package pl.edu.agh.quiz;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import pl.edu.agh.answer.AnswerDto;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("quizes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public String hello() {
        return "Welcome to Quiz Manager!";
    }

    @GetMapping("/{id}/answers")
    public List<AnswerDto> getAnswers(@PathVariable("id") int quizId) {
        try {
            return quizService.getAllAnswers(quizId).stream()
                    .map(answer -> new AnswerDto(answer.getPersonName(), answer.getCorrectAnswersCount()))
                    .toList();
        } catch (QuizNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @GetMapping("/{id}/winners")
    public Page<AnswerDto> getWinners(@PathVariable("id") int quizId, Pageable pageable) {
        return quizService.getWinnerAnswers(quizId, pageable)
                .map(answer -> new AnswerDto(answer.getPersonName(), answer.getCorrectAnswersCount()));
    }

    @GetMapping("/winners")
    public List<AnswerDto> getGlobalWinners() {
        return quizService.getGlobalWinners()
                .stream()
                .map(winnerAnswer -> new AnswerDto(winnerAnswer.getPersonName(), winnerAnswer.getTotalCorrectAnswersCount()))
                .toList();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public int uploadCsv(@RequestParam MultipartFile csvFile) {
        try {
            String csvContent = new String(csvFile.getBytes());
            return quizService.createQuiz(csvContent)
                    .map(Quiz::getId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
