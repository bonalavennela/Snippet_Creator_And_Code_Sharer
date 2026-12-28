package com.project.snippetCreator.Controller;

import com.project.snippetCreator.Entity.Snippet;
import com.project.snippetCreator.Entity.User;
import com.project.snippetCreator.Repository.SnippetRepo;
import com.project.snippetCreator.Repository.UserRepo;
import com.project.snippetCreator.Service.ISnippetService;
import com.project.snippetCreator.Service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@CrossOrigin("*")
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ISnippetService snippetService;


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @RequestParam("username")String username,
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            @RequestParam("image")MultipartFile image){
        Map<Object,Object> response = new HashMap<>();

        if(username!=null && password!=null){
            try{

                String imagepath = Paths.get("").toAbsolutePath().toString();
                Path imageUrl = Paths.get(imagepath,"src","main","resources","static","images",image.getOriginalFilename());
                image.transferTo(imageUrl);
                String imagePath = image.getOriginalFilename();

                User user =User.builder()
                        .username(username)
                        .password(password)
                        .email(email)
                        .image(imagePath)
                        .build();

                userService.register(user);
                response.put("msg","User registered successfully");
                return ResponseEntity.ok(response);
            }
            catch (Exception e){
                response.put("msg","User already registered");
                return ResponseEntity.internalServerError().body(response);
            }
        }
        else{
            response.put("msg","Some error occurred");
            return ResponseEntity.badRequest().body(response);
        }
    }

//    @PostMapping("/register")
//    public ResponseEntity<?> registerUser(@RequestBody User user){
//        HashMap<String, Object> response = new HashMap<>();
//        if(user!=null){
//            try{
//                userService.register(user);
//                response.put("msg","User registered successfully");
//                return ResponseEntity.ok(response);
//            }
//            catch (Exception e){
//                response.put("msg","User already registered");
//                return ResponseEntity.internalServerError().body(response);
//            }
//        }
//        else{
//            response.put("msg","Some error occurred");
//            return ResponseEntity.badRequest().body(response);
//        }
//    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User user){
        HashMap<String, Object> response = new HashMap<>();

        if (user.getEmail() == null || user.getEmail().isEmpty() || user.getPassword() == null || user.getPassword().isEmpty()) {
            response.put("msg", "Email and password are required");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            User login = userService.login(user.getEmail(), user.getPassword());
            if (login!=null) {
                response.put("msg", "Logged in successfully");
                response.put("user",login);
                return ResponseEntity.ok(response);
            }
        } catch (Exception e) {
            response.put("msg", "Login failed Enter correct details");
            return ResponseEntity.internalServerError().body(response);
        }

        response.put("msg", "Invalid email or password");
        return ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/create-snippet")
    public ResponseEntity<?> createSnippet(@RequestBody Snippet snippet){
        HashMap<String,Object> response = new HashMap<>();
        try{
            if(snippet.getTitle().isEmpty() ||
               snippet.getCode().isEmpty() ||
               snippet.getOutput().isEmpty() ||
               snippet.getTechnology().isEmpty() ||
               snippet.getCreatedBy().isEmpty()){
               response.put("msg","No code entered to save the snippet please enter some code");
               return ResponseEntity.badRequest().body(response);
            }
            else{
                snippet.setCreatedOn(LocalDate.now());
                snippetService.saveSnippet(snippet);
                response.put("msg","Snippet saved successfully");
                return ResponseEntity.ok().body(response);
            }
        }
        catch (Exception e){
            response.put("msg","Unable to save the code snippet please try again");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/get-snippets")
    public ResponseEntity<?> getSnippets(){
        HashMap<String,Object> response = new HashMap<>();
        try{
            List<Snippet> snippets = snippetService.getAllSnippets();
            response.put("Snippets",snippets);
            return ResponseEntity.ok().body(response);
        }
        catch (Exception e){
            response.put("msg","Unable to fetch snippets");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    @GetMapping("/get-snippetsById")
    public ResponseEntity<?> getSnippetsById(@RequestParam String createdBy){
        HashMap<String,Object> response = new HashMap<>();
        try{
            List<Snippet> snippets = snippetService.getSnippetsByUser(createdBy);
             if (snippets.isEmpty()){
                 response.put("msg","No snippets found for this user");
                 return ResponseEntity.badRequest().body(response);
             }
             else {
                 response.put("Snippets",snippets);
                 return ResponseEntity.ok().body(response);
             }
        }
        catch (Exception e){
             response.put("msg","No snippets found for this user");
             return ResponseEntity.internalServerError().body(response);
        }
    }

    @PutMapping("/edit-profile")
    public ResponseEntity<?> editProfile(@RequestBody User user){
        HashMap<String, Object> response = new HashMap<>();

        try {
            if (user.getId() == null) {
                response.put("message", "User ID is required for updating the profile.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (user.getEmail() == null || user.getPassword() == null) {
                response.put("message", "Email and Password are required.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            User updatedUser = userService.updateProfile(user.getId(), user);
            if (updatedUser == null) {
                response.put("message", "User not found.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.put("message", "Profile updated successfully.");
            response.put("updatedUser", updatedUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("message", "An error occurred while updating the profile.");
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

    }

    @PutMapping("/edit-image")
    public ResponseEntity<?> editImage(@RequestParam("userId")Long userId,
                                       @RequestParam("image")MultipartFile image){
        HashMap<Object,Object> response = new HashMap<>();
        try{
            if(image.isEmpty()){
                response.put("msg","No image file uploaded");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            String imagepath = Paths.get("").toAbsolutePath().toString();
            Path imageUrl = Paths.get(imagepath,"src","main","resources","static","images",image.getOriginalFilename());
            image.transferTo(imageUrl);

            Optional<User> existingUser = userService.findById(userId);
            if(!existingUser.isPresent()){
                response.put("msg","User not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

             User existUser = existingUser.get();

             existUser.setImage(image.getOriginalFilename());
             User updatedImage = userService.updateImage(existUser);

             response.put("msg","Profile picture updated successfully");
             response.put("updated image",updatedImage);
             return ResponseEntity.status(HttpStatus.OK).body(response);

        }
        catch (Exception e){
            response.put("message", "An error occurred while updating the profile picture.");
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

        @GetMapping("/view-snippet/{id}")
        public ResponseEntity<?> viewSnippetById(@PathVariable("id") Long snippetId){
            HashMap<Object,Object> response = new HashMap<>();
            try{
                Optional<Snippet> existingSnippet = snippetService.getSnippetById(snippetId);
                if(!existingSnippet.isEmpty()){
                    response.put("msg",existingSnippet);
                    return ResponseEntity.status(HttpStatus.OK).body(response);
                }
                else {
                    response.put("msg", "No snippet found for this id");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }
            }
            catch (Exception e){
                response.put("msg","Some error try again");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        }




}
