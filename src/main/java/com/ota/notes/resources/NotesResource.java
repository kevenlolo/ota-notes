package com.ota.notes.resources;

import com.ota.notes.dto.request.CreateNoteRequest;
import com.ota.notes.dto.request.UpdateNoteRequest;
import com.ota.notes.dto.response.NoteResponse;
import com.ota.notes.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NotesResource {

    private final NoteService service;

    @PostMapping
    public ResponseEntity<NoteResponse> save(@RequestBody @Valid CreateNoteRequest request) {
        var noteResponse = service.save(request);
        return new ResponseEntity<>(noteResponse, HttpStatus.CREATED);
    }

    @GetMapping
    public List<NoteResponse> getNotes() {
        return service.notes();
    }

    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(@PathVariable String id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> putNote(@PathVariable String id, @RequestBody @Valid UpdateNoteRequest request) {
        var noteResponse = service.update(id, request);
        return new ResponseEntity<>(noteResponse, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
