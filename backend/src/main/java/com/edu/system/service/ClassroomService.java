package com.edu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.edu.system.entity.Classroom;
import com.edu.system.mapper.ClassroomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClassroomService {

    @Autowired
    private ClassroomMapper classroomMapper;

    public Page<Classroom> getClassroomPage(int page, int size, String roomName, String building, String type) {
        Page<Classroom> pageParam = new Page<>(page, size);
        QueryWrapper<Classroom> queryWrapper = new QueryWrapper<>();
        
        if (roomName != null && !roomName.isEmpty()) {
            queryWrapper.like("room_name", roomName).or().like("room_code", roomName);
        }
        if (building != null && !building.isEmpty()) {
            queryWrapper.like("building", building);
        }
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq("type", type);
        }
        queryWrapper.orderByAsc("room_code");
        
        return classroomMapper.selectPage(pageParam, queryWrapper);
    }

    public Classroom getClassroomById(Long id) {
        return classroomMapper.selectById(id);
    }

    public boolean addClassroom(Classroom classroom) {
        QueryWrapper<Classroom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("room_code", classroom.getRoomCode());
        if (classroomMapper.selectOne(queryWrapper) != null) {
            throw new RuntimeException("教室编号已存在");
        }
        return classroomMapper.insert(classroom) > 0;
    }

    public boolean updateClassroom(Classroom classroom) {
        return classroomMapper.updateById(classroom) > 0;
    }

    public boolean deleteClassroom(Long id) {
        return classroomMapper.deleteById(id) > 0;
    }

    public List<Classroom> getAllClassrooms() {
        QueryWrapper<Classroom> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1).orderByAsc("room_code");
        return classroomMapper.selectList(queryWrapper);
    }
}
