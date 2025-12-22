package com.cdac.freelancer;

public class test {
    public static void main(String[] args) {
        System.out.println(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("abcd@1234"));
    }
}
