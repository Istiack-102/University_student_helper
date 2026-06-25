package org.example.university_student_helper.service;

import org.example.university_student_helper.DAO.InstructorDAO;
import org.example.university_student_helper.model.instructor;
import org.example.university_student_helper.utils.hash_pass;
import org.example.university_student_helper.utils.strong_pass_check;

public class InstructorService {

    private final InstructorDAO instructorDAO = new InstructorDAO();

    public boolean registerInstructor(instructor inst, String plainPassword) {
        String validation = strong_pass_check.getValidationError(plainPassword);
        if (!validation.equals("VALID")) {
            throw new IllegalArgumentException(validation);
        }
        inst.setPasswordHash(hash_pass.hashPassword(plainPassword));
        return instructorDAO.saveInstructor(inst);
    }

    public boolean authenticateInstructor(String username, String password) {
        instructor inst = instructorDAO.getInstructorByUsername(username);
        if (inst != null) {
            String hashedPassword = hash_pass.hashPassword(password);
            return inst.getPasswordHash().equals(hashedPassword);
        }
        return false;
    }
}