package pl.edu.agh.iisg.to.service;

import pl.edu.agh.iisg.to.dao.CourseDao;
import pl.edu.agh.iisg.to.dao.GradeDao;
import pl.edu.agh.iisg.to.dao.StudentDao;
import pl.edu.agh.iisg.to.model.Course;
import pl.edu.agh.iisg.to.model.Grade;
import pl.edu.agh.iisg.to.model.Student;
import pl.edu.agh.iisg.to.session.TransactionService;
import pl.edu.agh.iisg.to.repository.StudentRepository;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class SchoolService {

    private final TransactionService transactionService;

    private final StudentDao studentDao;

    private final CourseDao courseDao;

    private final GradeDao gradeDao;

    private final StudentRepository studentRepository;

    public SchoolService(
        TransactionService transactionService,
        StudentDao studentDao,
        CourseDao courseDao,
        GradeDao gradeDao,
        StudentRepository studentRepository
    ) {
        this.transactionService = transactionService;
        this.studentDao = studentDao;
        this.courseDao = courseDao;
        this.gradeDao = gradeDao;
        this.studentRepository = studentRepository;
    }

    public boolean enrollStudent(final Course course, final Student student) {
        return transactionService.doAsTransaction(()-> {
            Set<Student> courseStudentSet = course.studentSet();
            if (courseStudentSet.contains(student))
                return false;
            courseStudentSet.add(student);
            student.courseSet().add(course);
            courseDao.save(course);
            return true;
        }).orElseThrow();
    }

    public boolean removeStudent(int indexNumber) {
        return transactionService.doAsTransaction(() -> {
            Student student = studentDao.findByIndexNumber(indexNumber).orElseThrow();
            studentRepository.remove(student);
            return true;
        }).orElse(false);
    }

    public boolean gradeStudent(final Student student, final Course course, final float gradeValue) {
        return transactionService.doAsTransaction(() -> {
            Grade grade = new Grade(student, course, gradeValue);
            student.gradeSet().add(grade);
            course.gradeSet().add(grade);
            gradeDao.save(grade);
            return true;
        }).orElseThrow();
    }

    public Map<String, List<Float>> getStudentGrades(String courseName) {
        Course course = courseDao.findByName(courseName).orElseThrow();

        return course.gradeSet().stream()
                .collect(Collectors.groupingBy(
                        Grade::getStudentFullName,
                        Collectors.mapping(
                                Grade::grade,
                                Collectors.collectingAndThen(
                                        Collectors.toList(), list -> {
                                            list.sort(Float::compareTo);
                                            return list;
                                        }
                                )
                        )
                ));
    }
}
