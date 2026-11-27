package com.human.mini_prj;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String password = "123!@#qwe";

        String encodedPassword =
                encoder.encode(password);

        System.out.println(encodedPassword);
    }
}