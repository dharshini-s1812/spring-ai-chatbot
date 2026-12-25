
package com.ai_chatbot.controller;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;

import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/firebase")
public class FirestoreTestController {

    private final Firestore firestore;

    public FirestoreTestController(Firestore firestore) {
        this.firestore = firestore;
    }

    @GetMapping("/test")
    public Map<String, Object> testFirestore()
            throws ExecutionException, InterruptedException {

        DocumentReference document = firestore
                .collection("connection_tests")
                .document("test");

        document.set(Map.of(
                "message", "Firebase connected successfully!",
                "status", "working"
        )).get();

        DocumentSnapshot snapshot = document.get().get();

        return snapshot.getData();
    }
}
