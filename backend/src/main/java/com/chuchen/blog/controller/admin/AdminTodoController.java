package com.chuchen.blog.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chuchen.blog.common.Result;
import com.chuchen.blog.entity.Todo;
import com.chuchen.blog.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/todo")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("isAuthenticated()")
@Tag(name = "待办管理", description = "待办事项管理相关接口")
public class AdminTodoController {
    private final TodoService todoService;

    @GetMapping
    @Operation(summary = "分页获取待办列表", description = "管理员分页获取待办列表")
    public Result<Page<Todo>> getTodoPage(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return todoService.getTodoPage(pageNum, pageSize);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取待办详情", description = "根据ID获取待办详情")
    public Result<Todo> getTodoById(@PathVariable Long id) {
        return todoService.getTodoById(id);
    }

    @GetMapping("/date/{date}")
    @Operation(summary = "获取指定日期待办", description = "获取指定日期的待办列表")
    public Result<java.util.List<Todo>> getTodosByDate(@PathVariable String date) {
        LocalDate todoDate = LocalDate.parse(date);
        return todoService.getTodosByDate(todoDate);
    }

    @GetMapping("/month/{year}/{month}")
    @Operation(summary = "获取指定月份待办", description = "获取指定月份的所有待办")
    public Result<java.util.List<Todo>> getTodosByMonth(
            @PathVariable int year,
            @PathVariable int month) {
        return todoService.getTodosByMonth(year, month);
    }

    @PostMapping
    @Operation(summary = "添加待办", description = "添加新的待办事项")
    public Result<Todo> addTodo(@RequestBody Todo todo) {
        return todoService.addTodo(todo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新待办", description = "更新待办事项")
    public Result<Todo> updateTodo(@PathVariable Long id, @RequestBody Todo todo) {
        return todoService.updateTodo(id, todo);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除待办", description = "删除待办事项")
    public Result<Void> deleteTodo(@PathVariable Long id) {
        return todoService.deleteTodo(id);
    }

    @PutMapping("/{id}/toggle")
    @Operation(summary = "切换待办状态", description = "切换待办完成状态")
    public Result<Void> toggleComplete(@PathVariable Long id) {
        return todoService.toggleComplete(id);
    }
}
