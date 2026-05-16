// src/main/java/com/example/backend/util/JwtKeyGenerator.java
package com.example.backend.util;

import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;

import java.security.Key;
import java.util.Base64;

public class JwtKeyGenerator {
    public static void main(String[] args) {
        // Generate a secure HS512 key
        Key key = Keys.secretKeyFor(SignatureAlgorithm.HS512);

        // Print out the Base64-encoded form
        String base64Key = Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println("Copy this into your application.properties:");
        System.out.println(base64Key);
    }
}
