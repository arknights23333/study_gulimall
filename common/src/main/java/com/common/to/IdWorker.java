package com.common.to;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 基于 Snowflake 算法思想的订单号生成器
 * 组成：时间戳(41位) + 机器标识(6位) + 序列号(6位)
 */
public class IdWorker {
    private final long twepoch = 1609459200000L; // 2021-01-01
    private final long workerIdBits = 6L;
    private final long sequenceBits = 6L;

    private final long maxWorkerId = ~(-1L << workerIdBits);
    private final long workerIdShift = sequenceBits;
    private final long timestampLeftShift = workerIdBits + sequenceBits;
    private final long sequenceMask = ~(-1L << sequenceBits);

    private final long workerId;
    private final AtomicLong sequence = new AtomicLong(0);
    private long lastTimestamp = -1L;

    public IdWorker(long workerId) {
        if (workerId > maxWorkerId || workerId < 0) {
            throw new IllegalArgumentException("workerId 超出范围: 0-" + maxWorkerId);
        }
        this.workerId = workerId;
    }

    /**
     * 生成下一个 ID（订单号）
     */
    public synchronized long nextId() {
        long timestamp = timeGen();
        if (timestamp < lastTimestamp) {
            throw new RuntimeException("时钟回拨，不允许生成 ID");
        }
        if (timestamp == lastTimestamp) {
            long seq = (sequence.incrementAndGet()) & sequenceMask;
            if (seq == 0) {
                timestamp = tilNextMillis(lastTimestamp);
            }
        } else {
            sequence.set(0);
        }
        lastTimestamp = timestamp;
        return ((timestamp - twepoch) << timestampLeftShift)
                | (workerId << workerIdShift)
                | sequence.get();
    }

    /**
     * 生成字符串形式的订单号
     */
    public String getTimeId() {
        return String.valueOf(nextId());
    }

    private long tilNextMillis(long lastTimestamp) {
        long timestamp = timeGen();
        while (timestamp <= lastTimestamp) {
            timestamp = timeGen();
        }
        return timestamp;
    }

    private long timeGen() {
        return System.currentTimeMillis();
    }
}
