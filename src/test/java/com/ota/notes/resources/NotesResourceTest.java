package com.ota.notes.resources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ota.notes.dto.request.CreateNoteRequest;
import com.ota.notes.dto.request.UpdateNoteRequest;
import com.ota.notes.dto.response.NoteResponse;
import com.ota.notes.entity.Note;
import com.ota.notes.service.NoteService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(NotesResource.class)
public class NotesResourceTest {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NoteService service;

    @Test
    public void test_getAllNotes() throws Exception {
        when(service.notes())
                .thenReturn(List.of(
                        new NoteResponse(new Note(UUID.randomUUID(), "1", "Note 1")),
                                new NoteResponse(new Note(UUID.randomUUID(), "2", "Note 2"))));
        this.mockMvc.perform(get("/notes")
                        .accept(MediaType.parseMediaType("application/json")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].title").exists())
                .andExpect(jsonPath("$[0].content").exists());
    }

    @Test
    public void test_getNote_byId() throws Exception {
        var id = UUID.randomUUID();
        when(service.findById(id.toString()))
                .thenReturn(new NoteResponse(new Note(id, "1", "Note 1")));
        this.mockMvc.perform(get("/notes/" + id)
                        .accept(MediaType.parseMediaType("application/json")))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.content").exists());
    }

    @Test
    public void test_deleteNote() throws Exception {
        this.mockMvc.perform(delete("/notes/" + UUID.randomUUID())
                        .accept(MediaType.parseMediaType("application/json")))
                .andExpect(status().isNoContent());
    }

    @Test
    public void test_saveNote() throws Exception {
        when(service.save(any(CreateNoteRequest.class)))
                .thenReturn(new NoteResponse(new Note(UUID.randomUUID(), "note test", "Note test content")));
        this.mockMvc.perform(post("/notes")
                        .content(OBJECT_MAPPER.writeValueAsString(
                                new CreateNoteRequest("note test", "Note test content")))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.content").exists());
    }

    @Test
    public void test_updateNote() throws Exception {
        var id = UUID.randomUUID();
        when(service.update(any(String.class), any(UpdateNoteRequest.class)))
                .thenReturn(new NoteResponse(new Note(id, "note test", "Note test content")));
        this.mockMvc.perform(put("/notes/" + id)
                        .content(OBJECT_MAPPER.writeValueAsString(
                                new CreateNoteRequest("note test", "Note test content")))
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .accept(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.content").exists());
    }
}
