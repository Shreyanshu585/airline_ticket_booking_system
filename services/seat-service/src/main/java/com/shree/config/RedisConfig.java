package com.shree.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;

@Configuration
public class RedisConfig {

    /**
     * Atomically checks the value at a seat_lock key equals the caller's
     * own lock token before deleting it. Doing this as one Lua script
     * (instead of GET-then-DELETE from Java) closes the race where the
     * lock could expire and be re-acquired by someone else in the gap
     * between the check and the delete.
     */
    @Bean
    public RedisScript<Long> compareAndDeleteScript() {
        String script =
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                "  return redis.call('del', KEYS[1]) " +
                "else " +
                "  return 0 " +
                "end";
        return new DefaultRedisScript<>(script, Long.class);
    }
}
