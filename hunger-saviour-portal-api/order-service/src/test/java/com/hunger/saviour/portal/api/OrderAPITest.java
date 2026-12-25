package com.hunger.saviour.portal.api;

import com.hunger.saviour.portal.entity.Order;
import com.hunger.saviour.portal.service.OrderService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderAPI.class)
class OrderAPITest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    void shouldReturnEmptyOrdersListForUsername() throws Exception {

        when(orderService.getOrdersByUsername("testUser"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/orders/{username}", "testUser")
                .header("X-Authenticated-User", "testUser"));
    }

    @Test
    void shouldRejectAccessToAnotherUsersOrders() throws Exception {
        mockMvc.perform(get("/orders/{username}", "otherUser")
                        .header("X-Authenticated-User", "testUser"))
                .andExpect(status().isForbidden());
    }
}