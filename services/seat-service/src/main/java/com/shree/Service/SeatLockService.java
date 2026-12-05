package com.shree.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * The actual concurrency guard for seat selection. Redis's SETNX
 * (via opsForValue().setIfAbsent) is atomic even across multiple
 * seat-service instances behind a load balancer - that atomicity, not any
 * in-JVM synchronization, is what stops two customers from both locking
 * the same seat.
 */
@Service
@RequiredArgsConstructor
public class SeatLockService {

    private final StringRedisTemplate redisTemplate;
    private final RedisScript<Long> compareAndDeleteScript;

    @Value("${skybook.seat-lock.ttl-seconds:600}")
    private long ttlSeconds;

    private String lockKey(Long flightId, String seatNumber) {
        return "seat_lock:" + flightId + ":" + seatNumber;
    }

    /**
     * All-or-nothing: if any requested seat is already locked by someone
     * else, every lock acquired earlier in this same call is rolled back
     * and an exception is thrown.
     */
    public void lockSeats(Long flightId, List<String> seatNumbers, String lockOwnerToken) throws Exception {
        List<String> acquired = new ArrayList<>();

        for (String seatNumber : seatNumbers) {
            String key = lockKey(flightId, seatNumber);
            Boolean success = redisTemplate.opsForValue()
                    .setIfAbsent(key, lockOwnerToken, Duration.ofSeconds(ttlSeconds));

            if (Boolean.TRUE.equals(success)) {
                acquired.add(seatNumber);
            } else {
                releaseAll(flightId, acquired, lockOwnerToken);
                throw new Exception("Seat " + seatNumber + " is already locked by another user");
            }
        }
    }

    public void unlockSeats(Long flightId, List<String> seatNumbers, String lockOwnerToken) {
        releaseAll(flightId, seatNumbers, lockOwnerToken);
    }

    private void releaseAll(Long flightId, List<String> seatNumbers, String lockOwnerToken) {
        for (String seatNumber : seatNumbers) {
            redisTemplate.execute(compareAndDeleteScript, List.of(lockKey(flightId, seatNumber)), lockOwnerToken);
        }
    }

    public boolean isLocked(Long flightId, String seatNumber) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(lockKey(flightId, seatNumber)));
    }

    /** Verifies the given owner still holds every listed seat's lock -
     * booking-service calls this right before confirming a reservation, in
     * case the lock expired mid-payment. */
    public boolean ownsAll(Long flightId, List<String> seatNumbers, String lockOwnerToken) {
        for (String seatNumber : seatNumbers) {
            String value = redisTemplate.opsForValue().get(lockKey(flightId, seatNumber));
            if (!lockOwnerToken.equals(value)) {
                return false;
            }
        }
        return true;
    }
}
