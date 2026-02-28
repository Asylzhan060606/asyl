<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List,java.util.ArrayList,com.example.labka.hotel.BookingView,com.example.labka.hotel.Booking,com.example.labka.hotel.Room,com.example.labka.hotel.Guest" %>
<%
    String ctx = request.getContextPath();
    List<BookingView> bookings = (List<BookingView>) request.getAttribute("bookings");
    List<Room> rooms = (List<Room>) request.getAttribute("rooms");
    List<Guest> guests = (List<Guest>) request.getAttribute("guests");
    Booking editBooking = (Booking) request.getAttribute("editBooking");
    Booking formBooking = (Booking) request.getAttribute("formBooking");
    List<Integer> selectedGuestIds = (List<Integer>) request.getAttribute("selectedGuestIds");
    if (selectedGuestIds == null) {
        selectedGuestIds = new ArrayList<>();
    }
    if (formBooking == null) {
        formBooking = editBooking;
    }
    String error = (String) request.getAttribute("error");
    String formPaidAmount = (String) request.getAttribute("formPaidAmount");

    Integer standardTotal = (Integer) request.getAttribute("standardTotal");
    Integer luxuryTotal = (Integer) request.getAttribute("luxuryTotal");
    Integer standardBooked = (Integer) request.getAttribute("standardBooked");
    Integer luxuryBooked = (Integer) request.getAttribute("luxuryBooked");
    Integer standardAvailable = (Integer) request.getAttribute("standardAvailable");
    Integer luxuryAvailable = (Integer) request.getAttribute("luxuryAvailable");
%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Bookings</title>
    <link rel="stylesheet" href="<%= ctx %>/assets/app.css">
</head>
<body>
<div class="container">
    <div class="topbar">
        <div class="brand">
            <span class="brand-badge">H</span>
            Hotel Lab
        </div>
        <nav class="nav">
            <a href="<%= ctx %>/">Home</a>
            <a href="<%= ctx %>/rooms">Rooms</a>
            <a href="<%= ctx %>/guests">Guests</a>
            <a class="active" href="<%= ctx %>/bookings">Bookings</a>
        </nav>
    </div>

    <section class="hero">
        <div class="hero-card">
            <span class="badge">Bookings</span>
            <h1>Automatic day-based booking total</h1>
            <p>Standard rooms: total <strong><%= standardTotal == null ? 0 : standardTotal %></strong>, booked <strong><%= standardBooked == null ? 0 : standardBooked %></strong>, available <strong><%= standardAvailable == null ? 0 : standardAvailable %></strong>.</p>
            <p>Luxury rooms: total <strong><%= luxuryTotal == null ? 0 : luxuryTotal %></strong>, booked <strong><%= luxuryBooked == null ? 0 : luxuryBooked %></strong>, available <strong><%= luxuryAvailable == null ? 0 : luxuryAvailable %></strong>.</p>
            <p>Total payment formula: room day price * number of days.</p>
            <p>Example: Standard 15000 * 2 days = 30000 tg, 2026-02-14 -> 2026-02-16.</p>
        </div>
        <div class="hero-card">
            <h2><%= editBooking == null ? "Add booking" : "Edit booking" %></h2>
            <% if (error != null) { %>
            <div class="alert"><%= error %></div>
            <% } %>
            <form class="form-grid" method="post" action="<%= ctx %>/bookings">
                <input type="hidden" name="action" value="<%= editBooking == null ? "create" : "update" %>">
                <% if (editBooking != null) { %>
                <input type="hidden" name="id" value="<%= editBooking.getId() %>">
                <% } %>
                <label>Room:
                    <select name="roomId" required>
                        <% if (rooms != null) {
                            for (Room room : rooms) {
                                boolean selected = formBooking != null && room.getId() == formBooking.getRoomId();
                        %>
                        <option value="<%= room.getId() %>" <%= selected ? "selected" : "" %>>
                            <%= room.getNumber() %> (<%= room.getType() %>) - <%= room.getPricePerDay() %> tg/day
                        </option>
                        <% } } %>
                    </select>
                </label>
                <label>Guests:
                    <select name="guestIds" multiple size="4" required>
                        <% if (guests != null) {
                            for (Guest guest : guests) {
                                boolean selected = selectedGuestIds.contains(guest.getId());
                        %>
                        <option value="<%= guest.getId() %>" <%= selected ? "selected" : "" %>>
                            <%= guest.getFullName() %> - <%= guest.getPassportNumber() %>
                        </option>
                        <% } } %>
                    </select>
                </label>
                <label>Check-in:
                    <input type="date" name="checkIn" value="<%= formBooking == null ? "" : formBooking.getCheckIn() %>" required>
                </label>
                <label>Paid amount (tg):
                    <input type="number" name="paidAmount" min="1" step="1" value="<%= formPaidAmount == null ? "" : formPaidAmount %>" required>
                </label>
                <button type="submit"><%= editBooking == null ? "Add" : "Save" %></button>
                <% if (editBooking != null) { %>
                <a class="button-secondary" href="<%= ctx %>/bookings">Cancel</a>
                <% } %>
            </form>
        </div>
    </section>

    <section class="grid">
        <div class="card">
            <h3>Booking list</h3>
            <div class="table-wrap">
                <table class="table">
                    <tr>
                        <th>ID</th>
                        <th>Room</th>
                        <th>Type</th>
                        <th>Guests</th>
                        <th>Check-in</th>
                        <th>Check-out</th>
                        <th>Days</th>
                        <th>Total (tg)</th>
                        <th>Actions</th>
                    </tr>
                    <% if (bookings != null) {
                        for (BookingView booking : bookings) { %>
                    <tr>
                        <td><%= booking.getId() %></td>
                        <td><%= booking.getRoomNumber() %></td>
                        <td><%= booking.getRoomType() %></td>
                        <td><%= booking.getGuestNames() %></td>
                        <td><%= booking.getCheckIn() %></td>
                        <td><%= booking.getCheckOut() %></td>
                        <td><%= booking.getDays() %></td>
                        <td><%= booking.getTotalPrice() %></td>
                        <td class="actions">
                            <a class="button-secondary" href="<%= ctx %>/bookings?action=edit&id=<%= booking.getId() %>">Edit</a>
                            <form method="post" action="<%= ctx %>/bookings">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= booking.getId() %>">
                                <button type="submit">Delete</button>
                            </form>
                        </td>
                    </tr>
                    <% } } %>
                </table>
            </div>
        </div>
    </section>
</div>
<div class="footer">Hotel Lab - Booking management</div>
</body>
</html>
