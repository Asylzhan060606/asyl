package com.example.labka.hotel;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/rooms")
public class RoomServlet extends HttpServlet {
    private final RoomDao roomDao = new RoomDao();
    private final BookingDao bookingDao = new BookingDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        List<Room> rooms = roomDao.findAll();
        req.setAttribute("rooms", rooms);
        req.setAttribute("standardLimit", RoomPolicy.STANDARD_LIMIT);
        req.setAttribute("luxuryLimit", RoomPolicy.LUXURY_LIMIT);
        setAvailabilityAttributes(req);
        if ("edit".equalsIgnoreCase(action)) {
            int id = parseId(req.getParameter("id"));
            req.setAttribute("editRoom", roomDao.findById(id));
        }
        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/rooms.jsp");
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            String action = req.getParameter("action");
            if ("create".equalsIgnoreCase(action)) {
                Room room = buildRoom(req, 0);
                String error = validateRoom(room, 0);
                if (error != null) {
                    forwardWithError(req, resp, error, room, null);
                    return;
                }
                RoomPolicy.applyPrices(room);
                roomDao.create(room);
            } else if ("update".equalsIgnoreCase(action)) {
                int id = parseId(req.getParameter("id"));
                Room room = buildRoom(req, id);
                String error = validateRoom(room, id);
                if (error != null) {
                    forwardWithError(req, resp, error, room, room);
                    return;
                }
                RoomPolicy.applyPrices(room);
                roomDao.update(room);
            } else if ("delete".equalsIgnoreCase(action)) {
                int id = parseId(req.getParameter("id"));
                roomDao.delete(id);
            }
            resp.sendRedirect(req.getContextPath() + "/rooms");
        } catch (RuntimeException ex) {
            forwardWithError(req, resp, "Input error. Check number, type, and capacity.", null, null);
        }
    }

    private int parseId(String value) {
        return Integer.parseInt(value);
    }

    private Room buildRoom(HttpServletRequest req, int id) {
        Room room = new Room();
        room.setId(id);
        room.setNumber(req.getParameter("number"));
        room.setType(req.getParameter("type"));
        room.setCapacity(parseId(req.getParameter("capacity")));
        return room;
    }

    private String validateRoom(Room room, int ignoreId) {
        if (room.getNumber() == null || room.getNumber().trim().isEmpty()) {
            return "Room number is required.";
        }
        if (!RoomPolicy.isSupportedType(room.getType())) {
            return "Only Standard and Luxury room types are allowed.";
        }
        if (room.getCapacity() <= 0) {
            return "Capacity must be greater than 0.";
        }

        String normalizedType = RoomPolicy.normalizeType(room.getType());
        int limit = RoomPolicy.getLimitForType(normalizedType);
        int currentCount = roomDao.countByType(normalizedType, ignoreId);
        if (currentCount >= limit) {
            return normalizedType + " room limit reached. Max: " + limit + ".";
        }

        room.setType(normalizedType);
        return null;
    }

    private void forwardWithError(HttpServletRequest req, HttpServletResponse resp, String error,
                                  Room formRoom, Room editRoom) throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("rooms", roomDao.findAll());
        req.setAttribute("standardLimit", RoomPolicy.STANDARD_LIMIT);
        req.setAttribute("luxuryLimit", RoomPolicy.LUXURY_LIMIT);
        setAvailabilityAttributes(req);
        if (editRoom != null) {
            req.setAttribute("editRoom", editRoom);
        } else if (formRoom != null && formRoom.getId() > 0) {
            req.setAttribute("editRoom", formRoom);
        }
        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/rooms.jsp");
        dispatcher.forward(req, resp);
    }

    private void setAvailabilityAttributes(HttpServletRequest req) {
        int standardTotal = roomDao.countByType(RoomPolicy.TYPE_STANDARD);
        int luxuryTotal = roomDao.countByType(RoomPolicy.TYPE_LUXURY);
        Map<String, Integer> bookedRooms = bookingDao.countBookedRoomsByType(null);
        int standardBooked = bookedRooms.getOrDefault(RoomPolicy.TYPE_STANDARD, 0);
        int luxuryBooked = bookedRooms.getOrDefault(RoomPolicy.TYPE_LUXURY, 0);

        req.setAttribute("standardAvailable", Math.max(standardTotal - standardBooked, 0));
        req.setAttribute("luxuryAvailable", Math.max(luxuryTotal - luxuryBooked, 0));
    }
}
