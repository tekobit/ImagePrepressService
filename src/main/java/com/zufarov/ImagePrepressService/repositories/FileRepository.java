package com.zufarov.ImagePrepressService.repositories;

import com.zufarov.ImagePrepressService.models.FileInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileRepository extends JpaRepository<FileInfo,Long> {

}
