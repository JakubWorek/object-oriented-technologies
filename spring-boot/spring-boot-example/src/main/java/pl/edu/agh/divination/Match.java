package pl.edu.agh.divination;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

@Entity
public class Match {

    @Id
    @GeneratedValue
    private int id;

    @ManyToOne
    private Person firstPerson;

    @ManyToOne
    private Person secondPerson;

    public Match(Person firstPerson, Person secondPerson) {
        this.firstPerson = firstPerson;
        this.secondPerson = secondPerson;
    }

    public Match() {
    }


    public Person getFirstPerson() {
        return firstPerson;
    }

    public Person getSecondPerson() {
        return secondPerson;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Match{" +
                "firstPerson=" + firstPerson +
                ", secondPerson=" + secondPerson +
                '}';
    }
}
