package com.example.sms_sender.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BlocklistServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private SetOperations<String, String> setOperations;

    private BlocklistService blocklistService;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForSet()).thenReturn(setOperations);
        blocklistService = new BlocklistService(redisTemplate);
    }

    @Test
    void testBlockUser() {
        String userId = "user123";

        blocklistService.blockUser(userId);

        verify(setOperations).add("blocked:users", userId);
    }

    @Test
    void testIsUserBlocked_WhenBlocked() {
        String userId = "user123";
        when(setOperations.isMember("blocked:users", userId)).thenReturn(true);

        boolean result = blocklistService.isUserBlocked(userId);

        assertTrue(result);
        verify(setOperations).isMember("blocked:users", userId);
    }

    @Test
    void testIsUserBlocked_WhenNotBlocked() {
        String userId = "user123";
        when(setOperations.isMember("blocked:users", userId)).thenReturn(false);

        boolean result = blocklistService.isUserBlocked(userId);

        assertFalse(result);
    }

    @Test
    void testIsUserBlocked_WhenRedisThrowsException() {
        String userId = "user123";
        when(setOperations.isMember("blocked:users", userId))
            .thenThrow(new RuntimeException("Redis connection failed"));

        boolean result = blocklistService.isUserBlocked(userId);

        assertFalse(result);
    }

    @Test
    void testUnblockUser() {
        String userId = "user123";

        blocklistService.unblockUser(userId);

        verify(setOperations).remove("blocked:users", userId);
    }
}