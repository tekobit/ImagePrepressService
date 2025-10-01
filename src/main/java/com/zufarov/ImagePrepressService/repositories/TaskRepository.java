package com.zufarov.ImagePrepressService.repositories;

import com.zufarov.ImagePrepressService.models.TaskInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface TaskRepository extends JpaRepository<TaskInfo,String> {
}
