package org.example.university_student_helper.service;

import org.example.university_student_helper.DAO.UserDAO;
import org.example.university_student_helper.model.user;
import org.example.university_student_helper.utils.hash_pass;
import org.example.university_student_helper.utils.strong_pass_check;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public boolean registerStudent(user student, String plainPassword) {
        String validation = strong_pass_check.getValidationError(plainPassword);
        if (!validation.equals("VALID")) {
            throw new IllegalArgumentException(validation);
        }
        student.setPasswordHash(hash_pass.hashPassword(plainPassword));
        return userDAO.saveUser(student);
    }

    public boolean authenticateStudent(String username, String password) {
        user student = userDAO.getUserByUsername(username);
        if (student != null) {
            String hashedPassword = hash_pass.hashPassword(password);
            return student.getPasswordHash().equals(hashedPassword);
        }
        return false;
    }
}