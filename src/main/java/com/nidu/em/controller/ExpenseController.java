package com.nidu.em.controller;

import com.nidu.em.dto.ExpenseRequest;
import com.nidu.em.model.Expense;
import com.nidu.em.store.ExpenseStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired private ExpenseStore expenseStore;

    @GetMapping
    public ResponseEntity<List<Expense>> getAll(Authentication auth) {
        String userId = auth.getName();
        return ResponseEntity.ok(expenseStore.findByUserId(userId));
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody ExpenseRequest req, Authentication auth) {

        String error = validate(req);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }

        String userId = auth.getName();
        LocalDateTime now = LocalDateTime.now();

        Expense expense = new Expense(
                UUID.randomUUID().toString(),
                userId,
                req.getCategory().trim(),
                req.getAmount(),
                req.getComments(),
                now,
                now
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(expenseStore.save(expense));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id,
                                    @RequestBody ExpenseRequest req,
                                    Authentication auth) {

        String error = validate(req);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("error", error));
        }

        Optional<Expense> existing = expenseStore.findById(id);

        if (existing.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Expense not found."));
        }

        Expense expense = existing.get();

        if (!expense.getUserId().equals(auth.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied."));
        }

        expense.setCategory(req.getCategory().trim());
        expense.setAmount(req.getAmount());
        expense.setComments(req.getComments());
        expense.setUpdatedAt(LocalDateTime.now());

        return ResponseEntity.ok(expenseStore.save(expense));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id, Authentication auth) {

        Optional<Expense> existing = expenseStore.findById(id);

        if (existing.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Expense not found."));
        }

        if (!existing.get().getUserId().equals(auth.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied."));
        }

        expenseStore.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Expense deleted successfully."));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, BigDecimal>> summary(Authentication auth) {
        String userId = auth.getName();

        Map<String, BigDecimal> summary = new LinkedHashMap<>();

        expenseStore.findByUserId(userId).forEach(e -> {
            String cat = e.getCategory();
            summary.merge(cat, e.getAmount(), BigDecimal::add);
        });

        return ResponseEntity.ok(summary);
    }

    private String validate(ExpenseRequest req) {
        if (req.getCategory() == null || req.getCategory().isBlank()) {
            return "Category is required.";
        }
        if (req.getAmount() == null || req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return "Amount must be greater than zero.";
        }
        return null;
    }
}
