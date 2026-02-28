<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="java.util.List,com.example.labka.hotel.Guest" %>
<%
    String ctx = request.getContextPath();
    List<Guest> guests = (List<Guest>) request.getAttribute("guests");
    Guest editGuest = (Guest) request.getAttribute("editGuest");
%>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Гости</title>
    <link rel="stylesheet" href="<%= ctx %>/assets/app.css">
</head>
<body>
<div class="container">
    <div class="topbar">
        <div class="brand">
            <span class="brand-badge">H</span>
            Лабораторная: Отель
        </div>
        <nav class="nav">
            <a href="<%= ctx %>/">Главная</a>
            <a href="<%= ctx %>/rooms">Номера</a>
            <a class="active" href="<%= ctx %>/guests">Гости</a>
            <a href="<%= ctx %>/bookings">Бронирования</a>
        </nav>
    </div>

    <section class="hero">
        <div class="hero-card">
            <span class="badge">Гости</span>
            <h1>Реестр гостей</h1>
            <p>Контактные данные и документы для регистрации и бронирования.</p>
        </div>
        <div class="hero-card">
            <h2><%= editGuest == null ? "Добавить гостя" : "Редактировать гостя" %></h2>
            <form class="form-grid" method="post" action="<%= ctx %>/guests">
                <input type="hidden" name="action" value="<%= editGuest == null ? "create" : "update" %>">
                <% if (editGuest != null) { %>
                <input type="hidden" name="id" value="<%= editGuest.getId() %>">
                <% } %>
                <input type="text" name="fullName" placeholder="ФИО" value="<%= editGuest == null ? "" : editGuest.getFullName() %>" required>
                <input type="text" name="phone" placeholder="Телефон" value="<%= editGuest == null ? "" : editGuest.getPhone() %>" required>
                <input type="text" name="passportNumber" placeholder="Паспорт" value="<%= editGuest == null ? "" : editGuest.getPassportNumber() %>" required>
                <input type="text" name="nationalId" placeholder="ИИН" value="<%= editGuest == null ? "" : editGuest.getNationalId() %>" required>
                <button type="submit"><%= editGuest == null ? "Добавить" : "Сохранить" %></button>
                <% if (editGuest != null) { %>
                <a class="button-secondary" href="<%= ctx %>/guests">Отмена</a>
                <% } %>
            </form>
        </div>
    </section>

    <section class="grid">
        <div class="card">
            <h3>Список гостей</h3>
            <div class="table-wrap">
                <table class="table">
                    <tr>
                        <th>ID</th>
                        <th>ФИО</th>
                        <th>Телефон</th>
                        <th>Паспорт</th>
                        <th>ИИН</th>
                        <th>Действия</th>
                    </tr>
                    <% if (guests != null) {
                        for (Guest guest : guests) { %>
                    <tr>
                        <td><%= guest.getId() %></td>
                        <td><%= guest.getFullName() %></td>
                        <td><%= guest.getPhone() %></td>
                        <td><%= guest.getPassportNumber() == null ? "" : guest.getPassportNumber() %></td>
                        <td><%= guest.getNationalId() == null ? "" : guest.getNationalId() %></td>
                        <td class="actions">
                            <a class="button-secondary" href="<%= ctx %>/guests?action=edit&id=<%= guest.getId() %>">Изменить</a>
                            <form method="post" action="<%= ctx %>/guests">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= guest.getId() %>">
                                <button type="submit">Удалить</button>
                            </form>
                        </td>
                    </tr>
                    <% } } %>
                </table>
            </div>
        </div>
    </section>
</div>
<div class="footer">Лабораторная: Отель • Управление гостями</div>
</body>
</html>
