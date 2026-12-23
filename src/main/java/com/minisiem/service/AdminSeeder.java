package com.minisiem.service;

import com.minisiem.dao.UserDAO;
import com.minisiem.model.Role;
import com.minisiem.security.PasswordHasher;
import java.util.Scanner;

/** Run once (right-click > Run) to create the first accounts. Password is typed in the Run console. */
public class AdminSeeder {
    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        System.out.print("Username: ");
        String username = in.nextLine().trim();
        System.out.print("Password: ");
        char[] password = in.nextLine().toCharArray();
        System.out.print("Role (ADMINISTRATEUR / ANALYSTE): ");
        Role role = Role.valueOf(in.nextLine().trim().toUpperCase());

        new UserDAO().create(username, PasswordHasher.hash(password), role);
        System.out.println("User created: " + username + " (" + role + ")");
    }
}
