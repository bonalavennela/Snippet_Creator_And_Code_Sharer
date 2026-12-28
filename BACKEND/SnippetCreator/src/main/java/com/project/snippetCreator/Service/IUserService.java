package com.project.snippetCreator.Service;

import com.project.snippetCreator.Entity.User;
import com.project.snippetCreator.Repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class IUserService {

    @Autowired
    private UserRepo userRepo;

    public User register(User user) {
        Optional<User> byEmail = userRepo.findByEmail(user.getEmail());
        if(byEmail.isPresent()){
            throw new RuntimeException("User already exists");
        }
        else {
            return userRepo.save(user);
        }
    }


    public User login(String email, String password) {
         User byEmailandPassword = userRepo.findByEmailAndPassword(email,password);
         if(byEmailandPassword ==null){
             throw new RuntimeException("User not present please register");
         }
         else {
             return byEmailandPassword;
         }
    }

    public User updateProfile(Long id, User user) {
        Optional<User> existingUserOptional = userRepo.findById(id);

        if (existingUserOptional.isPresent()) {
            User existingUser = existingUserOptional.get();

            if (user.getEmail() != null) {
                existingUser.setEmail(user.getEmail());
            }
            if (user.getPassword() != null) {
                existingUser.setPassword(user.getPassword());
            }
            if (user.getUsername() != null) {
                existingUser.setUsername(user.getUsername());
            }

            return userRepo.save(existingUser);
        } else {
            return null;
        }
    }


    public User updateImage(User user) {
        if (user != null && user.getId() != null) {
            return userRepo.save(user);
        }
        return null;
    }

    public Optional<User> findById(Long userId) {
        Optional<User> user = userRepo.findById(userId);
        return user;
    }
}
