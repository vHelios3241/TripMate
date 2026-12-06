package com.tripmate;

import com.tripmate.entity.User;
import com.tripmate.mapper.UserMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    private static Long testUserId;

    @Test
    @Order(1)
    void testInsert() {
        User user = new User();
        user.setUsername("test_user_crud");
        user.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy");
        user.setCreatedAt(java.time.LocalDateTime.parse("2026-12-02T12:00:00"));

        int rows = userMapper.insert(user);

        assertEquals(1, rows, "insert should affect exactly one row");
        assertNotNull(user.getId(), "MyBatis-Plus should populate the auto-generated id");
        testUserId = user.getId();
        System.out.println("INSERT OK, generated id = " + testUserId);
    }

    @Test
    @Order(2)
    void testSelectById() {
        assertNotNull(testUserId, "testInsert must run first to produce an id");

        User found = userMapper.selectById(testUserId);

        assertNotNull(found, "selectById should return the inserted entity");
        assertEquals("test_user_crud", found.getUsername());
        System.out.println("SELECT OK, found user = " + found);
    }

    @Test
    @Order(3)
    void testUpdateById() {
        assertNotNull(testUserId, "testInsert must run first to produce an id");

        User update = new User();
        update.setId(testUserId);
        update.setUsername("test_user_updated");
        update.setPassword("$2a$10$UpdatedHashPlaceholderValueHere123456");

        int rows = userMapper.updateById(update);

        assertEquals(1, rows, "updateById should affect exactly one row");

        User after = userMapper.selectById(testUserId);
        assertNotNull(after);
        assertEquals("test_user_updated", after.getUsername());
        System.out.println("UPDATE OK, row id = " + testUserId);
    }

    @Test
    @Order(4)
    void testDeleteById() {
        assertNotNull(testUserId, "testInsert must run first to produce an id");

        int rows = userMapper.deleteById(testUserId);

        assertEquals(1, rows, "deleteById should affect exactly one row");

        User after = userMapper.selectById(testUserId);
        assertNull(after, "selectById after delete should return null");
        System.out.println("DELETE OK, row id = " + testUserId);
    }
}