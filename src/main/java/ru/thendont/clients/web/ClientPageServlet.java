package ru.thendont.clients.web;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.thymeleaf.context.Context;
import ru.thendont.clients.model.Client;
import ru.thendont.clients.service.ClientService;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ClientPageServlet extends HttpServlet {

    private final ClientService service;

    public ClientPageServlet(ClientService service) {
        this.service = service;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        ServletContext appContext = getServletContext();
        AtomicInteger totalRequests = (AtomicInteger) appContext.getAttribute("totalRequests");
        if (totalRequests == null) {
            synchronized (appContext) {
                totalRequests = (AtomicInteger) appContext.getAttribute("totalRequests");
                if (totalRequests == null) {
                    totalRequests = new AtomicInteger();
                    appContext.setAttribute("totalRequests", totalRequests);
                }
            }
        }
        int total = totalRequests.incrementAndGet();

        HttpSession session = request.getSession(true);
        Integer sessionCount = (Integer) session.getAttribute("sessionCount");
        sessionCount = sessionCount == null ? 1 : sessionCount + 1;
        session.setAttribute("sessionCount", sessionCount);

        request.setAttribute("requestStartTime", System.currentTimeMillis());

        List<Client> clients = service.findAll();

        Context context = new Context();
        context.setVariable("clients", clients);
        context.setVariable("totalRequests", total);
        context.setVariable("sessionCount", sessionCount);
        context.setVariable("sessionId", session.getId());

        String html = ThymeleafUtil.render("clients", context);

        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().write(html);
    }
}