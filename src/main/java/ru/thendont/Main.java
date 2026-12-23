package ru.thendont;

import org.eclipse.jetty.ee11.servlet.ServletContextHandler;
import org.eclipse.jetty.ee11.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;

import java.util.EnumSet;

import jakarta.servlet.DispatcherType;

import ru.thendont.clients.dao.InMemoryClientDao;
import ru.thendont.clients.service.ClientService;
import ru.thendont.clients.service.ClientServiceImpl;
import ru.thendont.clients.web.ClientApiServlet;
import ru.thendont.clients.web.ClientPageServlet;
import ru.thendont.clients.web.HelloServlet;
import ru.thendont.clients.web.LoggingFilter;

public class Main {

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        Server server = new Server(port);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");

        ClientService clientService = new ClientServiceImpl(new InMemoryClientDao());

        context.addServlet(new ServletHolder(new HelloServlet()), "/hello");
        context.addServlet(new ServletHolder(new ClientPageServlet(clientService)), "/clients");
        context.addServlet(new ServletHolder(new ClientApiServlet(clientService)), "/api/clients/*");

        context.addFilter(LoggingFilter.class, "/*", EnumSet.of(DispatcherType.REQUEST));

        context.setAttribute("totalRequests", new java.util.concurrent.atomic.AtomicInteger());

        server.setHandler(context);
        server.start();

        System.out.println("Server started: http://localhost:" + port + "/clients");
        System.out.println("REST API:        http://localhost:" + port + "/api/clients");
        System.out.println("Analyze:         http://localhost:" + port + "/api/clients/analyze");

        server.join();
    }
}