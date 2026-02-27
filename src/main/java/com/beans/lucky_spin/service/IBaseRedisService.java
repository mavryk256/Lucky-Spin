package com.beans.lucky_spin.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IBaseRedisService {


    void set(String key, String value);

    /** Lưu key-value kèm TTL (giây) */
    void set(String key, Object value, long ttlInSeconds);

    void setTimeToLive(String key, long timeoutInDays);

    Object get(String key);


    void hashSet(String key, String field, Object value);

    boolean hashExists(String key, String field);

    Map<String, Object> getField(String key);

    Object hashGet(String key, String field);

    List<Object> hashGetByFieldPrefix(String key, String fieldPrefix);

    Set<String> getFieldPrefixes(String key);


    /** Tăng score của member lên delta (tạo mới nếu chưa có) */
    void sortedSetIncrementScore(String key, String member, double delta);

    /** Lấy top N member có score cao nhất kèm score, thứ tự giảm dần */
    List<org.springframework.data.redis.core.ZSetOperations.TypedTuple<Object>> sortedSetTopN(String key, int n);

    /** Lấy score hiện tại của member */
    Double sortedSetGetScore(String key, String member);


    void delete(String key);

    void delete(String key, String field);

    void delete(String key, List<String> fields);
}