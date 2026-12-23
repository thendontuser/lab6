package ru.thendont.clients.dao;

import ru.thendont.clients.model.Client;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryClientDao implements ClientDao {

    private final ConcurrentHashMap<Long, Client> store = new ConcurrentHashMap<>();

    private final AtomicLong sequence = new AtomicLong(0);

    public InMemoryClientDao() {
        save(new Client(null, "Иван Петров", "ivan@example.com"));
        save(new Client(null, "Анна Смирнова", "anna@example.com"));
        save(new Client(null, "Сергей Кузнецов", "sergey@example.com"));
    }

    @Override
    public List<Client> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public Optional<Client> findById(Long id) {
        if (id == null)
            return Optional.empty();
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Client save(Client client) {
        if (client == null)
            throw new IllegalArgumentException("client must not be null");

        if (client.getId() == null) {
            long id = sequence.incrementAndGet();
            client.setId(id);
            store.put(id, client);
            return client;
        }

        if (store.containsKey(client.getId())) {
            store.put(client.getId(), client);
            return client;
        }

        store.put(client.getId(), client);
        sequence.accumulateAndGet(client.getId(), Math::max);
        return client;
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null)
            return false;
        return store.remove(id) != null;
    }
}