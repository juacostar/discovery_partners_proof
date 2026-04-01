package com.example.demo.repository;

import com.example.demo.model.Item;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ItemRepository {

    private final ConcurrentHashMap<UUID, Item> store = new ConcurrentHashMap<>();

    public Item save(Item item) {
        store.put(item.getId(), item);
        return item;
    }

    public List<Item> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }
}
