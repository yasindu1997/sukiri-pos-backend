package lk.acpt.sukiri_pos.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lk.acpt.sukiri_pos.repository.OrderSequenceRepository;
import lk.acpt.sukiri_pos.service.OrderNumberService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderNumberServiceImpl implements OrderNumberService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.BASIC_ISO_DATE; // yyyyMMdd

    private final OrderSequenceRepository sequenceRepository;

    /** Runs inside the caller's transaction so the sequence row stays locked until the order is saved. */
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextOrderNumber() {
        LocalDate today = LocalDate.now();
        sequenceRepository.increment(today);
        int number = sequenceRepository.currentNumber(today);
        return String.format("ORD-%s-%04d", today.format(DAY), number);
    }
}
