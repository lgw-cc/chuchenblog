package com.chuchen.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chuchen.blog.entity.Todo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface TodoMapper extends BaseMapper<Todo> {
    @Select("SELECT * FROM todo WHERE todo_date = #{date} ORDER BY sort_order ASC, create_time DESC")
    List<Todo> findByDate(@Param("date") LocalDate date);

    @Select("SELECT * FROM todo WHERE todo_date BETWEEN #{startDate} AND #{endDate} ORDER BY todo_date ASC, sort_order ASC")
    List<Todo> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select("SELECT * FROM todo WHERE completed = #{completed} ORDER BY todo_date ASC, sort_order ASC")
    List<Todo> findByCompleted(@Param("completed") Integer completed);
}
