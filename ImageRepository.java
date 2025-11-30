package com.challenge.mediaHandlerApi.solution;

import com.challenge.mediaHandlerApi.nochange.ImageFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<ImageFile, Integer> {

}
