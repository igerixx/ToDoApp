package com.Model;

import com.Service.UserDetailService;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Entity
@Table(name = "Tasks")
public class Task {
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean completed;
    private String name;
    private String description;
    private LocalDate dueDate;

    @Setter
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Task() {}

    public Task(boolean completed, String name, String description, LocalDate dueDate) {
        this.completed = completed;
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
    }
}
