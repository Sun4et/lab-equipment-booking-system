package com.example.labequipmentbookingsystem.mapper;

import com.example.labequipmentbookingsystem.dto.BookingQuery;
import com.example.labequipmentbookingsystem.entity.Booking;
import com.example.labequipmentbookingsystem.vo.BookingVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface BookingMapper {

    int insert(Booking booking);

    Booking selectById(@Param("id") Long id);

    BookingVO selectVOById(@Param("id") Long id);

    long countVOByQuery(BookingQuery query);

    List<BookingVO> selectVOByQuery(BookingQuery query);

    List<BookingVO> selectRecent(@Param("limit") int limit);

    int review(@Param("id") Long id,
               @Param("expectedStatus") String expectedStatus,
               @Param("newStatus") String newStatus,
               @Param("comment") String comment,
               @Param("approverId") Long approverId,
               @Param("approveTime") LocalDateTime approveTime);

    int updateStatus(@Param("id") Long id,
                     @Param("expectedStatus") String expectedStatus,
                     @Param("newStatus") String newStatus,
                     @Param("returnTime") LocalDateTime returnTime);

    long countByEquipmentId(@Param("equipmentId") Long equipmentId);

    long countByUserId(@Param("userId") Long userId);

    long countByUser(@Param("userId") Long userId);

    long countByUserAndStatus(@Param("userId") Long userId, @Param("status") String status);

    long countPendingByOwnerRole(@Param("ownerRole") String ownerRole);

    long countPending();
}
