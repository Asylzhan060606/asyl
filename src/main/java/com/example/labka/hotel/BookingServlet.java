package com.example.labka.hotel;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/bookings")
public class BookingServlet extends HttpServlet {
    private final BookingDao bookingDao = new BookingDao();
    private final RoomDao roomDao = new RoomDao();
    private final GuestDao guestDao = new GuestDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        req.setAttribute("bookings", bookingDao.findAll());
        req.setAttribute("rooms", roomDao.findAll());
        req.setAttribute("guests", guestDao.findAll());
        setAvailabilityAttributes(req);

        if ("edit".equalsIgnoreCase(action)) {
            int id = parseId(req.getParameter("id"));
            Booking edit = bookingDao.findById(id);
            req.setAttribute("editBooking", edit);
            req.setAttribute("formBooking", edit);
            if (edit != null) {
                req.setAttribute("selectedGuestIds", new ArrayList<>(edit.getGuestIds()));
                req.setAttribute("formPaidAmount", calculatePaidAmount(edit));
            }
        }

        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/bookings.jsp");
        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String paidAmount = req.getParameter("paidAmount");
        try {
            String action = req.getParameter("action");
            if ("create".equalsIgnoreCase(action)) {
                Booking booking = buildBooking(req);
                String error = validateBooking(booking, 0);
                if (error != null) {
                    forwardWithError(req, resp, error, booking, null, paidAmount);
                    return;
                }
                bookingDao.create(booking);
            } else if ("update".equalsIgnoreCase(action)) {
                Booking booking = buildBooking(req);
                booking.setId(parseId(req.getParameter("id")));
                String error = validateBooking(booking, booking.getId());
                if (error != null) {
                    forwardWithError(req, resp, error, booking, booking, paidAmount);
                    return;
                }
                bookingDao.update(booking);
            } else if ("delete".equalsIgnoreCase(action)) {
                int id = parseId(req.getParameter("id"));
                bookingDao.delete(id);
            }
            resp.sendRedirect(req.getContextPath() + "/bookings");
        } catch (IllegalArgumentException ex) {
            forwardWithError(req, resp, ex.getMessage(), null, null, paidAmount);
        }
    }

    private Booking buildBooking(HttpServletRequest req) {
        int roomId = parseId(req.getParameter("roomId"));
        Room room = roomDao.findById(roomId);
        if (room == null) {
            throw new IllegalArgumentException("Room not found.");
        }

        List<Integer> guestIds = parseIds(req.getParameterValues("guestIds"));
        LocalDate checkIn = LocalDate.parse(req.getParameter("checkIn"));
        BigDecimal paidAmount = parseAmount(req.getParameter("paidAmount"));

        BigDecimal dayPrice = room.getPricePerDay();
        if (dayPrice == null || dayPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Room day price is not set.");
        }

        BigDecimal[] result = paidAmount.divideAndRemainder(dayPrice);
        if (result[1].compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Payment must be multiple of day price.");
        }

        long days;
        try {
            days = result[0].longValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Invalid day count from payment.");
        }

        if (days <= 0) {
            throw new IllegalArgumentException("Payment should be for at least 1 day.");
        }

        LocalDate checkOut = checkIn.plusDays(days);
        return new Booking(0, roomId, guestIds, checkIn, checkOut);
    }

    private BigDecimal parseAmount(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Paid amount is required.");
        }
        try {
            BigDecimal amount = new BigDecimal(value.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Paid amount must be greater than 0.");
            }
            return amount;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Paid amount format is invalid.");
        }
    }

    private int parseId(String value) {
        return Integer.parseInt(value);
    }

    private List<Integer> parseIds(String[] values) {
        List<Integer> ids = new ArrayList<>();
        if (values == null) {
            return ids;
        }
        for (String value : values) {
            ids.add(parseId(value));
        }
        return ids;
    }

    private String validateBooking(Booking booking, int ignoreId) {
        if (booking.getGuestIds() == null || booking.getGuestIds().isEmpty()) {
            return "Select at least one guest.";
        }
        if (booking.getCheckIn() == null || booking.getCheckOut() == null) {
            return "Check-in and check-out dates are required.";
        }
        if (!booking.getCheckOut().isAfter(booking.getCheckIn())) {
            return "Check-out date must be after check-in date.";
        }
        if (bookingDao.hasConflict(booking, ignoreId)) {
            return "Room is already booked for selected dates.";
        }
        return null;
    }

    private void forwardWithError(HttpServletRequest req, HttpServletResponse resp, String error,
                                  Booking formBooking, Booking editBooking, String formPaidAmount)
            throws ServletException, IOException {
        req.setAttribute("error", error);
        req.setAttribute("bookings", bookingDao.findAll());
        req.setAttribute("rooms", roomDao.findAll());
        req.setAttribute("guests", guestDao.findAll());
        setAvailabilityAttributes(req);
        req.setAttribute("formBooking", formBooking);
        req.setAttribute("formPaidAmount", formPaidAmount);
        if (editBooking != null) {
            req.setAttribute("editBooking", editBooking);
        }
        if (formBooking != null) {
            req.setAttribute("selectedGuestIds", new ArrayList<>(formBooking.getGuestIds()));
        }
        RequestDispatcher dispatcher = req.getRequestDispatcher("/WEB-INF/views/bookings.jsp");
        dispatcher.forward(req, resp);
    }

    private void setAvailabilityAttributes(HttpServletRequest req) {
        int standardTotal = roomDao.countByType(RoomPolicy.TYPE_STANDARD);
        int luxuryTotal = roomDao.countByType(RoomPolicy.TYPE_LUXURY);
        Map<String, Integer> bookedRooms = bookingDao.countBookedRoomsByType(null);
        int standardBooked = bookedRooms.getOrDefault(RoomPolicy.TYPE_STANDARD, 0);
        int luxuryBooked = bookedRooms.getOrDefault(RoomPolicy.TYPE_LUXURY, 0);

        req.setAttribute("standardTotal", standardTotal);
        req.setAttribute("luxuryTotal", luxuryTotal);
        req.setAttribute("standardBooked", standardBooked);
        req.setAttribute("luxuryBooked", luxuryBooked);
        req.setAttribute("standardAvailable", Math.max(standardTotal - standardBooked, 0));
        req.setAttribute("luxuryAvailable", Math.max(luxuryTotal - luxuryBooked, 0));
    }

    private String calculatePaidAmount(Booking booking) {
        if (booking == null) {
            return "";
        }
        Room room = roomDao.findById(booking.getRoomId());
        if (room == null || room.getPricePerDay() == null) {
            return "";
        }
        long days = ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut());
        if (days <= 0) {
            return "";
        }
        return room.getPricePerDay().multiply(BigDecimal.valueOf(days)).toPlainString();
    }
}
