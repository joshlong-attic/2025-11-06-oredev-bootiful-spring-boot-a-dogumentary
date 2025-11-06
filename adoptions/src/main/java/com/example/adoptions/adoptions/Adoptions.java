package com.example.adoptions.adoptions;

import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.annotation.Id;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

class Adoptions {
}

// look mom, no Lombok
record Dog(@Id int id, String name, String description, String owner) {
}

interface DogRepository extends ListCrudRepository<@NonNull Dog, @NonNull Integer> {
}

@Service
@Transactional
class AdoptionService {

    private final DogRepository dogRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    AdoptionService(DogRepository dogRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.dogRepository = dogRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    void adopt(int dogId, String owner) {
        this.dogRepository.findById(dogId).ifPresent(dog -> {
            var updated = this.dogRepository.save(
                    new Dog(dog.id(), dog.name(), dog.description(), owner));
            IO.println("adopted " + updated);
            this.applicationEventPublisher.publishEvent(
                    new DogAdoptedEvent(dogId));
        });
    }
}

@Controller
@ResponseBody
class AdoptionsController {

    private final AdoptionService adoptionService;

    AdoptionsController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    @PostMapping("/dogs/{dogId}/adoptions")
    void adopt(@PathVariable int dogId, @RequestParam String owner) {
        this.adoptionService.adopt(dogId, owner);
    }
}