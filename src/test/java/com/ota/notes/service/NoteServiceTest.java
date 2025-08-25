package com.ota.notes.service;

import com.ota.notes.dto.request.CreateNoteRequest;
import com.ota.notes.dto.request.UpdateNoteRequest;
import com.ota.notes.dto.response.NoteResponse;
import com.ota.notes.exception.DuplicateTitleExcpetion;
import com.ota.notes.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class NoteServiceTest {

    @InjectMocks
    private NoteService service;

    @Test
    void save_shouldCreateNote_andReturnResponse() {
        var request = new CreateNoteRequest("Title A", "Content A");

        NoteResponse response = service.save(request);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Title A", response.getTitle());
        assertEquals("Content A", response.getContent());

        List<NoteResponse> all = service.notes();
        assertTrue(all.stream().anyMatch(n -> n.getId().equals(response.getId())));
    }

    @Test
    void save_shouldThrow_whenDuplicateTitle() {
        var request1 = new CreateNoteRequest("Duplicate", "First");
        var request2 = new CreateNoteRequest("Duplicate", "Second");

        service.save(request1);
        assertThrows(DuplicateTitleExcpetion.class, () -> service.save(request2));
    }

    @Test
    void findById_shouldReturnNote_whenExists() {
        var created = service.save(new CreateNoteRequest("Find Me", "Some Content"));

        var found = service.findById(created.getId().toString());

        assertEquals(created.getId(), found.getId());
        assertEquals("Find Me", found.getTitle());
        assertEquals("Some Content", found.getContent());
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> service.findById("00000000-0000-0000-0000-000000000000"));
    }

    @Test
    void update_shouldModifyNote_whenValid() {
        var created = service.save(new CreateNoteRequest("Old", "Old Content"));

        var updated = service.update(created.getId().toString(), new UpdateNoteRequest("New", "New Content"));

        assertEquals(created.getId(), updated.getId());
        assertEquals("New", updated.getTitle());
        assertEquals("New Content", updated.getContent());

        var fromList = service.notes().stream()
                .filter(n -> n.getId().equals(created.getId()))
                .findFirst()
                .orElseThrow();
        assertEquals("New", fromList.getTitle());
        assertEquals("New Content", fromList.getContent());
    }

    @Test
    void update_shouldThrow_whenNoteNotFound() {
        assertThrows(ResourceNotFoundException.class,
                () -> service.update(UUID.randomUUID().toString(),
                        new UpdateNoteRequest("Note 1", "Note 1 Content")));
    }

    @Test
    void update_shouldThrow_whenDuplicateTitleOnAnotherNote() {
        var a = service.save(new CreateNoteRequest("Title1", "A"));
        var b = service.save(new CreateNoteRequest("Title2", "B"));

        assertThrows(DuplicateTitleExcpetion.class,
                () -> service.update(b.getId().toString(), new UpdateNoteRequest("Title1", "B updated")));
    }

    @Test
    void update_shouldAllowSameTitle_whenUpdatingSameNote() {
        var a = service.save(new CreateNoteRequest("SameTitle", "A"));

        var updated = service.update(a.getId().toString(), new UpdateNoteRequest("SameTitle", "A updated"));
        assertEquals(a.getId(), updated.getId());
        assertEquals("SameTitle", updated.getTitle());
        assertEquals("A updated", updated.getContent());
    }

    @Test
    void delete_shouldRemoveNote() {
        var created = service.save(new CreateNoteRequest("ToDelete", "C"));
        service.delete(created.getId().toString());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(created.getId().toString()));
    }

    @Test
    void notes_shouldReturnAllNotes() {
        var n1 = service.save(new CreateNoteRequest("N1", "C1"));
        var n2 = service.save(new CreateNoteRequest("N2", "C2"));

        var all = service.notes();

        assertTrue(all.stream().anyMatch(n -> n.getId().equals(n1.getId())));
        assertTrue(all.stream().anyMatch(n -> n.getId().equals(n2.getId())));
        assertTrue(all.size() >= 2);
    }
}