<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ page import="java.util.List,java.util.Map" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.text.DecimalFormat" %>

<%!
    private String esc(Object value) {
        if (value == null) return "";

        return String.valueOf(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String money(Object value) {
        if (value == null) return "0.00";

        DecimalFormat df = new DecimalFormat("#,##0.00");
        return df.format(value);
    }

    private String paymentClass(Object value) {
        if ("PAID".equalsIgnoreCase(String.valueOf(value))) {
            return "completed";
        }

        return "pending";
    }
%>

<%
    String ctx = request.getContextPath();

    String studentName =
        (String) request.getAttribute("studentName");

    if (studentName == null) {
        response.sendRedirect(ctx + "/wages");
        return;
    }

    List<Map<String, Object>> payments =
        (List<Map<String, Object>>)
        request.getAttribute("payments");

    BigDecimal totalEarnings =
        (BigDecimal) request.getAttribute("totalEarnings");

    BigDecimal totalPaid =
        (BigDecimal) request.getAttribute("totalPaid");

    BigDecimal totalPending =
        (BigDecimal) request.getAttribute("totalPending");

    String filter =
        (String) request.getAttribute("filter");

    if (filter == null) {
        filter = "ALL";
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1">

    <title>Wage Summary | SiswaGigs</title>

    <link rel="stylesheet"
          href="<%= ctx %>/StudentDashboard.css">

</head>

<body>

    <!-- NAVIGATION BAR -->

    <header class="top">

        <div class="bar">

            <a class="brand" href="<%= ctx %>/dashboard">
                SiswaGigs
            </a>

            <nav class="main">

                <a href="<%= ctx %>/dashboard">
                    Dashboard
                </a>

                <a href="<%= ctx %>/dashboard#posted-gigs">
                    My Posted Gigs
                </a>

                <a href="<%= ctx %>/dashboard#applications">
                    My Applications
                </a>

                <a href="<%= ctx %>/dashboard#active-gigs">
                    My Jobs
                </a>

                <a href="<%= ctx %>/wages"
                   aria-current="page">
                    Wage Summary
                </a>

            </nav>

            <div class="who">

                <a class="profile-link"
                   href="<%= ctx %>/dashboard#profile">

                    <span class="profile-avatar">S</span>

                    <span><%= esc(studentName) %></span>

                </a>

            </div>

        </div>

    </header>

    <!-- MAIN CONTENT -->

    <main id="main">

        <h1>Wage Summary</h1>

        <p class="lead">
            Track your earnings and payment history.
        </p>

        <!-- EARNINGS STATISTICS -->

        <div class="grid g3">

            <div class="card stat">

                <b>RM <%= money(totalEarnings) %></b>

                <span>Total Earnings</span>

            </div>

            <div class="card stat">

                <b>RM <%= money(totalPaid) %></b>

                <span>Total Paid</span>

            </div>

            <div class="card stat">

                <b>RM <%= money(totalPending) %></b>

                <span>Pending Payment</span>

            </div>

        </div>

        <!-- PAYMENT HISTORY -->

        <section class="dashboard-section">

            <div class="panel-heading">

                <div>

                    <h2>Payment History</h2>

                    <p>
                        View payments from your completed gigs.
                    </p>

                </div>

            </div>

            <!-- PAYMENT STATUS FILTER -->

            <form action="<%= ctx %>/wages"
                  method="GET"
                  class="filter-form">

                <label for="status">
                    Filter by status:
                </label>

                <select name="status"
                        id="status"
                        class="filter-select">

                    <option value="ALL"
                        <%= "ALL".equals(filter)
                            ? "selected" : "" %>>

                        All Payments

                    </option>

                    <option value="PAID"
                        <%= "PAID".equals(filter)
                            ? "selected" : "" %>>

                        Paid

                    </option>

                    <option value="PENDING"
                        <%= "PENDING".equals(filter)
                            ? "selected" : "" %>>

                        Pending

                    </option>

                </select>

                <button type="submit"
                        class="filter-button">

                    Filter

                </button>

                <a href="<%= ctx %>/wages"
                   class="reset-button">

                    Reset

                </a>

            </form>

            <!-- PAYMENT TABLE -->

            <div class="tw">

                <table>

                    <thead>

                        <tr>
                            <th>Payment ID</th>
                            <th>Gig Title</th>
                            <th>Amount (RM)</th>
                            <th>Payment Status</th>
                            <th>Payment Date</th>
                        </tr>

                    </thead>

                    <tbody>

                    <% if (payments == null ||
                           payments.isEmpty()) { %>

                        <tr>

                            <td colspan="5"
                                class="empty-state">

                                No payment records found.

                            </td>

                        </tr>

                    <% } else {

                        for (Map<String, Object> payment :
                                payments) { %>

                        <tr>

                            <td>
                                #<%= esc(payment.get("paymentId")) %>
                            </td>

                            <td class="item-title">

                                <%= esc(payment.get("title")) %>

                            </td>

                            <td>

                                <%= money(payment.get("amount")) %>

                            </td>

                            <td>

                                <span class="status-badge
                                    <%= paymentClass(
                                        payment.get("status")) %>">

                                    <%= esc(payment.get("status")) %>

                                </span>

                            </td>

                            <td>

                                <%= payment.get("paymentDate") == null
                                    ? "Not paid yet"
                                    : esc(payment.get("paymentDate")) %>

                            </td>

                        </tr>

                    <%  }
                       } %>

                    </tbody>

                </table>

            </div>

        </section>

        <!-- PAYMENT INFORMATION -->

        <section class="dashboard-section">

            <div class="card">

                <h2>Payment Information</h2>

                <p>
                    Total earnings include recorded payments
                    from your completed gigs.
                </p>

                <p>
                    Pending payments are wages that have not
                    been paid yet.
                </p>

                <p>
                    Paid payments are wages recorded as
                    successfully paid.
                </p>

            </div>

        </section>

        <!-- BACK TO DASHBOARD -->

        <a href="<%= ctx %>/dashboard"
           class="back-button">

            Back to Dashboard

        </a>

    </main>

    <!-- FOOTER -->

    <footer class="foot">

        SiswaGigs &middot; Student gig marketplace for UiTM

    </footer>

</body>

</html>