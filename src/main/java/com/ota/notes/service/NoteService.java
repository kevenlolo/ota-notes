package com.ota.notes.service;

import com.ota.notes.dto.request.CreateNoteRequest;
import com.ota.notes.dto.request.UpdateNoteRequest;
import com.ota.notes.dto.response.NoteResponse;
import com.ota.notes.entity.Note;
import com.ota.notes.exception.DuplicateTitleExcpetion;
import com.ota.notes.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NoteService {

    private static final Map<UUID, Note> CACHED_NOTES = new ConcurrentHashMap<>();

    public NoteResponse save(CreateNoteRequest request) {
        var note = Note.builder()
                .id(UUID.randomUUID())
                .title(request.getTitle())
                .content(request.getContent())
                .build();
        validateTitle(null, request.getTitle());
        CACHED_NOTES.put(note.getId(), note);
        return new NoteResponse(note);
    }

    public NoteResponse update(String noteId, UpdateNoteRequest request) {
        var dbNote = findNoteById(noteId);
        var newNote = Note.builder()
                .id(UUID.fromString(noteId))
                .title(request.getTitle())
                .content(request.getContent())
                .build();
        validateTitle(dbNote.getId(), request.getTitle());
        CACHED_NOTES.replace(dbNote.getId(), newNote);
        return new NoteResponse(newNote);
    }

    public void delete(String noteId) {
        var note = findNoteById(noteId);
        CACHED_NOTES.remove(note.getId());
    }

    public List<NoteResponse> notes(){
        return CACHED_NOTES.entrySet()
                .stream()
                .map(entry -> new NoteResponse(entry.getValue()))
                .toList();
    }

    public NoteResponse findById(String noteId) {
        var note = findNoteById(noteId);
        return new NoteResponse(note);
    }

    private Note findNoteById(String noteId) {
        var note = CACHED_NOTES.get(UUID.fromString(noteId));
        if(note == null){
            throw new ResourceNotFoundException("Note not found");
        }
        return note;
    }



    private void validateTitle(UUID id, String title){
        Optional<Note> foundNote;
        if(id == null) {
            foundNote = CACHED_NOTES.entrySet().stream()
                    .filter(entry -> entry
                            .getValue()
                            .getTitle()
                            .equals(title))
                    .map(Map.Entry::getValue)
                    .findFirst();
        } else {
            foundNote = CACHED_NOTES.entrySet().stream()
                   .filter(entry -> entry
                           .getValue()
                           .getTitle()
                           .equals(title) && !entry.getKey().equals(id))
                   .map(Map.Entry::getValue)
                   .findFirst();
        }
        if(foundNote.isPresent()){
            throw new DuplicateTitleExcpetion("Title already exist");
        }
    }
}
