package pl.edu.agh.divination;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DivinationService {

    private final MatchRepository matchRepository;

    public DivinationService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public Optional<Person> getDestinedLover(String name, Sex matchedSex) {
        if(matchedSex != null) {
            return matchRepository.findBestBatchFor(name, matchedSex)
                    .map(Match::getSecondPerson);
        }
        return matchRepository.findFirstByFirstPerson_Name(name)
                .map(Match::getSecondPerson);
    }
}
