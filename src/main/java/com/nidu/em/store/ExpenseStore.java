package com.nidu.em.store;

import com.nidu.em.model.Expense;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class ExpenseStore {

    private final ConcurrentHashMap<String, Expense> store = new ConcurrentHashMap<>();

    public Expense save(Expense expense) {
        store.put(expense.getId(), expense);
        return expense;
    }

    public Optional<Expense> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Expense> findByUserId(String userId) {
        return store.values().stream()
                .filter(e -> e.getUserId().equals(userId))
                .sorted(Comparator.comparing(Expense::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public boolean deleteById(String id) {
        return store.remove(id) != null;
    }
}
