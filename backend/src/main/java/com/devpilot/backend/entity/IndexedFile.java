
package com.devpilot.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "indexed_files",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "repo_owner",
                                "repo_name",
                                "file_path"
                        }
                )
        }
)
@Getter
@Setter
public class IndexedFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "repo_owner", nullable = false)
    private String repoOwner;

    @Column(name = "repo_name", nullable = false)
    private String repoName;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "content_hash", nullable = false)
    private String contentHash;

    @Column(name = "indexed_at", nullable = false)
    private LocalDateTime indexedAt;
}
