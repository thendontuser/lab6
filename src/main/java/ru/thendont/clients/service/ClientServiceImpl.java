package ru.thendont.clients.service;

import ru.thendont.clients.dao.ClientDao;
import ru.thendont.clients.model.Client;

import java.util.List;
import java.util.Optional;

public class ClientServiceImpl implements ClientService {

    private final ClientDao dao;

    public ClientServiceImpl(ClientDao dao) {
        this.dao = dao;
    }

    @Override
    public List<Client> findAll() {
        return dao.findAll();
    }

    @Override
    public Optional<Client> findById(Long id) {
        return dao.findById(id);
    }

    @Override
    public Client create(Client client) {
        if (client == null)
            throw new IllegalArgumentException("client must not be null");

        client.setId(null);
        return dao.save(client);
    }

    @Override
    public Optional<Client> update(Long id, Client client) {
        if (id == null || client == null)
            return Optional.empty();

        Optional<Client> existing = dao.findById(id);
        if (existing.isEmpty())
            return Optional.empty();

        client.setId(id);
        return Optional.of(dao.save(client));
    }

    @Override
    public boolean delete(Long id) {
        return dao.deleteById(id);
    }

    @Override
    public List<Client> analyzeClients() {
        long start = System.currentTimeMillis();
        System.out.printf("[analyze] start thread=%s time=%d%n", Thread.currentThread().getName(), start);

        try {
            Thread.sleep(2000); // имитация аналитической обработки
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf("[analyze] interrupted thread=%s%n", Thread.currentThread().getName());
            return List.of();
        }

        long end = System.currentTimeMillis();
        System.out.printf("[analyze] end   thread=%s time=%d duration=%d ms%n", Thread.currentThread().getName(), end, end - start);
        return dao.findAll();
    }
}