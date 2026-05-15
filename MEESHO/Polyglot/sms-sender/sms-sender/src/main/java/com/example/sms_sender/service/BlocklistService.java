package com.example.sms_sender.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class BlocklistService {

    private static final Logger logger = LoggerFactory.getLogger(BlocklistService.class);
    private static final String BLOCKLIST_KEY = "blocked:users";
    private final RedisTemplate<String, String> redisTemplate;

    public BlocklistService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void blockUser(String userId) {
        try {
            redisTemplate.opsForSet().add(BLOCKLIST_KEY, userId);
            logger.info("User {} added to blocklist", userId);
        } catch (Exception e) {
            logger.error("Error blocking user {}: {}", userId, e.getMessage());
            throw e;
        }
    }

    public boolean isUserBlocked(String userId) {
        try {
            Boolean isMember = redisTemplate.opsForSet().isMember(BLOCKLIST_KEY, userId);
            return Boolean.TRUE.equals(isMember);
        } catch (Exception e) {
            logger.error("Error checking blocklist for user {}: {}", userId, e.getMessage());
            return false;
        }
    }

    public void unblockUser(String userId) {
        try {
            redisTemplate.opsForSet().remove(BLOCKLIST_KEY, userId);
            logger.info("User {} removed from blocklist", userId);
        } catch (Exception e) {
            logger.error("Error unblocking user {}: {}", userId, e.getMessage());
            throw e;
        }
    }
}