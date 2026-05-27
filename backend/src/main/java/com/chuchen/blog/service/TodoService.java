package com.chuchen.blog.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.entity.Todo;
import com.chuchen.blog.mapper.TodoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TodoService {
    private final TodoMapper todoMapper;

    public Result<List<Todo>> getTodosByDate(LocalDate date) {
        List<Todo> todos = todoMapper.findByDate(date);
        return Result.success(todos);
    }

    public Result<List<Todo>> getTodosByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Todo> todos = todoMapper.findByDateRange(startDate, endDate);
        return Result.success(todos);
    }

    public Result<List<Todo>> getTodosByMonth(int year, int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);
        List<Todo> todos = todoMapper.findByDateRange(startDate, endDate);
        return Result.success(todos);
    }

    public Result<Page<Todo>> getTodoPage(int pageNum, int pageSize) {
        Page<Todo> page = new Page<>(pageNum, pageSize);
        Page<Todo> result = todoMapper.selectPage(page,
            new QueryWrapper<Todo>().orderByAsc("todo_date").orderByDesc("create_time"));
        return Result.success(result);
    }

    public Result<Todo> getTodoById(Long id) {
        Todo todo = todoMapper.selectById(id);
        if (todo == null) {
            return Result.error("待办事项不存在");
        }
        return Result.success(todo);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Todo> addTodo(Todo todo) {
        if (todo.getPriority() == null) {
            todo.setPriority(2);
        }
        if (todo.getCompleted() == null) {
            todo.setCompleted(0);
        }
        if (todo.getSortOrder() == null) {
            todo.setSortOrder(0);
        }
        todoMapper.insert(todo);
        return Result.success(todo);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Todo> updateTodo(Long id, Todo todo) {
        Todo existingTodo = todoMapper.selectById(id);
        if (existingTodo == null) {
            return Result.error("待办事项不存在");
        }
        existingTodo.setContent(todo.getContent());
        existingTodo.setTodoDate(todo.getTodoDate());
        existingTodo.setPriority(todo.getPriority());
        existingTodo.setCompleted(todo.getCompleted());
        existingTodo.setSortOrder(todo.getSortOrder());
        todoMapper.updateById(existingTodo);
        return Result.success(existingTodo);
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Void> deleteTodo(Long id) {
        todoMapper.deleteById(id);
        return Result.success();
    }

    @Transactional(rollbackFor = Exception.class)
    public Result<Void> toggleComplete(Long id) {
        Todo todo = todoMapper.selectById(id);
        if (todo == null) {
            return Result.error("待办事项不存在");
        }
        todo.setCompleted(todo.getCompleted() == 1 ? 0 : 1);
        todoMapper.updateById(todo);
        return Result.success();
    }
}
