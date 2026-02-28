<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List,com.example.labka.hotel.Room" %>
<%
    String ctx = request.getContextPath();
    List<Room> rooms = (List<Room>) request.getAttribute("rooms");
    Room editRoom = (Room) request.getAttribute("editRoom");
    String error = (String) request.getAttribute("error");
    Integer standardLimit = (Integer) request.getAttribute("standardLimit");
    Integer luxuryLimit = (Integer) request.getAttribute("luxuryLimit");
    Integer standardAvailable = (Integer) request.getAttribute("standardAvailable");
    Integer luxuryAvailable = (Integer) request.getAttribute("luxuryAvailable");
%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Rooms</title>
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
            <a class="active" href="<%= ctx %>/rooms">Rooms</a>
            <a href="<%= ctx %>/guests">Guests</a>
            <a href="<%= ctx %>/bookings">Bookings</a>
        </nav>
    </div>

    <section class="hero">
        <div class="hero-card">
            <span class="badge">Rooms</span>
            <h1>Room limits and fixed tariffs</h1>
            <p>Standard limit: <strong><%= standardLimit == null ? 10 : standardLimit %></strong></p>
            <p>Luxury limit: <strong><%= luxuryLimit == null ? 5 : luxuryLimit %></strong></p>
            <p>Standard available now: <strong><%= standardAvailable == null ? 0 : standardAvailable %></strong></p>
            <p>Luxury available now: <strong><%= luxuryAvailable == null ? 0 : luxuryAvailable %></strong></p>
            <p>Standard tariffs: day 15000 tg, half-day 9000 tg, hour 2500 tg.</p>
            <p>Luxury tariffs: day 30000 tg, half-day 18000 tg, hour 5000 tg.</p>
            <p>Tariffs are assigned automatically by room type.</p>
        </div>
        <div class="hero-card">
            <h2><%= editRoom == null ? "Add room" : "Edit room" %></h2>
            <% if (error != null) { %>
            <div class="alert"><%= error %></div>
            <% } %>
            <form class="form-grid" method="post" action="<%= ctx %>/rooms">
                <input type="hidden" name="action" value="<%= editRoom == null ? "create" : "update" %>">
                <% if (editRoom != null) { %>
                <input type="hidden" name="id" value="<%= editRoom.getId() %>">
                <% } %>
                <input type="text" name="number" placeholder="Room number" value="<%= editRoom == null ? "" : editRoom.getNumber() %>" required>
                <select name="type" required>
                    <option value="" disabled <%= editRoom == null || editRoom.getType() == null ? "selected" : "" %>>Select type</option>
                    <option value="Standard" <%= editRoom != null && "Standard".equalsIgnoreCase(editRoom.getType()) ? "selected" : "" %>>Standard</option>
                    <option value="Luxury" <%= editRoom != null && "Luxury".equalsIgnoreCase(editRoom.getType()) ? "selected" : "" %>>Luxury</option>
                </select>
                <input type="number" name="capacity" placeholder="Capacity" value="<%= editRoom == null ? "" : editRoom.getCapacity() %>" required>
                <button type="submit"><%= editRoom == null ? "Add" : "Save" %></button>
                <% if (editRoom != null) { %>
                <a class="button-secondary" href="<%= ctx %>/rooms">Cancel</a>
                <% } %>
            </form>
        </div>
    </section>

    <section class="grid">
        <div class="card">
            <h3>Room list</h3>
            <div class="table-wrap">
                <table class="table">
                    <tr>
                        <th>ID</th>
                        <th>Number</th>
                        <th>Type</th>
                        <th>Day (tg)</th>
                        <th>Half-day (tg)</th>
                        <th>Hour (tg)</th>
                        <th>Capacity</th>
                        <th>Actions</th>
                    </tr>
                    <% if (rooms != null) {
                        for (Room room : rooms) { %>
                    <tr>
                        <td><%= room.getId() %></td>
                        <td><%= room.getNumber() %></td>
                        <td><%= room.getType() %></td>
                        <td><%= room.getPricePerDay() %></td>
                        <td><%= room.getPricePerHalfDay() %></td>
                        <td><%= room.getPricePerHour() %></td>
                        <td><%= room.getCapacity() %></td>
                        <td class="actions">
                            <a class="button-secondary" href="<%= ctx %>/rooms?action=edit&id=<%= room.getId() %>">Edit</a>
                            <form method="post" action="<%= ctx %>/rooms">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= room.getId() %>">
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
<div class="footer">Hotel Lab - Room management</div>
</body>
</html>
