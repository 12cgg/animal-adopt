package org.example.animaladopt.controller;

import org.example.animaladopt.pojo.Pet;
import org.example.animaladopt.pojo.PetDetails;
import org.example.animaladopt.service.PetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pets")
public class PetController {

    @Autowired
    private PetService petService;

    @GetMapping
    public ResponseEntity<List<Pet>> listPets(
            @RequestParam(required = false) Integer typeId,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) Boolean adoptedStatus
    ) {
        Map<String, Object> filters = new HashMap<>();
        filters.put("typeId", typeId);
        filters.put("minAge", minAge);
        filters.put("maxAge", maxAge);
        filters.put("gender", gender);
        filters.put("name", name);
        filters.put("breed", breed);
        filters.put("adoptedStatus", adoptedStatus);
        List<Pet> list = petService.findByFilters(filters);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDetails> getPet(@PathVariable Long id) {
        PetDetails details = petService.getPetDetails(id);
        if (details == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(details);
    }
}

