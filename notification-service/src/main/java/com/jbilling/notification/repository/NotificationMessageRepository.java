package com.jbilling.notification.repository;

import com.jbilling.notification.entity.NotificationMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationMessageRepository extends JpaRepository<NotificationMessage, Integer> {
    List<NotificationMessage> findByEntityId(Integer entityId);
    Optional<NotificationMessage> findByTypeIdAndEntityIdAndLanguageId(Integer typeId, Integer entityId, Integer languageId);
}
