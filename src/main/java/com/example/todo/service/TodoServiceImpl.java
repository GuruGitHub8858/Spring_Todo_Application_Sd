package com.example.todo.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.todo.dto.TodoRequest;
import com.example.todo.model.TodoModel;
import com.example.todo.repository.TodoRepository;

@Service
public class TodoServiceImpl implements TodoService {
    private final TodoRepository todoRepository;

    public TodoServiceImpl(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Override
    public TodoModel postTodo(TodoRequest request) { // title, des,com
        TodoModel todo = new TodoModel();
        todo.setTitle(request.title());
        todo.setDescription(request.description());
        todo.setCompleted(request.completed() != null && request.completed());
        return todoRepository.save(todo); // ok
    }

    @Override
    public List<TodoModel> getAllTodo() {
        return todoRepository.findAll();
    }

    @Override
    @Cacheable(cacheNames = "TodobyId", key = "#p0")
    public TodoModel getTodoById(Long id) {
        return todoRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Data not Found"));
    }

    @Override
    @CacheEvict(cacheNames = "updateTodobyId", key = "#p0")
    public TodoModel updateTodo(Long id, TodoRequest request) {
        TodoModel todo = getTodoById(id);
        todo.setTitle(request.title());
        todo.setDescription(request.description());

        todo.setCompleted(request.completed() != null && request.completed());

        return todoRepository.save(todo);
    }

    @Override
    @CacheEvict(cacheNames = "deleteTodoById", key = "#p0")
    public void deleteTodo(Long id) {
        TodoModel todo = getTodoById(id);
        todoRepository.delete(todo);
    }

    public Page<TodoModel> pagination(Pageable pageable) {
        return todoRepository.findAll(pageable);
    }
}
