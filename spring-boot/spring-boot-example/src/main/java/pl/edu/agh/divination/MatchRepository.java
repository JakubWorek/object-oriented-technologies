package pl.edu.agh.divination;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Integer> {

    Optional<Match> findFirstByFirstPerson_Name(String firstPersonName);


    @Query("select m from Match m where m.firstPerson.name = :firstPersonName and m.secondPerson.sex = :secondPersonSex")
    Optional<Match> findBestBatchFor(@Param("firstPersonName") String firstPersonName, @Param("secondPersonSex") Sex secondPersonSex);

//    Optional<Match> findFirstByFirstPerson_NameAndSecondPerson_Sex(String firstPersonName, Sex secondPersonSex);
}
