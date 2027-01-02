
package com.devpilot.backend.repository;

import com.devpilot.backend.entity.IndexedFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface IndexedFileRepository
        extends JpaRepository<IndexedFile, Long> {

    Optional<IndexedFile> findByRepoOwnerAndRepoNameAndFilePath(
            String repoOwner,
            String repoName,
            String filePath
    );

    List<IndexedFile> findByRepoOwnerAndRepoName(
            String repoOwner,
            String repoName
    );

    @Transactional
    void deleteByRepoOwnerAndRepoNameAndFilePath(
            String repoOwner,
            String repoName,
            String filePath
    );
}
