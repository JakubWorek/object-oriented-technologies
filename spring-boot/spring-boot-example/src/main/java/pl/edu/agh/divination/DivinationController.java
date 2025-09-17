package pl.edu.agh.divination;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "divination")
public class DivinationController {

    private final DivinationService divinationService;

    public DivinationController(DivinationService divinationService) {
        this.divinationService = divinationService;
    }

    @GetMapping
    public String sayHello() {
        return "Wrozby Andrzejkowe czas zaczac! Sprawdz co powie Wielki Mistrz Lania Wosku";
    }

    @GetMapping("/match")
    public LoverDto pourWax(@RequestParam("name") String name, @RequestParam(value = "interestedIn", required = false) Sex sex) {
        return divinationService.getDestinedLover(name, sex)
                .map(person -> new LoverDto(name, person.getName()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Samotnosc jest Ci przeznaczona, %s. Naucz sie kochac siebie!".formatted(name)));
    }

    record LoverDto(String you, String yourLove) {}
}
