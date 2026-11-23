package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.NotificationRead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface NotificationReadRepository extends JpaRepository<NotificationRead, UUID> {

    boolean existsByNotificationIdAndEmployeeId(UUID notificationId, UUID employeeId);

    Optional<NotificationRead> findByNotificationIdAndEmployeeId(UUID notificationId, UUID employeeId);

    @Query("SELECT nr.notification.id FROM NotificationRead nr WHERE nr.employee.id = :employeeId AND nr.notification.id IN :notificationIds")
    Set<UUID> findReadNotificationIds(@Param("employeeId") UUID employeeId, @Param("notificationIds") Collection<UUID> notificationIds);

    void deleteByNotificationId(UUID notificationId);
}
