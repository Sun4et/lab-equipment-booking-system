package com.example.labequipmentbookingsystem.service;

import com.example.labequipmentbookingsystem.common.BusinessException;
import com.example.labequipmentbookingsystem.common.Constants;
import com.example.labequipmentbookingsystem.common.PageResult;
import com.example.labequipmentbookingsystem.dto.BookingCreateRequest;
import com.example.labequipmentbookingsystem.dto.BookingQuery;
import com.example.labequipmentbookingsystem.entity.Booking;
import com.example.labequipmentbookingsystem.entity.Equipment;
import com.example.labequipmentbookingsystem.mapper.BookingMapper;
import com.example.labequipmentbookingsystem.mapper.EquipmentMapper;
import com.example.labequipmentbookingsystem.vo.BookingVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class BookingService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final EquipmentMapper equipmentMapper;
    private final BookingMapper bookingMapper;

    /**
     * 提交预约。使用 SELECT ... FOR UPDATE 锁定设备行，避免并发提交造成超卖。
     */
    @Transactional
    public BookingVO create(Long userId, String userRole, BookingCreateRequest request) {
        LocalDateTime startTime = request.startTime();
        LocalDateTime endTime = request.endTime();
        if (!endTime.isAfter(startTime)) {
            throw new BusinessException("结束时间必须晚于开始时间");
        }
        if (startTime.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new BusinessException("预约开始时间不能早于当前时间");
        }

        Equipment equipment = equipmentMapper.selectByIdForUpdate(request.equipmentId());
        if (equipment == null) {
            throw new BusinessException(404, "设备不存在");
        }
        switch (equipment.getStatus()) {
            case Constants.EQUIPMENT_MAINTENANCE -> throw new BusinessException("该设备正在维护中，暂不可预约");
            case Constants.EQUIPMENT_DISABLED -> throw new BusinessException("该设备已停用，暂不可预约");
            default -> {
            }
        }
        if (!Constants.EQUIPMENT_AVAILABLE.equals(equipment.getStatus())) {
            throw new BusinessException("该设备当前不可预约");
        }
        if (request.quantity() > equipment.getTotalStock()) {
            throw new BusinessException("预约数量不能超过设备总数量（" + equipment.getTotalStock() + " 台）");
        }
        long booked = equipmentMapper.sumActiveQuantity(equipment.getId(), startTime, endTime);
        long available = Math.max(0, equipment.getTotalStock() - booked);
        if (request.quantity() > available) {
            throw new BusinessException(409, "该时间段设备余量不足，当前剩余 " + available + " 台");
        }

        LocalDateTime now = LocalDateTime.now();
        Booking booking = new Booking();
        booking.setBookingNo(generateBookingNo(now));
        booking.setUserId(userId);
        booking.setEquipmentId(equipment.getId());
        booking.setQuantity(request.quantity());
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setPurpose(request.purpose().trim());
        if (Constants.ROLE_ADMIN.equals(userRole)) {
            // 管理员提交的预约直接通过，避免出现自己审批自己的情况
            booking.setStatus(Constants.BOOKING_APPROVED);
            booking.setApprovalComment("管理员提交，自动通过");
            booking.setApproverId(userId);
            booking.setApproveTime(now);
        } else {
            booking.setStatus(Constants.BOOKING_PENDING);
        }
        bookingMapper.insert(booking);
        return bookingMapper.selectVOById(booking.getId());
    }

    public PageResult<BookingVO> myBookings(Long userId, BookingQuery query) {
        query.setUserId(userId);
        query.normalize();
        long total = bookingMapper.countVOByQuery(query);
        List<BookingVO> records = total == 0 ? List.of() : bookingMapper.selectVOByQuery(query);
        return PageResult.of(total, records);
    }

    /**
     * 取消预约：待审批的预约可随时取消；已通过的预约需在开始时间前取消。
     */
    @Transactional
    public void cancel(Long id, Long userId) {
        Booking booking = requireBooking(id);
        if (!booking.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能取消自己的预约");
        }
        if (Constants.BOOKING_PENDING.equals(booking.getStatus())) {
            int rows = bookingMapper.updateStatus(id, Constants.BOOKING_PENDING, Constants.BOOKING_CANCELLED, null);
            if (rows == 0) {
                throw new BusinessException(409, "预约状态已变化，请刷新后重试");
            }
            return;
        }
        if (Constants.BOOKING_APPROVED.equals(booking.getStatus())) {
            if (!LocalDateTime.now().isBefore(booking.getStartTime())) {
                throw new BusinessException("预约已开始，无法取消，请使用后归还设备");
            }
            int rows = bookingMapper.updateStatus(id, Constants.BOOKING_APPROVED, Constants.BOOKING_CANCELLED, null);
            if (rows == 0) {
                throw new BusinessException(409, "预约状态已变化，请刷新后重试");
            }
            return;
        }
        throw new BusinessException("当前预约状态不允许取消");
    }

    /**
     * 归还设备：已通过的预约归还后变为已完成，并释放对应时间段库存。
     */
    @Transactional
    public void returnEquipment(Long id, Long userId) {
        Booking booking = requireBooking(id);
        if (!booking.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能归还自己的预约");
        }
        if (!Constants.BOOKING_APPROVED.equals(booking.getStatus())) {
            throw new BusinessException("只有已通过的预约可以归还");
        }
        int rows = bookingMapper.updateStatus(id, Constants.BOOKING_APPROVED, Constants.BOOKING_COMPLETED, LocalDateTime.now());
        if (rows == 0) {
            throw new BusinessException(409, "预约状态已变化，请刷新后重试");
        }
    }

    private Booking requireBooking(Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw new BusinessException(404, "预约记录不存在");
        }
        return booking;
    }

    private String generateBookingNo(LocalDateTime now) {
        return "BK" + now.format(NO_FORMATTER) + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }
}
