package com.legacytracker;

import java.sql.*;
import java.util.Scanner;

public class ConstructionTrackerApp {

    static String url = "jdbc:postgresql://localhost:5432/construction_tracker";
    static String user = "jd";
    static String pass = "";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        Class.forName("org.postgresql.Driver");
        boolean run = true;
        while (run) {
            System.out.println("\n==== Construction Cost & Asset Tracker ====");
            System.out.println("1. Create Project");
            System.out.println("2. Add Line Item (Labor/Material)");
            System.out.println("3. Add Change Order");
            System.out.println("4. View Budget Summary");
            System.out.println("5. Add Equipment");
            System.out.println("6. Check Out Equipment");
            System.out.println("7. Check In Equipment");
            System.out.println("8. View Equipment Status");
            System.out.println("9. Search Projects By Name");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            if (choice.equals("1")) {
                createProject();
            } else if (choice.equals("2")) {
                addLineItem();
            } else if (choice.equals("3")) {
                addChangeOrder();
            } else if (choice.equals("4")) {
                viewBudgetSummary();
            } else if (choice.equals("5")) {
                addEquipment();
            } else if (choice.equals("6")) {
                checkOutEquipment();
            } else if (choice.equals("7")) {
                checkInEquipment();
            } else if (choice.equals("8")) {
                viewEquipmentStatus();
            } else if (choice.equals("9")) {
                searchProjects();
            } else if (choice.equals("0")) {
                run = false;
            } else {
                System.out.println("Invalid choice");
            }
        }
        System.out.println("Bye");
    }

    static void createProject() throws Exception {
        System.out.print("Project name: ");
        String name = sc.nextLine();
        System.out.print("Budget: ");
        double budget = Double.parseDouble(sc.nextLine());

        Connection c = DriverManager.getConnection(url, user, pass);
        PreparedStatement ps = c.prepareStatement("INSERT INTO projects (name, budget) VALUES (?, ?)");
        ps.setString(1, name);
        ps.setDouble(2, budget);
        ps.executeUpdate();
        ps.close();
        c.close();
        System.out.println("Project created.");
    }

    static void addLineItem() throws Exception {
        System.out.print("Project id: ");
        int pid = Integer.parseInt(sc.nextLine());
        System.out.print("Description: ");
        String desc = sc.nextLine();
        System.out.print("Category (LABOR/MATERIAL): ");
        String cat = sc.nextLine();
        System.out.print("Cost: ");
        double cost = Double.parseDouble(sc.nextLine());

        Connection c = DriverManager.getConnection(url, user, pass);
        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO line_items (project_id, description, category, cost) VALUES (?, ?, ?, ?)");
        ps.setInt(1, pid);
        ps.setString(2, desc);
        ps.setString(3, cat);
        ps.setDouble(4, cost);
        ps.executeUpdate();
        ps.close();
        c.close();

        // print running total right here since we're already connected to the idea of this project
        printRunningTotal(pid);
    }

    static void addChangeOrder() throws Exception {
        System.out.print("Project id: ");
        int pid = Integer.parseInt(sc.nextLine());
        System.out.print("Description: ");
        String desc = sc.nextLine();
        System.out.print("Cost delta (+/-): ");
        double delta = Double.parseDouble(sc.nextLine());

        Connection c = DriverManager.getConnection(url, user, pass);
        PreparedStatement ps = c.prepareStatement(
                "INSERT INTO change_orders (project_id, description, cost_delta) VALUES (?, ?, ?)");
        ps.setInt(1, pid);
        ps.setString(2, desc);
        ps.setDouble(3, delta);
        ps.executeUpdate();
        ps.close();
        c.close();

        printRunningTotal(pid);
    }

    static void printRunningTotal(int pid) throws Exception {
        Connection c = DriverManager.getConnection(url, user, pass);

        PreparedStatement ps1 = c.prepareStatement("SELECT budget, name FROM projects WHERE id = ?");
        ps1.setInt(1, pid);
        ResultSet rs1 = ps1.executeQuery();
        double budget = 0;
        String name = "";
        if (rs1.next()) {
            budget = rs1.getDouble("budget");
            name = rs1.getString("name");
        }

        PreparedStatement ps2 = c.prepareStatement("SELECT COALESCE(SUM(cost),0) as total FROM line_items WHERE project_id = ?");
        ps2.setInt(1, pid);
        ResultSet rs2 = ps2.executeQuery();
        double lineTotal = 0;
        if (rs2.next()) {
            lineTotal = rs2.getDouble("total");
        }

        PreparedStatement ps3 = c.prepareStatement("SELECT COALESCE(SUM(cost_delta),0) as total FROM change_orders WHERE project_id = ?");
        ps3.setInt(1, pid);
        ResultSet rs3 = ps3.executeQuery();
        double coTotal = 0;
        if (rs3.next()) {
            coTotal = rs3.getDouble("total");
        }

        double spent = lineTotal + coTotal;
        System.out.println(name + " -- Budget: " + budget + " | Spent: " + spent + " | Remaining: " + (budget - spent));
        if (spent > budget) {
            System.out.println("*** OVER BUDGET ***");
        }

        c.close();
    }

    static void viewBudgetSummary() throws Exception {
        Connection c = DriverManager.getConnection(url, user, pass);
        Statement st = c.createStatement();
        ResultSet rs = st.executeQuery("SELECT id, name, budget FROM projects ORDER BY id");
        while (rs.next()) {
            int pid = rs.getInt("id");
            System.out.println("---");
            printRunningTotal(pid);
        }
        c.close();
    }

    static void addEquipment() throws Exception {
        System.out.print("Equipment name: ");
        String name = sc.nextLine();
        System.out.print("Type: ");
        String type = sc.nextLine();

        Connection c = DriverManager.getConnection(url, user, pass);
        PreparedStatement ps = c.prepareStatement("INSERT INTO equipment (name, type, status) VALUES (?, ?, 'AVAILABLE')");
        ps.setString(1, name);
        ps.setString(2, type);
        ps.executeUpdate();
        ps.close();
        c.close();
        System.out.println("Equipment added.");
    }

    static void checkOutEquipment() throws Exception {
        System.out.print("Equipment id: ");
        int eid = Integer.parseInt(sc.nextLine());
        System.out.print("Project id: ");
        int pid = Integer.parseInt(sc.nextLine());
        System.out.print("Checked out by: ");
        String who = sc.nextLine();

        Connection c = DriverManager.getConnection(url, user, pass);

        Statement st = c.createStatement();
        ResultSet rs = st.executeQuery("SELECT status FROM equipment WHERE id = " + eid);
        String status = null;
        if (rs.next()) {
            status = rs.getString("status");
        }
        if (status == null) {
            System.out.println("No such equipment.");
            c.close();
            return;
        }
        if (status.equals("CHECKED_OUT")) {
            System.out.println("Equipment already checked out.");
            c.close();
            return;
        }

        PreparedStatement ps1 = c.prepareStatement("UPDATE equipment SET status = 'CHECKED_OUT' WHERE id = ?");
        ps1.setInt(1, eid);
        ps1.executeUpdate();

        PreparedStatement ps2 = c.prepareStatement(
                "INSERT INTO equipment_checkouts (equipment_id, project_id, checked_out_by, checkout_time) VALUES (?, ?, ?, now())");
        ps2.setInt(1, eid);
        ps2.setInt(2, pid);
        ps2.setString(3, who);
        ps2.executeUpdate();

        c.close();
        System.out.println("Checked out.");
    }

    static void checkInEquipment() throws Exception {
        System.out.print("Equipment id: ");
        int eid = Integer.parseInt(sc.nextLine());

        Connection c = DriverManager.getConnection(url, user, pass);

        PreparedStatement ps1 = c.prepareStatement("UPDATE equipment SET status = 'AVAILABLE' WHERE id = ?");
        ps1.setInt(1, eid);
        ps1.executeUpdate();

        PreparedStatement ps2 = c.prepareStatement(
                "UPDATE equipment_checkouts SET checkin_time = now() WHERE equipment_id = ? AND checkin_time IS NULL");
        ps2.setInt(1, eid);
        ps2.executeUpdate();

        c.close();
        System.out.println("Checked in.");
    }

    static void viewEquipmentStatus() throws Exception {
        Connection c = DriverManager.getConnection(url, user, pass);
        Statement st = c.createStatement();
        ResultSet rs = st.executeQuery("SELECT id, name, type, status FROM equipment ORDER BY id");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " + rs.getString("name") + " | " + rs.getString("type") + " | " + rs.getString("status"));
        }
        c.close();
    }

    static void searchProjects() throws Exception {
        System.out.print("Search by name contains: ");
        String q = sc.nextLine();

        Connection c = DriverManager.getConnection(url, user, pass);
        Statement st = c.createStatement();
        ResultSet rs = st.executeQuery("SELECT id, name, budget FROM projects WHERE name LIKE '%" + q + "%'");
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " | " + rs.getString("name") + " | " + rs.getDouble("budget"));
        }
        c.close();
    }
}
