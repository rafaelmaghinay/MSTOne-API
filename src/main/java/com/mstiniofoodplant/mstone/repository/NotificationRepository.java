package com.mstiniofoodplant.mstone.repository;

import com.mstiniofoodplant.mstone.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    @Query(value = "SELECT n.* FROM notifications n " +
            "WHERE (n.recipient_employee_id = :employeeId OR (n.target_role IN (:roles) AND n.recipient_employee_id IS NULL)) " +
            "ORDER BY n.created_at DESC", nativeQuery = true)
    List<Notification> findAllVisibleNotifications(
            @Param("employeeId") UUID employeeId,
            @Param("roles") Collection<String> roles);

    @Query(value = "SELECT n.* FROM notifications n " +
            "WHERE ((n.recipient_employee_id = :employeeId AND n.is_read = false) " +
            "   OR (n.target_role IN (:roles) AND n.recipient_employee_id IS NULL AND NOT EXISTS (" +
            "       SELECT 1 FROM notification_reads nr WHERE nr.notification_id = n.id AND nr.employee_id = :employeeId" +
            "   ))) " +
            "ORDER BY n.created_at DESC", nativeQuery = true)
    List<Notification> findUnreadVisibleNotifications(
            @Param("employeeId") UUID employeeId,
            @Param("roles") Collection<String> roles);

    @Query(value = "SELECT COUNT(*) FROM notifications n " +
            "WHERE ((n.recipient_employee_id = :employeeId AND n.is_read = false) " +
            "   OR (n.target_role IN (:roles) AND n.recipient_employee_id IS NULL AND NOT EXISTS (" +
            "       SELECT 1 FROM notification_reads nr WHERE nr.notification_id = n.id AND nr.employee_id = :employeeId" +
            "   )))", nativeQuery = true)
    long countUnreadVisibleNotifications(
            @Param("employeeId") UUID employeeId,
            @Param("roles") Collection<String> roles);

    List<Notification> findByRecipientEmployeeIdAndIsReadFalse(UUID employeeId);

    @Query(value = "SELECT n.* FROM notifications n " +
            "WHERE (n.target_role IN (:roles) AND n.recipient_employee_id IS NULL AND NOT EXISTS (" +
            "       SELECT 1 FROM notification_reads nr WHERE nr.notification_id = n.id AND nr.employee_id = :employeeId" +
            "))", nativeQuery = true)
    List<Notification> findUnreadRoleNotifications(
            @Param("employeeId") UUID employeeId,
            @Param("roles") Collection<String> roles);
}
