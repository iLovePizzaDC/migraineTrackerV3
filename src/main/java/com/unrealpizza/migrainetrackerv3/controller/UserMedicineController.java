package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
import com.unrealpizza.migrainetrackerv3.service.impl.UserMedicineService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserMedicineController {
    private final UserMedicineService userMedicineService;
    private final SessionService sessionService;

    public UserMedicineController(UserMedicineService userMedicineService, SessionService sessionService) {
        this.userMedicineService = userMedicineService;
        this.sessionService = sessionService;
    }

    @GetMapping("UserMedicine")
    public ResponseEntity<List<MedicineVo>> getUserMedicine(@CookieValue(value = "MT_session", required = false) String sessionId) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        SessionService.SessionData session = sessionService.get(sessionId);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(userMedicineService.collectMedicine(session.googleUserId()));
    }

    @PostMapping("UserMedicine")
    public ResponseEntity<String> postUserMedicine(@CookieValue(value = "MT_session", required = false) String sessionId,
                                                   @RequestParam String name,
                                                   @RequestParam String abbreviation,
                                                   @RequestParam String type) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        SessionService.SessionData session = sessionService.get(sessionId);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        boolean isMedicineInserted = userMedicineService.insertMedicine(name, abbreviation, type, session.googleUserId());

        if(isMedicineInserted) {

            return ResponseEntity.status(HttpStatus.CREATED).body("Medicine inserted successfully");
        } else {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Medicine with abbreviation already exists");
        }
    }

    @DeleteMapping("UserMedicine")
    public ResponseEntity<Object> deleteUserMedicine(@CookieValue(value = "MT_session", required = false) String sessionId,
                                                     @RequestParam String abbreviation){

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        SessionService.SessionData session = sessionService.get(sessionId);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        userMedicineService.deleteMedicine(abbreviation, session.googleUserId());

        return ResponseEntity.status(HttpStatus.OK).build();

    }
}
