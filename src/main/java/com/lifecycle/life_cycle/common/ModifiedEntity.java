package com.lifecycle.life_cycle.common;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDateTime;
import lombok.Getter;

@Getter
@MappedSuperclass
public abstract class ModifiedEntity extends CreatedEntity {

    @Column(name = "modified_at", nullable = false)
    private LocalDateTime modifiedAt;

    @PrePersist
    @PreUpdate
    protected void updateModifiedAt() {
        modifiedAt = LocalDateTime.now();
    }
}
