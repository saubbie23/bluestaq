package com.example.demo.controller;

import com.example.demo.dto.ApiResponse;
import com.example.demo.dto.NoteRequest;
import com.example.demo.dto.NoteResponse;
import com.example.demo.exception.NoteNotFoundException;
import com.example.demo.service.NoteService;
import com.example.demo.web.GlobalExceptionHandler;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class NoteControllerTest {

    private NoteService service;
    private NoteController controller;
    private final NoteRequest request = new NoteRequest("T", "C");
    private final NoteResponse response = new NoteResponse(1L, "u1", "T", "C", Instant.EPOCH, Instant.EPOCH);

    @Before
    public void setUp() {
        service = Mockito.mock(NoteService.class);
        controller = new NoteController(service);
    }

    private void assertSuccess(ResponseEntity<ApiResponse> r, String endPoint, Object content) {
        assertEquals(HttpStatus.OK, r.getStatusCode());
        ApiResponse b = r.getBody();
        assertEquals("200", b.getCode());
        assertEquals(endPoint, b.getEndPoint());
        assertEquals(content, b.getContent());
        assertNull(b.getErrorContent());
    }

    private void assertFailure(ResponseEntity<ApiResponse> r, String endPoint, String message) {
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, r.getStatusCode());
        ApiResponse b = r.getBody();
        assertEquals("500", b.getCode());
        assertEquals(endPoint, b.getEndPoint());
        assertNull(b.getContent());
        assertEquals(message, b.getErrorContent());
    }

    @Test
    public void createSuccess() {
        when(service.create("u1", request)).thenReturn(response);
        assertSuccess(controller.create("u1", request), "users/u1/Note/create", response);
    }

    @Test
    public void createFailure() {
        when(service.create("u1", request)).thenThrow(new RuntimeException("boom"));
        assertFailure(controller.create("u1", request), "users/u1/Note/create", "boom");
    }

    @Test
    public void getSuccess() {
        when(service.get("u1", 1L)).thenReturn(response);
        assertSuccess(controller.get("u1", 1L), "users/u1/Note/1", response);
    }

    @Test
    public void getFailureNotFound() {
        when(service.get("u1", 1L)).thenThrow(new NoteNotFoundException());
        assertFailure(controller.get("u1", 1L), "users/u1/Note/1", "Note not found");
    }

    @Test
    public void listAllSuccess() {
        List<NoteResponse> list = List.of(response);
        when(service.listAll("u1")).thenReturn(list);
        assertSuccess(controller.listAll("u1"), "users/u1/all", list);
    }

    @Test
    public void listAllFailure() {
        when(service.listAll("u1")).thenThrow(new RuntimeException("db down"));
        assertFailure(controller.listAll("u1"), "users/u1/all", "db down");
    }

    @Test
    public void updateSuccess() {
        when(service.update("u1", 1L, request)).thenReturn(response);
        assertSuccess(controller.update("u1", 1L, request), "users/u1/1", response);
    }

    @Test
    public void updateFailure() {
        when(service.update("u1", 1L, request)).thenThrow(new NoteNotFoundException());
        assertFailure(controller.update("u1", 1L, request), "users/u1/1", "Note not found");
    }

    @Test
    public void deleteSuccess() {
        assertSuccess(controller.delete("u1", 1L), "users/u1/1", null);
        verify(service).delete("u1", 1L);
    }

    @Test
    public void deleteFailure() {
        doThrow(new NoteNotFoundException()).when(service).delete("u1", 1L);
        assertFailure(controller.delete("u1", 1L), "users/u1/1", "Note not found");
    }

    @Test
    public void httpLevelServiceFailureReturns500AndMalformedBodyReturns400() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler()).build();
        when(service.get("u1", 1L)).thenThrow(new RuntimeException("boom"));

        mvc.perform(get("/api/users/u1/Note/1")).andExpect(status().isInternalServerError());
        mvc.perform(post("/api/users/u1/Note").contentType(MediaType.APPLICATION_JSON).content("{bad"))
                .andExpect(status().isBadRequest());
        assertTrue(true);
    }
}
