package ru.thendont.clients.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.thendont.clients.model.Client;
import ru.thendont.clients.service.ClientService;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ClientApiServlet extends HttpServlet {

    private final ClientService service;

    private final ObjectMapper mapper = JsonUtil.mapper();

    public ClientApiServlet(ClientService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pathInfo = request.getPathInfo();

        if ("/analyze".equals(pathInfo)) {
            List<Client> clients = service.analyzeClients();
            writeJson(response, HttpServletResponse.SC_OK, clients);
            return;
        }

        if (pathInfo == null || pathInfo.equals("/")) {
            List<Client> clients = service.findAll();
            writeJson(response, HttpServletResponse.SC_OK, clients);
            return;
        }

        Long id = parseId(pathInfo);
        if (id == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid id");
            return;
        }

        Optional<Client> client = service.findById(id);
        if (client.isEmpty()) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND, "Client not found");
            return;
        }

        writeJson(response, HttpServletResponse.SC_OK, client.get());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Client incoming;

        try {
            incoming = mapper.readValue(request.getInputStream(), Client.class);
        } catch (IOException e) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON");
            return;
        }
        if (incoming.getName() == null || incoming.getName().isBlank()) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "name is required");
            return;
        }

        Client created = service.create(incoming);
        writeJson(response, HttpServletResponse.SC_CREATED, created);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String pathInfo = request.getPathInfo();
        Long id = parseId(pathInfo);

        if (id == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid id");
            return;
        }

        Client incoming;

        try {
            incoming = mapper.readValue(request.getInputStream(), Client.class);
        } catch (IOException e) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON");
            return;
        }

        Optional<Client> updated = service.update(id, incoming);
        if (updated.isEmpty()) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND, "Client not found");
            return;
        }

        writeJson(response, HttpServletResponse.SC_OK, updated.get());
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        if (id == null) {
            writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid id");
            return;
        }

        boolean deleted = service.delete(id);
        if (!deleted) {
            writeError(response, HttpServletResponse.SC_NOT_FOUND, "Client not found");
            return;
        }

        response.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }

    private Long parseId(String pathInfo) {
        if (pathInfo == null || pathInfo.length() <= 1)
            return null;

        try {
            return Long.parseLong(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void writeJson(HttpServletResponse response, int status, Object body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(response.getOutputStream(), body);
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        mapper.writeValue(response.getOutputStream(), java.util.Map.of("error", message));
    }
}