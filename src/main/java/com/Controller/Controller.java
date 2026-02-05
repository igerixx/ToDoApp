package com.Controller;

import com.Model.Task;
import com.Model.User;
import com.Repository.TaskRepository;
import com.Repository.UserRepository;
import com.Security.AuthManagerProvider;
import com.Security.SecurityConfig;
import com.Service.TaskService;
import com.Service.UserDetailService;
import com.Service.UserService;
import org.apache.coyote.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@org.springframework.stereotype.Controller
public class Controller {

    private User user;

    @Autowired
    TaskService taskService;
    @Autowired
    UserService userService;

    @Autowired
    UserRepository userRepository;
    @Autowired
    TaskRepository taskRepository;

    @Autowired
    PasswordEncoder passwordEncoder;
    
    @GetMapping("/")
    public String home() {
        return "home";
    }

    @PostMapping("/tasks")
    @ResponseBody
    public String addTask(@RequestBody String body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        JSONObject json = new JSONObject(body);
        Task task = new Task(
                json.getBoolean("completed"),
                json.getString("title"),
                json.getString("description"),
                LocalDate.parse(json.getString("dueDate"))
        );

        user = userRepository.findByUsername(userDetails.getUsername()).get();
        task.setUser(user);
        Task savedTask = taskService.saveTask(task);
        return String.format("""
        {
            "status": "ok",
            "id": "%s"
        }""", savedTask.getId());
    }

    @PutMapping("/tasks/edit")
    @ResponseBody
    public String editTask(@RequestBody String body) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        JSONObject json = new JSONObject(body);
        Task task = new Task(
                json.getBoolean("completed"),
                json.getString("title"),
                json.getString("description"),
                LocalDate.parse(json.getString("dueDate"))
        );
        task.setId(json.getLong("id"));

        user = userRepository.findByUsername(userDetails.getUsername()).get();
        task.setUser(user);
        taskService.saveTask(task);
        return """
        {
            "status": "ok"
        }""";
    }

    @DeleteMapping("/tasks/delete")
    @ResponseBody
    public String deleteTask(@RequestBody String body) {
        taskService.deleteTask(new JSONObject(body).getLong("id"));
        return """
        {
            "status": "ok"
        }""";
    }

    @GetMapping(value = "/all", produces = "application/json")
    @ResponseBody
    public String allTasks() {
        List<String> arr = new ArrayList<>();
        for (Task task : taskRepository.findAll()) {
            String str = String.format("""
                    {
                        "username": "%s",
                        "title": "%s",
                        "description": "%s",
                        "dueDate": "%s",
                        "completed": "%s",
                        "id": "%s"
                    }""",
                    task.getUser() != null ? task.getUser().getUsername() : "unknown",
                    task.getName(),
                    task.getDescription(),
                    task.getDueDate(),
                    task.isCompleted() ? 1 : 0,
                    task.getId()
            );
            arr.add(str);
        }
        return new JSONArray(arr.toString()).toString();
    }

    @PostMapping(value = "/all/profile", produces = "application/json")
    @ResponseBody
    public String allTasksById() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        user = userRepository.findByUsername(userDetails.getUsername()).get();

        List<String> arr = new ArrayList<>();
        for (Task task : user.getTasks()) {
            String str = String.format("""
                    {
                        "username": "%s",
                        "title": "%s",
                        "description": "%s",
                        "dueDate": "%s",
                        "completed": "%s",
                        "id": "%s"
                    }""",
                    task.getUser() != null ? task.getUser().getUsername() : "unknown",
                    task.getName(),
                    task.getDescription(),
                    task.getDueDate(),
                    task.isCompleted() ? 1 : 0,
                    task.getId()
            );
            arr.add(str);
        }
        return new JSONArray(arr.toString()).toString();
    }

//    @PostMapping("/log")
//    @ResponseBody
//    public String logUser() {
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        user = (User) auth.getPrincipal();
//
//        System.out.println(user.getId());
//        System.out.println(user.getUsername());
//        System.out.println(user.getTasks());
//
//        return """
//            {
//                "status": "ok"
//            }""";
//    }

    @PostMapping("/reg")
    @ResponseBody
    public String regUser(@RequestBody String body) {
        JSONObject json = new JSONObject(body);
        if (userService.findByUsername(json.getString("username")).isPresent()) {
            return """
            {
                "status": "Not Acceptable"
            }""";
        }
        userService.registerUser(json.getString("username"), passwordEncoder.encode(json.getString("password")));
        return """
            {
                "status": "Created"
            }""";
    }
}
