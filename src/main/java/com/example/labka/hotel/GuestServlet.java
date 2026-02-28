package com.example.labka.hotel;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/guests")
public class GuestServlet extends HttpServlet {
    private final GuestDao guestDao = new GuestDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        List<Guest> guests = guestDao.findAll();
        req.setAttribute("guests", guests);
        if ("edit".equalsIgnoreCase(action)) {
            int id = parseId(req.getParameter("id"));
            req.setAttribute("editGuest", guestDao.findById(id));
        }
        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/guests.jsp");
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String action = req.getParameter("action");
        if ("create".equalsIgnoreCase(action)) {
            Guest guest = new Guest();
            guest.setFullName(req.getParameter("fullName"));
            guest.setPhone(req.getParameter("phone"));
            guest.setPassportNumber(req.getParameter("passportNumber"));
            guest.setNationalId(req.getParameter("nationalId"));
            guestDao.create(guest);
        } else if ("update".equalsIgnoreCase(action)) {
            Guest guest = new Guest();
            guest.setId(parseId(req.getParameter("id")));
            guest.setFullName(req.getParameter("fullName"));
            guest.setPhone(req.getParameter("phone"));
            guest.setPassportNumber(req.getParameter("passportNumber"));
            guest.setNationalId(req.getParameter("nationalId"));
            guestDao.update(guest);
        } else if ("delete".equalsIgnoreCase(action)) {
            int id = parseId(req.getParameter("id"));
            guestDao.delete(id);
        }
        resp.sendRedirect(req.getContextPath() + "/guests");
    }

    private int parseId(String value) {
        return Integer.parseInt(value);
    }
}
