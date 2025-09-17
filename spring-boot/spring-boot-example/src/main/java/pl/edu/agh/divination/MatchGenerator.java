package pl.edu.agh.divination;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class MatchGenerator {

    private final PersonRepository personRepository;

    private final MatchRepository matchRepository;

    public MatchGenerator(PersonRepository personRepository, MatchRepository matchRepository) {
        this.personRepository = personRepository;
        this.matchRepository = matchRepository;
    }

    @PostConstruct
    public void fillDbWithLove() throws URISyntaxException, IOException {
        if(matchRepository.count() == 0) {
            Multimap<Sex, Person> persons = generatePersons();

            personRepository.saveAll(persons.values());

            List<Match> matches = generateDestinedLovers(persons);

            matchRepository.saveAll(matches);
        }
    }

    public List<Match> generateDestinedLovers(Multimap<Sex, Person> persons) {
        var greatWaxProphet = new Random();

        List<Match> matches = persons.values().stream()
                .flatMap(lonelyPerson -> persons.keySet().stream()
                        .map(persons::get)
                        .map(possibleMatches -> pourWax(List.copyOf(possibleMatches), greatWaxProphet))
                        .map(destinedLover -> new Match(lonelyPerson, destinedLover)))
                .collect(Collectors.toList());
        Collections.shuffle(matches);
        return matches;
    }

    private Person pourWax(List<Person> possibleMatches, Random greatWaxProphet) {
        return possibleMatches.get(greatWaxProphet.nextInt(possibleMatches.size()));
    }


    public Multimap<Sex, Person> generatePersons() {
        Multimap<Sex, Person> persons = HashMultimap.create();

        try(var scanner = new Scanner(MatchGenerator.class.getResourceAsStream("names.txt"))) {
            while(scanner.hasNext()) {
                var name = scanner.nextLine();
                var person = new Person(name, resolveSex(name));
                persons.put(person.getSex(), person);
            }
        }
        return persons;
    }

    private Sex resolveSex(String name) {
        return isFemale(name) ? Sex.FEMALE : Sex.MALE;
    }

    private boolean isFemale(String name) {
        return name.endsWith("a");
    }

//    public static void main(String[] args) throws URISyntaxException, IOException {
//        MatchGenerator matchGenerator = new MatchGenerator();
//        matchGenerator.generateDestinedLovers(matchGenerator.generatePersons())
//                .forEach(System.out::println);
//    }
}
